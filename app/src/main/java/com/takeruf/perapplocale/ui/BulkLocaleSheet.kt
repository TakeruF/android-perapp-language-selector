package com.takeruf.perapplocale.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.takeruf.perapplocale.R
import com.takeruf.perapplocale.data.LocaleCatalog
import com.takeruf.perapplocale.data.LocaleEntry
import com.takeruf.perapplocale.data.LocaleOption
import com.takeruf.perapplocale.data.SupportedLocales
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Locale picker used after selecting multiple apps. No app-specific support list is implied. */
@Composable
fun BulkLocaleSheet(
    appCount: Int,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onContinue: (LocaleOption) -> Unit,
) {
    var selectedTag by remember { mutableStateOf<String?>(null) }
    val search = remember { TextFieldState() }
    val query = search.text.toString()

    val context = LocalContext.current
    val catalog by produceState<List<LocaleEntry>?>(initialValue = null, key1 = context) {
        value = withContext(Dispatchers.Default) { LocaleCatalog.entries(context) }
    }
    val defaultLabel = stringResource(R.string.system_default)
    val rows = remember(catalog, query, defaultLabel) {
        catalog?.let {
            buildRows(it, query, "", SupportedLocales.NotDeclared, defaultLabel)
        }.orEmpty()
    }
    val listState = rememberLazyListState()
    LaunchedEffect(query) { listState.scrollToItem(0) }

    LocalePickerSheet(
        onDismiss = onDismiss,
        search = search,
        rows = rows,
        listState = listState,
        loading = catalog == null,
        selectedTag = selectedTag,
        onSelect = { selectedTag = it },
        header = {
            Text(
                stringResource(R.string.bulk_sheet_title, appCount),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(R.string.bulk_sheet_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        actions = {
            val selection = selectedTag?.let { tag ->
                catalog?.firstOrNull { it.tag == tag }?.toOption()
                    ?: LocaleOption(tag, LocaleOption.labelFor(tag))
            }
            Text(
                when {
                    selection == null -> stringResource(R.string.bulk_choose_language)
                    selection.isSystemDefault -> stringResource(R.string.selected_system_default)
                    else -> stringResource(
                        R.string.selected_language,
                        bidiWrap(selection.label),
                        bidiWrap(selection.tag),
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(8.dp))

            ActionButton(
                stringResource(R.string.continue_to_confirmation),
                onClick = { selection?.let(onContinue) },
                enabled = enabled && selection != null,
                modifier = Modifier.fillMaxWidth(),
            )

            if (!enabled) {
                Text(
                    stringResource(R.string.shizuku_not_ready),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
    )
}
