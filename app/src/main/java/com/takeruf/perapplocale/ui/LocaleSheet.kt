package com.takeruf.perapplocale.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.takeruf.perapplocale.R
import com.takeruf.perapplocale.data.AppInfo
import com.takeruf.perapplocale.data.LocaleCatalog
import com.takeruf.perapplocale.data.LocaleEntry
import com.takeruf.perapplocale.data.LocaleGroup
import com.takeruf.perapplocale.data.LocaleOption
import com.takeruf.perapplocale.data.SupportedLocales
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Locale picker for a single app. "Apply" only writes the locale; "Apply & Restart" also stops
 * and relaunches the target, which is what most apps need before the change is visible.
 *
 * The list offers every locale the device knows, ordered by how likely it is to be wanted (see
 * [LocaleCatalog]), and searchable by endonym, English name or tag — 日本語, Japanese and ja-JP
 * all find the same row.
 */
@Composable
fun LocaleSheet(
    app: AppInfo,
    enabled: Boolean,
    busy: Boolean,
    loadSupportedLocales: suspend (String) -> SupportedLocales,
    onDismiss: () -> Unit,
    onApply: (LocaleOption, Boolean) -> Unit,
) {

    var selectedTag by remember(app.target) { mutableStateOf(app.localeTag) }
    val search = remember(app.target) { TextFieldState() }
    val query = search.text.toString()

    val supportedLocales by produceState<SupportedLocales>(
        initialValue = SupportedLocales.Loading,
        key1 = app.target,
    ) {
        value = loadSupportedLocales(app.packageName)
    }

    // ~800 locales with several display names each: too slow for the frame that opens the sheet.
    val context = LocalContext.current
    val catalog by produceState<List<LocaleEntry>?>(initialValue = null, key1 = context) {
        value = withContext(Dispatchers.Default) { LocaleCatalog.entries(context) }
    }

    val defaultLabel = stringResource(R.string.system_default)
    val rows = remember(catalog, query, app.localeTag, supportedLocales, defaultLabel) {
        catalog?.let { buildRows(it, query, app.localeTag, supportedLocales, defaultLabel) }.orEmpty()
    }

    val listState = rememberLazyListState()
    // Editing the query rebuilds the list under the old scroll offset, which would otherwise
    // leave the user staring at the middle of the results.
    LaunchedEffect(query) { listState.scrollToItem(0) }
    LaunchedEffect(catalog, supportedLocales) {
        if (catalog == null || selectedTag.isEmpty()) return@LaunchedEffect
        val index = rows.indexOfFirst { it is SheetRow.Item && it.entry.tag == selectedTag }
        if (index > 0) listState.scrollToItem(index)
    }

    LocalePickerSheet(
        onDismiss = onDismiss,
        search = search,
        rows = rows,
        listState = listState,
        loading = catalog == null,
        selectedTag = selectedTag,
        onSelect = { selectedTag = it },
        header = {
            Text(app.label, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                app.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SupportedLocalesSummary(supportedLocales)
        },
        actions = {
            val selection = remember(catalog, selectedTag) {
                catalog?.firstOrNull { it.tag == selectedTag }?.toOption()
                    ?: LocaleOption(selectedTag, LocaleOption.labelFor(selectedTag))
            }
            Text(
                if (selection.isSystemDefault) {
                    stringResource(R.string.selected_system_default)
                } else {
                    stringResource(R.string.selected_language, bidiWrap(selection.label), bidiWrap(selection.tag))
                },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            val unsupportedSelection = selection
                .takeUnless { it.isSystemDefault }
                ?.let { selected ->
                    (supportedLocales as? SupportedLocales.Declared)
                        ?.takeUnless { it.supports(selected.tag) }
                } != null
            if (unsupportedSelection) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                ) {
                    Text(
                        stringResource(R.string.unsupported_language_warning, bidiWrap(selection.label)),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            val canApply = enabled && !busy
            ApplyButtons {
                ActionButton(
                    stringResource(R.string.apply), { onApply(selection, false) },
                    enabled = canApply, outlined = true,
                )
                ActionButton(
                    stringResource(R.string.apply_and_restart), { onApply(selection, true) },
                    enabled = canApply,
                )
            }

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

@Composable
private fun ApplyButtons(content: @Composable () -> Unit) {
    // Keep equal widths, stacking only if a translated label would wrap in half the row.
    Layout(content = content, modifier = Modifier.fillMaxWidth()) { buttons, constraints ->
        val width = constraints.maxWidth
        val half = (width - 12.dp.roundToPx()) / 2
        val stack = buttons.any { it.maxIntrinsicWidth(Int.MAX_VALUE) > half }
        val buttonWidth = if (stack) width else half
        val bounds = constraints.copy(minWidth = buttonWidth, maxWidth = buttonWidth)
        val (apply, restart) = buttons.map { it.measure(bounds) }
        val height = if (stack) apply.height + restart.height else maxOf(apply.height, restart.height)
        layout(width, height) {
            apply.placeRelative(0, 0)
            restart.placeRelative(width - buttonWidth, if (stack) apply.height else 0)
        }
    }
}

@Composable
private fun SupportedLocalesSummary(supportedLocales: SupportedLocales) {
    Column(Modifier.padding(top = 10.dp)) {
        when (supportedLocales) {
            SupportedLocales.Loading -> Text(
                stringResource(R.string.supported_languages_loading),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            is SupportedLocales.Declared -> {
                var showAll by remember(supportedLocales) { mutableStateOf(false) }
                val names = remember(supportedLocales.tags) {
                    supportedLocales.tags.map { tag ->
                        val entry = LocaleCatalog.entryFor(tag, LocaleGroup.SUPPORTED)
                        entry.displayName.ifBlank { entry.label }
                    }
                }
                val preview = names.take(SUPPORTED_LOCALE_PREVIEW_SIZE).joinToString(", ")
                val more = names.size > SUPPORTED_LOCALE_PREVIEW_SIZE
                Column(
                    Modifier.fillMaxWidth().then(
                        if (more) Modifier.clickable(
                            onClickLabel = stringResource(R.string.show_all_supported_languages),
                        ) { showAll = true } else Modifier,
                    ),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.supported_languages_count, names.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (more) Icon(Icons.Filled.KeyboardArrowDown, null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        if (more) stringResource(R.string.supported_languages_preview_more, preview, names.size - SUPPORTED_LOCALE_PREVIEW_SIZE)
                        else preview,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (showAll) {
                    AlertDialog(
                        onDismissRequest = { showAll = false },
                        title = { Text(stringResource(R.string.supported_languages_dialog_title)) },
                        text = {
                            LazyColumn(Modifier.heightIn(max = 360.dp)) {
                                items(names.size) { index ->
                                    Text(
                                        "${bidiWrap(names[index])} · ${bidiWrap(supportedLocales.tags[index])}",
                                        modifier = Modifier.padding(vertical = 6.dp),
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showAll = false }) { Text(stringResource(R.string.close)) }
                        },
                    )
                }
            }
            SupportedLocales.NotDeclared -> Text(
                stringResource(R.string.supported_languages_not_declared),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SupportedLocales.Invalid -> Text(
                stringResource(R.string.supported_languages_invalid),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
            SupportedLocales.Unavailable -> Text(
                stringResource(R.string.supported_languages_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

private const val SUPPORTED_LOCALE_PREVIEW_SIZE = 4

internal sealed interface SheetRow {
    val key: String

    data class Header(val group: LocaleGroup) : SheetRow {
        override val key: String get() = "header:$group"
    }

    data class Item(val entry: LocaleEntry, val index: Int, val count: Int) : SheetRow {
        override val key: String get() = "tag:${entry.group}:${entry.tag}"
    }
}

/**
 * Flattens the catalog into list rows.
 *
 * With no query the groups are kept and labelled, which is what carries the intended order
 * (device language → the user's other languages → this app's declared languages → other
 * languages). Search keeps those labels so official matches remain distinguishable.
 */
internal fun buildRows(
    catalog: List<LocaleEntry>,
    rawQuery: String,
    currentTag: String,
    supportedLocales: SupportedLocales,
    systemDefaultLabel: String,
): List<SheetRow> {
    // A locale already applied to this app that the catalog does not list — set by another tool,
    // or shipped by a system image this one does not know. It has to stay reachable.
    val extras = currentTag
        .takeIf { tag -> tag.isNotEmpty() && catalog.none { it.tag == tag } }
        ?.let { listOf(LocaleCatalog.entryFor(it, LocaleGroup.CURRENT)) }
        .orEmpty()

    val deviceTags = catalog
        .filter { it.group == LocaleGroup.SYSTEM || it.group == LocaleGroup.ADDED }
        .mapTo(mutableSetOf()) { it.tag }
    val currentTags = extras.mapTo(mutableSetOf()) { it.tag }
    val declared = supportedLocales as? SupportedLocales.Declared
    val supported = declared?.tags
        ?.distinct()
        ?.filter { it.isNotEmpty() }
        ?.map { LocaleCatalog.entryFor(it, LocaleGroup.SUPPORTED) }
        ?.filter { it.tag !in deviceTags && it.tag !in currentTags }
        .orEmpty()
    val supportedTags = supported.mapTo(mutableSetOf()) { it.tag }
    val other = catalog.filter { it.group == LocaleGroup.OTHER && it.tag !in supportedTags }
    val sections = buildList {
        if (extras.isNotEmpty()) add(LocaleGroup.CURRENT to extras)
        add(LocaleGroup.SYSTEM to catalog.filter { it.group == LocaleGroup.SYSTEM })
        add(LocaleGroup.ADDED to catalog.filter { it.group == LocaleGroup.ADDED })
        if (supported.isNotEmpty()) add(LocaleGroup.SUPPORTED to supported)
        add(LocaleGroup.OTHER to other)
    }.filter { it.second.isNotEmpty() }

    val needle = LocaleCatalog.normalizeQuery(rawQuery)

    if (needle.isEmpty()) {
        return sections.flatMapTo(ArrayList()) { (group, entries) ->
            buildList<SheetRow> {
                add(SheetRow.Header(group))
                entries.forEachIndexed { index, entry -> add(SheetRow.Item(entry, index, entries.size)) }
            }
        }
    }

    // Keep section labels while searching so an official match cannot look like an arbitrary
    // locale from the broad fallback list.
    return sections.flatMapTo(ArrayList()) { (group, entries) ->
        val matches = entries
            .mapNotNull { entry ->
                val rank = if (entry.isSystemDefault && needle in LocaleCatalog.normalizeQuery(systemDefaultLabel)) {
                    0
                } else entry.score(needle)
                if (rank >= 0) rank to entry else null
            }
            .sortedBy { it.first } // stable: ties keep each section's own ordering
        if (matches.isEmpty()) {
            emptyList()
        } else {
            buildList<SheetRow> {
                add(SheetRow.Header(group))
                matches.forEachIndexed { index, (_, entry) -> add(SheetRow.Item(entry, index, matches.size)) }
            }
        }
    }
}

@Composable
internal fun GroupHeader(group: LocaleGroup) {
    Text(
        stringResource(
            when (group) {
                LocaleGroup.CURRENT -> R.string.locale_group_current
                LocaleGroup.SYSTEM -> R.string.locale_group_system
                LocaleGroup.ADDED -> R.string.locale_group_added
                LocaleGroup.SUPPORTED -> R.string.locale_group_supported
                LocaleGroup.OTHER -> R.string.locale_group_other
            },
        ),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
    )
}

/** The two pickers share keyboard behavior, group boundaries and accessibility semantics. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LocalePickerSheet(
    onDismiss: () -> Unit,
    search: TextFieldState,
    rows: List<SheetRow>,
    listState: LazyListState,
    loading: Boolean,
    selectedTag: String?,
    onSelect: (String) -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    actions: @Composable ColumnScope.() -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        val focus = LocalFocusManager.current
        val keyboard = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        BoxWithConstraints(Modifier.fillMaxWidth().fillMaxHeight(0.94f).padding(horizontal = 16.dp)) {
            val available = maxHeight
            Column {
                // Keep results reachable in landscape, with a large font or with the IME open.
                if (!keyboard) {
                    Column(
                        Modifier.heightIn(max = available * 0.25f).verticalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        content = header,
                    )
                }
                InlineSearchBar(search, stringResource(R.string.language_search_hint))
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    when {
                        loading -> LoadingMark()
                        rows.isEmpty() -> Text(
                            stringResource(R.string.no_language_matches, search.text.toString().trim()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        else -> LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                            contentPadding = PaddingValues(bottom = 8.dp),
                        ) {
                            items(rows, key = { it.key }) { row ->
                                when (row) {
                                    is SheetRow.Header -> GroupHeader(row.group)
                                    is SheetRow.Item -> LocaleRow(row, selectedTag == row.entry.tag) {
                                        onSelect(row.entry.tag)
                                        focus.clearFocus()
                                    }
                                }
                            }
                        }
                    }
                }
                if (!keyboard) {
                    Column(
                        Modifier.fillMaxWidth().heightIn(max = available * 0.42f)
                            .verticalScroll(rememberScrollState()).padding(bottom = 12.dp),
                    ) {
                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        actions()
                    }
                }
            }
        }
    }
}

@Composable
private fun LocaleRow(row: SheetRow.Item, selected: Boolean, onClick: () -> Unit) {
    val entry = row.entry
    SegmentedListItem(
        selected = selected,
        onClick = onClick,
        shapes = segmentShapes(row.index, row.count),
        colors = segmentColors(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        trailingContent = if (selected) {
            { Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.onSecondaryContainer) }
        } else null,
        supportingContent = {
            Text(
                if (entry.isSystemDefault) stringResource(R.string.follows_device_language) else entry.subtitle,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
    ) {
        Text(
            if (entry.isSystemDefault) stringResource(R.string.system_default) else entry.label,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
