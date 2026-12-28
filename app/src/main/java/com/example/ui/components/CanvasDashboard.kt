package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ControlButton

@Composable
fun CanvasDashboard(
    buttons: List<ControlButton>,
    isLayoutLocked: Boolean,
    isGridSnap: Boolean,
    activeCommandFeedback: String?,
    onButtonTap: (ControlButton) -> Unit,
    onButtonPressDown: (ControlButton) -> Unit,
    onButtonPressRelease: (ControlButton) -> Unit,
    onButtonLongPress: (ControlButton) -> Unit,
    onButtonEditClick: (ControlButton) -> Unit = onButtonLongPress,
    onButtonPositionUpdate: (
        buttonId: String,
        newXPercent: Float,
        newYPercent: Float
    ) -> Unit,
    onDragFinished: () -> Unit,
    onAddButtonClick: () -> Unit,
    onLoadPresetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        // Background grid
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 40.dp.toPx()
            val dotColor = Color(0xFF1E283F)

            var x = 0f
            while (x < size.width) {
                var y = 0f
                while (y < size.height) {
                    drawCircle(
                        color = dotColor,
                        radius = 1.2f,
                        center = Offset(x, y)
                    )
                    y += gridSpacing
                }
                x += gridSpacing
            }

            drawRect(
                color = Color(0xFF1A2338),
                size = size,
                style = Stroke(width = 2f)
            )
        }

        // Active command feedback
        AnimatedVisibility(
            visible = activeCommandFeedback != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
        ) {
            Surface(
                color = Color(0xFF141D30).copy(alpha = 0.92f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Color(0xFF00E5FF).copy(alpha = 0.4f)
                ),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 14.dp,
                        vertical = 6.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                Color(0xFF00E5FF),
                                RoundedCornerShape(3.dp)
                            )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = activeCommandFeedback.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = Color(0xFFB5F4FF)
                    )
                }
            }
        }

        // Empty canvas state
        if (buttons.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .padding(32.dp)
                        .fillMaxWidth(0.9f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF131A2B)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Color(0xFF233252)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Widgets,
                            contentDescription = null,
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(54.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Canvas is Empty",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Add custom draggable buttons or pick a ready-made preset for Robot Car, Relays, or Sensors.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = onLoadPresetClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00E5FF)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("load_preset_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                tint = Color(0xFF00222B)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Load Preset Layout",
                                color = Color(0xFF00222B),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = onAddButtonClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("add_first_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Create Custom Button")
                        }
                    }
                }
            }
        }

        // Draggable control buttons
        buttons.forEach { button ->
            DraggableButtonView(
                button = button,
                containerWidthPx = widthPx,
                containerHeightPx = heightPx,
                isLayoutLocked = isLayoutLocked,
                onTap = { onButtonTap(button) },
                onPressDown = { onButtonPressDown(button) },
                onPressRelease = { onButtonPressRelease(button) },
                onLongPress = { onButtonLongPress(button) },
                onEditClick = {
                    // Layout Lock ON ho to pencil/edit callback block rahega.
                    if (!isLayoutLocked) {
                        onButtonEditClick(button)
                    }
                },
                onPositionUpdate = { newXPercent, newYPercent ->
                    onButtonPositionUpdate(
                        button.id,
                        newXPercent,
                        newYPercent
                    )
                },
                onDragFinished = onDragFinished
            )
        }

        // Bottom-left layout status
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isLayoutLocked) {
                        Icons.Filled.Lock
                    } else {
                        Icons.Filled.LockOpen
                    },
                    contentDescription = null,
                    tint = if (isLayoutLocked) {
                        Color(0xFF64748B)
                    } else {
                        Color(0xFF00E5FF)
                    },
                    modifier = Modifier.size(13.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = if (isLayoutLocked) {
                        "LOCKED (Drag disabled)"
                    } else {
                        "DRAG TO MOVE • PENCIL TO EDIT"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    ),
                    color = if (isLayoutLocked) {
                        Color(0xFF64748B)
                    } else {
                        Color(0xFF00E5FF).copy(alpha = 0.8f)
                    }
                )
            }
        }

        // GitHub ID: bottom-right, inside BoxWithConstraints
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 8.dp)
                .background(
                    color = Color(0xFF131A2B).copy(alpha = 0.90f),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Text(
                text = "GitHub: Ka521507",
                color = Color(0xFF00E5FF),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
