package com.ehviewer.core.ui.component

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.ehviewer.core.ui.util.snackBarPadding
import com.ehviewer.core.util.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

fun interface FabBuilder {
    fun onClick(icon: ImageVector, autoClose: Boolean, that: suspend () -> Unit)
    fun onClick(icon: ImageVector, that: suspend () -> Unit) = onClick(icon, true, that)
}

@Composable
context(_: CoroutineScope)
fun FabLayout(
    hidden: Boolean,
    expanded: Boolean,
    onExpandChanged: (Boolean) -> Unit,
    autoCancel: Boolean,
    fabBuilder: FabBuilder.() -> Unit,
) {
    PredictiveBackHandler(expanded) { progress ->
        progress.collect {}
        onExpandChanged(false)
    }
    if (hidden) return
    if (expanded && autoCancel) {
        Spacer(
            modifier = Modifier.fillMaxSize().pointerInput(onExpandChanged) {
                detectTapGestures { onExpandChanged(false) }
            },
        )
    }
    Box(
        modifier = Modifier.fillMaxSize().navigationBarsPadding().snackBarPadding(),
        contentAlignment = Alignment.BottomEnd,
    ) {
        if (expanded) {
            val actions = buildFab(fabBuilder)
            actions.forEachIndexed { index, (imageVector, autoClose, onClick) ->
                SmallFloatingActionButton(
                    onClick = {
                        launch(Dispatchers.Default) {
                            onClick()
                            if (autoClose) onExpandChanged(false)
                        }
                    },
                    modifier = Modifier.padding(20.dp).offset(y = -(FabInterval * (actions.size - index) + FabPadding)),
                ) {
                    Icon(imageVector = imageVector, contentDescription = null)
                }
            }
        }
        FloatingActionButton(
            onClick = { onExpandChanged(!expanded) },
            modifier = Modifier.padding(16.dp),
        ) {
            Icon(imageVector = if (expanded) Icons.Default.Close else Icons.Default.Add, contentDescription = null)
        }
    }
}

private fun buildFab(builder: FabBuilder.() -> Unit) = buildList {
    builder { icon, autoClose, action ->
        add(Triple(icon, autoClose, action))
    }
}

private val FabInterval = 56.dp // Small FAB height + 16 dp
private val FabPadding = 8.dp // (FAB height - small FAB height) / 2
