package info.bvlion.wearlink

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import info.bvlion.wearlink.compose.WearApp
import info.bvlion.wearlink.data.AppConstants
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
