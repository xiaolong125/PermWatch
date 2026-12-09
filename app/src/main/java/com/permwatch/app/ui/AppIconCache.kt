package com.permwatch.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

object AppIconCache {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()
    private val missing = ConcurrentHashMap.newKeySet<String>()

    fun getCached(packageName: String): ImageBitmap? = cache[packageName]

    fun getIcon(context: Context, packageName: String): ImageBitmap? {
        cache[packageName]?.let { return it }
        if (packageName in missing) return null

        val drawable = runCatching {
            context.packageManager.getApplicationIcon(packageName)
        }.getOrNull()
        if (drawable == null) {
            missing.add(packageName)
            return null
        }

        val bitmap = drawableToBitmap(drawable, 96)
        val imageBitmap = bitmap.asImageBitmap()
        cache[packageName] = imageBitmap
        return imageBitmap
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}

@Composable
fun rememberAppIcon(packageName: String): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    val cached = AppIconCache.getCached(packageName)
    val icon by produceState<ImageBitmap?>(initialValue = cached, key1 = packageName) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                AppIconCache.getIcon(context, packageName)
            }
        }
    }
    return icon
}
