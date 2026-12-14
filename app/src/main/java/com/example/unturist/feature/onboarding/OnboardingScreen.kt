package com.example.unturist.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unturist.ui.theme.FrauncesFontFamily
import com.example.unturist.ui.theme.PlusJakartaFontFamily
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onOnboardingFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pages = uiState.pages

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { pages.size }
    )
    val coroutineScope = rememberCoroutineScope()

    // Sincroniza a página atual com o ViewModel
    LaunchedEffect(pagerState.currentPage) {
        viewModel.onPageChanged(pagerState.currentPage)
    }

    // Ciclo permanente de transição automática a cada 5 segundos
    LaunchedEffect(pages) {
        if (pages.isEmpty()) return@LaunchedEffect
        while (isActive) {
            delay(5000L)
            if (!pagerState.isScrollInProgress) {
                val nextPage = (pagerState.currentPage + 1) % pages.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            val page = pages[pageIndex]
            Box(modifier = Modifier.fillMaxSize()) {
                // Imagem de fundo em ecrã inteiro
                Image(
                    painter = painterResource(id = page.imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Título em destaque no terço superior
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 40.dp, start = 20.dp, end = 20.dp)
                ) {
                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 40.sp
                        ),
                        color = UnTouristPrimitives.Stone900,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Cartão Inferior Fixo
        val currentPage = pagerState.currentPage
        val currentPageData = pages.getOrNull(currentPage) ?: pages.first()

        Surface(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = UnTouristPrimitives.Sand50,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg, vertical = 28.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = currentPageData.description,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 17.sp,
                        lineHeight = 24.sp
                    ),
                    color = UnTouristPrimitives.Stone900,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Indicador de Paging (3 pontos)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (i in pages.indices) {
                        val isActive = i == currentPage
                        Box(
                            modifier = Modifier
                                .size(if (isActive) 16.dp else 14.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) UnTouristPrimitives.Stone900 else Color(0xFF7D7063)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Botão "Começar"
                Button(
                    onClick = {
                        if (currentPage < pages.size - 1) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(currentPage + 1)
                            }
                        } else {
                            viewModel.completeOnboarding()
                            onOnboardingFinished()
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UnTouristPrimitives.Teal950,
                        contentColor = UnTouristPrimitives.Sand50
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text(
                        text = "Começar",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
