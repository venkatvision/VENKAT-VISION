package com.venkatvision.panels

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.venkatvision.ui.theme.Accent
import com.venkatvision.ui.theme.Ink
import com.venkatvision.ui.theme.InkDim

/**
 * Embedded WebView browser. Safety: http/https only (other schemes are blocked, see
 * [UrlNormalizer]), no file/content access, no mixed content, cleartext http is refused by the
 * platform default (targetSdk 34). States: loading (progress bar), error (card + Retry).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserPanel(initialUrl: String, onUrlChanged: (String) -> Unit) {
    var input by remember { mutableStateOf(initialUrl) }
    var loading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var error by remember { mutableStateOf<String?>(null) }
    var canBack by remember { mutableStateOf(false) }
    var canForward by remember { mutableStateOf(false) }
    var web by remember { mutableStateOf<WebView?>(null) }
    val report by rememberUpdatedState(onUrlChanged)

    fun go() {
        when (val t = UrlNormalizer.resolve(input)) {
            NavTarget.Empty -> Unit
            NavTarget.Blocked -> error = "Blocked: only http and https pages can be opened."
            is NavTarget.Url -> { error = null; web?.loadUrl(t.value) }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { web?.goBack() }, enabled = canBack, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = if (canBack) Ink else InkDim.copy(alpha = .4f))
            }
            IconButton(onClick = { web?.goForward() }, enabled = canForward, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, "Forward", tint = if (canForward) Ink else InkDim.copy(alpha = .4f))
            }
            IconButton(onClick = { if (loading) web?.stopLoading() else web?.reload() }, modifier = Modifier.size(40.dp)) {
                Icon(if (loading) Icons.Rounded.Close else Icons.Rounded.Refresh, if (loading) "Stop" else "Reload", tint = Ink)
            }
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                textStyle = TextStyle(color = Ink, fontSize = 14.sp),
                cursorBrush = SolidColor(Accent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { go() }),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
                    .background(Color(0x22FFFFFF), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }
        if (loading) LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = Accent)

        Box(Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true      // required by most sites
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                                !UrlNormalizer.isAllowedScheme(request.url.scheme)   // true = block

                            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                                loading = true; error = null
                                url?.let { input = it }
                            }

                            override fun onPageFinished(view: WebView, url: String?) {
                                loading = false
                                canBack = view.canGoBack(); canForward = view.canGoForward()
                                url?.let { input = it; report(it) }
                            }

                            override fun onReceivedError(view: WebView, request: WebResourceRequest, err: WebResourceError) {
                                if (request.isForMainFrame) error = err.description?.toString() ?: "Page could not be loaded"
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView, newProgress: Int) { progress = newProgress / 100f }
                        }
                        web = this
                        loadUrl(initialUrl)
                    }
                },
                onRelease = { it.stopLoading(); it.destroy(); web = null },
            )
            error?.let { msg ->
                Column(
                    Modifier.fillMaxSize().background(Color(0xE60B1220)).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    Text("Can't open this page", color = Ink, fontSize = 17.sp)
                    Text(msg, color = InkDim, fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
                    Button(onClick = { error = null; web?.reload() }) { Text("Retry") }
                }
            }
        }
    }
}
