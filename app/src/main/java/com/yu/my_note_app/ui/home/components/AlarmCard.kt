package com.yu.my_note_app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.ui.editor.EditorType
import com.yu.my_note_app.util.formatAlarmDate
import com.yu.my_note_app.util.formatAlarmTime
import com.yu.my_note_app.util.formatRemaining
import com.yu.my_note_app.util.toRepeatDays
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

/**
 * ホーム画面のアラーム 1 件分のカード。鳴る時刻とメモを表示する。
 *
 * @param onClick     タップされたとき（アラームの id と EditorType.ALARM を渡す）
 * @param onLongClick 長押しされたとき（同上）
 */
@Composable
fun AlarmCard(
    alarm: Alarm,
    modifier: Modifier = Modifier,
    onClick: (String, EditorType) -> Unit,
    onLongClick: (String, EditorType) -> Unit
) {

    // カードの上に置く文字・アイコンの色（背景色 secondary に合う色）
    val onCard = MaterialTheme.colorScheme.onSecondary

    val shape = RoundedCornerShape(24.dp)

    // 今の時刻。残り時間の表示のため、分が変わるたびに更新する
    // （produceState のコルーチンはカードが画面から消えると自動で止まる）
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(60_000 - value % 60_000) // 次の「00 秒」まで待つ
            value = System.currentTimeMillis()
        }
    }
    // 右上のチップ
    // - オン：「あと ○ 分」など（時刻が過ぎていれば「終了」）
    // - オフにしたもの（繰り返し、または時刻がまだ先）：「オフ」
    // - 鳴り終わったもの：「終了」
    val remainingText = when {
        alarm.enable -> formatRemaining(alarm.triggerAt, now) ?: "終了"
        alarm.isTurnedOff(now) -> "オフ"
        else -> "終了"
    }

    // ElevatedCard の onClick 引数は長押しを受け取れないので、
    // combinedClickable でタップ（編集）と長押し（削除など）の両方を受け取る
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 140.dp)
            .clip(shape) // 押したときの波紋をカードの角丸に合わせる
            .combinedClickable(
                onClick = { onClick(alarm.id, EditorType.ALARM) },
                onLongClick = { onLongClick(alarm.id, EditorType.ALARM) }
            ),
        shape = shape,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = onCard
        ),
        // pressedElevation はクリック可能版の ElevatedCard でしか効かないので指定しない
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Box(Modifier.fillMaxWidth()) {

            // 背景の飾り：右下にはみ出した、傾いた薄いタイマーアイコン
            Icon(
                imageVector = Icons.Outlined.Timer,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 22.dp, y = 22.dp)
                    .size(120.dp)
                    .rotate(-12f)
                    .alpha(0.08f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 16.dp)
            ) {
                // 「● TIMER」のラベル
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(
                                color = onCard,
                                shape = CircleShape
                            )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "TIMER" ,
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = onCard.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.weight(1f))

                    // 右上の残り時間のチップ（白の半透明のピル）
                    Text(
                        text = remainingText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = onCard,
                        modifier = Modifier
                            .background(onCard.copy(alpha = 0.18f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.height(6.dp))

                // 鳴る時刻（大きく）と日付・曜日（小さく）を 1 行に並べる。
                // alignByBaseline で、大きさの違う 2 つの文字の下端（ベースライン）をそろえる。
                // "tnum" で数字の幅をそろえ、時刻が変わっても文字がずれないようにする
                val timeText = formatAlarmTime(alarm.triggerAt)
                val dateText = formatAlarmDate(alarm.triggerAt)
                val timeStyle = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Light,
                    fontFeatureSettings = "tnum",
                    letterSpacing = (-0.5).sp
                )
                val dateStyle = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
                val repeatDays = alarm.repeatDays.toRepeatDays()

                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    // 曜日を日付の隣に置けるか決める。
                    // 曜日の文字は日付と同じ大きさなので、狭い画面では 7 つが入りきらない。そのときは次の行に置く
                    val textMeasurer = rememberTextMeasurer()
                    val density = LocalDensity.current
                    val besideDate = repeatDays.isNotEmpty() && with(density) {
                        val usedWidth = (textMeasurer.measure(timeText, timeStyle).size.width +
                                textMeasurer.measure(dateText, dateStyle).size.width).toDp() +
                                TimeDateGap + DateRepeatGap
                        maxWidth - usedWidth >= repeatDaysMinWidth(textMeasurer, dateStyle)
                    }

                    Column {
                        Row {
                            Text(
                                text = timeText,
                                style = timeStyle,
                                color = onCard,
                                modifier = Modifier.alignByBaseline()
                            )
                            Spacer(Modifier.width(TimeDateGap))
                            Text(
                                text = dateText,
                                style = dateStyle,
                                color = onCard.copy(alpha = 0.75f),
                                modifier = Modifier.alignByBaseline()
                            )

                            // 入るときは、日付の右の残りの幅を全部使って曜日を並べる
                            if (besideDate) {
                                Spacer(Modifier.width(DateRepeatGap))
                                RepeatDaysLabel(
                                    days = repeatDays,
                                    style = dateStyle,
                                    color = onCard,
                                    cardColor = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1f).alignByBaseline()
                                )
                            }
                        }

                        // 入らないときは、時刻の下の行に、カードの幅いっぱいに並べる
                        if (repeatDays.isNotEmpty() && !besideDate) {
                            Spacer(Modifier.height(4.dp))
                            RepeatDaysLabel(
                                days = repeatDays,
                                style = dateStyle,
                                color = onCard,
                                cardColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                // メモ（最大 2 行。右側は背景アイコンと重ならないように空ける）
                // 空のときは「メモなし」を薄く表示して、空白に見えないようにする
                val hasMemo = alarm.memo.isNotBlank()
                Text(
                    text = if (hasMemo) alarm.memo else "メモなし",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = onCard.copy(alpha = if (hasMemo) 0.85f else 0.5f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 48.dp)
                )
            }
        }
    }
}

// 月曜始まり（日曜は最後）。DayOfWeek.entries は月曜 → 日曜の順
private val CardWeekDays = DayOfWeek.entries

private val TimeDateGap = 10.dp      // 時刻と日付の間
private val DateRepeatGap = 8.dp     // 日付と曜日の間
private val RepeatIconSize = 14.dp
private val RepeatIconGap = 3.dp

/** 7 曜日を（丸なしで）並べるのに最低限いる幅。いちばん幅の広い曜日の文字 × 7 ＋ アイコン */
private fun Density.repeatDaysMinWidth(textMeasurer: TextMeasurer, style: TextStyle): Dp {
    val boldStyle = style.copy(fontWeight = FontWeight.Bold)
    val widestDay = CardWeekDays.maxOf { day ->
        textMeasurer.measure(day.getDisplayName(JavaTextStyle.SHORT, Locale.JAPANESE), boldStyle).size.width
    }
    return widestDay.toDp() * CardWeekDays.size + RepeatIconSize + RepeatIconGap
}

/**
 * 繰り返しのアイコンと 7 曜日（月 → 日）。もらった幅に均等に並べる。
 * 繰り返す曜日は太字で、1 曜日分の幅に丸が入るときは白い丸の上に書く。
 * 丸が入らないときは丸を描かず、太字・はっきりした色だけで区別する（それ以外の曜日は薄く表示）。
 * 読み上げでは「繰り返し：月曜日、水曜日、金曜日」（全部なら「毎日」）とまとめて読む
 *
 * @param style 曜日の文字の大きさ。日付より小さくしないように、日付と同じものを渡す
 */
@Composable
private fun RepeatDaysLabel(
    days: Set<DayOfWeek>,
    style: TextStyle,
    color: Color,
    cardColor: Color,
    modifier: Modifier = Modifier
) {
    val description = "繰り返し：" +
        if (days.size == CardWeekDays.size) "毎日"
        else CardWeekDays.filter { it in days }
            .joinToString("、") { it.getDisplayName(JavaTextStyle.FULL, Locale.JAPANESE) }

    BoxWithConstraints(modifier.clearAndSetSemantics { contentDescription = description }) {
        // 丸の大きさは文字の行の高さ。1 曜日分の幅がそれより狭ければ丸は描かない
        val circleSize = with(LocalDensity.current) { style.lineHeight.toDp() }
        val dayWidth = (maxWidth - RepeatIconSize - RepeatIconGap) / CardWeekDays.size
        val showCircle = dayWidth >= circleSize

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Repeat,
                contentDescription = null,
                modifier = Modifier.size(RepeatIconSize),
                tint = color.copy(alpha = 0.75f)
            )
            Spacer(Modifier.width(RepeatIconGap))
            CardWeekDays.forEach { day ->
                val selected = day in days
                Text(
                    text = day.getDisplayName(JavaTextStyle.SHORT, Locale.JAPANESE),
                    style = style.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal),
                    color = when {
                        selected && showCircle -> cardColor   // 白い丸の上なので、カードの色で書く
                        selected -> color
                        else -> color.copy(alpha = 0.35f)
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)  // 7 曜日で幅を等分する
                        // 丸は文字の後ろに描く（レイアウトやベースラインは変わらない）
                        .drawBehind {
                            if (selected && showCircle) drawCircle(
                                color = color.copy(alpha = 0.9f),
                                radius = circleSize.toPx() / 2
                            )
                        }
                )
            }
        }
    }
}

/**
 * 鳴り終わったのではなく、ユーザーがオフにしたアラームかどうか。
 * enable = false には「鳴り終わった」と「オフにした」の 2 つがあるので、次のどちらかならオフにしたものとみなす。
 * - 繰り返すアラーム（鳴ったら次の日時に予約し直すので、鳴り終わって無効になることがない）
 * - 鳴る時刻がまだ先（鳴る前に止めた）
 */
private fun Alarm.isTurnedOff(now: Long): Boolean =
    !enable && (repeatDays != null || triggerAt > now)
