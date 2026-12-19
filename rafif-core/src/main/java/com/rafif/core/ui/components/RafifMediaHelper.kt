package com.rafif.core.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.MutedMauve
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.RosePink
import com.rafif.core.ui.theme.SoftBlush
import com.rafif.core.ui.theme.SoftBorder
import com.rafif.core.ui.theme.SuccessEmerald
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

suspend fun encodePickedImageToDataUri(
    context: Context,
    uri: Uri,
    maxDimension: Int = 720,
    maxChars: Int = 220_000
): String? = withContext(Dispatchers.IO) {
    try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        val origW = bounds.outWidth
        val origH = bounds.outHeight
        if (origW <= 0 || origH <= 0) return@withContext null

        var sampleSize = 1
        while ((origW / sampleSize) > maxDimension * 2 || (origH / sampleSize) > maxDimension * 2) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@withContext null

        val maxSide = max(decoded.width, decoded.height)
        val scaled = if (maxSide > maxDimension) {
            val ratio = maxDimension.toFloat() / maxSide.toFloat()
            val targetW = (decoded.width * ratio).roundToInt().coerceAtLeast(1)
            val targetH = (decoded.height * ratio).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val stream = ByteArrayOutputStream()
        for (quality in intArrayOf(78, 66, 54, 42)) {
            stream.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, stream)
            val encoded = "data:image/jpeg;base64," + Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
            if (encoded.length <= maxChars) {
                scaled.recycle()
                return@withContext encoded
            }
        }
        scaled.recycle()
        null
    } catch (_: Exception) {
        null
    }
}

@Composable
fun RafifImagePickerSection(
    isArabic: Boolean,
    imageKey: String,
    titleAr: String = "صورة المنتج",
    titleEn: String = "Item Photo",
    maxDimension: Int = 720,
    allowUrlInput: Boolean = true,
    onImageSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isProcessing by remember { mutableStateOf(false) }
    var pickerError by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessing = true
            pickerError = null
            scope.launch {
                val dataUri = encodePickedImageToDataUri(context, uri, maxDimension = maxDimension)
                isProcessing = false
                if (dataUri != null) {
                    onImageSelected(dataUri)
                } else {
                    pickerError = if (isArabic) "تعذّر تجهيز الصورة، اختاري صورة أخرى" else "Could not process image, try another photo"
                }
            }
        }
    }

    val isUploadedPhoto = imageKey.startsWith("data:image", ignoreCase = true)
    val presets = remember(isArabic) {
        listOf(
            "fashion" to (if (isArabic) "أزياء" else "Fashion"),
            "beauty" to (if (isArabic) "تجميل وعطور" else "Beauty"),
            "accessories" to (if (isArabic) "إكسسوارات" else "Accessories"),
            "hero" to (if (isArabic) "بانر فاخر" else "Luxury Banner")
        )
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (isArabic) titleAr else titleEn,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = DeepPlum
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SoftBlush,
            border = BorderStroke(1.dp, RosePink),
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                RafifImage(
                    imageKey = imageKey.ifBlank { "fashion" },
                    contentDescription = if (isArabic) titleAr else titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DeepPlum.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(28.dp))
                    }
                }
                if (isUploadedPhoto) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(14.dp))
                            Text(
                                if (isArabic) "صورة مرفوعة" else "Uploaded Photo",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepPlum
                            )
                        }
                    }
                    IconButton(
                        onClick = { onImageSelected("fashion") },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(50))
                                .background(PureWhite.copy(alpha = 0.9f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Reset photo", tint = DeepPlum, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        RafifSecondaryButton(
            text = if (isArabic) "رفع صورة من الجهاز" else "Upload Photo from Device",
            icon = Icons.Rounded.AddPhotoAlternate,
            onClick = {
                launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("upload_photo_button")
        )

        if (pickerError != null) {
            Text(pickerError!!, style = MaterialTheme.typography.labelSmall, color = DeepRaspberry)
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(presets) { (key, label) ->
                FilterChip(
                    selected = imageKey == key,
                    onClick = { onImageSelected(key) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepRaspberry,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }

        if (allowUrlInput && !isUploadedPhoto) {
            OutlinedTextField(
                value = if (imageKey.startsWith("http", ignoreCase = true)) imageKey else "",
                onValueChange = { if (it.isNotBlank()) onImageSelected(it.trim()) else onImageSelected("fashion") },
                label = { Text(if (isArabic) "أو رابط صورة مباشر (اختياري)" else "Or direct photo link (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
