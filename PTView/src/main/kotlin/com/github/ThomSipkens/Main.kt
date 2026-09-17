package com.github.ThomSipkens

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application


fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "PT Emulator") {
        app()
    }
}

@Preview
@Composable
fun app() {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Emulator GUI Linked", style = MaterialTheme.typography.h6)

            Button(onClick = {
                println("Button clicked!!")
            }) {
                Text("Load .emul File!")
            }
        }
    }
}