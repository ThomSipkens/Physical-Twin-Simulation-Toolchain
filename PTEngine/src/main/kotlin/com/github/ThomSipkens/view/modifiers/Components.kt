package com.github.ThomSipkens.view.modifiers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonColors
import androidx.compose.material.Card
import androidx.compose.material.IconButton
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit

val standardPadding = PaddingValues(8.dp)
val largePadding = PaddingValues(16.dp)
val textPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 8.dp)

val standardModifier = Modifier.padding(standardPadding)
val largeModifier = Modifier.padding(largePadding)
val textModifier = Modifier.padding(textPadding)
val rowCardModifier = standardModifier.fillMaxHeight()
val colCardModifier = standardModifier.fillMaxWidth()

@Composable
fun textComposable(text : String, modifier : Modifier = textModifier, color : Color = textColor, style : TextStyle = LocalTextStyle.current, textAlign : TextAlign? = null) =
    Text(text = text, modifier = modifier, color = color, style = style, textAlign = textAlign)

@Composable
fun cardComposable(modifier : Modifier = standardModifier, shape : Shape = RoundedCornerShape(8.dp), backgroundColor : Color = com.github.ThomSipkens.view.modifiers.backgroundColor, border : BorderStroke? = BorderStroke(1.dp, Color.Gray), elevation : Dp = 4.dp, content: @Composable () -> Unit) =
    Card(modifier = modifier, shape = shape, backgroundColor = backgroundColor, elevation = elevation, border = border, content = content)

@Composable
fun buttonComposable(modifier : Modifier = standardModifier, contentPadding : PaddingValues = textPadding, shape : Shape = RoundedCornerShape(8.dp), border : BorderStroke? = BorderStroke(1.dp, Color.Gray), colors : ButtonColors = buttonColors, onClick : () -> Unit, content: @Composable RowScope.() -> Unit) =
    Button(modifier = modifier, contentPadding = contentPadding, shape = shape, border = border, colors = colors, onClick = onClick, content = content)

@Composable
fun iconButtonComposable(modifier : Modifier = standardModifier, onClick: () -> Unit, content: @Composable () -> Unit) =
    Box(modifier = modifier.clip(CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) { content() }

@Composable
fun tooltipComposable(text : String) =
    Box(modifier = Modifier.background(Color.Gray, shape = RoundedCornerShape(4.dp)).padding(standardPadding)) { textComposable(text, color = Color.White) }