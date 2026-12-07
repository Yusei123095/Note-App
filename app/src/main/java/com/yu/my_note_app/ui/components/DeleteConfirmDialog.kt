package com.yu.my_note_app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview

/**
 * 確認ダイアログ。メモ・アラームの削除のほか、アラームをオフにするときにも使う。
 * 何も指定しなければ削除用（ゴミ箱のアイコン、赤い「削除」ボタン）になる。
 *
 * 表示するかどうかは呼び出し側で決める（例：削除対象が null でないときだけ呼ぶ）。
 *
 * @param title     ダイアログのタイトル（例：「メモを削除」）
 * @param message   本文（例：「削除すると元に戻せません。よろしいですか？」）
 * @param confirmText 確定ボタンの文字（例：「削除」「オフにする」）
 * @param icon        上に表示するアイコン
 * @param destructive true なら取り消せない操作として、アイコンと確定ボタンを赤くする
 * @param onConfirm 確定ボタンが押されたとき
 * @param onDismiss 「キャンセル」・ダイアログの外側・戻るボタンで閉じられたとき
 */
@Composable
fun DeleteConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "削除の確認",
    message: String = "削除すると元に戻せません。よろしいですか？",
    confirmText: String = "削除",
    icon: ImageVector = Icons.Outlined.Delete,
    destructive: Boolean = true,
) {
    // 取り消せない操作はエラー色（赤）で目立たせる。それ以外は通常の色
    val accent = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent
            )
        },
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("キャンセル")
            }
        }
    )
}

@Preview
@Composable
private fun DeleteConfirmDialogPreview() {
    DeleteConfirmDialog(
        title = "メモを削除",
        onConfirm = {},
        onDismiss = {}
    )
}
