package com.xenonware.launcher.util


enum class DefaultDockRole(val id: String) {
    PHONE("phone"),
    SMS("sms"),
    BROWSER("browser"),
    CAMERA("camera")
}

fun orderedDefaultDockPackages(vararg packages: String?): List<String> =
    packages
        .mapNotNull { it?.trim()?.takeIf(String::isNotEmpty) }
        .distinct()
        .take(DefaultDockRole.entries.size)
