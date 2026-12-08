package com.github.ThomSipkens.view.composables

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.github.ThomSipkens.system.variables.Variable
import com.github.ThomSipkens.view.control.Controller
import com.github.ThomSipkens.view.modifiers.canvasColor
import com.github.ThomSipkens.view.modifiers.iconButtonComposable
import com.github.ThomSipkens.view.modifiers.startColor
import com.github.ThomSipkens.view.modifiers.textComposable
import com.github.ThomSipkens.view.modifiers.tooltipComposable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// View of single variable settings: mutability, visibility, cooldown.

// TODO The ToolTipArea composable is experimental, so we need to accept that it may break in future Kotlin versions!
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun stateVariableSettingsComposable(controller : Controller, variable : Variable, modifierButton : Modifier, modifierCooldown : Modifier) {
    var expandedVisibility by remember { mutableStateOf(false) }
    var expandedMutability by remember { mutableStateOf(false) }
    var currentValue by remember { mutableStateOf(variable.cooldown.toString()) }
    val focusManager = LocalFocusManager.current

    Box {
        TooltipArea(tooltip = { tooltipComposable("Edit visibility of ${variable.name}") }) {
            iconButtonComposable(
                modifier = modifierButton.size(24.dp).background(canvasColor, shape = CircleShape).border(0.5.dp, Color.Gray, shape = CircleShape),
                onClick = {
                    expandedVisibility = true
                }) {
                // Note that painterResource is depricated and may break in the future.
                Icon(painter = painterResource("tabler_eye_edit.svg"), contentDescription = "visibility", tint = Color.Gray)
            }
        }

        DropdownMenu(expanded = expandedVisibility, onDismissRequest = { expandedVisibility = false }) {

            textComposable("Edit visibility of ${variable.name}")

            controller.getProtocolNames().forEach {
                DropdownMenuItem(onClick = {
                    if (it in variable.visibility) {
                        controller.makeInvisible(variable.name, it)
                    } else {
                        controller.makeVisible(variable.name, it)
                    }
                    expandedVisibility = false
                }, modifier = if (it in variable.visibility) Modifier.background(startColor) else Modifier) {
                    textComposable(it)
                }
            }


        }
    }

    Box {
        TooltipArea(tooltip = { tooltipComposable("Edit mutability of ${variable.name}") }) {
            iconButtonComposable(
                modifier = modifierButton.size(24.dp).background(canvasColor, shape = CircleShape).border(0.5.dp, Color.Gray, shape = CircleShape),
                onClick = {
                    expandedMutability = true
                }) {
                // Note that painterResource is depricated and may break in the future.
                Icon(painter = painterResource("tabler_edit.svg"), contentDescription = "mutability", tint = Color.Gray)
            }
        }

        DropdownMenu(expanded = expandedMutability, onDismissRequest = { expandedMutability = false }) {

            textComposable("Edit mutability of ${variable.name}")

            controller.getProtocolNames().forEach {
                DropdownMenuItem(onClick = {
                    if (it in variable.mutability) {
                        controller.makeMutable(variable.name, it)
                    } else {
                        controller.makeImmutable(variable.name, it)
                    }
                    expandedMutability = false
                }, modifier = if (it in variable.mutability) Modifier.background(startColor) else Modifier) {
                    textComposable(it)
                }
            }


        }
    }

    LaunchedEffect(variable.cooldown) {
        currentValue = variable.cooldown.toString()
    }

    BasicTextField(value = currentValue, onValueChange = { currentValue = it }, singleLine = true, modifier = modifierCooldown.border(0.2.dp, Color.Gray).padding(start = 2.dp).onFocusChanged {
        if (!it.isFocused) {
            currentValue = variable.cooldown.toString()
        }
    },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            controller.updateCooldown(variable.name, currentValue)
            focusManager.clearFocus()
        }))
}