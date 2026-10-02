package com.github.ThomSipkens.view.composables

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.ThomSipkens.view.control.Controller
import com.github.ThomSipkens.view.modifiers.canvasColor
import com.github.ThomSipkens.view.modifiers.cardComposable
import com.github.ThomSipkens.view.modifiers.iconButtonComposable
import com.github.ThomSipkens.view.modifiers.standardModifier
import com.github.ThomSipkens.view.modifiers.stopColor
import com.github.ThomSipkens.view.modifiers.textComposable
import com.github.ThomSipkens.view.modifiers.tooltipComposable
import java.awt.FileDialog
import java.awt.Frame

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
                    iconButtonComposable(modifier = standardModifier.size(28.dp).background(stopColor, shape = CircleShape), onClick = {
                        controller.stopEmulator()
                    }) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop", tint = canvasColor)
                    }
                }

                TooltipArea(tooltip = { tooltipComposable("Pause Emulator") }) {
                    iconButtonComposable(modifier = standardModifier.size(28.dp).background(Color(0xFFcfa742), shape = CircleShape), onClick = {
                        controller.pauseEmulator()
                    }) {
                        Icon(Icons.Default.Pause, contentDescription = "Pause", tint = canvasColor)
                    }
                }

            }
        }

        cardComposable(modifier = standardModifier.padding(end = 4.dp, top = 4.dp), elevation = 0.dp, border = null) {
            textComposable("T.K.H. Sipkens, 2026", color = Color(0xFFbabdbf))
        }

    }
}