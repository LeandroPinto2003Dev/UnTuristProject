package com.example.unturist.feature.onboarding

import androidx.annotation.DrawableRes
import com.example.unturist.R

data class OnboardingPage(
    @param:DrawableRes val imageRes: Int,
    val title: String,
    val description: String
)

val defaultOnboardingPages = listOf(
    OnboardingPage(
        imageRes = R.drawable.carrousel1,
        title = "Encontra Pérolas\nEscondidas Em\nQualquer Lado",
        description = "Procura por sítios que aches interessantes quer estejas em viagem, passeio ou até a passar por perto."
    ),
    OnboardingPage(
        imageRes = R.drawable.carrusel2,
        title = "Partilha As Tuas\nDescobertas Com O\nMundo",
        description = "Não guardes tudo para ti. Partilha os sítios que descobriste com pessoas com a mesma curiosidade que tu."
    ),
    OnboardingPage(
        imageRes = R.drawable.carrusel3,
        title = "Não tens Rede?\nSem Problema,\nGuarda E Partilha\nDepois",
        description = "Podes guardar os detalhes da tua descoberta mesmo sem internet. Quando chegares a um sítio com rede, nos tratamos do assunto"
    )
)
