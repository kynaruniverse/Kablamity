package io.github.kynaruniverse.kablamity.ui.setup

import android.content.res.AssetManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.config.Session1Layout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal data class AssetLicenseEntry(
    val kind: String,
    val family: String,
    val path: String,
    val author: String,
    val license: String,
    val sourceUrl: String,
    val fullText: String?,
)

private sealed interface LicenseLoadState {
    data object Loading : LicenseLoadState
    data class Ready(val entries: List<AssetLicenseEntry>) : LicenseLoadState
    data object Failed : LicenseLoadState
}

internal object AssetLicenseRepository {
    fun load(assetManager: AssetManager): List<AssetLicenseEntry> {
        val manifestText = assetManager.open("manifest.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val manifest = JSONObject(manifestText)
        val records = manifest.getJSONArray("assets")
        val entries = buildList {
            for (index in 0 until records.length()) {
                val record = records.getJSONObject(index)
                val licensePath = record.optString("license_text_path").takeIf { it.isNotBlank() }
                val licenseText = licensePath?.let { path ->
                    assetManager.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
                }
                add(
                    AssetLicenseEntry(
                        kind = record.getString("kind"),
                        family = record.optString("family"),
                        path = record.getString("path"),
                        author = record.getString("author"),
                        license = record.getString("license"),
                        sourceUrl = record.getString("source_url"),
                        fullText = licenseText,
                    ),
                )
            }
        }
        check(entries.isNotEmpty()) { "The asset manifest contains no records." }
        return entries
    }
}

@Composable
internal fun AssetLicensesDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val loadState = produceState<LicenseLoadState>(
        initialValue = LicenseLoadState.Loading,
        key1 = context,
    ) {
        value = withContext(Dispatchers.IO) {
            try {
                LicenseLoadState.Ready(AssetLicenseRepository.load(context.assets))
            } catch (_: Exception) {
                LicenseLoadState.Failed
            }
        }
    }.value

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.font_licenses_title)) },
        text = {
            when (val state = loadState) {
                LicenseLoadState.Loading -> Text(stringResource(R.string.licenses_loading))
                LicenseLoadState.Failed -> Row(
                    horizontalArrangement = Arrangement.spacedBy(Session1Layout.cardItemSpacing),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_warning),
                        contentDescription = stringResource(R.string.warning_icon_description),
                        tint = Color.Unspecified,
                    )
                    Text(stringResource(R.string.licenses_load_failed))
                }
                is LicenseLoadState.Ready -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = Session1Layout.licenseDialogMaxHeight)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Session1Layout.sectionSpacing),
                ) {
                    state.entries.forEach { entry ->
                        val title = if (entry.kind == "font_license_text") {
                            stringResource(R.string.license_text_asset_title, entry.family)
                        } else {
                            entry.family.ifBlank { entry.path.substringAfterLast('/') }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(Session1Layout.cardItemSpacing)) {
                            Text(title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(R.string.asset_author_format, entry.author),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = stringResource(R.string.asset_license_format, entry.license),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = stringResource(R.string.asset_source_format, entry.sourceUrl),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            entry.fullText?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        }
                        Spacer(Modifier.height(Session1Layout.cardItemSpacing))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
    )
}
