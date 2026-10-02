package com.github.ThomSipkens.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.ThomSipkens.view.control.Controller
import com.github.ThomSipkens.view.modifiers.cardComposable
import com.github.ThomSipkens.view.modifiers.largeModifier
import com.github.ThomSipkens.view.modifiers.standardModifier
import com.github.ThomSipkens.view.modifiers.textComposable
import com.github.ThomSipkens.view.modifiers.textModifier
import org.intellij.lang.annotations.JdkConstants

@Composable
fun panelComposable(controller : Controller, modifier: Modifier = Modifier) {
    Row {
        if (controller.refresh) {
            consoleComposable(modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp).fillMaxHeight().weight(1f), controller)
        } else {
            consoleComposable(modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp).fillMaxHeight().weight(1f), controller)
        }

        if (controller.read) {
            stateComposable(controller, modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp, end = 12.dp).fillMaxHeight().weight(1f))
        } else {
            cardComposable(modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp, end = 12.dp).fillMaxHeight().weight(1f), shape = RoundedCornerShape(8.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    textComposable("Open an emulator to start...", style = MaterialTheme.typography.h5, textAlign = TextAlign.Center)
                }

            }
        }
    }
}