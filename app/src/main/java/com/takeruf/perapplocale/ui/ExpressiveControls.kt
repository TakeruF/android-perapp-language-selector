package com.takeruf.perapplocale.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.takeruf.perapplocale.R

// Keep the scroll viewport behind the navigation bar. The scrollable content applies
// the bottom inset at its end, including any floating toolbar measured by Scaffold.
internal fun Modifier.scrollViewport(insets: PaddingValues): Modifier =
    padding(object : PaddingValues by insets {
        override fun calculateBottomPadding() = 0.dp
    }).consumeWindowInsets(insets)

/** Inline results stay in the existing list, so the input must own the keyboard even when
 * there is no expanded SearchBar popup. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InlineSearchBar(state: TextFieldState, hint: String, modifier: Modifier = Modifier) {
    val focus = LocalFocusManager.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = SearchBarDefaults.inputFieldShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        SearchBarDefaults.InputField(
            textFieldState = state,
            searchBarState = rememberSearchBarState(),
            onSearch = { focus.clearFocus() },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(hint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = if (state.text.isEmpty()) null else {
                {
                    IconButton(onClick = { state.clearText() }) {
                        Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.clear_search))
                    }
                }
            },
        )
    }
}

@Composable
internal fun segmentShapes(index: Int, count: Int) = ListItemDefaults.segmentedShapes(
    index, count,
    defaultShapes = ListItemDefaults.shapes(
        shape = RoundedCornerShape(5.dp),
        selectedShape = RoundedCornerShape(24.dp),
        pressedShape = RoundedCornerShape(16.dp),
    ),
)

@Composable
internal fun segmentColors() = ListItemDefaults.segmentedColors(
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
    selectedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun LoadingMark(modifier: Modifier = Modifier) {
    LoadingIndicator(modifier = modifier)
}

@Composable
internal fun ActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false,
) {
    // Let Material keep its 40 dp visual height and 48 dp touch target, and grow for large text.
    val shapes = ButtonDefaults.shapes()
    val padding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    val content = @Composable {
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
    if (outlined) {
        OutlinedButton(onClick, shapes, modifier, enabled, contentPadding = padding) { content() }
    } else {
        Button(onClick, shapes, modifier, enabled, contentPadding = padding) { content() }
    }
}
