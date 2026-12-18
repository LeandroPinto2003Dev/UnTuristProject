package com.example.unturist.feature.profile

import androidx.annotation.RawRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.unturist.R
import com.example.unturist.data.local.PlaceEntity
import com.example.unturist.data.repository.PlaceRepository
import com.example.unturist.feature.placedetail.PlaceDetailScreen
import com.example.unturist.feature.placedetail.PlaceDetailViewModel
import com.example.unturist.ui.components.PlaceCard
import com.example.unturist.ui.theme.FrauncesFontFamily
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import com.example.unturist.ui.theme.UnTuristTheme

private val ProfileCardContainerColor = UnTouristPrimitives.Teal800

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    repository: PlaceRepository,
    userName: String,
    userEmail: String,
    onDiscoverClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onProfileCardClick: () -> Unit = {},
    @RawRes emptyLottieRes: Int = R.raw.empty_saved
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedXid by remember { mutableStateOf<String?>(null) }

    ProfileScreenContent(
        userName = userName,
        userEmail = userEmail,
        discoveredCount = uiState.discoveredCount,
        ratingsCount = uiState.ratingsCount,
        savedPlaces = uiState.savedPlaces,
        onProfileCardClick = onProfileCardClick,
        onDiscoverClick = onDiscoverClick,
        onLogoutClick = onLogoutClick,
        onBookmarkToggle = viewModel::toggleBookmark,
        onPlaceClick = { place -> selectedXid = place.xid },
        onPlaceVisible = viewModel::loadDetailsIfNeeded,
        emptyLottieRes = emptyLottieRes,
        modifier = modifier
    )

    selectedXid?.let { xid ->
        val detailViewModel: PlaceDetailViewModel = viewModel(
            key = xid,
            factory = PlaceDetailViewModel.Factory(xid, repository)
        )

        ModalBottomSheet(
            onDismissRequest = { selectedXid = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = UnTouristPrimitives.Sand50,
            dragHandle = null
        ) {
            PlaceDetailScreen(viewModel = detailViewModel)
        }
    }
}

@Composable
fun ProfileScreenContent(
    userName: String,
    userEmail: String,
    discoveredCount: Int,
    ratingsCount: Int,
    savedPlaces: List<PlaceEntity>,
    onProfileCardClick: () -> Unit,
    onDiscoverClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onBookmarkToggle: (PlaceEntity) -> Unit,
    onPlaceClick: (PlaceEntity) -> Unit,
    modifier: Modifier = Modifier,
    onPlaceVisible: (PlaceEntity) -> Unit = {},
    @RawRes emptyLottieRes: Int = R.raw.empty_saved
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = UnTouristPrimitives.Sand50
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Spacing.md)
        ) {
            Spacer(modifier = Modifier.height(Spacing.sm))

            Text(
                text = "Perfil",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = FrauncesFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 36.sp,
                    lineHeight = 42.sp
                ),
                color = UnTouristPrimitives.Stone900
            )

            Spacer(modifier = Modifier.height(Spacing.md))

            UserProfileBannerCard(
                userName = userName,
                userEmail = userEmail,
                onClick = onProfileCardClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ProfileStatItem(
                    count = discoveredCount,
                    label = "Locais descobertos",
                    modifier = Modifier.weight(1f)
                )
                ProfileStatItem(
                    count = ratingsCount,
                    label = "Avaliações",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(Spacing.md))

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 28.dp),
                thickness = 1.dp,
                color = UnTouristPrimitives.Stone200
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Guardados",
                style = MaterialTheme.typography.titleLarge,
                color = UnTouristPrimitives.Stone900
            )

            if (savedPlaces.isEmpty()) {
                EmptySavedSection(
                    lottieRes = emptyLottieRes,
                    onDiscoverClick = onDiscoverClick,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    contentPadding = PaddingValues(vertical = Spacing.sm),
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = savedPlaces,
                        key = { it.xid }
                    ) { place ->
                        LaunchedEffect(place.xid) {
                            onPlaceVisible(place)
                        }
                        PlaceCard(
                            name = place.name,
                            distanceMeters = place.dist,
                            rate = place.rate,
                            kinds = place.kinds,
                            imageUrl = place.imageUrl,
                            isBookmarked = place.isBookmarked,
                            onBookmarkClick = { onBookmarkToggle(place) },
                            onCardClick = { onPlaceClick(place) }
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onLogoutClick,
                shape = CircleShape,
                border = BorderStroke(1.dp, UnTouristPrimitives.Clay600),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = UnTouristPrimitives.Clay600
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.xs, bottom = Spacing.md)
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    tint = UnTouristPrimitives.Clay600,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Terminar Sessão",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = UnTouristPrimitives.Clay600
                )
            }
        }
    }
}

@Composable
private fun UserProfileBannerCard(
    userName: String,
    userEmail: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = ProfileCardContainerColor,
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.profile_icon),
                contentDescription = null,
                tint = UnTouristPrimitives.Sand50,
                modifier = Modifier.size(44.dp)
            )

            Spacer(modifier = Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp
                    ),
                    color = UnTouristPrimitives.Sand50,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (userEmail.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = UnTouristPrimitives.Sand200,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Detalhes da conta",
                tint = UnTouristPrimitives.Sand50,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun ProfileStatItem(
    count: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            color = UnTouristPrimitives.Stone900
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = UnTouristPrimitives.Stone600,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EmptySavedSection(
    @RawRes lottieRes: Int,
    onDiscoverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isInspection = LocalInspectionMode.current
    val composition = rememberSafeLottieComposition(lottieRes)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isInspection) {
            LottieAnimation(
                composition = composition,
                progress = { 0.75f },
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(120.dp)
            )
        } else {
            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(120.dp)
            )
        }

        Spacer(modifier = Modifier.height(Spacing.md))

        Text(
            text = "Parece que não tens locais guardados. Descobre locais para poderes visitá-los depois",
            style = MaterialTheme.typography.labelMedium,
            color = UnTouristPrimitives.Stone600,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = Spacing.lg)
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = onDiscoverClick,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, UnTouristPrimitives.Teal950),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = UnTouristPrimitives.Teal600
            ),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 10.dp),
            modifier = Modifier.heightIn(min = 44.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.mapunfoucused_icon),
                contentDescription = null,
                tint = UnTouristPrimitives.Teal950,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Descobrir",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = UnTouristPrimitives.Teal600
            )
        }
    }
}

@Composable
private fun rememberSafeLottieComposition(@RawRes rawRes: Int): LottieComposition? {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current

    val isZipArchive = remember(rawRes) {
        val header = ByteArray(4)
        val read = context.resources.openRawResource(rawRes).use { it.read(header) }
        read == 4 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()
    }

    if (isZipArchive) {
        val asyncComp by rememberLottieComposition(LottieCompositionSpec.RawRes(rawRes))
        return if (isInspection) {
            remember(rawRes) { LottieCompositionFactory.fromRawResSync(context, rawRes).value }
        } else {
            asyncComp
        }
    }

    val sanitizedJson = remember(rawRes) {
        context.resources.openRawResource(rawRes)
            .bufferedReader()
            .use { it.readText() }
            .replace(Regex(""",\s*"to"\s*:\s*null"""), "")
            .replace(Regex(""",\s*"ti"\s*:\s*null"""), "")
    }
    val asyncComp by rememberLottieComposition(LottieCompositionSpec.JsonString(sanitizedJson))
    return if (isInspection) {
        remember(rawRes) {
            LottieCompositionFactory.fromJsonStringSync(sanitizedJson, "raw_$rawRes").value
        }
    } else {
        asyncComp
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F0)
@Composable
private fun ProfileScreenEmptyPreview() {
    UnTuristTheme {
        ProfileScreenContent(
            userName = "Leandro Pinto",
            userEmail = "omeuemail@gmail.com",
            discoveredCount = 0,
            ratingsCount = 0,
            savedPlaces = emptyList(),
            onProfileCardClick = {},
            onDiscoverClick = {},
            onLogoutClick = {},
            onBookmarkToggle = {},
            onPlaceClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F0)
@Composable
private fun ProfileScreenSavedPreview() {
    UnTuristTheme {
        ProfileScreenContent(
            userName = "Leandro Pinto",
            userEmail = "omeuemail@gmail.com",
            discoveredCount = 2,
            ratingsCount = 3,
            savedPlaces = listOf(
                PlaceEntity(
                    xid = "1",
                    name = "Castelo de Beja",
                    dist = 650.0,
                    rate = 2,
                    kinds = "historic,castles",
                    lat = 38.015,
                    lon = -7.863,
                    isBookmarked = true,
                    userRating = 5
                )
            ),
            onProfileCardClick = {},
            onDiscoverClick = {},
            onLogoutClick = {},
            onBookmarkToggle = {},
            onPlaceClick = {}
        )
    }
}