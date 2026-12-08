package com.github.ThomSipkens.view.composables

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.view.control.Controller
import com.github.ThomSipkens.view.modifiers.canvasColor
import com.github.ThomSipkens.view.modifiers.cardComposable
import com.github.ThomSipkens.view.modifiers.iconButtonComposable
import com.github.ThomSipkens.view.modifiers.standardModifier
import com.github.ThomSipkens.view.modifiers.startColor
import com.github.ThomSipkens.view.modifiers.stopColor
import com.github.ThomSipkens.view.modifiers.textComposable
import com.github.ThomSipkens.view.modifiers.tooltipComposable
import java.awt.FileDialog
import java.awt.Frame

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// View of the taskbar with the open, swap use case, show model, start, stop, and pause buttons.

// TODO The ToolTipArea composable is experimental, so we need to accept that it may break in future Kotlin versions!
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun taskBarComposable(controller : Controller) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        cardComposable(modifier = standardModifier.padding(start = 4.dp, top = 4.dp), elevation = 0.dp) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                textComposable("Physical Twin Simulator", style = MaterialTheme.typography.subtitle1)

                TooltipArea(tooltip = { tooltipComposable("Open Simulator") }) {
                    iconButtonComposable(modifier = standardModifier.size(28.dp).background(canvasColor, shape = CircleShape).border(0.5.dp, Color.Gray, shape = CircleShape), onClick = {
                        val dialog = FileDialog(null as Frame?, "Select Simulator File", FileDialog.LOAD)
                        dialog.isVisible = true

                        val folder = dialog.directory
                        val fileName = dialog.file

                        if (folder != null && fileName != null) {
                            val fullPath = folder + fileName
                            controller.loadSimulator(fullPath)
                        }
                    }) {
                        Icon(Icons.Outlined.FileOpen, contentDescription = "Open", tint = Color.Gray)
                    }
                }

                var expanded by remember { mutableStateOf(false) }

                Box {
                    TooltipArea(tooltip = { tooltipComposable("Swap Use-case") }) {
                        iconButtonComposable(modifier = standardModifier.size(28.dp).background(canvasColor, shape = CircleShape).border(0.5.dp, Color.Gray, shape = CircleShape), onClick = {
                            if (controller.useCases != null) {
                                expanded = true
                            } else {
                                Log.addToLog("[Use-case] - No use-case found. No emulator has been loaded.", LogType.WARNING)
                            }
                        }) {
                            Icon(Icons.Outlined.SwapHoriz, contentDescription = "Swap Use-case", tint = Color.Gray)
                        }
                    }

                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {

                        textComposable("Select Use-case")

                        val useCases = controller.useCases
                        if (useCases != null) {
                            useCases.forEach {
                                DropdownMenuItem(onClick = {
                                    if (it.name == controller.currentUseCase) {
                                        Log.addToLog("[Use-case] - Could not swap use-case. Use-case was already selected.", LogType.WARNING)
                                    } else {
                                        controller.swapUsecase(it.name)
                                    }
                                    expanded = false
                                }, modifier = if (it.name == controller.currentUseCase) Modifier.background(canvasColor) else Modifier) {
                                    textComposable(it.name)
                                }
                            }
                        } else {
                            expanded = false
                        }

                    }
                }

                TooltipArea(tooltip = { tooltipComposable("View Model") }) {
                    iconButtonComposable(
                        modifier = standardModifier.size(28.dp).background(canvasColor, shape = CircleShape).border(0.5.dp, Color.Gray, shape = CircleShape),
                        onClick = {
                            if (controller.read) {
                                controller.toggleModel()
                            } else {
                                Log.addToLog("[View] - Could not show model. No emulator has been loaded.", LogType.WARNING)
                            }
                        }) {
                        // Note that painterResource is depricated and may break in the future.
                        Icon(painter = painterResource("vscode-codicons_eye.svg"), contentDescription = "View", tint = Color.Gray)
                    }
                }


                TooltipArea(tooltip = { tooltipComposable("Start Simulator") }) {
                    iconButtonComposable(
                        modifier = standardModifier.size(28.dp).background(startColor, shape = CircleShape).border(0.5.dp, Color.Gray, shape = CircleShape),
                        onClick = {
                            controller.startSimulator()
                        }) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Start", tint = canvasColor)
                    }
                }

                TooltipArea(tooltip = { tooltipComposable("Stop Simulator") }) {
                    iconButtonComposable(modifier = standardModifier.size(28.dp).background(stopColor, shape = CircleShape).border(0.5.dp, Color.Gray, shape = CircleShape), onClick = {
                        controller.stopSimulator()
                    }) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop", tint = canvasColor)
                    }
                }

                TooltipArea(tooltip = { tooltipComposable("Pause Simulator") }) {
                    iconButtonComposable(modifier = standardModifier.size(28.dp).background(Color(0xFFcfa742), shape = CircleShape).border(0.5.dp, Color.Gray, shape = CircleShape), onClick = {
                        controller.pauseSimulator()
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