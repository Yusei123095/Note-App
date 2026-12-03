package com.yu.my_note_app.ui.editor.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.yu.my_note_app.ui.editor.EditorType
import com.yu.my_note_app.ui.theme.MyNoteAppTheme

private val PillShape = RoundedCornerShape(50)

/**
 * トグルの切り替えアニメーションの長さ（ミリ秒）。
 * アラームのフォーム（TimerInput）は、この時間が過ぎてから重いピッカーを作る。
 * アニメーションの途中で重い処理が入ると、そのフレームで動きが止まって見えるため。
 */
const val TypeToggleAnimationMillis = 200

// 位置・色すべてに同じ長さとイージングを使い、決まった時間で必ず終わるようにする
// （ばね（spring）だと終わる時間が決まらず、ピッカーを作り始めるタイミングを合わせられない）
private fun <T> toggleAnimationSpec() =
    tween<T>(durationMillis = TypeToggleAnimationMillis, easing = FastOutSlowInEasing)

/**
 * Note / Alarm を切り替えるセグメント型のトグル。
 *
 * 薄い色のレール（トラック）の上を、選択中を示すピル（インジケーター）が左右に滑って移動する。
 * インジケーターの色は、メモは primary、アラームはホームのアラームカードと同じ secondary にしている。
 *
 * @param selected 今選ばれている種類
 * @param onSelect 種類が選ばれたとき
 */
@Composable
fun TypeToggle(
    selected: EditorType,
    onSelect: (EditorType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isNote = selected == EditorType.NOTE

    // 選択中の色。切り替えると色もなめらかに変わる
    val indicatorColor by animateColorAsState(
        targetValue = if (isNote) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
        animationSpec = toggleAnimationSpec(),
        label = "indicatorColor"
    )
    val selectedContentColor =
        if (isNote) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondary

    // BoxWithConstraints：横幅がわかるので、1 項目分の幅（＝インジケーターの移動距離）を計算できる
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(PillShape)
            .background(MaterialTheme.colorScheme.surfaceVariant) // レール
            .padding(4.dp)
            .selectableGroup() // 読み上げ機能で「2 つのうち 1 つを選ぶグループ」と伝わる
    ) {
        val segmentWidth = maxWidth / 2

        // インジケーターの位置。少しだけ弾むばねのアニメーションで移動する
        val indicatorOffset by animateDpAsState(
            targetValue = if (isNote) 0.dp else segmentWidth,
            animationSpec = toggleAnimationSpec(),
            label = "indicatorOffset"
        )

        // 選択中を示すピル。offset をラムダで渡すと、移動中に再コンポーズせず配置だけやり直すので軽い
        Box(
            Modifier
                .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(elevation = 2.dp, shape = PillShape)
                .background(indicatorColor, PillShape)
        )

        // ラベル（インジケーターの上に重ねる）
        Row(Modifier.fillMaxSize()) {
            TypeToggleButton(
                label = "Note",
                icon = Icons.Outlined.Description,
                selected = isNote,
                selectedContentColor = selectedContentColor,
                onClick = { onSelect(EditorType.NOTE) },
                modifier = Modifier.weight(1f)
            )
            TypeToggleButton(
                label = "Alarm",
                icon = Icons.Outlined.Timer,
                selected = !isNote,
                selectedContentColor = selectedContentColor,
                onClick = { onSelect(EditorType.ALARM) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * トグルの 1 項目（アイコン＋ラベル）。背景はインジケーターが担当するので、ここは透明。
 */
@Composable
private fun TypeToggleButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    selectedContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 選択中はインジケーターの上の色、未選択は控えめな色
    val contentColor by animateColorAsState(
        targetValue = if (selected) selectedContentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = toggleAnimationSpec(),
        label = "contentColor"
    )

    Row(
        modifier = modifier
            .fillMaxHeight()
            .clip(PillShape)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TypeTogglePreview() {
    MyNoteAppTheme {
        var selected by remember { mutableStateOf(EditorType.NOTE) }
        TypeToggle(
            selected = selected,
            onSelect = { selected = it },
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TypeToggleAlarmPreview() {
    MyNoteAppTheme {
        TypeToggle(
            selected = EditorType.ALARM,
            onSelect = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
