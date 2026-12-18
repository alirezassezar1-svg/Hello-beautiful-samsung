package com.example

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )
    setContent {
      MyApplicationTheme(darkTheme = true, dynamicColor = false) {
        NononickWebHost(onExitApp = { finish() })
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun NononickWebHost(onExitApp: () -> Unit) {
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  val density = LocalDensity.current
  val systemBars = WindowInsets.systemBars
  val topDp = with(density) { systemBars.getTop(density).toDp().value }
  val bottomDp = with(density) { systemBars.getBottom(density).toDp().value }

  BackHandler {
    val wv = webViewRef
    if (wv != null) {
      wv.evaluateJavascript(
        "(function(){ return window.__handleAndroidBack ? window.__handleAndroidBack() : false; })()"
      ) { result ->
        if (result != "true") {
          onExitApp()
        }
      }
    } else {
      onExitApp()
    }
  }

  Box(modifier = Modifier.fillMaxSize().background(Color(0xFF060911))) {
    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { context ->
        WebView(context).apply {
          setBackgroundColor(AndroidColor.parseColor("#060911"))
          overScrollMode = View.OVER_SCROLL_NEVER
          isVerticalScrollBarEnabled = false
          isHorizontalScrollBarEnabled = false

          settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            allowFileAccess = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mediaPlaybackRequiresUserGesture = false
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
          }

          webChromeClient = WebChromeClient()
          webViewClient =
            object : WebViewClient() {
              override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                view?.evaluateJavascript(
                  "document.documentElement.style.setProperty('--safe-top', '${topDp}px');" +
                    "document.documentElement.style.setProperty('--safe-bottom', '${bottomDp}px');",
                  null,
                )
              }
            }

          loadUrl("file:///android_asset/nononick.html")
          webViewRef = this
        }
      },
      update = { view ->
        view.evaluateJavascript(
          "document.documentElement.style.setProperty('--safe-top', '${topDp}px');" +
            "document.documentElement.style.setProperty('--safe-bottom', '${bottomDp}px');",
          null,
        )
      },
    )
  }
}
