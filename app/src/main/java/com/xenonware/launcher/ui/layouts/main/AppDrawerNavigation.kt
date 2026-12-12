package com.xenonware.launcher.ui.layouts.main

import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import android.view.KeyEvent as NativeKeyEvent

enum class DrawerNavAction {
    Up,
    Down,
    Left,
    Right,

    /** Launch the focused app (Enter / Center / gamepad A). */
    Select,

    /** Open the focused app's context menu (Shift+Enter / gamepad Y / Menu). */
    ContextMenu,

    /** Move focus up by roughly one viewport (gamepad left bumper). */
    PageUp,

    /** Move focus down by roughly one viewport (gamepad right bumper). */
    PageDown,

    /** Leave the current context: exit search first, then close the drawer. */
    Back,

    /** A printable character was typed; used for type-to-search. */
    TypeChar,
}

fun keyEventToNavAction(event: KeyEvent): DrawerNavAction? {
    if (event.type != KeyEventType.KeyDown) return null

    if (event.nativeKeyEvent.keyCode == NativeKeyEvent.KEYCODE_UNKNOWN) {
        return scanCodeToNavAction(event.nativeKeyEvent.scanCode)
    }

    val code = event.nativeKeyEvent.keyCode
    return when (code) {
        NativeKeyEvent.KEYCODE_DPAD_UP,
        NativeKeyEvent.KEYCODE_SYSTEM_NAVIGATION_UP,
        NativeKeyEvent.KEYCODE_PAGE_UP,
        NativeKeyEvent.KEYCODE_MOVE_HOME,
        -> DrawerNavAction.Up

        NativeKeyEvent.KEYCODE_DPAD_DOWN,
        NativeKeyEvent.KEYCODE_SYSTEM_NAVIGATION_DOWN,
        NativeKeyEvent.KEYCODE_PAGE_DOWN,
        NativeKeyEvent.KEYCODE_MOVE_END,
        -> DrawerNavAction.Down

        NativeKeyEvent.KEYCODE_DPAD_LEFT,
        NativeKeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT,
        -> DrawerNavAction.Left

        NativeKeyEvent.KEYCODE_DPAD_RIGHT,
        NativeKeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT,
        -> DrawerNavAction.Right

        NativeKeyEvent.KEYCODE_ENTER,
        NativeKeyEvent.KEYCODE_NUMPAD_ENTER,
        NativeKeyEvent.KEYCODE_DPAD_CENTER,
        NativeKeyEvent.KEYCODE_SPACE,
        NativeKeyEvent.KEYCODE_BUTTON_A,
        -> if (event.isShiftPressed) DrawerNavAction.ContextMenu else DrawerNavAction.Select

        NativeKeyEvent.KEYCODE_BUTTON_Y,
        NativeKeyEvent.KEYCODE_MENU,
        NativeKeyEvent.KEYCODE_BUTTON_MODE,
        -> DrawerNavAction.ContextMenu

        NativeKeyEvent.KEYCODE_BUTTON_B,
        NativeKeyEvent.KEYCODE_ESCAPE,
        NativeKeyEvent.KEYCODE_BACK,
        -> DrawerNavAction.Back

        NativeKeyEvent.KEYCODE_BUTTON_L1 -> DrawerNavAction.PageUp
        NativeKeyEvent.KEYCODE_BUTTON_R1 -> DrawerNavAction.PageDown

        // Type-to-search: any genuinely printable character that carries no Ctrl/Alt/Meta modifier.
        // Shift is fine (it types uppercase/symbols). We require a non-blank code point so keys like
        // the plain Shift or F-keys, which have a zero code point, are ignored.
        else -> {
            if (!event.isCtrlPressed && !event.isAltPressed && !event.isMetaPressed) {
                val char = event.utf16CodePoint.toChar()
                if (char.isLetterOrDigit() || char.isWhitespace() || (char in PRINTABLE_SYMBOLS)) {
                    DrawerNavAction.TypeChar
                } else null
            } else null
        }
    }
}

/**
 * Recovers a direction from a scan code when the key code is KEYCODE_UNKNOWN.
 *
 * The iKKO Mind keyboard reports Up/Down with no key code but a scan code of 544/545, while
 * Left/Right map to real key codes. The standard HID "keyboard arrow" usages (0x4F..0x52) are also
 * accepted so the same fix covers other keyboards that behave this way.
 */
internal fun scanCodeToNavAction(scanCode: Int): DrawerNavAction? = when (scanCode) {
    // Observed on the iKKO Mind keyboard: pressing Up reports scan code 544, Down 545.
    544 -> DrawerNavAction.Up
    545 -> DrawerNavAction.Down
    542 -> DrawerNavAction.Left
    543 -> DrawerNavAction.Right

    // Standard HID keyboard arrow usages (some stacks surface the raw usage as the scan code).
    0x52 -> DrawerNavAction.Up
    0x51 -> DrawerNavAction.Down
    0x50 -> DrawerNavAction.Left
    0x4F -> DrawerNavAction.Right

    else -> null
}

private val PRINTABLE_SYMBOLS = ".,-_=[]\\;'/`@+*#!?()&%$:<>\"{}|~^".toSet()

fun KeyEvent.isConfirmKey(): Boolean = when (nativeKeyEvent.keyCode) {
    NativeKeyEvent.KEYCODE_ENTER,
    NativeKeyEvent.KEYCODE_NUMPAD_ENTER,
    NativeKeyEvent.KEYCODE_DPAD_CENTER,
    NativeKeyEvent.KEYCODE_BUTTON_A,
    -> true

    else -> false
}

fun focusIndexAfterMove(
    current: Int,
    columns: Int,
    itemCount: Int,
    action: DrawerNavAction,
    pageSize: Int = columns * 4,
): Int {
    if (itemCount <= 0 || columns <= 0) return -1

    // Nothing focused yet: start at the top-left item.
    if (current !in 0..<itemCount) {
        return if (action == DrawerNavAction.Back) -1 else 0
    }

    val row = current / columns
    val col = current % columns
    val target: Int = when (action) {
        DrawerNavAction.Right -> {
            val next = current + 1
            if (next < itemCount) next
            else current
        }

        DrawerNavAction.Left -> {
            if (col > 0) current - 1
            else {
                val prevRowEnd = row * columns - 1
                if (row > 0) prevRowEnd else current
            }
        }

        DrawerNavAction.Down -> {
            val target = current + columns
            if (target < itemCount) target else current
        }

        DrawerNavAction.Up -> {
            val target = current - columns
            if (target >= 0) target else current
        }

        DrawerNavAction.PageDown -> (current + pageSize.coerceAtLeast(1)).coerceAtMost(itemCount - 1)
        DrawerNavAction.PageUp -> (current - pageSize.coerceAtLeast(1)).coerceAtLeast(0)

        // Non-movement actions never change the index.
        DrawerNavAction.Select,
        DrawerNavAction.ContextMenu,
        DrawerNavAction.Back,
        DrawerNavAction.TypeChar,
        -> current
    }
    return target.coerceIn(0, itemCount - 1)
}
