package com.github.ThomSipkens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.LocalMinimumTouchTargetEnforcement
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Start
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.view.control.Controller
import com.github.ThomSipkens.view.modifiers.buttonColor
import com.github.ThomSipkens.view.modifiers.canvasColor
import com.github.ThomSipkens.view.modifiers.buttonComposable
import com.github.ThomSipkens.view.modifiers.cardComposable
import com.github.ThomSipkens.view.modifiers.colCardModifier
import com.github.ThomSipkens.view.modifiers.errorColor
import com.github.ThomSipkens.view.modifiers.iconButtonComposable
import com.github.ThomSipkens.view.modifiers.infoColor
import com.github.ThomSipkens.view.modifiers.largeModifier
import com.github.ThomSipkens.view.modifiers.standardModifier
import com.github.ThomSipkens.view.modifiers.textComposable
import com.github.ThomSipkens.view.modifiers.tooltipComposable
import com.github.ThomSipkens.view.modifiers.warningColor
import io.ktor.utils.io.CancellationException
import java.awt.Dimension
import java.awt.FileDialog
import java.awt.Frame


fun main() = application {
    val windowState = rememberWindowState(size = DpSize(600.dp, 400.dp))
    Window(onCloseRequest = ::exitApplication, title = "Physical Twin Emulator", state = windowState) {
        window.minimumSize = Dimension(600, 400)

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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun taskBarComposable(controller : Controller, modifier : Modifier = Modifier) {



    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        cardComposable(modifier = standardModifier.padding(start = 4.dp, top = 4.dp), elevation = 0.dp) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                textComposable("Physical Twin Emulator", style = MaterialTheme.typography.subtitle1)

                TooltipArea(tooltip = { tooltipComposable("Open Emulator") }) {
                    iconButtonComposable(modifier = standardModifier.size(28.dp), onClick = {
                        val dialog = FileDialog(null as Frame?, "Select Emulator File", FileDialog.LOAD)
                        dialog.isVisible = true

                        val folder = dialog.directory
                        val fileName = dialog.file

                        if (folder != null && fileName != null) {
                            val fullPath = folder + fileName
                            controller.loadEmulator(fullPath)
                        }
                    }) {
                        Icon(Icons.Outlined.FileOpen, contentDescription = "Open", tint = Color.Gray)
                    }
                }

                TooltipArea(tooltip = { tooltipComposable("Start Emulator") }) {
                    iconButtonComposable(
                        modifier = standardModifier.size(28.dp).background(Color(0xFF60c466), shape = CircleShape),
                        onClick = {
                            controller.startEmulator()
                        }) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Start", tint = canvasColor)
                    }
                }

                TooltipArea(tooltip = { tooltipComposable("Stop Emulator") }) {
                    iconButtonComposable(modifier = standardModifier.size(28.dp).background(Color(0xFFe65050), shape = CircleShape), onClick = {
                        println("Stop")
                    }) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop", tint = canvasColor)
                    }
                }

            }
        }

        cardComposable(modifier = standardModifier.padding(end = 4.dp, top = 4.dp), elevation = 0.dp, border = null) {
            textComposable("T.K.H. Sipkens, 2026", color = Color(0xFFbabdbf))
        }

    }
}

@Composable
fun panelComposable(controller : Controller, modifier: Modifier = Modifier) {
    cardComposable(modifier = largeModifier.fillMaxSize(), shape = RoundedCornerShape(8.dp)) {

        Column {

            if (controller.loaded) {
                Row(modifier = Modifier.fillMaxSize()) {
                    consoleView(modifier = Modifier.weight(1f))
                    Divider(color = Color.Black, modifier = Modifier.padding(8.dp).fillMaxHeight().width(1.dp))
                    variablesView(controller, modifier = Modifier.weight(1f))
                }

            }
        }

    }
}


@Composable
fun consoleView(modifier : Modifier = Modifier) {
    val logs = remember { mutableStateListOf<String>()}

    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        Log.flow.collect {
            if (logs.size >= Log.size) {
                logs.removeFirst()
            }
            logs.add(it)
            try {
                listState.scrollToItem(logs.size - 1)
            } catch (e : CancellationException) {
                // This is not ideal, but sometimes scrolling can throw such an Exception and block the UI from updating.
            }

        }
    }

    LazyColumn(modifier = modifier.padding(16.dp).fillMaxHeight(), state = listState) {
        items(logs) {
            when {
                it.startsWith("[INFO] ") -> {
                    Text(it, color = infoColor)
                }
                it.startsWith("[WARNING] ") -> {
                    Text(it, color = warningColor)
                }
                it.startsWith("[ERROR] ") -> {
                    Text(it, color = errorColor)
                }
                else -> {
                    Text(it, color = infoColor)
                }
            }
        }
    }
}

@Composable
fun variablesView(controller: Controller, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.padding(16.dp).fillMaxHeight()) {
        items(controller.currentState.toList()) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(it.first + ": ", color = infoColor)
                Text(it.second + ": ", color = infoColor)
            }
        }
    }
}