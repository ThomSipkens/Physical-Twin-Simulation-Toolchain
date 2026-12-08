package com.github.ThomSipkens.view.modifiers

import androidx.compose.material.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Color values for the view

val canvasColor = Color(0xffc8d9e6)
val backgroundColor = Color(0xFFf5efeb)
val buttonColor = Color(0xFFa1b2c4)
val textColor = Color.Black
val stopColor = Color(0xFFe65050)
val startColor = Color(0xFF60c466)
val websocketColor = Color(0xFFa044c7)

val buttonColors @Composable get() = ButtonDefaults.buttonColors(backgroundColor = buttonColor)

val infoColor = Color(0xFF8baccc)
val warningColor = Color(0xFFcfa742)
val errorColor = Color(0xFFf24141)