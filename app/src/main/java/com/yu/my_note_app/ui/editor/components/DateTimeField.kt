package com.yu.my_note_app.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

// STRICT にすると、31/02 のような存在しない日付はエラーになる
val DateDigitsFormat: DateTimeFormatter =
    DateTimeFormatter.ofPattern("ddMMuuuu").withResolverStyle(ResolverStyle.STRICT)
val TimeDigitsFormat: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HHmm").withResolverStyle(ResolverStyle.STRICT)

/** 8 桁の数字（ddMMyyyy）→ 日付。存在しない日付なら null */
fun parseDateDigits(digits: String): LocalDate? =
    runCatching { LocalDate.parse(digits, DateDigitsFormat) }.getOrNull()

/** 4 桁の数字（HHmm）→ 時刻。存在しない時刻なら null */
fun parseTimeDigits(digits: String): LocalTime? =
    runCatching { LocalTime.parse(digits, TimeDigitsFormat) }.getOrNull()

val DateSeparator = SeparatorTransformation('/', listOf(2, 4))
val TimeSeparator = SeparatorTransformation(':', listOf(2))

// 数字の間に区切り文字を表示する（例: 1430 → 14:30）。入力された値は数字のまま
class SeparatorTransformation(
    private val separator: Char,
    private val positions: List<Int>
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val formatted = format(text.text)
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) =
                offset + positions.count { it < offset }

            override fun transformedToOriginal(offset: Int) =
                offset - formatted.take(offset).count { it == separator }
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }

    fun format(digits: String): String = buildString {
        digits.forEachIndexed { i, c ->
            if (i in positions) append(separator)
            append(c)
        }
    }
}

@Composable
fun DateTimeField(
    value: String,
    maxDigits: Int,
    separator: SeparatorTransformation,
    onComplete: (String) -> Boolean,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    // 入力途中の文字。ピッカーで値が変わったら、新しい値に置きかえる
    var text by remember(value) { mutableStateOf(value) }
    // 全部の桁を入力したのに、正しい値ではない
    val isError = text.length == maxDigits && text != value

    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.extraSmall
    val textStyle = MaterialTheme.typography.bodyLarge

    // OutlinedTextField は内側の余白が広く、大きい文字が入りきらないので使わない
    BasicTextField(
        value = text,
        onValueChange = { new ->
            if (new.length <= maxDigits && new.all { it in '0'..'9' }) {
                val changed = new != text
                text = new
                if (changed && new.length == maxDigits && onComplete(new)) focusManager.clearFocus()
            }
        },
        singleLine = true,
        textStyle = textStyle.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        visualTransformation = separator,
        modifier = modifier
            .height(56.dp)
            // タップしたら空にして入力しやすくし、途中でやめたら元の値に戻す
            .onFocusChanged { text = if (it.isFocused) "" else value }
            .background(colors.background, shape)
            .border(1.dp, if (isError) colors.error else colors.outline, shape),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon,
                    contentDescription = contentDescription,
                    modifier = Modifier.size(18.dp),
                    tint = colors.onSurfaceVariant
                )
                Box {
                    // 入力前は、今の値を薄く表示する
                    if (text.isEmpty()) Text(
                        text = separator.format(value),
                        style = textStyle,
                        color = colors.onSurface.copy(alpha = 0.4f),
                        maxLines = 1
                    )
                    innerTextField()
                }
            }
        }
    )
}
