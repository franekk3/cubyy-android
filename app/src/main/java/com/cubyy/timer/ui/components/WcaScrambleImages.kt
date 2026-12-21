package com.cubyy.timer.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.RectF
import android.util.LruCache
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.caverock.androidsvg.SVG
import com.cubyy.timer.scramble.RoundedStickers
import com.cubyy.timer.scramble.WcaEvent
import com.cubyy.timer.ui.localization.LocalAppLanguage
import com.cubyy.timer.ui.localization.Text
import com.cubyy.timer.ui.localization.localize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.sqrt

/** Displays vector scramble diagrams. Multi-Blind shows each cube separately. */
@Composable
fun WcaScrambleImages(
    eventId: String,
    scramble: String,
    imageScale: Float = 1f,
    modifier: Modifier = Modifier,
    allowSave: Boolean = false
) {
    val lines = if (eventId == "333mbf") {
        scramble.lineSequence().map(String::trim).filter(String::isNotEmpty).toList()
    } else listOf(scramble.trim()).filter(String::isNotEmpty)

    if (lines.size <= 1) {
        val renderEventId = if (eventId == "333mbf") WcaEvent.CUBE_3_BLIND.id else eventId
        WcaScrambleImage(renderEventId, lines.firstOrNull().orEmpty(), imageScale, modifier, allowSave)
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(lines) { index, line ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Cube ${index + 1}", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                    WcaScrambleImage(
                        WcaEvent.CUBE_3_BLIND.id, line, imageScale,
                        Modifier.fillMaxWidth().aspectRatio(1.35f), allowSave
                    )
                }
            }
        }
    }
}

private data class DiagramKey(val event: String, val scramble: String)
private data class Diagram(val svg: SVG, val width: Float, val height: Float, val bounds: RectF) {
    // AndroidSVG documents are shared by the preview and PNG export.
    fun draw(canvas: AndroidCanvas) = synchronized(svg) {
        svg.renderToCanvas(canvas, RectF(0f, 0f, width, height))
    }
}

private object DiagramCache {
    val diagrams = object : LruCache<DiagramKey, Diagram>(24) {}
    val previews = object : LruCache<DiagramKey, Bitmap>(16 * 1024 * 1024) {
        override fun sizeOf(key: DiagramKey, value: Bitmap): Int = value.byteCount
    }
    val renderSlots = Semaphore(2)
}

// TNoodle sets fixed pixel dimensions on the root SVG. AndroidSVG gives those
// precedence over the requested viewport, so scaled renders would keep the
// original dimensions and crop to a corner. Keep the viewBox and let the
// requested viewport control the output size.
private val svgRoot = Regex("""<svg\b[^>]*>""")
private val rootDimensions = Regex("""\s(?:width|height)="[^"]*"""")
private fun withScalableViewport(svg: String): String {
    val root = svgRoot.find(svg) ?: return svg
    return svg.replaceRange(root.range, rootDimensions.replace(root.value, ""))
}

private val viewBoxPattern = Regex("viewBox=[\"']\\s*[-+0-9.eE]+\\s+[-+0-9.eE]+\\s+([0-9.]+)\\s+([0-9.]+)[\"']")

private fun loadDiagram(eventId: String, scramble: String): Diagram {
    val svg = RoundedStickers.apply(WcaEvent.fromId(eventId).drawScrambleSvg(scramble), eventId)
    val size = viewBoxPattern.find(svg)?.groupValues
    val width = size?.getOrNull(1)?.toFloatOrNull()?.coerceAtLeast(1f) ?: 130f
    val height = size?.getOrNull(2)?.toFloatOrNull()?.coerceAtLeast(1f) ?: 98f
    val document = SVG.getFromString(withScalableViewport(svg))
    // Determine transparent margins at a small scale before rendering the preview.
    val scale = minOf(3f, 1024f / maxOf(width, height))
    val thumb = Bitmap.createBitmap(
        ceil(width * scale).toInt().coerceAtLeast(1),
        ceil(height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888
    )
    document.renderToCanvas(AndroidCanvas(thumb), RectF(0f, 0f, thumb.width.toFloat(), thumb.height.toFloat()))
    val row = IntArray(thumb.width)
    var left = thumb.width
    var right = -1
    var top = thumb.height
    var bottom = -1
    for (y in 0 until thumb.height) {
        thumb.getPixels(row, 0, thumb.width, 0, y, thumb.width, 1)
        var first = 0
        while (first < row.size && row[first] ushr 24 == 0) first++
        if (first == row.size) continue
        var last = row.lastIndex
        while (last > first && row[last] ushr 24 == 0) last--
        left = minOf(left, first)
        right = maxOf(right, last)
        top = minOf(top, y)
        bottom = y
    }
    val bounds = if (right < left) RectF(0f, 0f, width, height) else {
        val sx = width / thumb.width
        val sy = height / thumb.height
        RectF(
            (left - 2).coerceAtLeast(0) * sx, (top - 2).coerceAtLeast(0) * sy,
            (right + 3).coerceAtMost(thumb.width) * sx, (bottom + 3).coerceAtMost(thumb.height) * sy
        )
    }
    thumb.recycle()
    return Diagram(document, width, height, bounds)
}

// Render above screen resolution, then let Compose fit the cropped image
// into the original preview area. This keeps the same sizing as the bitmap preview.
private fun previewBitmap(diagram: Diagram): Bitmap {
    val bounds = diagram.bounds
    val scale = minOf(
        1024f / maxOf(bounds.width(), bounds.height()),
        sqrt(1_000_000f / (bounds.width() * bounds.height()))
    )
    val bitmap = Bitmap.createBitmap(
        ceil(bounds.width() * scale).toInt().coerceAtLeast(1),
        ceil(bounds.height() * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888
    )
    val canvas = AndroidCanvas(bitmap)
    canvas.scale(scale, scale)
    canvas.translate(-bounds.left, -bounds.top)
    diagram.draw(canvas)
    return bitmap
}

private fun exportBitmap(diagram: Diagram): Bitmap {
    val bounds = diagram.bounds
    // High resolution for sharing, with an 8 megapixel memory ceiling.
    val scale = minOf(3072f / maxOf(bounds.width(), bounds.height()), sqrt(8_000_000f / (bounds.width() * bounds.height())))
    val bitmap = Bitmap.createBitmap(
        ceil(bounds.width() * scale).toInt().coerceAtLeast(1),
        ceil(bounds.height() * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888
    )
    val canvas = AndroidCanvas(bitmap)
    canvas.scale(scale, scale)
    canvas.translate(-bounds.left, -bounds.top)
    diagram.draw(canvas)
    return bitmap
}

@Composable
private fun Modifier.saveDiagramOnLongPress(diagram: Diagram?, eventId: String): Modifier {
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null && diagram != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    runCatching {
                        val bitmap = exportBitmap(diagram)
                        try {
                            context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } == true
                        } finally {
                            bitmap.recycle()
                        }
                    }.getOrDefault(false)
                }
                Toast.makeText(
                    context, localize(if (saved) "Scramble image saved" else "Could not save scramble image", language),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    if (diagram == null) return this
    val label = localize("Save scramble image", language)
    val save = { launcher.launch("cubyy-scramble-$eventId.png") }
    return this
        .semantics { onLongClick(label = label) { save(); true } }
        .pointerInput(diagram, eventId) { detectTapGestures(onLongPress = { save() }) }
}

@Composable
private fun WcaScrambleImage(
    eventId: String,
    scramble: String,
    imageScale: Float,
    modifier: Modifier,
    allowSave: Boolean
) {
    val key = DiagramKey(eventId, scramble)
    val preview by produceState<Pair<Diagram, Bitmap>?>(null, key) {
        value = if (scramble.isBlank()) null else withContext(Dispatchers.Default) {
            DiagramCache.renderSlots.withPermit {
                runCatching {
                    val diagram = DiagramCache.diagrams.get(key)
                        ?: loadDiagram(eventId, scramble).also { DiagramCache.diagrams.put(key, it) }
                    val bitmap = DiagramCache.previews.get(key)
                        ?: previewBitmap(diagram).also { DiagramCache.previews.put(key, it) }
                    diagram to bitmap
                }.getOrNull()
            }
        }
    }
    val language = LocalAppLanguage.current
    val interaction = if (allowSave) Modifier.saveDiagramOnLongPress(preview?.first, eventId) else Modifier
    Box(modifier.clipToBounds(), contentAlignment = Alignment.Center) {
        val current = preview
        if (current == null) {
            if (scramble.isBlank()) Text("No scramble", modifier = Modifier.padding(8.dp), textAlign = TextAlign.Center)
            else CircularProgressIndicator()
        } else {
            Image(
                bitmap = current.second.asImageBitmap(),
                contentDescription = localize("2D scramble diagram", language),
                modifier = Modifier.fillMaxSize().then(interaction).graphicsLayer {
                    scaleX = imageScale
                    scaleY = imageScale
                },
                contentScale = ContentScale.Fit
            )
        }
    }
}
