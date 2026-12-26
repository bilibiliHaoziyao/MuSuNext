package org.musu.next.ui.component.coui

import android.os.SystemClock
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import io.github.suqi8.coui.kmp.basic.TopAppBarSearchBar
import org.musu.next.R
import org.musu.next.ui.component.SearchStatus

/**
 * Guards against the focus bounce triggered by COUI InputField when collapsing:
 * InputField calls focusManager.clearFocus(), Android's View.clearFocus() runs rootViewRequestFocus(),
 * and focus lands back on the still-enabled BasicTextField, firing onExpandedChange(true).
 * A real user touch on the capsule always clears the guard immediately.
 */
private class SearchCollapseGuard {
    private var collapsedAtMs: Long = 0L
    private var touchedSinceCollapse: Boolean = true

    fun onUserTouch() {
        touchedSinceCollapse = true
    }

    fun onCollapse() {
        collapsedAtMs = SystemClock.uptimeMillis()
        touchedSinceCollapse = false
    }

    fun canExpand(): Boolean {
        if (touchedSinceCollapse) return true
        return SystemClock.uptimeMillis() - collapsedAtMs > FOCUS_BOUNCE_WINDOW_MS
    }

    private companion object {
        const val FOCUS_BOUNCE_WINDOW_MS = 600L
    }
}

/**
 * Official COUI top app bar search bar bound to [SearchStatus].
 * Back press and Cancel are handled by COUI SearchBar via onExpandedChange(false).
 */
@Composable
fun CouiTopSearchBar(
    searchStatus: SearchStatus,
    onSearchStatusChange: (SearchStatus) -> Unit,
) {
    val defaultHint = stringResource(R.string.search_hint)
    val guard = remember { SearchCollapseGuard() }
    Box(
        modifier = Modifier
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    guard.onUserTouch()
                }
            }
            .pointerInput(searchStatus.shouldExpand()) {
                if (!searchStatus.shouldExpand()) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        guard.onUserTouch()
                        val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                        if (up != null) {
                            guard.onUserTouch()
                            onSearchStatusChange(
                                searchStatus.copy(current = SearchStatus.Status.EXPANDED)
                            )
                        }
                    }
                }
            },
    ) {
        TopAppBarSearchBar(
            query = searchStatus.searchText,
            onQueryChange = { query ->
                onSearchStatusChange(searchStatus.copy(searchText = query))
            },
            expanded = searchStatus.shouldExpand(),
            onExpandedChange = { expanded ->
                if (expanded) {
                    if (guard.canExpand()) {
                        onSearchStatusChange(
                            searchStatus.copy(current = SearchStatus.Status.EXPANDED)
                        )
                    }
                } else {
                    guard.onCollapse()
                    onSearchStatusChange(
                        searchStatus.copy(searchText = "", current = SearchStatus.Status.COLLAPSED)
                    )
                }
            },
            cancelText = stringResource(android.R.string.cancel),
            label = searchStatus.label.ifBlank { defaultHint },
        )
    }
}
