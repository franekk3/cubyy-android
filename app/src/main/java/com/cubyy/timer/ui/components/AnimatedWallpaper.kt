package com.cubyy.timer.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Movie
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.os.SystemClock
import android.view.Surface
import android.view.TextureView
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

internal enum class WallpaperKind { IMAGE, GIF, VIDEO }

internal fun wallpaperKind(context: Context, uri: String): WallpaperKind = runCatching {
    val parsed = Uri.parse(uri)
    val mime = context.contentResolver.getType(parsed).orEmpty()
    val header = context.contentResolver.openInputStream(parsed)?.use { stream ->
        val bytes = ByteArray(12)
        val count = stream.read(bytes)
        bytes.copyOf(count.coerceAtLeast(0))
    } ?: byteArrayOf()
    when {
        header.size >= 6 && String(header, 0, 3, Charsets.US_ASCII) == "GIF" -> WallpaperKind.GIF
        mime == "image/gif" -> WallpaperKind.GIF
        mime.startsWith("video/") || (header.size >= 8 && String(header, 4, 4, Charsets.US_ASCII) == "ftyp") -> WallpaperKind.VIDEO
        else -> WallpaperKind.IMAGE
    }
}.getOrDefault(WallpaperKind.IMAGE)

@Composable
internal fun AnimatedWallpaper(
    uri: String,
    kind: WallpaperKind,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
    rotation: Float,
    modifier: Modifier,
    onImageDimensions: ((Int, Int) -> Unit)?
) {
    val context = LocalContext.current.applicationContext
    if (kind == WallpaperKind.GIF) {
        val movie by produceState<Movie?>(null, uri) {
            value = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openInputStream(Uri.parse(uri))?.use { Movie.decodeStream(it) } }.getOrNull()
            }
        }
        movie?.let { gif ->
            androidx.compose.runtime.LaunchedEffect(gif, onImageDimensions) {
                onImageDimensions?.invoke(gif.width(), gif.height())
            }
            AndroidView(
                factory = { GifWallpaperView(it) },
                modifier = modifier,
                update = { it.update(gif, scale, offsetX, offsetY, rotation) }
            )
        }
    } else {
        AndroidView(
            factory = { VideoWallpaperView(it) },
            modifier = modifier,
            onRelease = { it.release() },
            update = { it.update(uri, scale, offsetX, offsetY, rotation, onImageDimensions) }
        )
    }
}

private fun fitTransform(
    width: Float, height: Float, imageWidth: Float, imageHeight: Float,
    scale: Float, x: Float, y: Float, rotation: Float
): Matrix {
    val matrix = Matrix()
    if (width <= 0 || height <= 0 || imageWidth <= 0 || imageHeight <= 0) return matrix
    val fit = minOf(width / imageWidth, height / imageHeight)
    val rotationFit = if (rotation.toInt() % 180 != 0) {
        minOf(width / (imageHeight * fit), height / (imageWidth * fit))
    } else 1f
    val factor = scale.coerceIn(0.35f, 6f) * rotationFit
    val pan = maxOf(abs(scale - 1f), 0.25f)
    matrix.postTranslate(-imageWidth / 2f, -imageHeight / 2f)
    matrix.postScale(fit * factor, fit * factor)
    matrix.postRotate(rotation)
    matrix.postTranslate(width / 2f + width * x.coerceIn(-1f, 1f) * pan / 2f,
        height / 2f + height * y.coerceIn(-1f, 1f) * pan / 2f)
    return matrix
}

@Suppress("DEPRECATION")
private class GifWallpaperView(context: Context) : View(context) {
    private var movie: Movie? = null
    private var scale = 1f
    private var x = 0f
    private var y = 0f
    private var rotation = 0f
    private var start = SystemClock.uptimeMillis()
    fun update(movie: Movie, scale: Float, x: Float, y: Float, rotation: Float) {
        if (this.movie !== movie) start = SystemClock.uptimeMillis()
        this.movie = movie
        this.scale = scale
        this.x = x
        this.y = y
        this.rotation = rotation
        invalidate()
    }
    override fun onDraw(canvas: Canvas) {
        val gif = movie ?: return
        val duration = gif.duration().takeIf { it > 0 } ?: 1000
        gif.setTime(((SystemClock.uptimeMillis() - start) % duration).toInt())
        val save = canvas.save()
        canvas.concat(fitTransform(width.toFloat(), height.toFloat(), gif.width().toFloat(), gif.height().toFloat(), scale, x, y, rotation))
        gif.draw(canvas, 0f, 0f)
        canvas.restoreToCount(save)
        if (isShown && windowVisibility == VISIBLE) postInvalidateOnAnimation()
    }
}

private class VideoWallpaperView(context: Context) : TextureView(context), TextureView.SurfaceTextureListener {
    private var player: MediaPlayer? = null
    private var surface: Surface? = null
    private var uri: String? = null
    private var scale = 1f
    private var x = 0f
    private var y = 0f
    private var rotation = 0f
    private var videoWidth = 0
    private var videoHeight = 0
    private var prepared = false
    private var dimensionsCallback: ((Int, Int) -> Unit)? = null

    init { surfaceTextureListener = this }

    fun update(uri: String, scale: Float, x: Float, y: Float, rotation: Float, onDimensions: ((Int, Int) -> Unit)?) {
        dimensionsCallback = onDimensions
        val changed = this.uri != uri
        this.uri = uri
        this.scale = scale
        this.x = x
        this.y = y
        this.rotation = rotation
        if (changed) {
            releasePlayer()
            if (isAvailable) open()
        }
        transform()
    }

    private fun open() {
        val source = uri ?: return
        val texture = surfaceTexture ?: return
        releasePlayer()
        runCatching {
            surface = Surface(texture)
            val next = MediaPlayer()
            player = next
            next.setDataSource(context, Uri.parse(source))
            next.setSurface(surface)
            next.isLooping = true
            next.setVolume(0f, 0f)
            next.setOnVideoSizeChangedListener { _, w, h ->
                videoWidth = w
                videoHeight = h
                dimensionsCallback?.invoke(w, h)
                transform()
            }
            next.setOnPreparedListener {
                if (player === it) {
                    prepared = true
                    if (isShown && windowVisibility == VISIBLE) it.start()
                }
            }
            next.prepareAsync()
        }.onFailure { releasePlayer() }
    }

    private fun transform() {
        if (width <= 0 || height <= 0 || videoWidth <= 0 || videoHeight <= 0) return
        // TextureView initially stretches the buffer to its bounds.
        val matrix = Matrix()
        matrix.postScale(videoWidth.toFloat() / width, videoHeight.toFloat() / height)
        matrix.postConcat(fitTransform(width.toFloat(), height.toFloat(), videoWidth.toFloat(), videoHeight.toFloat(), scale, x, y, rotation))
        setTransform(matrix)
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        val current = player ?: return
        if (prepared) runCatching {
            if (visibility == VISIBLE && isShown) current.start() else current.pause()
        }
    }
    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) = open()
    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) = transform()
    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
        releasePlayer()
        return true
    }
    private fun releasePlayer() {
        prepared = false
        player?.release()
        player = null
        surface?.release()
        surface = null
    }
    fun release() {
        releasePlayer()
        surfaceTextureListener = null
    }
}
