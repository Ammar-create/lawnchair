package app.lawnchair.ui.expressive

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Bouncy Material 3 [Switch] where the thumb expands `24.dp -> 28.dp` via
 * `spring(DampingRatioMediumBouncy, StiffnessMediumLow)` and transitions between
 * [Icons.Rounded.Check] and [Icons.Rounded.Close] with `scaleIn(0.5f)`.
 */
@Composable
fun ExpressiveAnimatedSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource? = null,
) {
    val thumbSize by animateDpAsState(
        targetValue = if (checked) 28.dp else 24.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "ExpressiveSwitchThumbSize",
    )

    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource,
        thumbContent = {
            Box(
                modifier = Modifier.size(thumbSize),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = checked,
                    transitionSpec = {
                        (
                            scaleIn(
                                initialScale = 0.5f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            ) + fadeIn(animationSpec = tween(120))
                        ) togetherWith (
                            scaleOut(
                                targetScale = 0.5f,
                                animationSpec = tween(100),
                            ) + fadeOut(animationSpec = tween(90))
                        )
                    },
                    label = "ExpressiveSwitchIcon",
                ) { isChecked ->
                    Icon(
                        imageVector = if (isChecked) Icons.Rounded.Check else Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                    )
                }
            }
        },
    )
}

/**
 * Size tiers for [ExpressivePrimaryButton].
 */
enum class ExpressivePrimaryButtonSize(
    val height: Dp,
    val iconSize: Dp,
    val startPadding: Dp,
    val endPadding: Dp,
) {
    Hero(height = 76.dp, iconSize = 28.dp, startPadding = 10.dp, endPadding = 28.dp),
    Large(height = 64.dp, iconSize = 24.dp, startPadding = 10.dp, endPadding = 24.dp),
    Medium(height = 52.dp, iconSize = 20.dp, startPadding = 8.dp, endPadding = 20.dp),
}

/**
 * Relay-inspired pill primary CTA using Material 3 Expressive [ButtonDefaults.shapes]
 * (`CircleShape` -> `RoundedCornerShape(height * 0.3f)` on press) and a leading translucent
 * circular icon well (`contentColor.copy(alpha = 0.16f)`).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressivePrimaryButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: ExpressivePrimaryButtonSize = ExpressivePrimaryButtonSize.Large,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    interactionSource: MutableInteractionSource? = null,
) {
    val labelStyle = when (size) {
        ExpressivePrimaryButtonSize.Hero -> MaterialTheme.typography.titleLargeEmphasized
        ExpressivePrimaryButtonSize.Large -> MaterialTheme.typography.titleMediumEmphasized
        ExpressivePrimaryButtonSize.Medium -> MaterialTheme.typography.labelLargeEmphasized
    }
    val wellSize = size.height - size.startPadding * 2

    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(
            shape = CircleShape,
            pressedShape = RoundedCornerShape(size.height * 0.3f),
        ),
        modifier = modifier.height(size.height),
        enabled = enabled,
        colors = colors,
        contentPadding = PaddingValues(start = size.startPadding, end = size.endPadding),
        interactionSource = interactionSource,
    ) {
        Box(
            modifier = Modifier
                .size(wellSize)
                .clip(CircleShape)
                .background(LocalContentColor.current.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(size.iconSize),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = text,
            style = labelStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Generic Material 3 Expressive connected [ToggleButton] row using
 * [ButtonGroupDefaults.ConnectedSpaceBetween] and position-aware connected button shapes,
 * enhanced with a `±12px` outward horizontal flinch on direct neighbors when selection changes.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> ExpressiveConnectedButtonGroup(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ((T) -> ImageVector)? = null,
) {
    if (options.isEmpty()) return

    val layoutDirection = LocalLayoutDirection.current
    val selectedIndex = options.indexOf(selectedOption)
    var previousSelectedIndex by remember { mutableIntStateOf(selectedIndex) }
    var selectionGeneration by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedIndex) {
        if (selectedIndex != previousSelectedIndex && selectedIndex >= 0) {
            selectionGeneration++
            previousSelectedIndex = selectedIndex
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = index == selectedIndex
            val flinchOffset = remember(index) { Animatable(0f) }
            val popScale = remember(index) { Animatable(1f) }

            LaunchedEffect(selectionGeneration) {
                if (selectionGeneration == 0) return@LaunchedEffect
                val rtlSign = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
                when {
                    index == selectedIndex -> {
                        popScale.animateTo(
                            targetValue = 1.05f,
                            animationSpec = tween(durationMillis = 125, easing = FastOutSlowInEasing),
                        )
                        popScale.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 125, easing = FastOutSlowInEasing),
                        )
                    }
                    index == selectedIndex - 1 -> {
                        flinchOffset.animateTo(
                            targetValue = -12f * rtlSign,
                            animationSpec = tween(durationMillis = 125, easing = FastOutSlowInEasing),
                        )
                        flinchOffset.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 125, easing = FastOutSlowInEasing),
                        )
                    }
                    index == selectedIndex + 1 -> {
                        flinchOffset.animateTo(
                            targetValue = 12f * rtlSign,
                            animationSpec = tween(durationMillis = 125, easing = FastOutSlowInEasing),
                        )
                        flinchOffset.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 125, easing = FastOutSlowInEasing),
                        )
                    }
                }
            }

            val shapes = when {
                options.size == 1 -> ToggleButtonDefaults.shapesFor(ToggleButtonDefaults.size)
                index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                index == options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }

            ToggleButton(
                checked = isSelected,
                onCheckedChange = { checked ->
                    if (checked && !isSelected) {
                        onOptionSelected(option)
                    }
                },
                shapes = shapes,
                enabled = enabled,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        translationX = flinchOffset.value
                        scaleX = popScale.value
                    },
            ) {
                val itemIcon = icon?.invoke(option)
                if (itemIcon != null) {
                    Icon(
                        imageVector = itemIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = label(option),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Position of an [ExpressiveGroupedRow] inside a vertically grouped tonal card stack.
 */
enum class ExpressiveGroupPosition {
    Single,
    First,
    Middle,
    Last,
    ;

    companion object {
        fun fromIndex(index: Int, count: Int): ExpressiveGroupPosition = when {
            count <= 1 -> Single
            index == 0 -> First
            index == count - 1 -> Last
            else -> Middle
        }
    }
}

/**
 * Tonal grouped settings row (`surfaceContainerLow`, outer corners `24.dp`, inner corners `6.dp`
 * softening to `20.dp` on press via `spring(0.6f, 800f)`, `0.97f` press scale, and an optional
 * leading `40.dp` circular/organic icon badge).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveGroupedRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    position: ExpressiveGroupPosition = ExpressiveGroupPosition.Single,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    leadingIcon: ImageVector? = null,
    leadingIconShape: Shape = CircleShape,
    leadingIconContainerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    leadingIconContentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isTapHeld by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val activePress = (isPressed || isTapHeld) && enabled && onClick != null

    val cornerSpring = remember {
        spring<Dp>(dampingRatio = 0.6f, stiffness = 800f)
    }

    val restTop = when (position) {
        ExpressiveGroupPosition.Single, ExpressiveGroupPosition.First -> 24.dp
        ExpressiveGroupPosition.Middle, ExpressiveGroupPosition.Last -> 6.dp
    }
    val restBottom = when (position) {
        ExpressiveGroupPosition.Single, ExpressiveGroupPosition.Last -> 24.dp
        ExpressiveGroupPosition.First, ExpressiveGroupPosition.Middle -> 6.dp
    }

    val topRadius by animateDpAsState(
        targetValue = if (activePress && restTop == 6.dp) 20.dp else restTop,
        animationSpec = cornerSpring,
        label = "ExpressiveRowTopRadius",
    )
    val bottomRadius by animateDpAsState(
        targetValue = if (activePress && restBottom == 6.dp) 20.dp else restBottom,
        animationSpec = cornerSpring,
        label = "ExpressiveRowBottomRadius",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (activePress) 0.97f else 1f,
        animationSpec = if (activePress) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 3800f)
        } else {
            spring(dampingRatio = 0.6f, stiffness = 800f)
        },
        label = "ExpressiveRowPressScale",
    )

    val rowShape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomEnd = bottomRadius,
        bottomStart = bottomRadius,
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                scope.launch {
                    isTapHeld = true
                    delay(110L)
                    isTapHeld = false
                }
                onClick()
            },
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = rowShape,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(clickModifier)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(leadingIconShape)
                        .background(
                            if (enabled) leadingIconContainerColor
                            else leadingIconContainerColor.copy(alpha = 0.38f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (enabled) leadingIconContentColor
                        else leadingIconContentColor.copy(alpha = 0.38f),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(12.dp))
                trailingContent()
            }
        }
    }
}
