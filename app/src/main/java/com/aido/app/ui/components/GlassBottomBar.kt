package com.aido.app.ui.components

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aido.app.ui.theme.AidoColors
import com.aido.app.ui.theme.LocalReduceMotion

data class NavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

/**
 * Floating glass navigation tray.
 */
@Composable
fun GlassBottomBar(
    tabs: List<NavTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduce = LocalReduceMotion.current
    val shape = RoundedCornerShape(34.dp)

    BoxWithConstraints(
        modifier
            .padding(horizontal = 14.dp)
            .padding(bottom = 10.dp)
            .navigationBarsPadding()
            .fillMaxWidth()
            .height(78.dp)
            .shadow(
                18.dp, shape,
                ambientColor = AidoColors.Royal.copy(alpha = 0.18f),
                spotColor = AidoColors.Navy.copy(alpha = 0.28f),
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), Color.White.copy(alpha = 0.85f))),
                shape,
            )
            .drawBehind {
                // thin specular highlight along the top edge
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.95f), Color.Transparent)),
                    start = Offset(size.width * 0.12f, 1.5.dp.toPx()),
                    end = Offset(size.width * 0.88f, 1.5.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
            .border(
                1.2.dp,
                Brush.linearGradient(listOf(Color.White.copy(0.95f), Color.White.copy(0.25f), Color.White.copy(0.75f))),
                shape,
            )
    ) {
        val inner = 8.dp
        val itemWidth = (maxWidth - inner * 2) / tabs.size
        val spec: AnimationSpec<Dp> =
            if (reduce) snap() else spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
        val x by animateDpAsState(inner + itemWidth * selectedIndex, spec, label = "glassIndicator")
        val pillShape = RoundedCornerShape(26.dp)

        // sliding glass selection pill
        Box(
            Modifier
                .offset(x = x, y = inner)
                .width(itemWidth)
                .height(maxHeight - inner * 2)
                .shadow(6.dp, pillShape, ambientColor = AidoColors.Royal.copy(0.15f), spotColor = AidoColors.Royal.copy(0.3f))
                .clip(pillShape)
                .background(Brush.verticalGradient(listOf(Color.White.copy(0.95f), AidoColors.InfoBg.copy(0.75f))))
                .border(1.dp, Brush.verticalGradient(listOf(Color.White, AidoColors.RoyalLight.copy(0.35f))), pillShape)
        )

        Row(Modifier.fillMaxSize().padding(horizontal = inner, vertical = inner)) {
            tabs.forEachIndexed { i, tab ->
                NavItem(tab, selected = i == selectedIndex, onClick = { onSelect(i) }, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun NavItem(tab: NavTab, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val reduce = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed && !reduce) 0.92f else 1f,
        spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium), label = "navPress",
    )
    val color = if (selected) AidoColors.Royal else AidoColors.NavySoft
    Column(
        modifier
            .fillMaxHeight()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .selectable(
                selected = selected, interactionSource = interaction, indication = null, role = Role.Tab,
                onClick = {
                    if (!selected) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null, tint = color, modifier = Modifier.size(26.dp))
        Text(
            tab.label, color = color, maxLines = 1,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
        )
    }
}
