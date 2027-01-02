package info.bvlion.wearlink.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight

@Composable
internal fun TransformingLazyColumnItemScope.ScreenHeader(
  text: String,
  transformationSpec: TransformationSpec,
) {
  ListHeader(
    modifier = Modifier
      .fillMaxWidth()
      .transformedHeight(this, transformationSpec)
      .minimumVerticalContentPadding(ListHeaderDefaults.minimumTopListContentPadding, 0.dp),
    transformation = SurfaceTransformation(transformationSpec),
  ) {
    Text(text)
  }
}

@Composable
internal fun ScreenDescription(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
  )
}
