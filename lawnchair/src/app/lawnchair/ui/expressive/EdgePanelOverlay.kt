package app.lawnchair.ui.expressive

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.lawnchair.ui.preferences.PreferenceActivity
import app.lawnchair.ui.preferences.navigation.Root
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class EdgeQuickApp(
    val packageName: String,
    val label: String,
    val icon: Drawable,
)

/**
 * Real working Expressive Edge Panel overlay hosted inside [app.lawnchair.LawnchairLauncher].
 * Anchors a subtle swipe/tap handle on the Left or Right screen edge and opens a floating
 * quick-launch panel of installed apps + Settings shortcut.
 */
@Composable
fun ExpressiveEdgePanelOverlay(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsState()
    val haptics = LocalExpressiveHaptics.current

    if (!settings.edgePanelEnabled) return

    val isLeft = settings.edgePanelSide == "left"
    val handleTouchWidth = settings.edgePanelTriggerWidthDp.coerceIn(16f, 40f).dp
    var isExpanded by remember { mutableStateOf(false) }
    var quickApps by remember { mutableStateOf<List<EdgeQuickApp>>(emptyList()) }

    LaunchedEffect(isExpanded) {
        if (isExpanded && quickApps.isEmpty()) {
            quickApps = loadQuickApps(context)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Scrim to dismiss when expanded
        if (isExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { isExpanded = false },
                    ),
            )
        }

        // Edge Handle (subtle translucent pill anchored on left or right edge)
        if (!isExpanded) {
            Box(
                modifier = Modifier
                    .align(if (isLeft) Alignment.CenterStart else Alignment.CenterEnd)
                    .width(handleTouchWidth)
                    .height(104.dp)
                    .pointerInput(isLeft) {
                        var dragAccum = 0f
                        detectHorizontalDragGestures(
                            onDragEnd = { dragAccum = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                dragAccum += dragAmount
                                val triggered = if (isLeft) dragAccum > 28f else dragAccum < -28f
                                if (triggered && !isExpanded) {
                                    haptics.perform(ExpressiveHapticEvent.MEDIUM)
                                    isExpanded = true
                                }
                            },
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(ExpressiveHapticEvent.MEDIUM)
                            isExpanded = true
                        },
                    ),
                contentAlignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .width(5.dp)
                        .height(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)),
                )
            }
        }

        // Sliding Floating Expressive Edge Panel
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + slideInHorizontally(initialOffsetX = { if (isLeft) -it else it }),
            exit = fadeOut() + slideOutHorizontally(targetOffsetX = { if (isLeft) -it else it }),
            modifier = Modifier
                .align(if (isLeft) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 12.dp),
        ) {
            Surface(
                shape = SmoothRoundedShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .width(210.dp)
                    .height(420.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Edge Panel",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                .clickable {
                                    haptics.perform(ExpressiveHapticEvent.LIGHT)
                                    isExpanded = false
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close edge panel",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(quickApps, key = { it.packageName }) { app ->
                            val rowShape = SmoothRoundedShape(16.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    .clickable {
                                        haptics.perform(ExpressiveHapticEvent.SELECTION)
                                        isExpanded = false
                                        context.packageManager
                                            .getLaunchIntentForPackage(app.packageName)
                                            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            ?.let { context.startActivity(it) }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Image(
                                    painter = rememberDrawablePainter(drawable = app.icon),
                                    contentDescription = app.label,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape),
                                )
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // Quick Settings Button
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .clickable {
                                haptics.perform(ExpressiveHapticEvent.SELECTION)
                                isExpanded = false
                                context.startActivity(
                                    PreferenceActivity.createIntent(context, Root)
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "  Launcher Settings",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun loadQuickApps(context: Context): List<EdgeQuickApp> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    pm.queryIntentActivities(launcherIntent, 0)
        .asSequence()
        .filter { it.activityInfo.packageName != context.packageName }
        .distinctBy { it.activityInfo.packageName }
        .take(10)
        .mapNotNull { info ->
            runCatching {
                EdgeQuickApp(
                    packageName = info.activityInfo.packageName,
                    label = info.loadLabel(pm).toString(),
                    icon = info.loadIcon(pm),
                )
            }.getOrNull()
        }
        .toList()
}
