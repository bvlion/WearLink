package info.bvlion.wearlink.compose

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.tooling.preview.devices.WearDevices
import info.bvlion.wearlink.wear.R

@Composable
internal fun LocalNetworkAccessExplanation(
  onGrant: () -> Unit,
  onBack: () -> Unit,
) {
  val listState = rememberTransformingLazyColumnState()
  val transformationSpec = rememberTransformationSpec()
  ScreenScaffold(
    scrollState = listState,
    edgeButton = {
      EdgeButton(onClick = onGrant, buttonSize = EdgeButtonSize.Medium) {
        Text(stringResource(R.string.local_network_access_grant))
      }
    },
  ) { contentPadding ->
    TransformingLazyColumn(
      state = listState,
      contentPadding = contentPadding,
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxSize(),
    ) {
      item {
        ScreenHeader(stringResource(R.string.local_network_access), transformationSpec)
      }
      item {
        ScreenDescription(stringResource(R.string.local_network_access_description))
      }
      item {
        FilledTonalButton(
          onClick = onBack,
          modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
          transformation = SurfaceTransformation(transformationSpec),
          label = { Text(stringResource(R.string.local_network_access_back)) },
        )
      }
    }
  }
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  name = "small round - ja - explanation"
)
@Composable
fun LocalNetworkAccessExplanationJaPreview() {
  WearLinkScreen {
    LocalNetworkAccessExplanation(onGrant = {}, onBack = {})
  }
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "en",
  name = "small round - en - explanation"
)
@Composable
fun LocalNetworkAccessExplanationEnPreview() {
  WearLinkScreen {
    LocalNetworkAccessExplanation(onGrant = {}, onBack = {})
  }
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "en",
  fontScale = 1.24f,
  name = "small round - en - large font - explanation"
)
@Composable
fun LocalNetworkAccessExplanationEnLargeFontPreview() {
  WearLinkScreen {
    LocalNetworkAccessExplanation(onGrant = {}, onBack = {})
  }
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  fontScale = 1.24f,
  name = "small round - ja - large font - explanation"
)
@Composable
fun LocalNetworkAccessExplanationJaLargeFontPreview() {
  WearLinkScreen {
    LocalNetworkAccessExplanation(onGrant = {}, onBack = {})
  }
}
