package com.github.ThomSipkens.view.composables

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.TooltipPlacement
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.substring
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.view.control.Controller
import com.github.ThomSipkens.view.modifiers.buttonColor
import com.github.ThomSipkens.view.modifiers.canvasColor
import com.github.ThomSipkens.view.modifiers.cardComposable
import com.github.ThomSipkens.view.modifiers.errorColor
import com.github.ThomSipkens.view.modifiers.iconButtonComposable
import com.github.ThomSipkens.view.modifiers.infoColor
import com.github.ThomSipkens.view.modifiers.standardModifier
import com.github.ThomSipkens.view.modifiers.stopColor
import com.github.ThomSipkens.view.modifiers.textColor
import com.github.ThomSipkens.view.modifiers.textComposable
import com.github.ThomSipkens.view.modifiers.tooltipComposable
import com.github.ThomSipkens.view.modifiers.warningColor
import io.ktor.utils.io.CancellationException

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Console view for non-protocol messages

// TODO The ToolTipArea composable is experimental, so we need to accept that it may break in future Kotlin versions!
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun consoleComposable(modifier : Modifier = Modifier, controller: Controller) {
    cardComposable(modifier = modifier) {
            val logs = remember { mutableStateListOf<String>()}

            val listState = rememberLazyListState()

            LaunchedEffect(Unit) {
                Log.flow.collect {
                    if (logs.size >= Log.size) {
                        logs.removeFirst()
                    }
                    logs.add(it)
                    try {
                        listState.scrollToItem(logs.size - 1)
                    } catch (e : CancellationException) {
                        // This is not ideal, but sometimes scrolling can throw such an Exception and block the UI from updating.
                    }

                }
            }

            Column {
                Box(modifier = standardModifier.background(color = buttonColor, shape = RoundedCornerShape(16.dp)).fillMaxWidth().border(1.dp, Color.Gray, shape = RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                    textComposable("Log", style = MaterialTheme.typography.subtitle1)
                }

                SelectionContainer(modifier = Modifier.padding(16.dp).weight(1f)) {
                    LazyColumn(state = listState) {
                        items(logs) {

                            when {
                                it.substring(9).startsWith("[INFO] ") -> {
                                    Text(getLogText(it, infoColor))
                                }
                                it.substring(9).startsWith("[WARNING] ") -> {
                                    Text(getLogText(it, warningColor))
                                }
                                it.substring(9).startsWith("[ERROR] ") -> {
                                    Text(getLogText(it, errorColor))
                                }
                                else -> {
                                    Text(it, color = infoColor)
                                }
                            }
                        }
                    }
                }


                Row(horizontalArrangement = Arrangement.End) {
                    TooltipArea(tooltip = { tooltipComposable("Clear Log") },
                        tooltipPlacement = TooltipPlacement.CursorPoint(DpOffset(16.dp, 16.dp))) {
                        iconButtonComposable(
                            modifier = standardModifier.size(28.dp).background(stopColor, shape = CircleShape),
                            onClick = {
                                controller.clearLogView()
                            }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = canvasColor)
                        }
                    }
                }
            }

    }

}

private fun getLogText(text : String, color : Color) : AnnotatedString {
    val logText = buildAnnotatedString {
        withStyle(style = SpanStyle(color = Color(0xFF7d7d79))) {
            append(text.substring(0, 8))
        }
        withStyle(style = SpanStyle(color = color)) {
            append(text.substring(8))
        }
    }
    return logText
}