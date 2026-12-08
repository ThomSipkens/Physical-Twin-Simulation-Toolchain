package com.github.ThomSipkens.view.composables

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.github.ThomSipkens.view.control.Controller
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// View of single variable value. It can be edited

@Composable
fun stateValueComposable(controller : Controller, varName : String, value : String, modifier : Modifier) {

    var currentValue by remember { mutableStateOf(value) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(value) {
        currentValue = value
    }

    BasicTextField(value = currentValue, onValueChange = { currentValue = it }, singleLine = true, modifier = modifier.border(0.2.dp, Color.Gray).padding(start = 2.dp).onFocusChanged {
        if (!it.isFocused) {
            currentValue = value
        }
    },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            controller.setVariable(varName, currentValue)
            focusManager.clearFocus()
        }))
}