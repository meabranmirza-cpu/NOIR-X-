package com.example.ui.studios

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.designsystem.LiquidGlassSwitch
import com.example.designsystem.LiquidGlassToolbar
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.theme.LocalNoirGlassPalette

@Composable
fun StudioScaffold(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    onReset: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = true)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.deepBackground.copy(alpha = 0.56f))
                .navigationBarsPadding()
        ) {
            LiquidGlassToolbar(
                title = title,
                subtitle = subtitle,
                onBack = onBack,
                actions = {
                    if (onReset != null) {
                        IconButton(
                            onClick = onReset,
                            modifier = Modifier.testTag("studio_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset section to default",
                                tint = palette.mintHighlight
                            )
                        }
                    }
                }
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content()
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun StudioSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
            modifier = Modifier.weight(1f)
        )
        LiquidGlassSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            contentDescription = label
        )
    }
}

val StudioSwatchHexes = listOf(
    0xFF00D68F, // Emerald Green
    0xFF073D2B, // Forest Green
    0xFFC6D0CA, // Silver
    0xFFFFFFFF, // Soft White
    0xFF4C9A8E, // Frost Cyan
    0xFF7FA994, // Silver Mint
    0xFF232926, // Graphite
    0xFF080D0B  // Midnight
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorChipSelector(
    label: String,
    selectedHex: Long,
    onSelect: (Long) -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.mintHighlight)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StudioSwatchHexes.forEach { hex ->
                val selected = hex == selectedHex
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) palette.accentGlow else palette.glassBorderHighlight,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}
