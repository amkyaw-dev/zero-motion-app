package com.motion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.Violet500
import kotlin.math.abs

private val WheelItemHeight = 44.dp

/**
 * A scrollable wheel for picking a value within [range]. The list snaps to the
 * nearest item when the user stops dragging and reports the selection via
 * [onValueChanged].
 */
@Composable
fun WheelPicker(
    value: Int,
    range: IntRange,
    onValueChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    format: (Int) -> String = { it.toString().padStart(2, '0') },
    visibleItems: Int = 5,
) {
    val listState = rememberLazyListState()
    val centerRow = visibleItems / 2
    val values = remember(range) { range.toList() }
    val showAll = values.size <= visibleItems

    // Position the wheel so `value` sits in the center row when first shown,
    // but never fight an in-progress drag.
    LaunchedEffect(value, values.size, centerRow) {
        if (!listState.isScrollInProgress) {
            val target = if (showAll) 0 else (value - range.first)
            listState.scrollToItem((target - centerRow).coerceAtLeast(0))
        }
    }

    // When dragging stops, snap to the row nearest the top plus the center
    // offset, then report it.
    val isScrolling by remember { derivedStateOf { listState.isScrollInProgress } }
    LaunchedEffect(isScrolling, listState, showAll) {
        if (showAll) {
            onValueChanged(values.first())
            return@LaunchedEffect
        }
        if (!isScrolling) {
            val selectedRow = listState.firstVisibleItemIndex + centerRow
            val snapTarget = selectedRow.coerceIn(0, values.lastIndex)
            if (listState.firstVisibleItemScrollOffset != 0) {
                listState.animateScrollToItem(snapTarget)
            }
            onValueChanged(range.first + snapTarget)
        }
    }

    Box(
        modifier = modifier
            .height(WheelItemHeight * visibleItems)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
    ) {
        // Center highlight.
        Box(
            Modifier
                .fillMaxWidth()
                .height(WheelItemHeight)
                .align(Alignment.Center)
                .clip(RoundedCornerShape(10.dp))
                .background(Violet500.copy(alpha = 0.16f)),
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
        ) {
            val padding = (visibleItems - 1) / 2
            itemsIndexed(values, key = { _, v -> v }) { index, itemValue ->
                val offsetFromCenter = index - (listState.firstVisibleItemIndex + centerRow - padding)
                val distance = abs(offsetFromCenter)
                val scale = (1f - distance / visibleItems.toFloat()).coerceIn(0.45f, 1f)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(WheelItemHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = format(itemValue),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (offsetFromCenter == 0) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (offsetFromCenter == 0) TextHigh
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (showAll) {
                item { /* spacer so the mini wheel centers visually */ }
            }
        }
    }
}