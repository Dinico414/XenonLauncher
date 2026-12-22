package com.xenonware.launcher.ui.res

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.xenon.mylibrary.res.XenonBorder
import com.xenon.mylibrary.res.xenonBorder

/**
 * Hairline border for the launcher's blurred surfaces (search bar, dropdowns, dock outer edge).
 *
 * Thin delegate to [XenonBorder.Hairline] in Commons rather than a second literal: the value lives in
 * one place so the launcher and every other Commons consumer cannot drift apart. Dialogs get the same
 * border automatically from `XenonDialog`'s default, so they do not need to opt in.
 */
val SurfaceBorderHairline: XenonBorder = XenonBorder.Hairline

/** Draws [SurfaceBorderHairline] with the same shape as the surface it wraps. */
@Composable
fun Modifier.surfaceBorder(shape: Shape): Modifier =
    xenonBorder(SurfaceBorderHairline, shape)
