package com.example.ui.navigation

object Routes {
    const val DASHBOARD = "dashboard"
    const val APP_LIST = "app_list"
    const val APP_DETAILS = "app_details/{packageName}"
    const val SANDBOX = "sandbox"
    const val SANDBOX_WEBVIEW = "sandbox_webview/{id}"
    const val TOOLS = "tools"
    const val PERMISSIONS = "permissions"
    const val STORAGE_ANALYZER = "storage_analyzer"
    const val SETTINGS = "settings"

    fun appDetailsRoute(packageName: String): String {
        return "app_details/$packageName"
    }

    fun sandboxWebviewRoute(configId: Int): String {
        return "sandbox_webview/$configId"
    }
}
