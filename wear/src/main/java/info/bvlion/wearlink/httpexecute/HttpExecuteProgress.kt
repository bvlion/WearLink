package info.bvlion.wearlink.httpexecute

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.requestFocusOnHierarchyActive
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.CircularProgressIndicatorDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ProgressIndicatorDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import info.bvlion.wearlink.ui.theme.WearLinkTheme
import info.bvlion.wearlink.wear.R

@Composable
fun HttpExecuteProgress(title: String) {
  WearLinkTheme {
    val scrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }
    ScreenScaffold(
      scrollState = scrollState,
      modifier = Modifier.background(MaterialTheme.colorScheme.background),
    ) {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
      ) {
        CircularProgressIndicator(
          colors = ProgressIndicatorDefaults.colors(
            indicatorColor = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f),
          ),
          strokeWidth = CircularProgressIndicatorDefaults.largeStrokeWidth,
          modifier = Modifier.fillMaxSize()
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(40.dp)
            .requestFocusOnHierarchyActive()
            .rotaryScrollable(
              behavior = RotaryScrollableDefaults.behavior(scrollState),
              focusRequester = focusRequester,
            )
            .verticalScroll(scrollState),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = stringResource(R.string.execute_message, title),
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
    }
  }
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  name = "small round - normal font"
)
@Composable
fun HttpExecuteProgressPreview() {
  HttpExecuteProgress("玄関の鍵")
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  fontScale = 1.24f,
  name = "small round - large font - normal title"
)
@Composable
fun HttpExecuteProgressLargeFontPreview() {
  HttpExecuteProgress("玄関の鍵")
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  fontScale = 1.24f,
  name = "small round - large font - long title"
)
@Composable
fun HttpExecuteProgressLargeFontLongTitlePreview() {
  HttpExecuteProgress(PREVIEW_LONG_REQUEST_TITLE)
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "en",
  fontScale = 1.24f,
  name = "small round - en - large font - continuous long title"
)
@Composable
fun HttpExecuteProgressEnLargeFontContinuousLongTitlePreview() {
  HttpExecuteProgress(PREVIEW_LONG_REQUEST_TITLE_CONTINUOUS_EN)
}

// 長い日本語メッセージをスクロールしても、本文が外周CircularProgressIndicatorの
// 帯へ入り込まないことを確認する。
@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  fontScale = 1.24f,
  name = "small round - ja - large font - long title"
)
@Composable
fun HttpExecuteProgressJaLargeFontLongTitlePreview() {
  HttpExecuteProgress(PREVIEW_LONG_REQUEST_TITLE)
}
