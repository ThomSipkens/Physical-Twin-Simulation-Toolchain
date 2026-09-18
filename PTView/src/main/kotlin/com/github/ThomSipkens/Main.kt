package com.github.ThomSipkens

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.github.ThomSipkens.modifiers.backgroundColor
import com.github.ThomSipkens.modifiers.buttonBackgroundColor
import com.github.ThomSipkens.modifiers.buttonColors


fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "PT Emulator") {
        bootView()
    }
}

@Preview
@Composable
fun bootView() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = backgroundColor){
            Card(modifier = Modifier.fillMaxSize().padding(16.dp), shape = RoundedCornerShape(16.dp), elevation = 4.dp) {
                Column {
                    Row {
                        Card(modifier = Modifier.padding(8.dp), shape = RoundedCornerShape(8.dp), backgroundColor = buttonBackgroundColor, elevation = 2.dp) {
                            Text("Physical Twin Emulator", modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), style = MaterialTheme.typography.h6)
                        }
                        Card(modifier = Modifier.padding(8.dp).weight(1f), shape = RoundedCornerShape(8.dp), backgroundColor = backgroundColor, elevation = 2.dp) {
                            Text("Menu", modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                        }
                    }
                    Row {
                        Text("Text here", modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                    }
                }
            }
        }

    }
}