package com.xenonware.launcher.weather

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Draws the weather icon for [condition].
 *
 * When [iconUri] is set (from Overcast's weather API) that PNG is loaded directly via
 * [ContentResolver.openInputStream], matching Overcast's official developer documentation.
 * Overcast serves a 256×256 image in the user's active icon style (including imported icon packs).
 * If [iconTintable] is true, the icon is tinted with [tintColor].
 *
 * A cloned, tinted, and blurred image is drawn behind it as a halo/shadow.
 *
 * Without a URI or before it loads, it falls back to the launcher's built-in `wi_*` set.
 */
@Composable
fun WeatherIcon(
    condition: String,
    isDay: Boolean,
    iconUri: String?,
    iconTintable: Boolean,
    tintColor: Color,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bitmapState = produceState<Bitmap?>(initialValue = null, key1 = iconUri) {
        if (!iconUri.isNullOrBlank()) {
            value = withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openInputStream(Uri.parse(iconUri))?.use {
                        BitmapFactory.decodeStream(it)
                    }
                } catch (_: Exception) {
                    null
                }
            }
        } else {
            value = null
        }
    }

    val bitmap = bitmapState.value
    if (!iconUri.isNullOrBlank() && bitmap != null) {
        Box(contentAlignment = Alignment.Center, modifier = modifier) {
            // Cloned, tinted, and blurred halo / shadow behind the image
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.2f)),
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 2.dp)
                    .blur(2.dp),
            )
            // Main image on top
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = condition,
                colorFilter = if (iconTintable) ColorFilter.tint(tintColor) else null,
                modifier = Modifier.matchParentSize(),
            )
        }
        return
    }

    if (!iconUri.isNullOrBlank() && bitmap == null) {
        // Placeholder box while loading
        Box(modifier = modifier)
        return
    }

    Image(
        painter = painterResource(stockWeatherIconRes(condition, isDay)),
        contentDescription = condition,
        modifier = modifier,
    )
}

