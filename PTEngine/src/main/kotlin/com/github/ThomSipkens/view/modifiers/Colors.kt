package com.github.ThomSipkens.view.modifiers

import androidx.compose.material.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val backgroundColor = Color(0xffdae2f0)
val titleColor = Color(0xFF8bc8f7)
val buttonBackgroundColor = Color(0xFF4287f5)
val buttonColors @Composable get() = ButtonDefaults.buttonColors(backgroundColor = buttonBackgroundColor)

val infoColor = Color(0xFF8baccc)
val warningColor = Color(0xFFfab62d)
val errorColor = Color(0xFFf24141)