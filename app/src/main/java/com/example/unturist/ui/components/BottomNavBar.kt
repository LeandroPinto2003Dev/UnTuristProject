package com.example.unturist.ui.components

import com.example.unturist.R
import android.R.attr.text
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import com.example.unturist.ui.theme.UnTuristTheme

enum class BottomTab(
    val label: String,
    val route: String,
    @DrawableRes val unfocusedIcon: Int,
    @DrawableRes val focusedIcon: Int,
    val iconSize: Dp = 24.dp
) {
    PROFILE(
        label = "Perfil",
        route = "profile",
        unfocusedIcon = R.drawable.profile_icon, // Confirma o nome exato em res/drawable
        focusedIcon = R.drawable.profilefoucused,
        iconSize = 18.dp
    ),
    NAVIGATE(
        label = "Navegar",
        route = "navigate",
        unfocusedIcon = R.drawable.pointerguide2unfocused_icon, // Confirma o nome exato em res/drawable
        focusedIcon = R.drawable.pointerguide2_icon,
        iconSize = 24.dp
    ),
    EXPLORE(
        label = "Explorar",
        route = "explore",
        unfocusedIcon = R.drawable.mapunfoucused_icon, // Atenção ao typo "unfoucused" no teu ficheiro!
        focusedIcon = R.drawable.mapfocused_icon,
        iconSize = 25.dp
    )
}

@Composable
fun BottomNavBar(
    modifier: Modifier = Modifier,
    currentRoute: String,
    onTabSelected: (BottomTab) -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = UnTouristPrimitives.Sand50,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = Spacing.sm),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically

        ) {
            BottomTab.entries.forEach { tab ->
                val isSelected = currentRoute == tab.route
                val iconRes = if (isSelected) tab.unfocusedIcon else tab.unfocusedIcon

                val iconTint = if (isSelected) {
                    Color.Unspecified
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }

                val labelColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(tab) }
                        )
                        .padding(vertical = Spacing.xxs),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = tab.label,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = labelColor
                    )

                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F0)
@Composable
private fun BottomNavBarPreview() {
    UnTuristTheme {
        BottomNavBar(
            currentRoute = BottomTab.EXPLORE.route,
            onTabSelected = {}
        )
    }
}