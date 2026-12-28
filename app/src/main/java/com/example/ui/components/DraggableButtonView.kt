package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ButtonMode
import com.example.model.ControlButton
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun DraggableButtonView(
    button: ControlButton,
    containerWidthPx: Float,
    containerHeightPx: Float,
    isLayoutLocked: Boolean,
    onTap: () -> Unit,
    onPressDown: () -> Unit,
    onPressRelease: () -> Unit,
    onLongPress: () -> Unit,
    onPositionUpdate: (newXPercent: Float, newYPercent: Float) -> Unit,
    onDragFinished: () -> Unit,
    onEditClick: () -> Unit = onLongPress,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    val parsedColor = remember(button.colorHex) {
        try {
            Color(AndroidColor.parseColor(button.colorHex))
        } catch (_: Exception) {
            Color(0xFF00E5FF)
        }
    }

    var isPressedState by remember(button.id) {
        mutableStateOf(false)
    }

    var isDraggingState by remember(button.id) {
        mutableStateOf(false)
    }

    val buttonWidthPx = with(density) {
        button.widthDp.dp.toPx()
    }

    val buttonHeightPx = with(density) {
        button.heightDp.dp.toPx()
    }

    val safeContainerWidth = containerWidthPx.coerceAtLeast(1f)
    val safeContainerHeight = containerHeightPx.coerceAtLeast(1f)

    val maxX = (
        safeContainerWidth - buttonWidthPx - 4f
    ).coerceAtLeast(4f)

    val maxY = (
        safeContainerHeight - buttonHeightPx - 4f
    ).coerceAtLeast(4f)

    val topLeftX = (
        button.xPercent * safeContainerWidth -
            buttonWidthPx / 2f
    ).coerceIn(4f, maxX)

    val topLeftY = (
        button.yPercent * safeContainerHeight -
            buttonHeightPx / 2f
    ).coerceIn(4f, maxY)

    var dragPosition by remember(button.id) {
        mutableStateOf<Offset?>(null)
    }

    LaunchedEffect(button.xPercent, button.yPercent) {
        dragPosition = null
    }

    val displayedX = dragPosition?.x ?: topLeftX
    val displayedY = dragPosition?.y ?: topLeftY

    val scaleAnimate by animateFloatAsState(
        targetValue = when {
            isDraggingState -> 1.0f
            isPressedState -> 0.94f
            button.mode == ButtonMode.TOGGLE &&
                button.isToggleActive -> 1.02f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = 400f
        ),
        label = "button_scale"
    )

    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnPressDown by rememberUpdatedState(onPressDown)
    val currentOnPressRelease by rememberUpdatedState(onPressRelease)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val currentOnEditClick by rememberUpdatedState(onEditClick)
    val currentOnPositionUpdate by rememberUpdatedState(onPositionUpdate)
    val currentOnDragFinished by rememberUpdatedState(onDragFinished)

    val shape = remember {
        RoundedCornerShape(16.dp)
    }

    val isActiveToggle =
        button.mode == ButtonMode.TOGGLE &&
            button.isToggleActive

    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    displayedX.roundToInt(),
                    displayedY.roundToInt()
                )
            }
            .size(
                width = button.widthDp.dp,
                height = button.heightDp.dp
            )
            .pointerInput(
                button.id,
                button.xPercent,
                button.yPercent,
                button.widthDp,
                button.heightDp,
                isLayoutLocked,
                containerWidthPx,
                containerHeightPx
            ) {
                coroutineScope {
                    awaitEachGesture {
                        val down = awaitFirstDown(
                            requireUnconsumed = false
                        )

                        var isLongPressed = false
                        var isDragStarted = false
                        var completed = false

                        var totalDragOffset = Offset.Zero

                        val startTopLeftX = displayedX
                        val startTopLeftY = displayedY

                        var dragTopLeftX = startTopLeftX
                        var dragTopLeftY = startTopLeftY

                        val editAreaWidth = with(density) {
                            30.dp.toPx()
                        }

                        val editAreaHeight = with(density) {
                            30.dp.toPx()
                        }

                        val isEditTouch =
                            !isLayoutLocked &&
                                down.position.x >=
                                size.width - editAreaWidth &&
                                down.position.y <= editAreaHeight

                        isPressedState = true

                        if (!isEditTouch) {
                            currentOnPressDown()
                        }

                        val touchSlop = viewConfiguration.touchSlop

                        // LOCK ON hone par long press se Edit nahi khulega.
                        val longPressJob = launch {
                            if (!isLayoutLocked && !isEditTouch) {
                                delay(450)

                                if (
                                    !isDragStarted &&
                                    isPressedState &&
                                    !isLayoutLocked
                                ) {
                                    isLongPressed = true
                                    currentOnLongPress()
                                }
                            }
                        }

                        var pointer = down

                        while (!completed) {
                            val event = awaitPointerEvent()

                            val change = event.changes.firstOrNull {
                                it.id == pointer.id
                            }

                            if (
                                change == null ||
                                !change.pressed
                            ) {
                                completed = true
                                break
                            }

                            val dragChange = change.positionChange()

                            totalDragOffset += dragChange

                            if (
                                !isLayoutLocked &&
                                !isEditTouch &&
                                !isLongPressed &&
                                totalDragOffset.getDistance() > touchSlop
                            ) {
                                if (!isDragStarted) {
                                    isDragStarted = true
                                    isDraggingState = true

                                    longPressJob.cancel()
                                    isPressedState = false

                                    currentOnPressRelease()

                                    dragTopLeftX = (
                                        startTopLeftX +
                                            totalDragOffset.x
                                    ).coerceIn(4f, maxX)

                                    dragTopLeftY = (
                                        startTopLeftY +
                                            totalDragOffset.y
                                    ).coerceIn(4f, maxY)
                                } else {
                                    dragTopLeftX = (
                                        dragTopLeftX + dragChange.x
                                    ).coerceIn(4f, maxX)

                                    dragTopLeftY = (
                                        dragTopLeftY + dragChange.y
                                    ).coerceIn(4f, maxY)
                                }

                                change.consume()

                                dragPosition = Offset(
                                    dragTopLeftX,
                                    dragTopLeftY
                                )
                            }

                            pointer = change
                        }

                        longPressJob.cancel()

                        if (isDragStarted) {
                            val newCenterX =
                                dragTopLeftX + buttonWidthPx / 2f

                            val newCenterY =
                                dragTopLeftY + buttonHeightPx / 2f

                            val newXPercent = (
                                newCenterX / safeContainerWidth
                            ).coerceIn(0.08f, 0.92f)

                            val newYPercent = (
                                newCenterY / safeContainerHeight
                            ).coerceIn(0.08f, 0.92f)

                            currentOnPositionUpdate(
                                newXPercent,
                                newYPercent
                            )

                            isDraggingState = false
                            currentOnDragFinished()
                        }

                        if (isPressedState) {
                            isPressedState = false

                            if (!isEditTouch) {
                                currentOnPressRelease()
                            }

                            if (
                                !isLongPressed &&
                                !isDragStarted
                            ) {
                                if (isEditTouch) {
                                    currentOnEditClick()
                                } else {
                                    currentOnTap()
                                }
                            }
                        }
                    }
                }
            }
            .scale(scaleAnimate)
            .shadow(
                elevation = when {
                    isDraggingState -> 16.dp
                    isActiveToggle || isPressedState -> 10.dp
                    else -> 4.dp
                },
                shape = shape,
                spotColor = parsedColor.copy(
                    alpha = if (
                        isDraggingState || isActiveToggle
                    ) 0.6f else 0.25f
                ),
                ambientColor = parsedColor.copy(alpha = 0.2f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = when {
                        isActiveToggle -> listOf(
                            parsedColor.copy(alpha = 0.35f),
                            parsedColor.copy(alpha = 0.18f)
                        )

                        isPressedState -> listOf(
                            parsedColor.copy(alpha = 0.25f),
                            Color(0xFF161F33)
                        )

                        else -> listOf(
                            Color(0xFF1E283F),
                            Color(0xFF111728)
                        )
                    }
                )
            )
            .border(
                width = when {
                    isDraggingState -> 2.5.dp
                    isActiveToggle -> 2.dp
                    else -> 1.2.dp
                },
                color = when {
                    isDraggingState -> parsedColor
                    isActiveToggle -> parsedColor
                    isPressedState ->
                        parsedColor.copy(alpha = 0.8f)
                    else -> parsedColor.copy(alpha = 0.45f)
                },
                shape = shape
            )
            .testTag("button_${button.id}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 5.dp,
                    vertical = 2.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                (-1).dp,
                Alignment.CenterVertically
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isLayoutLocked) {
                    Icon(
                        imageVector = Icons.Filled.DragIndicator,
                        contentDescription = "Drag handle",
                        tint = parsedColor.copy(alpha = 0.85f),
                        modifier = Modifier.size(13.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.size(13.dp))
                }

                if (!isLayoutLocked) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit button",
                        tint = parsedColor.copy(alpha = 0.9f),
                        modifier = Modifier.size(12.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.size(12.dp))
                }
            }

            Icon(
                imageVector = IconHelper.getIcon(button.iconName),
                contentDescription = button.title,
                tint = if (
                    isActiveToggle || isPressedState
                ) {
                    parsedColor
                } else {
                    parsedColor.copy(alpha = 0.9f)
                },
                modifier = Modifier.size(18.dp)
            )

            if (button.mode == ButtonMode.TOGGLE) {
                // Toggle status indicator is kept compact.
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (button.isToggleActive) {
                                parsedColor
                            } else {
                                Color(0xFF64748B)
                            }
                        )
                )
            }

            // Button title.
            Text(
                text = button.title.uppercase(),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp,
                    fontFamily = FontFamily.Monospace
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )

            // Command preview - visible below the button name.
            Text(
                text = when (button.mode) {
                    ButtonMode.MOMENTARY ->
                        "HOLD [${button.commandPress}]"

                    ButtonMode.TOGGLE -> {
                        if (button.isToggleActive) {
                            "ON [${button.commandPress}]"
                        } else {
                            "OFF [${button.commandRelease}]"
                        }
                    }

                    ButtonMode.PULSE ->
                        "CMD: ${button.commandPress}"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                ),
                color = parsedColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible,
                textAlign = TextAlign.Center,
                lineHeight = 11.sp
            )
        }
    }
}
