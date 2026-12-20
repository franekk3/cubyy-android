package com.cubyy.timer.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import android.util.LruCache
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AppWallpaperLayer(
    settings: com.cubyy.timer.data.UserSettings,
    darkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val landscape = configuration.screenWidthDp > configuration.screenHeightDp
    val uri = if (landscape) {
        settings.landscapeWallpaperUri ?: settings.portraitWallpaperUri
    } else {
        settings.portraitWallpaperUri ?: settings.landscapeWallpaperUri
    }
    val scale = if (landscape) settings.landscapeWallpaperScale else settings.portraitWallpaperScale
    val offsetX = if (landscape) settings.landscapeWallpaperOffsetX else settings.portraitWallpaperOffsetX
    val offsetY = if (landscape) settings.landscapeWallpaperOffsetY else settings.portraitWallpaperOffsetY
    val rotation = if (landscape) settings.landscapeWallpaperRotation else settings.portraitWallpaperRotation
    val selectedOverlayAlpha = if (landscape) {
        settings.landscapeWallpaperOverlayAlpha
    } else {
        settings.portraitWallpaperOverlayAlpha
    }
    val overlayAlpha = if (selectedOverlayAlpha >= 0f) selectedOverlayAlpha else if (darkTheme) 0.46f else 0.58f
    Box(modifier = modifier) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        if (uri != null) {
            WallpaperImage(uri, scale, offsetX, offsetY, Modifier.fillMaxSize(), rotation.toFloat())
            Box(
                Modifier.fillMaxSize().background(
                    MaterialTheme.colorScheme.background.copy(alpha = overlayAlpha)
                )
            )
        }
    }
}

@Composable
fun WallpaperImage(
    uri: String,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
    modifier: Modifier = Modifier,
    rotationDegrees: Float = 0f,
    onImageDimensions: ((Int, Int) -> Unit)? = null,
    contentScale: ContentScale = ContentScale.Fit
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, uri) {
        value = withContext(Dispatchers.IO) { cachedWallpaper(context.applicationContext, uri) }
    }

    bitmap?.let { image ->
        if (onImageDimensions != null) {
            LaunchedEffect(image, onImageDimensions) {
                onImageDimensions(image.width, image.height)
            }
        }
        Image(
            bitmap = remember(image) { image.asImageBitmap() },
            contentDescription = null,
            contentScale = contentScale,
            modifier = modifier.graphicsLayer {
                val safeScale = scale.coerceIn(0.35f, 6f)
                val rotationFitScale = if (
                    rotationDegrees.toInt() % 180 != 0 && size.width > 0f && size.height > 0f
                ) {
                    val fitScale = minOf(size.width / image.width, size.height / image.height)
                    val rotatedWidth = image.height * fitScale
                    val rotatedHeight = image.width * fitScale
                    minOf(size.width / rotatedWidth, size.height / rotatedHeight)
                } else 1f
                val effectiveScale = safeScale * rotationFitScale
                val panFactor = maxOf(kotlin.math.abs(safeScale - 1f), 0.25f)
                scaleX = effectiveScale
                scaleY = effectiveScale
                rotationZ = rotationDegrees
                translationX = size.width * offsetX.coerceIn(-1f, 1f) * panFactor / 2f
                translationY = size.height * offsetY.coerceIn(-1f, 1f) * panFactor / 2f
            }
        )
    }
}

// Keep decoded wallpapers shared across screen changes. Bound the cache on low-memory devices.
private val wallpaperCache = object : LruCache<String, Bitmap>(
    (Runtime.getRuntime().maxMemory() / 8 / 1024).toInt().coerceIn(1024, 32768)
) {
    override fun sizeOf(key: String, value: Bitmap): Int = (value.allocationByteCount / 1024).coerceAtLeast(1)
}

private fun cachedWallpaper(context: android.content.Context, uri: String): Bitmap? =
    synchronized(wallpaperCache) {
        wallpaperCache.get(uri) ?: loadSampledBitmap(context, Uri.parse(uri))?.also {
            wallpaperCache.put(uri, it)
        }
    }

private fun loadSampledBitmap(context: android.content.Context, uri: Uri): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > 2048) sampleSize *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}.getOrNull()