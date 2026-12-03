package com.pixelpushers.sonixa.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil.request.ImageRequest
import coil.size.Precision

object CoilOptimizer {
    @Composable
    fun rememberOptimizedModel(uri: String?, width: Int = 300, height: Int = 300): Any? {
        val context = LocalContext.current
        if (uri.isNullOrBlank()) return null
        return remember(uri, width, height) {
            ImageRequest.Builder(context)
                .data(uri)
                .size(width, height)
                .precision(Precision.INEXACT)
                .crossfade(true)
                .build()
        }
    }
}
