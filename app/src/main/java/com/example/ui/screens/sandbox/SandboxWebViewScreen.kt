package com.example.ui.screens.sandbox

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.viewmodel.DualAppsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SandboxWebViewScreen(
    configId: Int,
    viewModel: DualAppsViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val configs by viewModel.sandboxConfigs.collectAsState()
    val config = remember(configs) { configs.find { it.id == configId } }

    var isLoading by remember { mutableStateOf(true) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var desktopMode by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = config) {
        if (config != null) {
            // Force desktop mode for WhatsApp Web as it requires it to display QR scan code
            if (config.iconName == "whatsapp") {
                desktopMode = true
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = config?.name ?: "Web Sandbox",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                actions = {
                    // Desktop mode toggle
                    IconButton(onClick = {
                        desktopMode = !desktopMode
                        webViewInstance?.let { webView ->
                            val settings = webView.settings
                            if (desktopMode) {
                                val desktopUA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36"
                                settings.userAgentString = desktopUA
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                            } else {
                                settings.userAgentString = null // Use default
                                settings.useWideViewPort = false
                                settings.loadWithOverviewMode = false
                            }
                            webView.reload()
                        }
                    }) {
                        Icon(
                            imageVector = if (desktopMode) Icons.Default.DesktopMac else Icons.Default.Smartphone,
                            contentDescription = "Toggle Desktop Mode",
                            tint = if (desktopMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Reload
                    IconButton(onClick = { webViewInstance?.reload() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reload")
                    }

                    // Reset / Clear Session Cookies (Logout)
                    IconButton(onClick = {
                        CookieManager.getInstance().removeAllCookies {
                            CookieManager.getInstance().flush()
                            webViewInstance?.clearHistory()
                            webViewInstance?.clearCache(true)
                            webViewInstance?.reload()
                        }
                    }) {
                        Icon(imageVector = Icons.Default.Logout, contentDescription = "Clear Cookies & Logout", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (config == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Configuration not found.")
                }
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            webViewInstance = this

                            // Set up secure settings
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.databaseEnabled = true
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            settings.allowContentAccess = false
                            settings.allowFileAccess = false
                            settings.javaScriptCanOpenWindowsAutomatically = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

                            // Set zoom configurations
                            settings.setSupportZoom(true)
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false

                            if (desktopMode) {
                                val desktopUA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36"
                                settings.userAgentString = desktopUA
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                            }

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    isLoading = true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    super.onProgressChanged(view, newProgress)
                                    if (newProgress >= 100) {
                                        isLoading = false
                                    }
                                }
                            }

                            loadUrl(config.url)
                        }
                    },
                    update = { view ->
                        // Re-trigger layout parameters if necessary
                    }
                )

                if (isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}
