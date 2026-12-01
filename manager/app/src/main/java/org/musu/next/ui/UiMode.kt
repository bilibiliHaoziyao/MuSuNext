package org.musu.next.ui

import androidx.compose.runtime.staticCompositionLocalOf

enum class UiMode(val value: String) {
    Miuix("miuix"),
    Material("material"),
    Life("life"),
    Coui("coui");

    companion object {
        fun fromValue(value: String): UiMode = when (value) {
            Material.value -> Material
            Life.value -> Life
            Coui.value -> Coui
            else -> Miuix
        }

        val DEFAULT_VALUE = Miuix.value
    }
}

val LocalUiMode = staticCompositionLocalOf { UiMode.Miuix }
