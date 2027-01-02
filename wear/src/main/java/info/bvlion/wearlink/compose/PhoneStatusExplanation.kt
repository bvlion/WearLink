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
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.tooling.preview.devices.WearDevices
import info.bvlion.wearlink.data.AppConstants.PhoneConnectionStatus
import info.bvlion.wearlink.wear.R

@Composable
internal fun PhoneStatusExplanation(
  status: PhoneConnectionStatus,
  onOpenPlayStore: () -> Unit,
  onBack: () -> Unit,
) {
  val titleRes = when (status) {
    PhoneConnectionStatus.MOBILE_APP_MISSING -> R.string.phone_app_required_title
    PhoneConnectionStatus.PHONE_DISCONNECTED -> R.string.phone_disconnected_title
    PhoneConnectionStatus.UNKNOWN -> R.string.phone_status_unknown_title
  }
  val descriptionRes = when (status) {
    PhoneConnectionStatus.MOBILE_APP_MISSING -> R.string.phone_app_required_description
    PhoneConnectionStatus.PHONE_DISCONNECTED -> R.string.phone_disconnected_description
    PhoneConnectionStatus.UNKNOWN -> R.string.phone_status_unknown_description
  }
  // 未インストールと断定できるときだけ、行動につながる Play Store 導線を出す
  val showOpenPlayStore = status == PhoneConnectionStatus.MOBILE_APP_MISSING

  val listState = rememberTransformingLazyColumnState()
  val transformationSpec = rememberTransformationSpec()
  ScreenScaffold(
    scrollState = listState,
    edgeButton = {
      if (showOpenPlayStore) {
        // Large より小さいと、小さい画面で文言が省略される
        EdgeButton(onClick = onOpenPlayStore, buttonSize = EdgeButtonSize.Large) {
          Text(stringResource(R.string.phone_status_open_play))
        }
      } else {
        EdgeButton(onClick = onBack, colors = ButtonDefaults.filledTonalButtonColors()) {
          Text(stringResource(R.string.phone_status_back))
        }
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
        ScreenHeader(stringResource(titleRes), transformationSpec)
      }
      item {
        ScreenDescription(stringResource(descriptionRes))
      }
      if (showOpenPlayStore) {
        item {
          FilledTonalButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
            transformation = SurfaceTransformation(transformationSpec),
            label = { Text(stringResource(R.string.phone_status_back)) },
          )
        }
      }
    }
  }
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  name = "small round - ja - phone app required"
)
@Composable
fun PhoneStatusExplanationAppRequiredJaPreview() {
  WearLinkScreen {
    PhoneStatusExplanation(
      status = PhoneConnectionStatus.MOBILE_APP_MISSING,
      onOpenPlayStore = {}, onBack = {}
    )
  }
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  name = "small round - ja - phone disconnected"
)
@Composable
fun PhoneStatusExplanationDisconnectedJaPreview() {
  WearLinkScreen {
    PhoneStatusExplanation(
      status = PhoneConnectionStatus.PHONE_DISCONNECTED,
      onOpenPlayStore = {}, onBack = {}
    )
  }
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  fontScale = 1.24f,
  name = "small round - ja - large font - phone status unknown"
)
@Composable
fun PhoneStatusExplanationUnknownJaLargeFontPreview() {
  WearLinkScreen {
    PhoneStatusExplanation(
      status = PhoneConnectionStatus.UNKNOWN,
      onOpenPlayStore = {}, onBack = {}
    )
  }
}

@Preview(
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "en",
  name = "small round - en - phone status unknown"
)
@Composable
fun PhoneStatusExplanationUnknownEnPreview() {
  WearLinkScreen {
    PhoneStatusExplanation(
      status = PhoneConnectionStatus.UNKNOWN,
      onOpenPlayStore = {}, onBack = {}
    )
  }
}
