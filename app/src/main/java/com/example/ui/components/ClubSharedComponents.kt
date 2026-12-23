package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.RuleVariant
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EmeraldCaribbean
import com.example.ui.theme.EthiopianCrimson
import com.example.ui.theme.EthiopianGold
import com.example.ui.theme.WalnutBorder
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutElevated

fun variantAccentColor(@Suppress("UNUSED_PARAMETER") variant: RuleVariant): Color = EthiopianGold

fun variantBadgeColor(@Suppress("UNUSED_PARAMETER") variant: RuleVariant): Color =
    EthiopianCrimson.copy(alpha = 0.28f)

@Composable
fun VariantPillSelector(
    selectedVariant: RuleVariant?,
    onSelectVariant: (RuleVariant?) -> Unit,
    includeAllOption: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WalnutDark)
            .border(1.dp, WalnutBorder, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (includeAllOption) {
            val active = selectedVariant == null
            Box(
                modifier = Modifier
                    .weight(0.75f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) BrassGold else Color.Transparent)
                    .clickable { onSelectVariant(null) }
                    .testTag("variant_filter_all"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "All",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        RuleVariant.entries.forEach { variant ->
            val active = selectedVariant == variant
            val accent = variantAccentColor(variant)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) WalnutElevated else Color.Transparent)
                    .border(
                        width = if (active) 1.dp else 0.dp,
                        color = if (active) accent.copy(alpha = 0.85f) else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectVariant(variant) }
                    .testTag("variant_pill_${variant.id}"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (active) accent else accent.copy(alpha = 0.45f))
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = variant.displayName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun RuleTagChip(
    text: String,
    accent: Color = BrassGold,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(0.75.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
fun BrassHairline(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(WalnutBorder.copy(alpha = 0.7f))
    )
}
