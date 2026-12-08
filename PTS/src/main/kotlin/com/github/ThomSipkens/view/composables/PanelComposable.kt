package com.github.ThomSipkens.view.composables

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.ThomSipkens.view.control.Controller
import com.github.ThomSipkens.view.modifiers.cardComposable
import com.github.ThomSipkens.view.modifiers.textComposable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// The main view. It updates the logs if you click on clear.

@Composable
fun panelComposable(controller : Controller, modifier: Modifier = Modifier) {
    Row {
        if (controller.refresh) {
            consoleComposable(modifier = modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp).fillMaxHeight().weight(1f), controller)
        } else {
            consoleComposable(modifier = modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp).fillMaxHeight().weight(1f), controller)
        }

        if (controller.read) {
            stateComposable(controller, modifier = modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp, end = 4.dp).fillMaxHeight().weight(1f))
            if (controller.refreshProtocol) {
                protocolComposable(controller, modifier = modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp, end = 12.dp).fillMaxHeight().weight(1f))
            } else {
                protocolComposable(controller, modifier = modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp, end = 12.dp).fillMaxHeight().weight(1f))
            }
        } else {
            cardComposable(modifier = modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp, end = 12.dp).fillMaxHeight().weight(1f), shape = RoundedCornerShape(8.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    textComposable("Open a simulator to start...", style = MaterialTheme.typography.h5, textAlign = TextAlign.Center)
                }

            }
        }
    }

    if (controller.read && controller.showModel) {
        modelPopupComposable(modifier = Modifier.fillMaxHeight().fillMaxWidth(0.65f), controller)
    }
}