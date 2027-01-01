package info.bvlion.wearlink

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.tooling.preview.devices.WearDevices
import info.bvlion.wearlink.data.AppConstants
import info.bvlion.wearlink.data.AppConstants.PhoneConnectionStatus
import info.bvlion.wearlink.ui.theme.WearLinkTheme
import info.bvlion.wearlink.wear.BuildConfig
import info.bvlion.wearlink.wear.R
import kotlinx.coroutines.launch

class WearMainActivity : ComponentActivity() {
  private val isLocalNetworkPermissionGranted = mutableStateOf(false)

  override fun onCreate(savedInstanceState: Bundle?) {
    installSplashScreen()
    super.onCreate(savedInstanceState)
    setContent {
      val localNetworkPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
      ) {
        isLocalNetworkPermissionGranted.value = ContextCompat.checkSelfPermission(
          this@WearMainActivity,
          Manifest.permission.ACCESS_LOCAL_NETWORK
        ) == PackageManager.PERMISSION_GRANTED
      }
      WearApp(
        isLocalNetworkPermissionGranted = isLocalNetworkPermissionGranted.value,
        requestLocalNetworkPermission = {
          if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN &&
            !isLocalNetworkPermissionGranted.value
          ) {
            localNetworkPermissionLauncher.launch(
              Manifest.permission.ACCESS_LOCAL_NETWORK
            )
          }
        },
        openPhone = { onFailure ->
          AppConstants.startMobileActivity(
            this,
            successProcess = {
              Toast.makeText(this, getString(R.string.main_launched_mobile), Toast.LENGTH_SHORT).show()
            }
          ) {
            lifecycleScope.launch {
              onFailure(AppConstants.resolvePhoneConnectionStatus(this@WearMainActivity))
            }
          }
        },
        openPhonePlayStore = {
          AppConstants.openPhonePlayStore(
            this,
            successProcess = {
              Toast.makeText(this, getString(R.string.phone_playstore_opened), Toast.LENGTH_SHORT).show()
            }
          ) {
            Toast.makeText(this, getString(R.string.phone_playstore_open_failed), Toast.LENGTH_SHORT).show()
          }
        }
      )
    }
  }

  override fun onResume() {
    super.onResume()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
      isLocalNetworkPermissionGranted.value = ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_LOCAL_NETWORK
      ) == PackageManager.PERMISSION_GRANTED
    }
  }
}

@Composable
fun WearApp(
  isLocalNetworkPermissionGranted: Boolean = false,
  requestLocalNetworkPermission: () -> Unit = {},
  openPhone: (onFailure: (PhoneConnectionStatus) -> Unit) -> Unit = {},
  openPhonePlayStore: () -> Unit = {},
) {
  val showLocalNetworkAccessExplanationState = rememberSaveable { mutableStateOf(false) }
  val phoneGuidanceState = rememberSaveable { mutableStateOf<PhoneConnectionStatus?>(null) }

  WearLinkScreen {
    when {
      showLocalNetworkAccessExplanationState.value -> {
        BackHandler {
          showLocalNetworkAccessExplanationState.value = false
        }
        LocalNetworkAccessExplanation(
          onGrant = {
            showLocalNetworkAccessExplanationState.value = false
            requestLocalNetworkPermission()
          },
          onBack = { showLocalNetworkAccessExplanationState.value = false }
        )
      }
      phoneGuidanceState.value != null -> {
        BackHandler { phoneGuidanceState.value = null }
        PhoneStatusExplanation(
          status = phoneGuidanceState.value!!,
          onOpenPlayStore = openPhonePlayStore,
          onBack = { phoneGuidanceState.value = null }
        )
      }
      else -> {
        WearMainScreen(
          isLocalNetworkPermissionGranted = isLocalNetworkPermissionGranted,
          onRequestLocalNetworkPermission = { showLocalNetworkAccessExplanationState.value = true },
          onOpenPhone = { openPhone { phoneGuidanceState.value = it } }
        )
      }
    }
  }
}

@Composable
private fun WearLinkScreen(content: @Composable () -> Unit) {
  WearLinkTheme {
    AppScaffold {
      content()
    }
  }
}

@Composable
private fun WearMainScreen(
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
        ListHeader(
          modifier = Modifier
            .fillMaxWidth()
            .transformedHeight(this, transformationSpec)
            .minimumVerticalContentPadding(ListHeaderDefaults.minimumTopListContentPadding, 0.dp),
          transformation = SurfaceTransformation(transformationSpec),
        ) {
          Text(stringResource(info.bvlion.wearlink.shared.R.string.app_name))
        }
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

@Composable
private fun LocalNetworkAccessExplanation(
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
        ListHeader(
          modifier = Modifier
            .fillMaxWidth()
            .transformedHeight(this, transformationSpec)
            .minimumVerticalContentPadding(ListHeaderDefaults.minimumTopListContentPadding, 0.dp),
          transformation = SurfaceTransformation(transformationSpec),
        ) {
          Text(stringResource(R.string.local_network_access))
        }
      }
      item {
        Text(
          text = stringResource(R.string.local_network_access_description),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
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

@Composable
private fun PhoneStatusExplanation(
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
        ListHeader(
          modifier = Modifier
            .fillMaxWidth()
            .transformedHeight(this, transformationSpec)
            .minimumVerticalContentPadding(ListHeaderDefaults.minimumTopListContentPadding, 0.dp),
          transformation = SurfaceTransformation(transformationSpec),
        ) {
          Text(stringResource(titleRes))
        }
      }
      item {
        Text(
          text = stringResource(descriptionRes),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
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
