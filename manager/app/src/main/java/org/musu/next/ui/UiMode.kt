package org.musu.next.ui

import androidx.compose.runtime.staticCompositionLocalOf

enum class UiMode(val value: String) {
    Coui("coui"),
    Material("material");

    companion object {
        fun fromValue(value: String): UiMode = when (value) {
            Material.value -> Material
            // 旧 Coui（"miuix"）及已移除的 Life / 旧仿 COUI 统一迁移到官方 COUI
            else -> Coui
        }

        val DEFAULT_VALUE = Coui.value
    }
}

val LocalUiMode = staticCompositionLocalOf { UiMode.Coui }
