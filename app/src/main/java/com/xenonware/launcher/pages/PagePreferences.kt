package com.xenonware.launcher.pages

interface PagePreferences {
    var pageOrder: List<String>
    var disabledPageIds: Set<String>

    var homePageId: String?
}