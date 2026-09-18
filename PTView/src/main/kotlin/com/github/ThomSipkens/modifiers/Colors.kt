package com.github.ThomSipkens.modifiers

import androidx.compose.material.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val backgroundColor = Color(0xffdae2f0)
val buttonBackgroundColor = Color(0xFF4287f5)
val buttonColors @Composable get() = ButtonDefaults.buttonColors(backgroundColor = buttonBackgroundColor)