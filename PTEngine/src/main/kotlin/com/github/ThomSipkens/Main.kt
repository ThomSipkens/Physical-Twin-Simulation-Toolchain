package com.github.ThomSipkens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.github.ThomSipkens.view.composables.panelComposable
import com.github.ThomSipkens.view.composables.taskBarComposable
import com.github.ThomSipkens.view.control.Controller
import com.github.ThomSipkens.view.modifiers.canvasColor
import java.awt.Dimension

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Main function to start the view, which will create a Controller with an Engine.

fun main() = application {
    val windowState = rememberWindowState(size = DpSize(900.dp, 600.dp))
    Window(onCloseRequest = ::exitApplication, title = "Physical Twin Simulator", state = windowState) {
        window.minimumSize = Dimension(1350, 750)

        bootView()
    }
}

@Preview
@Composable
fun bootView() {

    val controller = remember { Controller() }

    Surface(modifier = Modifier.fillMaxSize(), color = canvasColor) {
        Column {
            taskBarComposable(controller)

            panelComposable(controller)
        }
    }

}