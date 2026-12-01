package com.aido.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aido.app.ui.theme.AidoColors
import com.aido.app.ui.theme.AidoDimens
import com.aido.app.ui.theme.LocalReduceMotion

// ---------------------------------------------------------------- Card

@Composable
fun AidoCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(AidoDimens.CardRadius),
    containerColor: Color = Color.White,
    borderColor: Color = AidoColors.Border,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val base = modifier
        .shadow(
            elevation = 8.dp, shape = shape,
            ambientColor = AidoColors.Royal.copy(alpha = 0.10f),
            spotColor = AidoColors.Royal.copy(alpha = 0.16f),
        )
        .clip(shape)
        .background(containerColor)
        .border(1.dp, borderColor, shape)
    val clickable = if (onClick != null) base.clickable(role = Role.Button, onClick = onClick) else base
    Column(clickable.padding(contentPadding), content = content)
}

// ---------------------------------------------------------------- Button

enum class ButtonUiState { Idle, Saving, Pending, Error }
enum class AidoButtonStyle { Primary, OnBlue, DangerOutline }

@Composable
fun AidoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    state: ButtonUiState = ButtonUiState.Idle,
    style: AidoButtonStyle = AidoButtonStyle.Primary,
    enabled: Boolean = true,
    height: Dp = 56.dp,
) {
    val reduce = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduce) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "buttonScale",
    )
    val elevation by animateDpAsState(if (pressed) 2.dp else 10.dp, tween(if (reduce) 0 else 120), label = "buttonElevation")
    val shape = RoundedCornerShape(height / 2)

    // Pending and Error look different from Idle so they can never be mistaken for success.
    val (bg, fg) = when {
        state == ButtonUiState.Pending -> Brush.horizontalGradient(listOf(AidoColors.WarnBg, AidoColors.WarnBg)) to AidoColors.Warn
        state == ButtonUiState.Error -> Brush.horizontalGradient(listOf(AidoColors.DangerBg, AidoColors.DangerBg)) to AidoColors.Danger
        style == AidoButtonStyle.OnBlue -> Brush.horizontalGradient(listOf(Color.White, Color.White)) to AidoColors.Royal
        style == AidoButtonStyle.DangerOutline -> Brush.horizontalGradient(listOf(Color.White, Color.White)) to AidoColors.Danger
        else -> Brush.horizontalGradient(listOf(AidoColors.RoyalLight, AidoColors.Royal)) to Color.White
    }
    val clickEnabled = enabled && state != ButtonUiState.Saving && state != ButtonUiState.Pending

    val shadowColor = when (style) {
        AidoButtonStyle.Primary -> AidoColors.Royal
        AidoButtonStyle.OnBlue -> AidoColors.RoyalDeep
        AidoButtonStyle.DangerOutline -> AidoColors.Danger
    }
    var m = modifier
        .heightIn(min = height)
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .shadow(elevation, shape, ambientColor = shadowColor.copy(0.25f), spotColor = shadowColor.copy(0.45f))
        .clip(shape)
        .background(bg)
    if (style == AidoButtonStyle.DangerOutline && state == ButtonUiState.Idle) {
        m = m.border(BorderStroke(1.5.dp, AidoColors.Danger.copy(alpha = 0.7f)), shape)
    }
    m = m
        .semantics {
            when (state) {
                ButtonUiState.Saving -> stateDescription = "Saving"
                ButtonUiState.Pending -> stateDescription = "Pending device confirmation"
                ButtonUiState.Error -> stateDescription = "Save failed"
                ButtonUiState.Idle -> Unit
            }
        }
        .clickable(
            interactionSource = interaction, indication = null, enabled = clickEnabled, role = Role.Button,
            onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() },
        )
        .padding(horizontal = 20.dp, vertical = 12.dp)

    Box(m, contentAlignment = Alignment.Center) {
        AnimatedContent(
            targetState = state to text,
            transitionSpec = { fadeIn(tween(if (reduce) 0 else 150)) togetherWith fadeOut(tween(if (reduce) 0 else 100)) },
            label = "buttonContent",
        ) { (s, label) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                when (s) {
                    ButtonUiState.Saving -> {
                        CircularProgressIndicator(Modifier.size(22.dp), color = fg, strokeWidth = 2.5.dp)
                        Text("Saving\u2026", color = fg, style = MaterialTheme.typography.labelLarge)
                    }
                    ButtonUiState.Pending -> {
                        Icon(Icons.Rounded.Schedule, null, tint = fg, modifier = Modifier.size(24.dp))
                        Text("Pending device confirmation", color = fg, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                    }
                    ButtonUiState.Error -> {
                        Icon(Icons.Rounded.ErrorOutline, null, tint = fg, modifier = Modifier.size(24.dp))
                        Text("Couldn\u2019t save \u00B7 Tap to retry", color = fg, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                    }
                    ButtonUiState.Idle -> {
                        if (icon != null) Icon(icon, null, tint = fg, modifier = Modifier.size(24.dp))
                        Text(label, color = fg, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Badges, headings

enum class BadgeTone { Success, Warning, Danger, Info, Neutral }

@Composable
fun StatusBadge(text: String, tone: BadgeTone, modifier: Modifier = Modifier, showDot: Boolean = false) {
    val (bg, fg) = when (tone) {
        BadgeTone.Success -> AidoColors.SuccessBg to AidoColors.Success
        BadgeTone.Warning -> AidoColors.WarnBg to AidoColors.Warn
        BadgeTone.Danger -> AidoColors.DangerBg to AidoColors.Danger
        BadgeTone.Info -> AidoColors.InfoBg to AidoColors.RoyalDeep
        BadgeTone.Neutral -> AidoColors.Field to AidoColors.NavySoft
    }
    Row(
        modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showDot) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(fg))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = fg, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), maxLines = 1)
    }
}

@Composable
fun DemoChip(modifier: Modifier = Modifier, text: String = "Demo preview") {
    Text(
        text,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(AidoColors.InfoBg)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        style = MaterialTheme.typography.labelMedium,
        color = AidoColors.NavySoft,
        maxLines = 1,
    )
}

@Composable
fun SectionHeading(title: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title, Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
        if (trailing != null) trailing()
    }
}

// ---------------------------------------------------------------- Segmented selector (sliding)

@Composable
fun SegmentedSelector(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduce = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current
    val outer = RoundedCornerShape(50)
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(outer)
            .background(AidoColors.Field)
            .border(1.dp, AidoColors.Border, outer)
            .padding(4.dp)
    ) {
        val segment = maxWidth / options.size
        val spec: AnimationSpec<Dp> = if (reduce) snap() else spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
        val x by animateDpAsState(segment * selectedIndex, spec, label = "segmentX")
        Box(
            Modifier
                .offset(x = x)
                .width(segment)
                .fillMaxHeight()
                .shadow(6.dp, outer, ambientColor = AidoColors.Royal.copy(0.2f), spotColor = AidoColors.Royal.copy(0.35f))
                .clip(outer)
                .background(Brush.verticalGradient(listOf(AidoColors.RoyalLight, AidoColors.Royal)))
        )
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { i, label ->
                val selected = i == selectedIndex
                val color by animateColorAsState(
                    if (selected) Color.White else AidoColors.Navy, tween(if (reduce) 0 else 160), label = "segmentText",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(outer)
                        .selectable(selected = selected, role = Role.Tab, onClick = {
                            if (!selected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelected(i)
                            }
                        }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, color = color, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Text field

@Composable
fun AidoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    onClear: (() -> Unit)? = null,
    errorText: String? = null,
) {
    val trailing: (@Composable () -> Unit)? =
        if (value.isNotEmpty() && onClear != null) {
            {
                IconButton(onClick = onClear) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = AidoColors.NavySoft)
                }
            }
        } else null
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
        placeholder = { Text(placeholder, color = AidoColors.NavySoft) },
        trailingIcon = trailing,
        isError = errorText != null,
        supportingText = errorText?.let { { Text(it) } },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AidoColors.Royal,
            unfocusedBorderColor = AidoColors.Border,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            cursorColor = AidoColors.Royal,
        ),
    )
}

// ---------------------------------------------------------------- Stepper

@Composable
fun Stepper(
    valueText: String,
    label: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusEnabled: Boolean,
    plusEnabled: Boolean,
    modifier: Modifier = Modifier,
    valueMinWidth: Dp = 64.dp,
) {
    val reduce = LocalReduceMotion.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier.height(52.dp).clip(shape).background(Color.White).border(1.dp, AidoColors.Border, shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepButton(Icons.Rounded.Remove, "Decrease $label", onMinus, minusEnabled)
        Box(Modifier.width(1.dp).fillMaxHeight().background(AidoColors.Border))
        AnimatedContent(
            targetState = valueText,
            transitionSpec = {
                if (reduce) ContentTransform(EnterTransition.None, ExitTransition.None)
                else (fadeIn(tween(160)) + slideInVertically(tween(160)) { it / 3 }) togetherWith
                    (fadeOut(tween(100)) + slideOutVertically(tween(100)) { -it / 3 })
            },
            modifier = Modifier.widthIn(min = valueMinWidth).padding(horizontal = 10.dp).semantics { contentDescription = "$label: $valueText" },
            contentAlignment = Alignment.Center,
            label = "stepperValue",
        ) { t ->
            Text(t, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, maxLines = 1)
        }
        Box(Modifier.width(1.dp).fillMaxHeight().background(AidoColors.Border))
        StepButton(Icons.Rounded.Add, "Increase $label", onPlus, plusEnabled)
    }
}

@Composable
private fun StepButton(icon: ImageVector, description: String, onClick: () -> Unit, enabled: Boolean) {
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier
            .width(AidoDimens.MinTouch)
            .fillMaxHeight()
            .clickable(enabled = enabled, role = Role.Button, onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick()
            }),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, tint = if (enabled) AidoColors.Navy else AidoColors.Navy.copy(alpha = 0.28f), modifier = Modifier.size(24.dp))
    }
}

// ---------------------------------------------------------------- Switch

@Composable
fun AidoSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, label: String, modifier: Modifier = Modifier) {
    val haptic = LocalHapticFeedback.current
    Switch(
        checked = checked,
        onCheckedChange = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onCheckedChange(it) },
        modifier = modifier.semantics { contentDescription = label },
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = AidoColors.Royal,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = Color(0xFFD5DDEB),
            uncheckedBorderColor = Color.Transparent,
        ),
    )
}
