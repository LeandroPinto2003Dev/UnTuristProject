package com.example.unturist.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.unturist.R
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import com.example.unturist.ui.theme.UnTuristTheme


// Fonte única de verdade para todas as categorias da app
enum class PlaceCategory(
    val label: String,
    @DrawableRes val iconRes: Int?,
    val apiKindPrefix: String?
) {
    ALL("Tudo", null, null),
    LEISURE("Lazer", R.drawable.castle_icon, "historic"),
    NATURE("Natureza", R.drawable.leaf_icon, "natural"),
    CULTURE("Cultura", R.drawable.attraction, "cultural"),
    TRAILS("Trilhos", R.drawable.footprint_icon, "sport"),
    BEACHES("Zonas Balneares", R.drawable.beach_icon, "beaches"),
    SAVED("Guardados", R.drawable.bannerunsaved_icon, null)
}

@Composable
fun UnTouristChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    useLightSurface: Boolean = false
) {
    val backgroundColor = when {
        selected -> MaterialTheme.colorScheme.primary
        useLightSurface -> UnTouristPrimitives.Sand50
        else -> UnTouristPrimitives.Sand200
    }

    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    // Sem contorno quando selecionado; contorno fino quando inativo
    val border = if (selected) {
        null
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = CircleShape,
        color = backgroundColor,
        contentColor = contentColor,
        border = border
    ) {
        Row(
            modifier = Modifier.padding(
                start = if (iconRes != null) 12.dp else 16.dp,
                end = 16.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, backgroundColor = 0xFFFAF6F0)
@Composable
fun UnTouristChipPreview() {
    UnTuristTheme {
        FlowRow(
            modifier = Modifier.padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            UnTouristChip(
                label = "Lazer",
                selected = true,
                onClick = {},
                iconRes = R.drawable.attraction
            )
            UnTouristChip(
                label = "Património",
                selected = false,
                onClick = {},
                iconRes = R.drawable.castle_icon
            )
            UnTouristChip(
                label = "Zonas Balneares",
                selected = false,
                onClick = {},
                iconRes = R.drawable.beach_icon
            )
            UnTouristChip(
                label = "Guardados (Mapa)",
                selected = false,
                onClick = {},
                iconRes = R.drawable.bannerunsaved_icon,
                useLightSurface = true
            )
        }
    }
}