package io.c5s.astryx.catalog

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(onCloseRequest = ::exitApplication) {
        // Catalog shell lands here (nav + pages). Temporary scaffold.
    }
}