package com.mica.island.ui

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mica.island.state.IslandUiState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DynamicIslandPill(
    state: IslandUiState,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onLongPress: () -> Unit,
    onDismiss: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val dynamicColors = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(LocalContext.current)
    } else {
        darkColorScheme()
    }

    Row(
        modifier = Modifier
            .padding(top = state.offsetY.dp)
            .offset(x = state.offsetX.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Main Island Pill
        Surface(
            color = Color.Black,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (expanded) 28.dp else 50.dp,
                bottomEnd = if (expanded) 28.dp else 50.dp
            ),
            modifier = Modifier
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount < -45f) onSwipeLeft()
                        else if (dragAmount > 45f) onSwipeRight()
                    }
                }
                .combinedClickable(
                    onClick = { if (state.isActive) expanded = !expanded },
                    onLongClick = onLongPress
                )
        ) {
            if (expanded && state.isActive) {
                // Expanded View (pushes content below the waterdrop notch)
                Column(
                    modifier = Modifier
                        .width(320.dp)
                        .padding(top = 34.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (state.isMedia) Icons.Rounded.MusicNote else Icons.Rounded.Notifications,
                                contentDescription = null,
                                tint = dynamicColors.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = state.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (state.subtitle.isNotBlank()) {
                                    Text(
                                        text = state.subtitle,
                                        color = Color.LightGray,
                                        fontSize = 13.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        IconButton(onClick = {
                            expanded = false
                            onDismiss()
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.Gray)
                        }
                    }
                }
            } else {
                // Compact Split-Wing View (wraps around center waterdrop camera)
                Row(
                    modifier = Modifier
                        .defaultMinSize(minWidth = state.pillWidth.dp, minHeight = state.pillHeight.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (state.isActive) {
                        // Left Wing: App/Media Icon
                        Box(
                            modifier = Modifier.width(36.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Icon(
                                imageVector = if (state.isMedia) Icons.Rounded.MusicNote else Icons.Rounded.Notifications,
                                contentDescription = null,
                                tint = dynamicColors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Center Dead-Zone for Waterdrop Notch
                        Spacer(modifier = Modifier.width(state.cameraGapWidth.dp))

                        // Right Wing: Short Text / Visualizer
                        Box(
                            modifier = Modifier.widthIn(min = 36.dp, max = 95.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = state.title,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Secondary Split Mini-Pill
        AnimatedVisibility(
            visible = !expanded && state.hasSecondaryAlert,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            Surface(
                color = Color.Black,
                shape = CircleShape,
                modifier = Modifier.size(state.pillHeight.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = null,
                    tint = dynamicColors.primary,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}
