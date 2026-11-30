package app.lawnchair.ui.expressive

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Adaptive Material 3 Expressive modal sheet that automatically switches between:
 * - A [ModalBottomSheet] (`RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)`,
 *   `surfaceContainerLow`, and a `48.dp x 5.dp` pill drag handle) on phones (`screenWidthDp < 600`).
 * - A centered [Dialog] (`RoundedCornerShape(32.dp)`, `shadowElevation = 16.dp`,
 *   `widthIn(max = maxDialogWidth)`) on tablets and foldables (`screenWidthDp >= 600`).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveAdaptiveModalSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    showCloseButton: Boolean = true,
    maxDialogWidth: Dp = 560.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    val isTabletOrFoldable = LocalConfiguration.current.screenWidthDp >= 600

    if (isTabletOrFoldable) {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                modifier = modifier
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .fillMaxWidth()
                    .widthIn(max = maxDialogWidth),
                shape = RoundedCornerShape(32.dp),
                color = containerColor,
                shadowElevation = 16.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                ) {
                    if (title != null || showCloseButton) {
                        AdaptiveSheetHeader(
                            title = title,
                            showCloseButton = showCloseButton,
                            onDismissRequest = onDismissRequest,
                            modifier = Modifier.padding(bottom = 16.dp),
                        )
                    }
                    content()
                }
            }
        }
    } else {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
            containerColor = containerColor,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 5.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f)),
                    )
                }
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
            ) {
                if (title != null || showCloseButton) {
                    AdaptiveSheetHeader(
                        title = title,
                        showCloseButton = showCloseButton,
                        onDismissRequest = onDismissRequest,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                }
                content()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AdaptiveSheetHeader(
    title: String?,
    showCloseButton: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (showCloseButton) {
                Spacer(modifier = Modifier.width(12.dp))
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        if (showCloseButton) {
            AdaptiveSheetCloseButton(onClick = onDismissRequest)
        }
    }
}

/**
 * Tactile `36.dp` modal sheet close button whose corner radius morphs `10.dp -> 18.dp`, rotates
 * `0f -> 90f` degrees on `spring(DampingRatioMediumBouncy, StiffnessMedium)`, scales to `0.92f`
 * on press, and shifts to `errorContainer` / `onErrorContainer`.
 */
@Composable
fun AdaptiveSheetCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Close",
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isTapHeld by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val active = isPressed || isTapHeld

    val motionSpring = remember {
        spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        )
    }

    val cornerRadius by animateDpAsState(
        targetValue = if (active) 18.dp else 10.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "AdaptiveCloseCornerRadius",
    )
    val rotation by animateFloatAsState(
        targetValue = if (active) 90f else 0f,
        animationSpec = motionSpring,
        label = "AdaptiveCloseRotation",
    )
    val scale by animateFloatAsState(
        targetValue = if (active) 0.92f else 1f,
        animationSpec = motionSpring,
        label = "AdaptiveCloseScale",
    )
    val animatedContainerColor by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.errorContainer else containerColor,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "AdaptiveCloseContainerColor",
    )
    val animatedContentColor by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.onErrorContainer else contentColor,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "AdaptiveCloseContentColor",
    )

    Box(
        modifier = modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = rotation
            }
            .clip(RoundedCornerShape(cornerRadius))
            .background(animatedContainerColor)
            .semantics {
                this.role = Role.Button
                this.contentDescription = contentDescription
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    scope.launch {
                        isTapHeld = true
                        delay(100L)
                        isTapHeld = false
                        onClick()
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = null,
            tint = animatedContentColor,
            modifier = Modifier.size(18.dp),
        )
    }
}
