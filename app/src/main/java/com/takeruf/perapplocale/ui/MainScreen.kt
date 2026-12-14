package com.takeruf.perapplocale.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.takeruf.perapplocale.R
import com.takeruf.perapplocale.data.AppFilter
import com.takeruf.perapplocale.data.AppInfo
import com.takeruf.perapplocale.data.AppTarget
import com.takeruf.perapplocale.data.LocaleOption
import com.takeruf.perapplocale.shizuku.ShizukuState
import com.takeruf.perapplocale.util.rememberAppIcon

@Composable
fun MainScreen(
    state: MainUiState,
    snackbarHostState: SnackbarHostState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (AppFilter) -> Unit,
    onShowSystemAppsChange: (Boolean) -> Unit,
    onConfiguredFirstChange: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenHelp: () -> Unit,
    onRecheckShizuku: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    selectedTargets: Set<AppTarget>,
    canChangeSelection: Boolean,
    onSelectionToggle: (AppInfo) -> Unit,
    onClearSelection: () -> Unit,
    onChangeSelectedLanguage: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val selectionMode = selectedTargets.isNotEmpty()

    val search = remember { TextFieldState(state.query) }
    LaunchedEffect(search) {
        snapshotFlow { search.text.toString() }.collect { onQueryChange(it) }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AnimatedVisibility(visible = selectionMode) {
                Box(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    HorizontalFloatingToolbar(expanded = true, contentPadding = PaddingValues(6.dp)) {
                        IconButton(onClick = onClearSelection) {
                            Icon(Icons.Filled.Clear, stringResource(R.string.cancel_selection))
                        }
                        Button(
                            onClick = onChangeSelectedLanguage,
                            enabled = canChangeSelection,
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Text(stringResource(R.string.change_language), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                title = {
                    Text(
                        if (selectionMode) stringResource(R.string.selected_apps_count, selectedTargets.size)
                        else stringResource(R.string.app_name),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                subtitle = {
                    if (!selectionMode) {
                        Text(
                            stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    if (!selectionMode) {
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.refresh))
                        }
                        Box {
                            IconButton(onClick = { menuOpen = true }) {
                                Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more_options))
                            }
                            DropdownMenu(
                                expanded = menuOpen,
                                onDismissRequest = { menuOpen = false },
                                shape = MaterialTheme.shapes.large,
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.show_system_apps)) },
                                    trailingIcon = {
                                        Switch(
                                            checked = state.showSystemApps,
                                            onCheckedChange = onShowSystemAppsChange,
                                        )
                                    },
                                    onClick = { onShowSystemAppsChange(!state.showSystemApps) },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.configured_apps_first)) },
                                    trailingIcon = {
                                        Switch(
                                            checked = state.configuredFirst,
                                            onCheckedChange = onConfiguredFirstChange,
                                        )
                                    },
                                    onClick = { onConfiguredFirstChange(!state.configuredFirst) },
                                )
                                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.backup_title)) },
                                    leadingIcon = { Icon(painterResource(R.drawable.ic_backup_import), null) },
                                    enabled = state.packageVisibilityDisclosureAcknowledged &&
                                        !state.resettingAll && state.busyTargets.isEmpty(),
                                    onClick = {
                                        menuOpen = false
                                        onOpenBackup()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.shizuku_setup_guide)) },
                                    leadingIcon = { Icon(Icons.Filled.Settings, null) },
                                    onClick = {
                                        menuOpen = false
                                        onOpenSetup()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.help)) },
                                    leadingIcon = { Icon(Icons.Filled.Info, null) },
                                    onClick = {
                                        menuOpen = false
                                        onOpenHelp()
                                    },
                                )
                            }
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.scrollViewport(padding).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            InlineSearchBar(
                search, stringResource(R.string.search_apps),
                Modifier.widthIn(max = 760.dp).padding(horizontal = 16.dp, vertical = 4.dp),
            )
            LazyRow(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item {
                    LanguageChip(
                        selected = state.filter == AppFilter.ALL,
                        onClick = { onFilterChange(AppFilter.ALL) },
                        label = { Text(stringResource(R.string.all_apps)) },
                    )
                }
                item {
                    LanguageChip(
                        selected = state.filter == AppFilter.CONFIGURED,
                        onClick = { onFilterChange(AppFilter.CONFIGURED) },
                        label = { Text(stringResource(R.string.configured_apps_count, state.configuredCount)) },
                    )
                }
                item {
                    LanguageChip(
                        selected = state.filter == AppFilter.UNCONFIGURED,
                        onClick = { onFilterChange(AppFilter.UNCONFIGURED) },
                        label = { Text(stringResource(R.string.unconfigured_apps_count, state.unconfiguredCount)) },
                    )
                }
                items(state.languageCounts.keys.toList(), key = { it }) { tag ->
                    val languageFilter = AppFilter.Language(tag)
                    LanguageChip(
                        selected = state.filter == languageFilter,
                        onClick = { onFilterChange(languageFilter) },
                        label = {
                            Text(
                                stringResource(
                                    R.string.language_apps_count,
                                    bidiWrap(LocaleOption.labelFor(tag)),
                                    state.languageCounts.getValue(tag),
                                ),
                            )
                        },
                    )
                }
            }

            if (state.readingLocales) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }

            LazyColumn(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    top = 4.dp,
                    end = 12.dp,
                    bottom = padding.calculateBottomPadding() + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                if (state.shizuku != ShizukuState.READY && state.query.isBlank()) {
                    item(key = "connection") {
                        ShizukuStatusCard(
                            state = state.shizuku,
                            onRequestPermission = onRequestPermission,
                            onOpenSetup = onOpenSetup,
                            onRecheck = onRecheckShizuku,
                            modifier = Modifier.padding(bottom = 10.dp),
                        )
                    }
                }
                when {
                    state.loadingApps -> item { CenteredBox { LoadingMark() } }
                    state.apps.isEmpty() -> item {
                        CenteredBox {
                            Text(
                                emptyMessage(state),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    else -> itemsIndexed(state.apps, key = { _, app -> app.target.runtimeKey }) { index, app ->
                        AppRow(
                            app = app,
                            index = index,
                            count = state.apps.size,
                            busy = app.target in state.busyTargets,
                            selected = app.target in selectedTargets,
                            selectionMode = selectionMode,
                            onClick = {
                                if (selectionMode) onSelectionToggle(app) else onAppClick(app)
                            },
                            onLongClick = { onSelectionToggle(app) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageChip(selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        border = null,
        shapes = FilterChipDefaults.shapes(
            shape = RoundedCornerShape(50),
            selectedShape = RoundedCornerShape(12.dp),
            pressedShape = RoundedCornerShape(8.dp),
        ),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
        ),
        leadingIcon = if (selected) {
            { Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) }
        } else null,
    )
}

@Composable
private fun emptyMessage(state: MainUiState): String = when {
    !state.packageVisibilityDisclosureAcknowledged ->
        stringResource(R.string.package_visibility_disclosure_not_acknowledged)
    state.query.isNotBlank() -> stringResource(R.string.no_app_matches, state.query)
    state.filter == AppFilter.CONFIGURED && state.shizuku != ShizukuState.READY ->
        stringResource(R.string.nothing_recorded)
    state.filter == AppFilter.CONFIGURED -> stringResource(R.string.no_configured_apps)
    state.filter == AppFilter.UNCONFIGURED && state.shizuku != ShizukuState.READY ->
        stringResource(R.string.unconfigured_requires_shizuku)
    state.filter == AppFilter.UNCONFIGURED -> stringResource(R.string.no_unconfigured_apps)
    else -> stringResource(R.string.no_apps_to_show)
}

@Composable
private fun CenteredBox(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun AppRow(
    app: AppInfo,
    index: Int,
    count: Int,
    busy: Boolean,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val icon: ImageBitmap? by rememberAppIcon(app.packageName)

    SegmentedListItem(
        selected = selected,
        onClick = onClick,
        onLongClick = onLongClick,
        shapes = segmentShapes(index, count),
        colors = segmentColors(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        leadingContent = {
            val bitmap = icon
            if (bitmap != null) {
                Image(bitmap = bitmap, contentDescription = null, modifier = Modifier.size(40.dp))
            } else {
                Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)))
            }
        },
        trailingContent = when {
            busy -> { { LoadingMark(Modifier.size(24.dp)) } }
            selectionMode -> { { Checkbox(checked = selected, onCheckedChange = null) } }
            app.isConfigured -> {
                { Box(Modifier.size(9.dp).background(MaterialTheme.colorScheme.primary, CircleShape)) }
            }
            else -> null
        },
        supportingContent = {
            Column {
                Text(
                    if (app.isConfigured) "${bidiWrap(LocaleOption.labelFor(app.localeTag))} · ${bidiWrap(app.localeTag)}"
                    else stringResource(R.string.system_default),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (app.isConfigured) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (app.isClone) {
                    Text(
                        stringResource(R.string.cloned_app),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                Text(
                    app.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
    ) {
        Text(app.label, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
