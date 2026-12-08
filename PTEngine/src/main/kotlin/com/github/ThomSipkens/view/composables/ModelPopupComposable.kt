package com.github.ThomSipkens.view.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Popup
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.view.control.Controller
import com.github.ThomSipkens.view.modifiers.buttonColor
import com.github.ThomSipkens.view.modifiers.cardComposable
import com.github.ThomSipkens.view.modifiers.standardModifier
import com.github.ThomSipkens.view.modifiers.textComposable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// View of a popup with the model information

@Composable
fun modelPopupComposable(modifier : Modifier, controller : Controller) {
    Popup(alignment = Alignment.Center, onDismissRequest = { controller.closeModel() }, properties = PopupProperties(
        focusable = true
    )
    ) {
        // We specifically make the box clickable so that we can click in the padding and still close the popup.
        Box(modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() },
            indication = null) { controller.closeModel() }) {
            cardComposable(modifier = modifier.padding(bottom = 16.dp, top = 60.dp).clickable(interactionSource = remember { MutableInteractionSource() },
                indication = null) {}, elevation = 16.dp) {
                Column {
                    Box(
                        modifier = standardModifier.background(color = buttonColor, shape = RoundedCornerShape(16.dp))
                            .fillMaxWidth().border(1.dp, Color.Gray, shape = RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center
                    ) {
                        SelectionContainer {
                            Column {
                                val currentFileName = controller.currentFileName
                                val currentUseCase = controller.currentUseCase

                                if (currentFileName != null) {
                                    textComposable("Model: $currentFileName", style = MaterialTheme.typography.subtitle1, modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 4.dp))
                                } else {
                                    Log.addToLog("[Model] - Model could not be shown. The file name is unknown. Please try again.",
                                        LogType.ERROR)
                                    controller.closeModel()
                                }

                                if (currentUseCase != null) {
                                    Text("Use-case: ${controller.currentUseCase}", style = MaterialTheme.typography.subtitle1, modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp))
                                } else {
                                    Log.addToLog("[Model] - Model could not be shown. The use-case is unknown. Please try again.",
                                        LogType.ERROR)
                                    controller.closeModel()
                                }
                            }
                        }
                    }

                    SelectionContainer {
                        LazyColumn(modifier = modifier.padding(16.dp).fillMaxHeight()) {
                            items(controller.getFormattedModel()) {
                                Text(it)
                            }
                        }
                    }
                }

            }
        }
    }
}
