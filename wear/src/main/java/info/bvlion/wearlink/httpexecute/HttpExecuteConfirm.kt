package info.bvlion.wearlink.httpexecute

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.AlertDialogContent
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import info.bvlion.wearlink.ui.theme.WearLinkTheme
import info.bvlion.wearlink.wear.R

@Composable
fun HttpExecuteConfirm(
  title: String,
  onExecute: () -> Unit = {},
  onCancel: () -> Unit = {}
) {
  WearLinkTheme {
    AlertDialogContent(
      // title が先頭の項目だと、画面より長いときに途中から表示されるため、icon に余白を置く。
      // 高さがないと、title の1行目が丸い画面の端で欠ける
      icon = { Spacer(Modifier.height(8.dp)) },
      title = {
        // 標準のタイトルは3行で省略されるため、長いリクエスト名も全文を出す
        Text(
          text = stringResource(R.string.execute_message_confirm, title),
          maxLines = Int.MAX_VALUE,
        )
      },
      confirmButton = { AlertDialogDefaults.ConfirmButton(onClick = onExecute) },
      dismissButton = { AlertDialogDefaults.DismissButton(onClick = onCancel) },
      modifier = Modifier.background(MaterialTheme.colorScheme.background),
    )
  }
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  name = "small round - normal font - normal title"
)
@Composable
fun HttpExecuteConfirmPreview() {
  HttpExecuteConfirm("玄関の鍵")
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  name = "small round - normal font - long title"
)
@Composable
fun HttpExecuteConfirmLongTitlePreview() {
  HttpExecuteConfirm(PREVIEW_LONG_REQUEST_TITLE)
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  fontScale = 1.24f,
  name = "small round - large font - normal title"
)
@Composable
fun HttpExecuteConfirmLargeFontPreview() {
  HttpExecuteConfirm("玄関の鍵")
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  fontScale = 1.24f,
  name = "small round - large font - long title"
)
@Composable
fun HttpExecuteConfirmLargeFontLongTitlePreview() {
  HttpExecuteConfirm(PREVIEW_LONG_REQUEST_TITLE)
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "en",
  fontScale = 1.24f,
  name = "small round - en - large font - continuous long title"
)
@Composable
fun HttpExecuteConfirmEnLargeFontContinuousLongTitlePreview() {
  HttpExecuteConfirm(PREVIEW_LONG_REQUEST_TITLE_CONTINUOUS_EN)
}

// Wear OS公式の最大font scale(WearPreviewFontScalesのLargest = 1.24)で、
// 本文と確認ボタンがクリップされていないかを確認する。
@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  fontScale = 1.24f,
  name = "small round - ja - large font - normal title"
)
@Composable
fun HttpExecuteConfirmJaLargeFontPreview() {
  HttpExecuteConfirm("玄関の鍵")
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  fontScale = 1.24f,
  name = "small round - ja - large font - long title"
)
@Composable
fun HttpExecuteConfirmJaLargeFontLongTitlePreview() {
  HttpExecuteConfirm(PREVIEW_LONG_REQUEST_TITLE)
}
