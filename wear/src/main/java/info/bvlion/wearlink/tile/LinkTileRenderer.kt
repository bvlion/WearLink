package info.bvlion.wearlink.tile

import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.materialScope
import androidx.wear.protolayout.material3.primaryLayout
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textEdgeButton
import androidx.wear.protolayout.modifiers.LayoutModifier
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.protolayout.types.layoutString
import androidx.wear.tiles.tooling.preview.Preview
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tiles.tooling.preview.TilePreviewHelper
import androidx.wear.tooling.preview.devices.WearDevices
import info.bvlion.wearlink.data.AppConstants
import info.bvlion.wearlink.data.Constant
import info.bvlion.wearlink.data.RequestParams
import info.bvlion.wearlink.ui.theme.tileColorScheme
import info.bvlion.wearlink.wear.R

private const val OPEN_MAIN_ACTIVITY_CLICKABLE_ID = "openMainActivity"

internal fun MaterialScope.linkTileLayout(
  context: Context,
  state: LinkTileState,
): LayoutElementBuilders.LayoutElement =
  primaryLayout(
    titleSlot = {
      text(
        context.getString(info.bvlion.wearlink.shared.R.string.app_name).layoutString,
        color = colorScheme.primary,
        modifier = LayoutModifier.clickable(
          launchClickable(OPEN_MAIN_ACTIVITY_CLICKABLE_ID, ClickAction.openMainActivity(context))
        ),
      )
    },
    mainSlot = {
      linkContentLayout(context, state.requests) { requestParams ->
        launchClickable(requestParams.title, ClickAction.requestExecute(context, requestParams))
      }
    },
    bottomSlot = {
      textEdgeButton(
        onClick = ModifiersBuilders.Clickable.Builder()
          .setId(AppConstants.SYNC_STORE_DATA)
          .setOnClick(ActionBuilders.LoadAction.Builder().build())
          .build()
      ) {
        text(context.getString(R.string.tile_sync_button).layoutString)
      }
    },
  )

private fun launchClickable(id: String, activity: ActionBuilders.AndroidActivity) =
  ModifiersBuilders.Clickable.Builder()
    .setId(id)
    .setOnClick(
      ActionBuilders.LaunchAction.Builder()
        .setAndroidActivity(activity)
        .build()
    )
    .build()

private fun linkTilePreviewData(context: Context, titles: List<String>) =
  TilePreviewData(
    onTileRequest = { request ->
      val requests = titles.map {
        RequestParams(
          url = "https://www.google.com/",
          title = it,
          method = Constant.HttpMethod.GET,
          bodyType = Constant.BodyType.QUERY,
          headers = "",
          parameters = ""
        )
      }
      TilePreviewHelper.singleTimelineEntryTileBuilder(
        materialScope(
          context = context,
          deviceConfiguration = request.deviceConfiguration,
          allowDynamicTheme = false,
          defaultColorScheme = tileColorScheme,
        ) {
          linkTileLayout(context, LinkTileState(requests))
        }
      ).build()
    }
  )

@Preview(device = WearDevices.SMALL_ROUND, name = "0件")
fun linkTileEmptyPreview(context: Context) =
  linkTilePreviewData(context, emptyList())

@Preview(device = WearDevices.SMALL_ROUND, name = "1件")
fun linkTileOneRequestPreview(context: Context) =
  linkTilePreviewData(context, listOf("玄関の鍵"))

@Preview(device = WearDevices.SMALL_ROUND, name = "2件")
fun linkTileTwoRequestsPreview(context: Context) =
  linkTilePreviewData(context, listOf("玄関の鍵", "居間ｴｱｺﾝ"))

@Preview(device = WearDevices.SMALL_ROUND, name = "3件")
fun linkTileThreeRequestsPreview(context: Context) =
  linkTilePreviewData(context, listOf("玄関の鍵", "居間ｴｱｺﾝ", "寝る準備"))

@Preview(device = WearDevices.SMALL_ROUND, name = "4件")
fun linkTileFourRequestsPreview(context: Context) =
  linkTilePreviewData(context, listOf("玄関の鍵", "居間ｴｱｺﾝ", "寝る準備", "外出"))

@Preview(device = WearDevices.SMALL_ROUND, fontScale = 1.24f, name = "4件・長い名前・大きい文字")
fun linkTileLongTitlesLargeFontPreview(context: Context) =
  linkTilePreviewData(context, listOf("リビングのエアコン", "玄関の鍵を開ける", "寝室の照明を消す", "Bathroom heater"))
