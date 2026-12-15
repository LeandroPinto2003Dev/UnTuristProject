package com.example.unturist.ui.components

import android.graphics.BlurMaskFilter
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.unturist.R
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import com.example.unturist.ui.theme.UnTuristTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

enum class BottomTab(
    val label: String,
    val route: String,
    @param:DrawableRes val unfocusedIcon: Int,
    @param:DrawableRes val focusedIcon: Int,
    val iconSize: Dp = 26.dp
) {
    PROFILE(
        label = "Perfil",
        route = "profile",
        unfocusedIcon = R.drawable.profile_icon,
        focusedIcon = R.drawable.profilefoucused,
        iconSize = 25.dp
    ),
    NAVIGATE(
        label = "Navegar",
        route = "navigate",
        unfocusedIcon = R.drawable.pointerguide2unfocused_icon,
        focusedIcon = R.drawable.pointerguide2_icon,
        iconSize = 24.dp
    ),
    EXPLORE(
        label = "Explorar",
        route = "explore",
        unfocusedIcon = R.drawable.mapunfoucused_icon,
        focusedIcon = R.drawable.mapfocused_icon,
        iconSize = 26.dp
    )
}

@Composable
fun BottomNavBar(
    currentRoute: String,
    hazeState: HazeState,
    onTabSelected: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val navCornerRadius = 40.dp
    val navShape = RoundedCornerShape(topStart = navCornerRadius, topEnd = navCornerRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .topRoundedShadow(
                color = UnTouristPrimitives.Stone900,
                cornerRadius = navCornerRadius,
                ambientAlpha = 0.28f,
                contactAlpha = 0.18f
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(navShape)
                .hazeEffect(
                    state = hazeState,
                    style = HazeStyle(
                        backgroundColor = UnTouristPrimitives.Sand50,
                        tint = HazeTint(UnTouristPrimitives.Sand50.copy(alpha = 0.70f)),
                        blurRadius = 20.dp
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 16.dp, bottom = Spacing.xxs, start = Spacing.xs, end = Spacing.xs),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomTab.entries.forEach { tab ->
                    val isSelected = currentRoute == tab.route
                    val iconRes = if (isSelected) tab.focusedIcon else tab.unfocusedIcon

                    val iconTint = if (isSelected) {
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
                        Box(
                            modifier = Modifier.size(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = iconRes),
                                contentDescription = tab.label,
                                tint = iconTint,
                                modifier = Modifier.size(tab.iconSize)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = labelColor
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.topRoundedShadow(
    color: Color,
    cornerRadius: Dp,
    ambientAlpha: Float = 0.28f,
    contactAlpha: Float = 0.18f
): Modifier = drawWithCache {
    val radiusPx = cornerRadius.toPx()

    fun createBlurPaint(alpha: Float, blurDp: Dp): Paint = Paint().apply {
        asFrameworkPaint().apply {
            isAntiAlias = true
            this.color = color.copy(alpha = alpha).toArgb()
            maskFilter = BlurMaskFilter(blurDp.toPx(), BlurMaskFilter.Blur.NORMAL)
        }
    }

    val ambientPaint = createBlurPaint(ambientAlpha, 26.dp)
    val ambientOffsetY = (-8).dp.toPx()

    val contactPaint = createBlurPaint(contactAlpha, 10.dp)
    val contactOffsetY = (-2).dp.toPx()

    onDrawBehind {
        drawIntoCanvas { canvas ->
            canvas.drawRoundRect(
                left = 0f,
                top = ambientOffsetY,
                right = size.width,
                bottom = size.height + radiusPx,
                radiusX = radiusPx,
                radiusY = radiusPx,
                paint = ambientPaint
            )
            canvas.drawRoundRect(
                left = 0f,
                top = contactOffsetY,
                right = size.width,
                bottom = size.height + radiusPx,
                radiusX = radiusPx,
                radiusY = radiusPx,
                paint = contactPaint
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F0)
@Composable
private fun BottomNavBarPreview() {
    UnTuristTheme {
        BottomNavBar(
            currentRoute = BottomTab.EXPLORE.route,
            hazeState = remember { HazeState() },
            onTabSelected = {}
        )
    }
}
