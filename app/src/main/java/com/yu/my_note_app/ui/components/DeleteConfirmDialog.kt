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
import androidx.compose.ui.tooling.preview.Preview

/**
 * 削除の確認ダイアログ。メモ・アラームのどちらにも使える。
 *
 * 表示するかどうかは呼び出し側で決める（例：削除対象が null でないときだけ呼ぶ）。
 *
 * @param title     ダイアログのタイトル（例：「メモを削除」）
 * @param message   本文（例：「削除すると元に戻せません。よろしいですか？」）
 * @param onConfirm 「削除」が押されたとき
 * @param onDismiss 「キャンセル」・ダイアログの外側・戻るボタンで閉じられたとき
 */
@Composable
fun DeleteConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "削除の確認",
    message: String = "削除すると元に戻せません。よろしいですか？",
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        icon = {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                // 取り消せない操作なので、エラー色（赤）で目立たせる
                Text("削除", color = MaterialTheme.colorScheme.error)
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
