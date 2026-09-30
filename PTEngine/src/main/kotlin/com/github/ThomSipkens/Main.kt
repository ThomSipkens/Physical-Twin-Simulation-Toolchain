package com.github.ThomSipkens

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.view.control.Controller
import com.github.ThomSipkens.view.modifiers.canvasColor
import com.github.ThomSipkens.view.modifiers.buttonComposable
import com.github.ThomSipkens.view.modifiers.cardComposable
import com.github.ThomSipkens.view.modifiers.colCardModifier
import com.github.ThomSipkens.view.modifiers.errorColor
import com.github.ThomSipkens.view.modifiers.infoColor
import com.github.ThomSipkens.view.modifiers.largeModifier
import com.github.ThomSipkens.view.modifiers.standardModifier
import com.github.ThomSipkens.view.modifiers.textComposable
import com.github.ThomSipkens.view.modifiers.warningColor
import io.ktor.utils.io.CancellationException
import java.awt.FileDialog
import java.awt.Frame


fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Physical Twin Emulator") {
        bootView()
    }
}

@Preview
@Composable
fun bootView() {

    val controller = remember { Controller() }

    Surface(modifier = Modifier.fillMaxSize(), color = canvasColor){
        Column {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                cardComposable(modifier = standardModifier.padding(start = 8.dp, top = 8.dp), elevation = 0.dp, border = null) {

                    textComposable("Physical Twin Emulator", style = MaterialTheme.typography.h6)
                }

                cardComposable(modifier = standardModifier.padding(end = 8.dp, top = 8.dp), elevation = 0.dp, border = null) {
                    textComposable("T.K.H. Sipkens, 2026", color = Color(0xFFbabdbf))
                }

            }

            cardComposable(modifier = largeModifier.fillMaxSize(), shape = RoundedCornerShape(16.dp)) {

                Column {

                        cardComposable(modifier = colCardModifier, elevation = 2.dp) {

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                textComposable("Menu")

                                Divider(color = Color.Black, modifier = largeModifier.height(16.dp).width(1.dp))

                                buttonComposable(
                                    onClick = {
                                        println("Start button clicked!")
                                        controller.startEmulator()
                                    }) {
                                    textComposable("Start")
                                }
                            }

                        }


                        if (controller.loaded) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                consoleView(modifier = Modifier.weight(1f))
                                Divider(color = Color.Black, modifier = Modifier.padding(8.dp).fillMaxHeight().width(1.dp))
                                variablesView(controller, modifier = Modifier.weight(1f))
                            }

                        } else {
                            buttonComposable(modifier = Modifier.padding(64.dp).fillMaxSize(),
                                onClick = {
                                    println("Button Clicked!")

                                    val dialog = FileDialog(null as Frame?, "Select Emulator File", FileDialog.LOAD)
                                    dialog.isVisible = true

                                    val folder = dialog.directory
                                    val fileName = dialog.file

                                    if (folder != null && fileName != null) {
                                        val fullPath = folder + fileName
                                        controller.loadEmulator(fullPath)
                                    }
                                }) {
                                textComposable("Click To Open An Emulator Model")
                            }
                        }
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