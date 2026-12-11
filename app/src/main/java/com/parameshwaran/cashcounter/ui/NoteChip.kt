package com.parameshwaran.cashcounter.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.parameshwaran.cashcounter.R
import com.parameshwaran.cashcounter.model.CashKind
import com.parameshwaran.cashcounter.model.Denomination
import com.parameshwaran.cashcounter.ui.theme.CC
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Loads a saved note photo off the main thread; reloads when [version] changes. */
@Composable
fun rememberNotePhoto(path: String?, version: Int): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(null, path, version) {
        value = if (path == null) null else withContext(Dispatchers.IO) {
            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        }
    }
    return bitmap
}

/** Built-in photo shipped with the app for the standard notes; null for extra notes and coins. */
fun defaultNotePhotoRes(d: Denomination): Int? =
    if (d.kind != CashKind.NOTE || d.custom) null else when (d.value) {
        500 -> R.drawable.note_default_500
        200 -> R.drawable.note_default_200
        100 -> R.drawable.note_default_100
        50 -> R.drawable.note_default_50
        20 -> R.drawable.note_default_20
        10 -> R.drawable.note_default_10
        else -> null
    }

/**
 * A banknote chip with a large, readable value. Shows the user's photo for this
 * note when one is set in Settings, otherwise a drawn note in the note's colour.
 */
@Composable
fun NoteChip(d: Denomination, modifier: Modifier, photoPath: String? = null, photoVersion: Int = 0) {
    val userPhoto = rememberNotePhoto(photoPath, photoVersion)
    val defaultRes = defaultNotePhotoRes(d)
    val photo: Painter? = when {
        userPhoto != null -> BitmapPainter(userPhoto)
        photoPath == null && defaultRes != null -> painterResource(defaultRes)
        else -> null
    }
    val shape = RoundedCornerShape(8.dp)
    val labelSize = when {
        d.value >= 10_000 -> 16.sp
        d.value >= 1_000 -> 18.sp
        d.value >= 100 -> 21.sp
        else -> 23.sp
    }
    Box(modifier.semantics { contentDescription = "${d.value} rupee note" }, contentAlignment = Alignment.CenterEnd) {
        if (photo != null) {
            Image(
                painter = photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .border(2.dp, d.darkColor, shape),
            )
            Text(
                "₹${d.value}",
                fontSize = labelSize,
                fontWeight = FontWeight.ExtraBold,
                color = CC.Navy,
                maxLines = 1,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.85f))
                    .padding(horizontal = 5.dp),
            )
        } else {
            Canvas(Modifier.fillMaxSize()) {
                val cr = CornerRadius(10f)
                drawRoundRect(d.darkColor.copy(alpha = 0.35f), Offset(0f, 4f), size, cr)
                drawRoundRect(d.color, Offset.Zero, Size(size.width, size.height - 4f), cr)
                drawRoundRect(d.darkColor.copy(alpha = 0.6f), Offset(5f, 5f), Size(size.width - 10f, size.height - 14f), CornerRadius(6f), style = Stroke(2.5f))
                // watermark window + generic emblem (no real-currency portrait)
                drawCircle(d.darkColor.copy(alpha = 0.6f), size.height * 0.12f, Offset(size.width * 0.1f, size.height * 0.48f), style = Stroke(2.5f))
                drawCircle(d.darkColor.copy(alpha = 0.35f), size.height * 0.24f, Offset(size.width * 0.27f, size.height * 0.48f))
                drawCircle(Color.White.copy(alpha = 0.45f), size.height * 0.13f, Offset(size.width * 0.27f, size.height * 0.44f))
            }
            Text(
                "₹${d.value}",
                fontSize = labelSize,
                fontWeight = FontWeight.ExtraBold,
                color = CC.Navy,
                maxLines = 1,
                modifier = Modifier.padding(end = 8.dp, bottom = 4.dp),
            )
        }
    }
}
