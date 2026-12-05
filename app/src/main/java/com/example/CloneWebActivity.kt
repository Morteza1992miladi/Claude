package com.example

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.Profile
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.example.data.CloneDatabase
import com.example.data.CloneEntity
import com.example.system.CloneIconRenderer
import com.example.system.CloneShortcutHelper
import com.example.ui.theme.CloneSazTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CloneWebActivity : ComponentActivity() {
    private val launchTargetState = mutableStateOf<Pair<Long, String?>>(-1L to null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        launchTargetState.value = extractTarget(intent)

        setContent {
            val (cloneId, cloneUuid) = launchTargetState.value
            CloneSazTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    CloneWebContainer(
                        cloneId = cloneId,
                        cloneUuid = cloneUuid,
                        onExit = { finish() }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchTargetState.value = extractTarget(intent)
    }

    private fun extractTarget(intent: Intent?): Pair<Long, String?> {
        val cloneId = intent?.getLongExtra(CloneShortcutHelper.EXTRA_CLONE_ID, -1L) ?: -1L
        val extraUuid = intent?.getStringExtra(CloneShortcutHelper.EXTRA_CLONE_UUID)
        val uriUuid = intent?.data?.takeIf { it.scheme == "clonesaz" }?.lastPathSegment
        val resolvedUuid = extraUuid?.takeIf { it.isNotBlank() } ?: uriUuid
        return cloneId to resolvedUuid
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun CloneWebContainer(
    cloneId: Long,
    cloneUuid: String?,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var clone by remember { mutableStateOf<CloneEntity?>(null) }
    var isLoadingClone by remember { mutableStateOf(true) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var activeProfile by remember { mutableStateOf<Profile?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var pageProgress by remember { mutableIntStateOf(0) }
    var currentUrl by remember { mutableStateOf("") }
    var isMultiProfileActive by remember { mutableStateOf(false) }
    var multiProfileChecked by remember { mutableStateOf(false) }
    var desktopMode by remember { mutableStateOf(false) }
    var defaultMobileUserAgent by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(cloneId, cloneUuid) {
        isLoadingClone = true
        val loaded = withContext(Dispatchers.IO) {
            val dao = CloneDatabase.getInstance(context.applicationContext).cloneDao()
            when {
                !cloneUuid.isNullOrBlank() -> dao.getCloneByUuid(cloneUuid)
                cloneId > 0L -> dao.getCloneById(cloneId)
                else -> null
            }
        }
        clone = loaded
        currentUrl = loaded?.targetUrl.orEmpty()
        desktopMode = loaded?.presetKey == "whatsapp" ||
            loaded?.targetUrl?.contains("web.whatsapp.com", ignoreCase = true) == true
        isLoadingClone = false
        if (loaded != null) {
            val taskBitmap = withContext(Dispatchers.Default) {
                CloneIconRenderer.renderForClone(context, loaded, sizePx = 192)
            }
            val activity = context as? Activity
            if (activity != null) {
                @Suppress("DEPRECATION")
                val desc = ActivityManager.TaskDescription(
                    loaded.customName,
                    taskBitmap,
                    loaded.iconColorArgb
                )
                activity.setTaskDescription(desc)
            }
        }
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onExit()
        }
    }

    val activeClone = clone
    val accentColor = activeClone?.let { Color(it.iconColorArgb) } ?: MaterialTheme.colorScheme.primary
    val onAccentColor = if (accentColor.luminance() > 0.55f) Color(0xFF0F172A) else Color.White

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = accentColor,
                contentColor = onAccentColor,
                tonalElevation = 4.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onExit,
                                modifier = Modifier.testTag("web_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "بستن"
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = activeClone?.customName ?: "کلون وب",
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(onAccentColor.copy(alpha = 0.18f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (isMultiProfileActive || !multiProfileChecked) {
                                                    Icons.Filled.Lock
                                                } else {
                                                    Icons.Filled.Warning
                                                },
                                                contentDescription = null,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = if (isMultiProfileActive) "ایزوله" else "وب مشترک",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                                if (currentUrl.isNotBlank()) {
                                    Text(
                                        text = currentUrl,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = onAccentColor.copy(alpha = 0.80f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (canGoBack) {
                                IconButton(
                                    onClick = { webViewRef?.goBack() },
                                    modifier = Modifier.testTag("web_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "بازگشت"
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    desktopMode = !desktopMode
                                    val wv = webViewRef
                                    if (wv != null) {
                                        wv.settings.userAgentString = if (desktopMode) {
                                            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
                                        } else {
                                            defaultMobileUserAgent
                                        }
                                        wv.reload()
                                    }
                                },
                                modifier = Modifier.testTag("web_desktop_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (desktopMode) Icons.Filled.PhoneAndroid else Icons.Filled.Computer,
                                    contentDescription = if (desktopMode) "حالت موبایل" else "حالت دسکتاپ"
                                )
                            }
                            IconButton(
                                onClick = { webViewRef?.reload() },
                                modifier = Modifier.testTag("web_refresh_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "بارگذاری مجدد"
                                )
                            }
                            if (activeClone != null) {
                                IconButton(
                                    onClick = {
                                        val ok = CloneShortcutHelper.pinCloneToHomeScreen(context, activeClone)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (ok) "درخواست سنجاق به صفحه اصلی ارسال شد"
                                                else context.getString(R.string.pin_not_supported)
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("web_pin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PushPin,
                                        contentDescription = "سنجاق به صفحه اصلی"
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val profile = activeProfile
                                        if (profile != null) {
                                            try {
                                                profile.cookieManager.removeAllCookies(null)
                                                profile.cookieManager.flush()
                                                profile.webStorage.deleteAllData()
                                            } catch (_: Exception) {
                                            }
                                        } else {
                                            try {
                                                CookieManager.getInstance().removeAllCookies(null)
                                                CookieManager.getInstance().flush()
                                                WebStorage.getInstance().deleteAllData()
                                            } catch (_: Exception) {
                                            }
                                        }
                                        webViewRef?.clearCache(true)
                                        webViewRef?.clearHistory()
                                        webViewRef?.clearFormData()
                                        webViewRef?.loadUrl(activeClone.targetUrl ?: "https://example.com")
                                        scope.launch {
                                            snackbarHostState.showSnackbar("داده‌های نشست این کلون پاک شد؛ می‌توانید با اکانت جدید وارد شوید")
                                        }
                                    },
                                    modifier = Modifier.testTag("web_clear_profile_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteSweep,
                                        contentDescription = "پاک کردن نشست کلون"
                                    )
                                }
                            }
                        }
                    }

                    if (pageProgress in 1..99) {
                        LinearProgressIndicator(
                            progress = { pageProgress / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp),
                            color = onAccentColor,
                            trackColor = onAccentColor.copy(alpha = 0.25f)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (multiProfileChecked && !isMultiProfileActive) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "نسخه Android System WebView این گوشی از پروفایل چندگانه پشتیبانی نمی‌کند؛ برای جداسازی اکانت‌ها، WebView گوشی را از گوگل‌پلی آپدیت کنید.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (isLoadingClone) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (activeClone == null || activeClone.targetUrl.isNullOrBlank()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.errorContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "آدرس وب‌اپ معتبر نیست",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                } else {
                    val targetUrl = activeClone.targetUrl
                    val profileName = activeClone.cloneUuid
                    androidx.compose.runtime.key(profileName) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    if (WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
                                        try {
                                            val profile = ProfileStore.getInstance().getOrCreateProfile(profileName)
                                            WebViewCompat.setProfile(this, profile.name)
                                            profile.cookieManager.setAcceptCookie(true)
                                            profile.cookieManager.setAcceptThirdPartyCookies(this, true)
                                            activeProfile = profile
                                            isMultiProfileActive = true
                                        } catch (_: Exception) {
                                            activeProfile = null
                                            isMultiProfileActive = false
                                        }
                                    } else {
                                        activeProfile = null
                                        isMultiProfileActive = false
                                    }
                                    multiProfileChecked = true

                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        javaScriptCanOpenWindowsAutomatically = true
                                        mediaPlaybackRequiresUserGesture = false
                                        setSupportZoom(true)
                                        builtInZoomControls = true
                                        displayZoomControls = false
                                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                        useWideViewPort = true
                                        loadWithOverviewMode = true
                                        defaultMobileUserAgent = userAgentString
                                        if (desktopMode) {
                                            userAgentString =
                                                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
                                        }
                                    }

                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            val uri = request?.url ?: return false
                                            val scheme = uri.scheme?.lowercase().orEmpty()
                                            if (scheme == "http" || scheme == "https") {
                                                return false
                                            }
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "باز کردن برنامه اصلی گوشی مسدود شد تا نشست این کلون مجزا بماند"
                                                )
                                            }
                                            return true
                                        }

                                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                            super.onPageStarted(view, url, favicon)
                                            currentUrl = url.orEmpty()
                                            canGoBack = view?.canGoBack() == true
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            super.onPageFinished(view, url)
                                            currentUrl = url.orEmpty()
                                            canGoBack = view?.canGoBack() == true
                                        }
                                    }

                                    webChromeClient = object : WebChromeClient() {
                                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                            pageProgress = newProgress
                                        }
                                    }

                                    loadUrl(targetUrl)
                                    webViewRef = this
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
