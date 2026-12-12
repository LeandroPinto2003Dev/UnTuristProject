package com.example.unturist.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.unturist.R
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTuristTheme


@Composable
fun SearchFiltreBar(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.search_icon),
                contentDescription = "Filtrar",
                modifier = Modifier.size(22.dp)
            )

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Spacing.sm),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Património, Locais, Jardins"
                            )
                        }
                    }
                    innerTextField()
                }
            )

            IconButton(onClick = onFilterClick) {
                Icon(
                    painter = painterResource(R.drawable.filter_icon),
                    modifier = Modifier.size(22.dp),
                    contentDescription = "Filtro"
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F0) // Sand50
@Composable
private fun SearchFilterBarPreview() {
    UnTuristTheme {
        SearchFiltreBar(
            query = "",
            onQueryChange = {},
            onFilterClick = {},
            modifier = Modifier.padding(Spacing.md)
        )
    }
}