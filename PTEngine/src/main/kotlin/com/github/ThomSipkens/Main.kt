package com.github.ThomSipkens

import androidx.compose.foundation.BorderStroke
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
import com.github.ThomSipkens.view.modifiers.backgroundColor
import com.github.ThomSipkens.view.modifiers.buttonColors
import com.github.ThomSipkens.view.modifiers.errorColor
import com.github.ThomSipkens.view.modifiers.infoColor
import com.github.ThomSipkens.view.modifiers.titleColor
import com.github.ThomSipkens.view.modifiers.warningColor
import io.ktor.utils.io.CancellationException
import java.awt.FileDialog
import java.awt.Frame


fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "PT Emulator") {
        bootView()
    }
}

@Preview
@Composable
fun bootView() {

    val controller = remember { Controller() }

    Surface(modifier = Modifier.fillMaxSize(), color = backgroundColor){
        Column {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Card(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), shape = RoundedCornerShape(8.dp),
                    backgroundColor = titleColor, border = BorderStroke(1.dp, Color.Black), elevation = 4.dp) {

                    Text("Physical Twin Emulator", modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), style = MaterialTheme.typography.h6)
                }

                Card(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), shape = RoundedCornerShape(8.dp),
                    backgroundColor = backgroundColor, elevation = 0.dp) {
                    Text("T.K.H. Sipkens, 2026", color = Color(0xFFbabdbf), modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                }

            }

            Card(modifier = Modifier.fillMaxSize().padding(bottom = 16.dp, start = 16.dp, end = 16.dp),
                shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Color.Black), elevation = 4.dp) {

                Column {
                    Row {
                        Card(modifier = Modifier.padding(8.dp).weight(1f), shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color.Black), backgroundColor = backgroundColor, elevation = 2.dp) {

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Menu", modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))


                                Divider(color = Color.Black, modifier = Modifier.padding(end = 16.dp).height(16.dp).width(1.dp))

                                Button(modifier = Modifier.padding(8.dp), shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Color.Black), colors = buttonColors,
                                    onClick = {
                                        println("Start button clicked!")
                                        controller.startEmulator()
                                    }) {
                                    Text("Start", modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                                }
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
                            Button(modifier = Modifier.padding(64.dp).fillMaxSize(), shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color.Black), colors = buttonColors,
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
                                Text("Click To Open An Emulator Model", modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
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