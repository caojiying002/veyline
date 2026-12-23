package com.veyline.app.ui.error

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalResources
import com.veyline.app.R

/** 把 UiError 转为可直接展示给用户的文案，用于 Composable 之外（如 effect 回调、Toast） */
fun UiError.toMessage(resources: Resources): String = when (this) {
    UiError.Connection -> resources.getString(R.string.error_connection)
    UiError.Technical -> resources.getString(R.string.error_technical)
    is UiError.DisplayReady -> message
}

/** 把 UiError 转为可直接展示给用户的文案，用于 Composable 内 */
@Composable
@ReadOnlyComposable
fun UiError.toMessage(): String = toMessage(LocalResources.current)
