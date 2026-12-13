package com.example.ui.visualsearch

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.media.projection.MediaProjectionManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassCard
import com.example.designsystem.LiquidGlassToolbar
import com.example.launcher.NoirSearchEngine
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.visualsearch.CircleSearchUiState
import com.example.visualsearch.CircleSearchViewModel
import com.example.visualsearch.ScreenCaptureService

@Composable
fun CircleToSearchScreen(
    viewModel: CircleSearchViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current

    val sourceBitmap by viewModel.sourceBitmap.collectAsStateWithLifecycle()
    val captureError by viewModel.captureError.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var leftFrac by remember { mutableFloatStateOf(0.18f) }
    var topFrac by remember { mutableFloatStateOf(0.22f) }
    var rightFrac by remember { mutableFloatStateOf(0.82f) }
    var bottomFrac by remember { mutableFloatStateOf(0.68f) }
    var query by remember { mutableStateOf("") }
    var copiedMsg by remember { mutableStateOf(false) }

    val screenCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { res ->
            if (res.resultCode == Activity.RESULT_OK && res.data != null) {
                val intent = ScreenCaptureService.createStartIntent(context, res.resultCode, res.data!!)
                ContextCompat.startForegroundService(context, intent)
            }
        }
    )

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.loadPickedImage(uri)
            }
        }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.deepBackground.copy(alpha = 0.62f))
                .navigationBarsPadding()
        ) {
            LiquidGlassToolbar(
                title = stringResource(R.string.circle_title),
                subtitle = stringResource(R.string.circle_subtitle),
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LiquidGlassButton(
                        text = stringResource(R.string.circle_capture_screen),
                        icon = Icons.Rounded.Screenshot,
                        onClick = {
                            val mpm = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                            screenCaptureLauncher.launch(mpm.createScreenCaptureIntent())
                        },
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = stringResource(R.string.circle_pick_image),
                        icon = Icons.Rounded.PhotoLibrary,
                        primary = false,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (captureError != null) {
                    LiquidGlassCard {
                        Text(
                            text = captureError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                if (sourceBitmap == null) {
                    LiquidGlassCard(accentBorder = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CenterFocusWeak, contentDescription = null, tint = palette.mintHighlight)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.circle_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.circle_consent_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                } else {
                    val bmp = sourceBitmap!!
                    Text(
                        text = stringResource(R.string.circle_instruction),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mintHighlight
                    )

                    // Interactive crop selection canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.Black)
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Selected capture",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        val dx = dragAmount.x / size.width
                                        val dy = dragAmount.y / size.height
                                        val w = rightFrac - leftFrac
                                        val h = bottomFrac - topFrac
                                        val newLeft = (leftFrac + dx).coerceIn(0f, 1f - w)
                                        val newTop = (topFrac + dy).coerceIn(0f, 1f - h)
                                        leftFrac = newLeft
                                        rightFrac = newLeft + w
                                        topFrac = newTop
                                        bottomFrac = newTop + h
                                    }
                                }
                        ) {
                            val l = leftFrac * size.width
                            val t = topFrac * size.height
                            val w = (rightFrac - leftFrac) * size.width
                            val h = (bottomFrac - topFrac) * size.height
                            drawRect(
                                color = palette.accentGlow,
                                topLeft = Offset(l, t),
                                size = Size(w, h),
                                style = Stroke(width = 6f)
                            )
                        }
                    }

                    // Region size adjustment sliders/controls
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        LiquidGlassButton(
                            text = "Tighter",
                            primary = false,
                            onClick = {
                                leftFrac = (leftFrac + 0.05f).coerceAtMost(0.4f)
                                rightFrac = (rightFrac - 0.05f).coerceAtLeast(0.6f)
                                topFrac = (topFrac + 0.05f).coerceAtMost(0.4f)
                                bottomFrac = (bottomFrac - 0.05f).coerceAtLeast(0.6f)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassButton(
                            text = "Wider",
                            primary = false,
                            onClick = {
                                leftFrac = (leftFrac - 0.06f).coerceAtLeast(0.02f)
                                rightFrac = (rightFrac + 0.06f).coerceAtMost(0.98f)
                                topFrac = (topFrac - 0.06f).coerceAtLeast(0.02f)
                                bottomFrac = (bottomFrac + 0.06f).coerceAtMost(0.98f)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(stringResource(R.string.circle_query_hint)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.mintHighlight,
                            unfocusedBorderColor = palette.glassBorderHighlight,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LiquidGlassButton(
                            text = stringResource(R.string.circle_search_action),
                            icon = Icons.Rounded.Search,
                            onClick = {
                                copiedMsg = false
                                viewModel.analyzeNormalizedCrop(leftFrac, topFrac, rightFrac, bottomFrac, query)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassButton(
                            text = stringResource(R.string.action_cancel),
                            primary = false,
                            onClick = { viewModel.reset() },
                            modifier = Modifier.weight(0.55f)
                        )
                    }
                }

                when (val s = uiState) {
                    CircleSearchUiState.Idle -> Unit
                    CircleSearchUiState.Analyzing -> {
                        LiquidGlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = palette.mintHighlight
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Analyzing selected region…", style = MaterialTheme.typography.bodyMedium, color = palette.mintHighlight)
                            }
                        }
                    }
                    is CircleSearchUiState.Error -> {
                        LiquidGlassCard {
                            Text(s.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is CircleSearchUiState.Success -> {
                        val res = s.result
                        LiquidGlassCard(accentBorder = true) {
                            Text(
                                text = stringResource(R.string.circle_analysis_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.mintHighlight
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(res.summary, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)

                            if (res.keyDetails.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                res.keyDetails.forEach { bullet ->
                                    Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                }
                            }

                            if (res.extractedText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.circle_extracted_text),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.mintHighlight
                                    )
                                    IconButton(onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Extracted Text", res.extractedText))
                                        copiedMsg = true
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.action_copy), tint = palette.mintHighlight)
                                    }
                                }
                                Text(res.extractedText, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                                if (copiedMsg) {
                                    Text(stringResource(R.string.copied_to_clipboard), style = MaterialTheme.typography.labelSmall, color = palette.mintHighlight)
                                }
                            }

                            if (res.suggestedSearchQuery.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                LiquidGlassButton(
                                    text = "${stringResource(R.string.circle_web_search)}: ${res.suggestedSearchQuery}",
                                    icon = Icons.Rounded.Public,
                                    onClick = { NoirSearchEngine.openWebSearch(context, res.suggestedSearchQuery) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
