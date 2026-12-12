package com.example.guideview.ui.guide

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.guideview.BuildConfig
import com.example.guideview.data.GuideRepository
import com.example.guideview.domain.GuidePolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface StartRoute {
    data object Pending : StartRoute
    data object Guide : StartRoute
    data object Login : StartRoute
}

class GuideViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GuideRepository(application)
    private val versionName: String = BuildConfig.VERSION_NAME

    private val _startRoute = MutableStateFlow<StartRoute>(StartRoute.Pending)
    val startRoute: StateFlow<StartRoute> = _startRoute.asStateFlow()

    init {
        viewModelScope.launch {
            val completed = runCatching { repository.completedVersion.first() }.getOrNull()
            _startRoute.value = if (GuidePolicy.shouldShowGuide(completed, versionName)) {
                StartRoute.Guide
            } else {
                StartRoute.Login
            }
        }
    }

    fun completeGuide(onFinished: () -> Unit) {
        viewModelScope.launch {
            runCatching { repository.markGuideCompleted(versionName) }
            onFinished()
        }
    }
}
