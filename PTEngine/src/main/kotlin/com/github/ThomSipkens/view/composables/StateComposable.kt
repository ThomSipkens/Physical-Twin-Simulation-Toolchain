package com.github.ThomSipkens.view.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

// View of the state. The lines for the variables specifically are in StateValueComposable and StateVariableSettingsComposable

@Composable
fun stateComposable(controller: Controller, modifier: Modifier = Modifier) {
    cardComposable(modifier = modifier) {
        Column {
            Box(
                modifier = standardModifier.background(color = buttonColor, shape = RoundedCornerShape(16.dp))
                    .fillMaxWidth().border(1.dp, Color.Gray, shape = RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center
            ) {
                textComposable("State", style = MaterialTheme.typography.subtitle1)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Name", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold)
                Text("Value", modifier = Modifier.weight(3f), fontWeight = FontWeight.Bold)

                // Use Spacers to fill the exact horizontal space of the buttons below
                Spacer(modifier = Modifier.width(50.dp))

                Text("Cooldown", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold)
            }

            LazyColumn(modifier = Modifier.padding(16.dp).fillMaxHeight()) {
                val currentState = controller.currentState

                if (currentState != null) {
                    items(currentState.toList()) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            SelectionContainer(modifier = Modifier.weight(5f)) {
                                Row {
                                    Text(it.first + ": ", modifier = Modifier.weight(2f).padding(2.dp))
                                    stateValueComposable(controller, it.first, it.second.value.toString(), modifier = Modifier.weight(3f).padding(2.dp))
                                }
                            }
                            stateVariableSettingsComposable(controller, it.second, Modifier.weight(1f).padding(1.dp), Modifier.weight(1.5f).padding(1.dp))
                        }
                    }
                }
            }
        }
    }
}