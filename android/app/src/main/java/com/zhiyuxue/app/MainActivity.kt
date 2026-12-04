package com.zhiyuxue.app

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.zhiyuxue.app.data.AppPreferences
import com.zhiyuxue.app.ui.theme.ZhiYuXueTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    private var filePathCallback: ValueCallback<Array<Uri>>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = AppPreferences(applicationContext)
        val initialUrl = runBlocking { prefs.baseUrl.first() }

        setContent {
            ZhiYuXueTheme {
                var baseUrl by remember { mutableStateOf(initialUrl) }
                var showSettings by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()

                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (showSettings) {
                        SettingsScreen(
                            current = baseUrl,
                            onCancel = { showSettings = false },
                            onSave = { next ->
                                scope.launch {
                                    prefs.setBaseUrl(next)
                                    baseUrl = AppPreferences.normalizeUrl(next)
                                    showSettings = false
                                }
                            }
                        )
                    } else {
                        BlogShell(
                            baseUrl = baseUrl,
                            onOpenSettings = { showSettings = true },
                            registerFileChooser = { cb -> filePathCallback = cb },
                            takeFileChooser = {
                                val cb = filePathCallback
                                filePathCallback = null
                                cb
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BlogShell(
    baseUrl: String,
    onOpenSettings: () -> Unit,
    registerFileChooser: (ValueCallback<Array<Uri>>?) -> Unit,
    takeFileChooser: () -> ValueCallback<Array<Uri>>?
) {
    var webView by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }
    var loading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf(false) }
    var pageTitle by remember { mutableStateOf("志于学") }

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val cb = takeFileChooser()
        if (uris.isEmpty()) cb?.onReceiveValue(null)
        else cb?.onReceiveValue(uris.toTypedArray())
    }

    BackHandler(enabled = canGoBack) {
        webView?.goBack()
    }

    LaunchedEffect(baseUrl) {
        loadError = false
        webView?.loadUrl(baseUrl)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandMark()
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = pageTitle.ifBlank { stringResource(R.string.app_name) },
                            maxLines = 1,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                navigationIcon = {
                    if (canGoBack) {
                        IconButton(onClick = { webView?.goBack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        loadError = false
                        webView?.reload()
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.reload))
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.statusBarsPadding()
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            BlogWebView(
                url = baseUrl,
                onCreated = { webView = it },
                onProgress = { progress = it / 100f; loading = it in 1..99 },
                onNavigated = { title, back ->
                    pageTitle = title.ifBlank { "志于学" }
                    canGoBack = back
                },
                onError = { loadError = true; loading = false },
                onFileChooser = { cb, accept ->
                    registerFileChooser(cb)
                    try {
                        filePicker.launch(accept.ifEmpty { arrayOf("*/*") })
                    } catch (_: Exception) {
                        takeFileChooser()?.onReceiveValue(null)
                    }
                }
            )

            if (loading && progress < 1f) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                )
            }

            if (loadError) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.loading_error))
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = {
                        loadError = false
                        webView?.reload()
                    }) {
                        Text(stringResource(R.string.reload))
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onOpenSettings) {
                        Text(stringResource(R.string.settings))
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandMark() {
    val context = LocalContext.current
    val bmp = remember {
        runCatching {
            ContextCompat.getDrawable(context, R.drawable.zhiyuxue)?.toBitmap(72, 72)?.asImageBitmap()
        }.getOrNull()
    }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = null,
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(6.dp))
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun BlogWebView(
    url: String,
    onCreated: (WebView) -> Unit,
    onProgress: (Int) -> Unit,
    onNavigated: (title: String, canGoBack: Boolean) -> Unit,
    onError: () -> Unit,
    onFileChooser: (ValueCallback<Array<Uri>>, Array<String>) -> Unit
) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.databaseEnabled = true
                settings.allowFileAccess = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                settings.userAgentString = settings.userAgentString + " ZhiYuXueApp/1.0"
                CookieManager.getInstance().setAcceptCookie(true)
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        onProgress(newProgress)
                    }

                    override fun onReceivedTitle(view: WebView?, title: String?) {
                        onNavigated(title ?: "志于学", view?.canGoBack() == true)
                    }

                    override fun onShowFileChooser(
                        webView: WebView?,
                        filePathCallback: ValueCallback<Array<Uri>>?,
                        fileChooserParams: FileChooserParams?
                    ): Boolean {
                        if (filePathCallback == null) return false
                        val accept = fileChooserParams?.acceptTypes
                            ?.filter { it.isNotBlank() }
                            ?.toTypedArray()
                            ?: arrayOf("*/*")
                        onFileChooser(filePathCallback, accept)
                        return true
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val u = request.url ?: return false
                        val scheme = u.scheme?.lowercase()
                        if (scheme == "http" || scheme == "https") {
                            return false
                        }
                        return runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, u))
                            true
                        }.getOrDefault(true)
                    }

                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        onNavigated(view?.title ?: "志于学", view?.canGoBack() == true)
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        onNavigated(view?.title ?: "志于学", view?.canGoBack() == true)
                        // Soften mobile chrome: site already has mobile CSS; inject minor viewport fix if needed.
                        view?.evaluateJavascript(
                            """
                            (function(){
                              var m=document.querySelector('meta[name=viewport]');
                              if(!m){
                                m=document.createElement('meta');
                                m.name='viewport';
                                document.head.appendChild(m);
                              }
                              m.content='width=device-width, initial-scale=1, maximum-scale=1, viewport-fit=cover';
                            })();
                            """.trimIndent(),
                            null
                        )
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        if (request?.isForMainFrame == true) onError()
                    }
                }

                onCreated(this)
                loadUrl(url)
            }
        },
        update = { view ->
            val current = view.url
            if (current == null || !current.startsWith(url)) {
                // Only force reload when host root changes from settings.
                if (current == null || Uri.parse(current).host != Uri.parse(url).host ||
                    Uri.parse(current).port != Uri.parse(url).port
                ) {
                    view.loadUrl(url)
                }
            }
        }
    )
}

@Composable
private fun SettingsScreen(
    current: String,
    onCancel: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember { mutableStateOf(current) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (com.zhiyuxue.app.BuildConfig.FLAVOR == "server") {
                "默认连接线上服务器 https://zhangjingliang.com。一般无需修改；也可改成其他域名。"
            } else {
                "模拟器用 10.0.2.2:8090；真机用电脑局域网 IP（如 192.168.0.103:8090）；线上用 https 域名。"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("服务器地址") },
            placeholder = { Text(stringResource(R.string.base_url_hint)) }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onCancel) { Text("取消") }
            Button(onClick = { onSave(text) }) { Text(stringResource(R.string.save)) }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("默认端口与网页一致：8090（生产可为 Nginx 后的 443/域名）。", style = MaterialTheme.typography.bodySmall)
        if (text.isBlank()) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp))
        }
    }
}
