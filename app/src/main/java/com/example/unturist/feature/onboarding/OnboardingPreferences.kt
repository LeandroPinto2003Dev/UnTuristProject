package com.example.unturist.feature.onboarding

import android.content.Context
import androidx.core.content.edit

class OnboardingPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("untourist_prefs", Context.MODE_PRIVATE)

    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean("onboarding_completed", false)
    }

    fun setOnboardingCompleted(completed: Boolean = true) {
        prefs.edit {
            putBoolean("onboarding_completed", completed)
        }
    }
}
