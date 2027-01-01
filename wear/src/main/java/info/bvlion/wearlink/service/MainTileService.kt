package info.bvlion.wearlink.service

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.tiles.Material3TileService
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import info.bvlion.wearlink.wear.R
import info.bvlion.wearlink.data.AppConstants
import info.bvlion.wearlink.data.AppDataStore
import info.bvlion.wearlink.data.RequestParams.Companion.parseRequestParams
import info.bvlion.wearlink.request.WearMobileConnector
import info.bvlion.wearlink.tile.LinkTileState
import info.bvlion.wearlink.tile.linkTileLayout
import info.bvlion.wearlink.toast.ToastActivity
import info.bvlion.wearlink.ui.theme.tileColorScheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@SuppressLint("WearRecents")
class MainTileService : Material3TileService(
  allowDynamicTheme = false,
  defaultColorScheme = tileColorScheme,
) {
  private val dataStore by lazy { AppDataStore.getDataStore(this) }

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override suspend fun MaterialScope.tileResponse(
    requestParams: RequestBuilders.TileRequest
  ): TileBuilders.Tile {
    when (requestParams.currentState.lastClickableId) {
      AppConstants.SYNC_STORE_DATA -> {
        AppConstants.startMobileActivity(
          this@MainTileService,
          "wearlink://sync",
          {
            scope.launch {
              delay(500)
              WearMobileConnector(this@MainTileService)
                .sendMessageToMobile(
                  WearMobileConnector.MOBILE_REQUEST_SYNC_PATH,
                  successProcess = {
                    startActivity(
                      Intent(this@MainTileService, ToastActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        .putExtra(ToastActivity.EXTRA_TOAST_MESSAGE, getString(R.string.tiles_toast_synced))
                    )
                  }
                ) {
                  showSyncFailedToast()
                }
            }
          }
        ) {
          showSyncFailedToast()
        }
      }
    }

    val requests = dataStore.getSavedRequest.first()
      ?.takeIf { it.isNotEmpty() }
      ?.parseRequestParams()
      ?.filter { it.watchSync }
      ?: listOf()

    return TileBuilders.Tile.Builder()
      .setTileTimeline(
        TimelineBuilders.Timeline.fromLayoutElement(
          linkTileLayout(this@MainTileService, LinkTileState(requests))
        )
      )
      .build()
  }

  override fun onDestroy() {
    scope.cancel()
    super.onDestroy()
  }

  private fun showSyncFailedToast() =
    startActivity(
      Intent(this, ToastActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        .putExtra(ToastActivity.EXTRA_TOAST_MESSAGE, getString(R.string.tiles_toast_sync_failed))
    )

  companion object {
    fun tileUpdate(context: Context) {
      getUpdater(context).requestUpdate(MainTileService::class.java)
    }
  }
}
