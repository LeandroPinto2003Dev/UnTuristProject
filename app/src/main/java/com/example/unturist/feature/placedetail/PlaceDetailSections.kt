package com.example.unturist.feature.placedetail

import android.view.Surface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unturist.ui.theme.FrauncesFontFamily
import com.example.unturist.ui.theme.PlusJakartaFontFamily
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import org.w3c.dom.Text

@Composable
internal fun SheetDragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(UnTouristPrimitives.Stone600.copy(alpha = 0.45f))
        )
    }
}

@Composable
internal fun PlaceHeaderSection(
    categorySubtitle: String,
    name: String,
    ratingText: String?,
    distanceText: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = categorySubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = UnTouristPrimitives.Stone600
        )

        Spacer(modifier = Modifier.height(Spacing.xxs))

        Text(
            text = name,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = FrauncesFontFamily,
                fontSize = 34.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.Normal
            ),
            color = UnTouristPrimitives.Stone900
        )

        Spacer(modifier = Modifier.height(Spacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color =  Color(0xFFD4E6E1),
                shape = CircleShape
            ) {
                Text(
                    text = "Criado pela Untourist",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color(0xFF1D5E52),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            if (ratingText != null) {
                Spacer(modifier = Modifier.weight(1f))

                Row(verticalAlignment = Alignment.CenterVertically) {

                }
            }
        }
    }
}