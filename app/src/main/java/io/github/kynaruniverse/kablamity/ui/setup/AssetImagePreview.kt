package io.github.kynaruniverse.kablamity.ui.setup

import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.config.Session1Assets
import io.github.kynaruniverse.kablamity.config.Session1Layout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val IMAGE_LOG_TAG = "KablamityAssets"

private sealed interface ImageLoadState {
    data object Loading : ImageLoadState
    data class Ready(val bitmap: androidx.compose.ui.graphics.ImageBitmap) : ImageLoadState
    data object Failed : ImageLoadState
}

@Composable
internal fun AssetImagePreview(
    assetPath: String,
    descriptionRes: Int,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    val context = LocalContext.current.applicationContext
    val state = produceState<ImageLoadState>(
        initialValue = ImageLoadState.Loading,
        key1 = assetPath,
        key2 = context,
    ) {
        value = withContext(Dispatchers.IO) {
            try {
                val bitmap = context.assets.open(assetPath).use { stream ->
                    val options = BitmapFactory.Options().apply {
                        inSampleSize = Session1Assets.IMAGE_DECODE_SAMPLE_SIZE
                        inScaled = false
                    }
                    BitmapFactory.decodeStream(stream, null, options)
                        ?: error("Bitmap decoder returned no image for $assetPath")
                }
                ImageLoadState.Ready(bitmap.asImageBitmap())
            } catch (exception: Exception) {
                Log.w(IMAGE_LOG_TAG, "Could not decode bundled asset: $assetPath", exception)
                ImageLoadState.Failed
            }
        }
    }.value

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        when (val imageState = state) {
            ImageLoadState.Loading -> Text(stringResource(R.string.preview_loading))
            ImageLoadState.Failed -> Row(
                horizontalArrangement = Arrangement.spacedBy(Session1Layout.cardItemSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_warning),
                    contentDescription = stringResource(R.string.warning_icon_description),
                    tint = Color.Unspecified,
                    modifier = Modifier.size(Session1Layout.warningIconSize),
                )
                Text(stringResource(R.string.preview_load_failed))
            }
            is ImageLoadState.Ready -> Image(
                bitmap = imageState.bitmap,
                contentDescription = stringResource(descriptionRes),
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
