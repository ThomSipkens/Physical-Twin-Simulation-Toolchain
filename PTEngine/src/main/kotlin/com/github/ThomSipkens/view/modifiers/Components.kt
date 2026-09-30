package com.github.ThomSipkens.view.modifiers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonColors
import androidx.compose.material.Card
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

val standardPadding = PaddingValues(8.dp)
val largePadding = PaddingValues(16.dp)
val textPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 8.dp)

val standardModifier = Modifier.padding(standardPadding)
val largeModifier = Modifier.padding(largePadding)
val textModifier = Modifier.padding(textPadding)
val rowCardModifier = standardModifier.fillMaxHeight()
val colCardModifier = standardModifier.fillMaxWidth()

@Composable
fun textComposable(text : String, modifier : Modifier = textModifier, color : Color = textColor, style : TextStyle = LocalTextStyle.current) =
    Text(text = text, modifier = modifier, color = color, style = style)

@Composable
fun cardComposable(modifier : Modifier = standardModifier, shape : Shape = RoundedCornerShape(8.dp), backgroundColor : Color = com.github.ThomSipkens.view.modifiers.backgroundColor, border : BorderStroke? = BorderStroke(1.dp, Color.Black), elevation : Dp = 4.dp, content: @Composable () -> Unit) =
    Card(modifier = modifier, shape = shape, backgroundColor = backgroundColor, elevation = elevation, border = border, content = content)

@Composable
fun buttonComposable(modifier : Modifier = standardModifier, contentPadding : PaddingValues = textPadding, shape : Shape = RoundedCornerShape(8.dp), border : BorderStroke? = BorderStroke(1.dp, Color.Black), colors : ButtonColors = buttonColors, onClick : () -> Unit, content: @Composable RowScope.() -> Unit) =
    Button(modifier = modifier, contentPadding = contentPadding, shape = shape, border = border, colors = colors, onClick = onClick, content = content)