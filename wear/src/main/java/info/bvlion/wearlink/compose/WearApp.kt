package info.bvlion.wearlink.compose

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.wear.compose.material3.AppScaffold
import info.bvlion.wearlink.data.AppConstants.PhoneConnectionStatus
import info.bvlion.wearlink.ui.theme.WearLinkTheme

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
internal fun WearLinkScreen(content: @Composable () -> Unit) {
  WearLinkTheme {
    AppScaffold {
      content()
    }
  }
}
