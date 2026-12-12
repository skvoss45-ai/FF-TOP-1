package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CropSpec
import com.example.data.ImageEncodingUtils
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ImageCropDialog(
    sourceBitmap: Bitmap,
    cropSpec: CropSpec,
    onCropped: (String) -> Unit,
    onCancel: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val imageBitmap = remember(sourceBitmap) { sourceBitmap.asImageBitmap() }

    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var scale by remember(sourceBitmap, cropSpec) { mutableFloatStateOf(1f) }
    var offset by remember(sourceBitmap, cropSpec) { mutableStateOf(Offset.Zero) }
    var isSaving by remember { mutableStateOf(false) }

    fun applyClampedTransform(nextScale: Float, nextOffset: Offset) {
        val clampedScale = nextScale.coerceIn(1f, 4f)
        if (viewportSize.width > 0 && viewportSize.height > 0) {
            val geom = ImageEncodingUtils.computeCropGeometry(
                bitmapWidth = sourceBitmap.width,
                bitmapHeight = sourceBitmap.height,
                viewportWidth = viewportSize.width.toFloat(),
                viewportHeight = viewportSize.height.toFloat(),
                aspectRatio = cropSpec.aspectRatio,
                scale = clampedScale,
                rawOffset = nextOffset
            )
            scale = clampedScale
            offset = geom.clampedOffset
        } else {
            scale = clampedScale
            offset = nextOffset
        }
    }

    Dialog(
        onDismissRequest = { if (!isSaving) onCancel() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .cyberGlassCard(borderColor = NeonCyan, cornerRadius = 22.dp, borderWidth = 1.6.dp)
                .padding(16.dp)
                .testTag("image_crop_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Standard Output Size Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Crop,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = cropSpec.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = cropSpec.specBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = LegendaryGold,
                            modifier = Modifier.testTag("crop_spec_badge")
                        )
                    }
                }
                IconButton(
                    onClick = { if (!isSaving) onCancel() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close cropper",
                        tint = TextSecondary
                    )
                }
            }

            // Interactive Zoom & Pan Cropper Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF05070E))
                    .border(1.dp, ElectricPurple.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .clipToBounds()
                    .onSizeChanged { newSize ->
                        viewportSize = newSize
                        applyClampedTransform(scale, offset)
                    }
                    .pointerInput(sourceBitmap, cropSpec, viewportSize) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 4f)
                            val nextOffset = offset + pan
                            applyClampedTransform(nextScale, nextOffset)
                        }
                    }
                    .testTag("crop_viewport")
            ) {
                if (viewportSize.width > 0 && viewportSize.height > 0) {
                    val geom = ImageEncodingUtils.computeCropGeometry(
                        bitmapWidth = sourceBitmap.width,
                        bitmapHeight = sourceBitmap.height,
                        viewportWidth = viewportSize.width.toFloat(),
                        viewportHeight = viewportSize.height.toFloat(),
                        aspectRatio = cropSpec.aspectRatio,
                        scale = scale,
                        rawOffset = offset
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawImage(
                            image = imageBitmap,
                            dstOffset = IntOffset(geom.imgLeft.roundToInt(), geom.imgTop.roundToInt()),
                            dstSize = IntSize(
                                geom.drawnWidth.roundToInt().coerceAtLeast(1),
                                geom.drawnHeight.roundToInt().coerceAtLeast(1)
                            )
                        )

                        val cLeft = geom.cropLeft
                        val cTop = geom.cropTop
                        val cRight = cLeft + geom.cropWidth
                        val cBottom = cTop + geom.cropHeight
                        val scrim = Color.Black.copy(alpha = 0.65f)

                        // Outer darkened scrim regions
                        drawRect(color = scrim, topLeft = Offset.Zero, size = Size(size.width, cTop))
                        drawRect(
                            color = scrim,
                            topLeft = Offset(0f, cBottom),
                            size = Size(size.width, (size.height - cBottom).coerceAtLeast(0f))
                        )
                        drawRect(
                            color = scrim,
                            topLeft = Offset(0f, cTop),
                            size = Size(cLeft, geom.cropHeight)
                        )
                        drawRect(
                            color = scrim,
                            topLeft = Offset(cRight, cTop),
                            size = Size((size.width - cRight).coerceAtLeast(0f), geom.cropHeight)
                        )

                        // Rule-of-thirds guide lines inside crop frame
                        val gridColor = Color.White.copy(alpha = 0.25f)
                        for (i in 1..2) {
                            val gx = cLeft + (geom.cropWidth * i / 3f)
                            val gy = cTop + (geom.cropHeight * i / 3f)
                            drawLine(gridColor, Offset(gx, cTop), Offset(gx, cBottom), strokeWidth = 1.dp.toPx())
                            drawLine(gridColor, Offset(cLeft, gy), Offset(cRight, gy), strokeWidth = 1.dp.toPx())
                        }

                        // Glowing Neon Cyan Crop Border
                        drawRect(
                            color = NeonCyan,
                            topLeft = Offset(cLeft, cTop),
                            size = Size(geom.cropWidth, geom.cropHeight),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Crisp Gold Corner Brackets
                        val bracket = minOf(18.dp.toPx(), minOf(geom.cropWidth, geom.cropHeight) * 0.25f)
                        val strokeW = 3.dp.toPx()
                        // Top-left
                        drawLine(LegendaryGold, Offset(cLeft, cTop), Offset(cLeft + bracket, cTop), strokeW)
                        drawLine(LegendaryGold, Offset(cLeft, cTop), Offset(cLeft, cTop + bracket), strokeW)
                        // Top-right
                        drawLine(LegendaryGold, Offset(cRight - bracket, cTop), Offset(cRight, cTop), strokeW)
                        drawLine(LegendaryGold, Offset(cRight, cTop), Offset(cRight, cTop + bracket), strokeW)
                        // Bottom-left
                        drawLine(LegendaryGold, Offset(cLeft, cBottom), Offset(cLeft + bracket, cBottom), strokeW)
                        drawLine(LegendaryGold, Offset(cLeft, cBottom - bracket), Offset(cLeft, cBottom), strokeW)
                        // Bottom-right
                        drawLine(LegendaryGold, Offset(cRight - bracket, cBottom), Offset(cRight, cBottom), strokeW)
                        drawLine(LegendaryGold, Offset(cRight, cBottom - bracket), Offset(cRight, cBottom), strokeW)
                    }
                }
            }

            Text(
                text = "Pinch or use slider to zoom • Drag image to frame inside box",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            // Accessible Zoom Slider + Reset Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = { applyClampedTransform(scale - 0.3f, offset) },
                    enabled = !isSaving && scale > 1f,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("crop_zoom_out_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ZoomOut,
                        contentDescription = "Zoom out",
                        tint = if (scale > 1f) NeonCyan else TextSecondary
                    )
                }

                Slider(
                    value = scale,
                    onValueChange = { nextScale -> applyClampedTransform(nextScale, offset) },
                    valueRange = 1f..4f,
                    enabled = !isSaving,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("crop_zoom_slider")
                )

                IconButton(
                    onClick = { applyClampedTransform(scale + 0.3f, offset) },
                    enabled = !isSaving && scale < 4f,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("crop_zoom_in_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ZoomIn,
                        contentDescription = "Zoom in",
                        tint = if (scale < 4f) NeonCyan else TextSecondary
                    )
                }

                Text(
                    text = String.format(Locale.US, "%.1fx", scale),
                    style = MaterialTheme.typography.labelSmall,
                    color = LegendaryGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                IconButton(
                    onClick = { applyClampedTransform(1f, Offset.Zero) },
                    enabled = !isSaving,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("crop_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = "Reset crop and zoom",
                        tint = TextSecondary
                    )
                }
            }

            // Cancel & Apply Crop Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    enabled = !isSaving,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("crop_cancel_button")
                ) {
                    Text("CANCEL", color = TextSecondary)
                }

                Button(
                    onClick = {
                        if (viewportSize.width <= 0 || viewportSize.height <= 0 || isSaving) return@Button
                        isSaving = true
                        scope.launch {
                            val encoded = ImageEncodingUtils.cropBitmapToBase64(
                                sourceBitmap = sourceBitmap,
                                spec = cropSpec,
                                viewportWidth = viewportSize.width.toFloat(),
                                viewportHeight = viewportSize.height.toFloat(),
                                scale = scale,
                                offset = offset
                            )
                            isSaving = false
                            if (encoded != null) {
                                onCropped(encoded)
                            } else {
                                onCancel()
                            }
                        }
                    },
                    enabled = !isSaving && viewportSize.width > 0 && viewportSize.height > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = CyberObsidian
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("crop_apply_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = CyberObsidian,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("APPLY CROP", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
