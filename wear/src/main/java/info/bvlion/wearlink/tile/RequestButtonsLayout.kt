package info.bvlion.wearlink.tile

import android.content.Context
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.material3.ButtonDefaults.filledTonalButtonColors
import androidx.wear.protolayout.material3.ButtonGroupDefaults
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.Typography
import androidx.wear.protolayout.material3.buttonGroup
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textButton
import androidx.wear.protolayout.modifiers.padding
import androidx.wear.protolayout.types.layoutString
import info.bvlion.wearlink.data.RequestParams
import info.bvlion.wearlink.wear.R

internal fun MaterialScope.requestButtonsLayout(
  context: Context,
  requests: List<RequestParams>,
  requestClickable: (RequestParams) -> ModifiersBuilders.Clickable,
): LayoutElementBuilders.LayoutElement {
  // 3・4件はボタンの幅が半分になり、縦に2つ並ぶボタンは高さも半分になる（3件の右側は高さが全体のまま）。
  // 幅も高さも半分のボタンに2行入るように、3件以上は文字を一段小さくする
  val labelTypography =
    if (requests.size > 2) Typography.LABEL_SMALL else Typography.LABEL_MEDIUM

  fun requestButton(request: RequestParams) = textButton(
    onClick = requestClickable(request),
    labelContent = {
      text(
        request.title.layoutString,
        typography = labelTypography,
        maxLines = 2,
        // 大きい文字設定の小さい画面では入りきらないため、その場合に縮められる候補を渡す
        incrementsForTypographySize = listOf(-1f, -2f, -3f),
      )
    },
    width = expand(),
    height = expand(),
    shape = shapes.large,
    colors = filledTonalButtonColors(),
    // 既定の余白では、3・4件のときに2行分の高さが残らない
    contentPadding = padding(horizontal = 6f, vertical = 0f),
  )

  fun requestColumn(top: RequestParams, bottom: RequestParams) =
    LayoutElementBuilders.Column.Builder()
      .setWidth(expand())
      .setHeight(expand())
      .addContent(requestButton(top))
      .addContent(ButtonGroupDefaults.DEFAULT_SPACER_BETWEEN_BUTTON_GROUPS)
      .addContent(requestButton(bottom))
      .build()

  return when (requests.size) {
    0 -> text(
      context.getString(R.string.tile_empty_message).layoutString,
      typography = Typography.BODY_MEDIUM,
      color = colorScheme.onSurface,
      maxLines = 3,
    )
    1 -> requestButton(requests[0])
    2 -> requestColumn(requests[0], requests[1])
    3 -> buttonGroup {
      buttonGroupItem { requestColumn(requests[0], requests[1]) }
      buttonGroupItem { requestButton(requests[2]) }
    }
    else -> buttonGroup {
      buttonGroupItem { requestColumn(requests[0], requests[1]) }
      buttonGroupItem { requestColumn(requests[2], requests[3]) }
    }
  }
}
