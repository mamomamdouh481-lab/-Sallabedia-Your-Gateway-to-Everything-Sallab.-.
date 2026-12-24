package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bathtub
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Sanitizer
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CatalogSection

fun categoryIconFor(iconKey: String): ImageVector = when (iconKey) {
    "grid" -> Icons.Outlined.GridView
    "wash" -> Icons.Outlined.Sanitizer
    "faucet" -> Icons.Outlined.WaterDrop
    "bathtub" -> Icons.Outlined.Bathtub
    else -> Icons.Outlined.Apps
}

@Composable
fun CategoryFilterRow(
    sections: List<CatalogSection>,
    selectedCategoryId: String?,
    totalBrandCount: Int,
    onSelectCategory: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryChip(
            label = "${stringResource(R.string.filter_all_categories)} ($totalBrandCount)",
            icon = Icons.Outlined.Apps,
            selected = selectedCategoryId == null,
            onClick = { onSelectCategory(null) },
            testTag = "category_chip_all",
        )
        sections.forEach { section ->
            CategoryChip(
                label = "${section.title} (${section.brands.size})",
                icon = categoryIconFor(section.iconKey),
                selected = selectedCategoryId == section.id,
                onClick = { onSelectCategory(section.id) },
                testTag = "category_chip_${section.id}",
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val fgColor = if (selected) {
        MaterialTheme.colorScheme.onSecondary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val border = if (selected) {
        null
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = border,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) fgColor else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fgColor,
                maxLines = 1,
            )
        }
    }
}
