package com.yu.my_note_app.data

/**
 * Repository の保存・更新・削除の結果。
 * sealed なので、when で分岐するときに全パターンを網羅しているかコンパイラがチェックしてくれる。
 */
sealed interface SaveResult {
    // 成功
    data object Success: SaveResult
    // 対象のデータが見つからなかった（更新・削除した行数が 0）
    data object NotFound: SaveResult
    // DB のエラーで失敗した
    data object Failure: SaveResult
    // 鳴る時刻が過ぎていて、そのままではオンにできない（1 回だけのアラーム）
    data object PastTime: SaveResult
}
