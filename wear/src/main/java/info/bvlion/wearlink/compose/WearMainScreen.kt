package info.bvlion.wearlink.compose

import android.os.Build
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.tooling.preview.devices.WearDevices
import info.bvlion.wearlink.wear.BuildConfig
import info.bvlion.wearlink.wear.R

@Composable
internal fun WearMainScreen(
  isLocalNetworkPermissionGranted: Boolean,
  onRequestLocalNetworkPermission: () -> Unit,
  onOpenPhone: () -> Unit,
) {
  val listState = rememberTransformingLazyColumnState()
  val transformationSpec = rememberTransformationSpec()
  ScreenScaffold(scrollState = listState) { contentPadding ->
    TransformingLazyColumn(
      state = listState,
      contentPadding = contentPadding,
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxSize(),
    ) {
      item {
        ScreenHeader(stringResource(info.bvlion.wearlink.shared.R.string.app_name), transformationSpec)
      }
      item {
        Button(
          onClick = onOpenPhone,
          modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
          transformation = SurfaceTransformation(transformationSpec),
          label = { Text(stringResource(R.string.main_launch_mobile)) },
        )
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
        item {
          ListSubHeader(
            modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
            transformation = SurfaceTransformation(transformationSpec),
          ) {
            Text(stringResource(R.string.local_network_access))
          }
        }
        item {
          if (isLocalNetworkPermissionGranted) {
            CompactButton(
              onClick = {},
              enabled = false,
              colors = ButtonDefaults.filledTonalButtonColors(),
              modifier = Modifier.transformedHeight(this, transformationSpec),
              transformation = SurfaceTransformation(transformationSpec),
              label = { Text(stringResource(R.string.local_network_access_granted)) },
            )
          } else {
            Button(
              onClick = onRequestLocalNetworkPermission,
              modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
              transformation = SurfaceTransformation(transformationSpec),
              label = { Text(stringResource(R.string.local_network_access_grant)) },
            )
          }
        }
      }
      item {
        Text(
          text = stringResource(R.string.menu_title_version, BuildConfig.VERSION_NAME),
          style = MaterialTheme.typography.bodyExtraSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .minimumVerticalContentPadding(0.dp, ListHeaderDefaults.minimumBottomListContentPadding),
        )
      }
    }
  }
}

@Preview(
  apiLevel = 37,
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  name = "small round - ja - not granted"
)
@Composable
fun WearAppJaNotGrantedPreview() {
  WearApp(isLocalNetworkPermissionGranted = false)
}

@Preview(
  apiLevel = 37,
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  name = "small round - ja - granted"
)
@Composable
fun WearAppJaGrantedPreview() {
  WearApp(isLocalNetworkPermissionGranted = true)
}

@Preview(
  apiLevel = 37,
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "en",
  name = "small round - en - not granted"
)
@Composable
fun WearAppEnNotGrantedPreview() {
  WearApp(isLocalNetworkPermissionGranted = false)
}

@Preview(
  apiLevel = 37,
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "en",
  name = "small round - en - granted"
)
@Composable
fun WearAppEnGrantedPreview() {
  WearApp(isLocalNetworkPermissionGranted = true)
}

@Preview(
  apiLevel = 37,
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "en",
  fontScale = 1.24f,
  name = "small round - en - large font - not granted"
)
@Composable
fun WearAppEnNotGrantedLargeFontPreview() {
  WearApp(isLocalNetworkPermissionGranted = false)
}

@Preview(
  apiLevel = 37,
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "en",
  fontScale = 1.24f,
  name = "small round - en - large font - granted"
)
@Composable
fun WearAppEnGrantedLargeFontPreview() {
  WearApp(isLocalNetworkPermissionGranted = true)
}

@Preview(
  apiLevel = 37,
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  fontScale = 1.24f,
  name = "small round - ja - large font - not granted"
)
@Composable
fun WearAppJaNotGrantedLargeFontPreview() {
  WearApp(isLocalNetworkPermissionGranted = false)
}

@Preview(
  apiLevel = 37,
  device = WearDevices.SMALL_ROUND,
  showSystemUi = true,
  locale = "ja",
  fontScale = 1.24f,
  name = "small round - ja - large font - granted"
)
@Composable
fun WearAppJaGrantedLargeFontPreview() {
  WearApp(isLocalNetworkPermissionGranted = true)
}
