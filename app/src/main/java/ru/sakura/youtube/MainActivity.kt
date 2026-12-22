package ru.sakura.youtube

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface

class MainActivity : Activity() {
 private lateinit var web: WebView
 private lateinit var root: LinearLayout
 private lateinit var header: LinearLayout
 private var fullscreenView: View? = null
 private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null
 private lateinit var chrome: WebChromeClient

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor = Color.rgb(255,214,228)
  window.navigationBarColor = Color.rgb(255,231,239)
  window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

  root = LinearLayout(this).apply {
   orientation = LinearLayout.VERTICAL
   setBackgroundColor(Color.rgb(255,231,239))
   fitsSystemWindows = true
  }
  header = LinearLayout(this).apply {
   orientation = LinearLayout.HORIZONTAL
   gravity = android.view.Gravity.CENTER_VERTICAL
   setPadding(16,8,16,8)
   setBackgroundColor(Color.rgb(255,214,228))
  }
  val title = TextView(this).apply {
   text = "🌸 Sakura YouTube"
   textSize = 20f
   setTextColor(Color.rgb(83,35,70))
   typeface = Typeface.DEFAULT_BOLD
  }
  header.addView(title, LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
  header.addView(Button(this).apply {
   text = "Обновить"
   setTextColor(Color.rgb(83,35,70))
   setOnClickListener { if (::web.isInitialized) web.reload() }
  })
  root.addView(header)

  web = WebView(this)
  web.settings.javaScriptEnabled = true
  web.settings.domStorageEnabled = true
  web.settings.mediaPlaybackRequiresUserGesture = true
  web.settings.loadsImagesAutomatically = true
  web.settings.javaScriptCanOpenWindowsAutomatically = true
  web.settings.setSupportMultipleWindows(false)
  CookieManager.getInstance().setAcceptCookie(true)
  CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)
  web.webViewClient = WebViewClient()
  chrome = object : WebChromeClient() {
   override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
    if (view == null) return
    if (fullscreenView != null) {
     callback?.onCustomViewHidden()
     return
    }
    fullscreenView = view
    fullscreenCallback = callback
    header.visibility = View.GONE
    web.visibility = View.GONE
    root.addView(view, LinearLayout.LayoutParams(
     ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
    ))
    window.decorView.systemUiVisibility = (
     View.SYSTEM_UI_FLAG_FULLSCREEN or
     View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
     View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    )
   }

   override fun onHideCustomView() {
    val view = fullscreenView ?: return
    root.removeView(view)
    fullscreenView = null
    fullscreenCallback?.onCustomViewHidden()
    fullscreenCallback = null
    header.visibility = View.VISIBLE
    web.visibility = View.VISIBLE
    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
   }
  }
  web.webChromeClient = chrome
  root.addView(web,LinearLayout.LayoutParams(
   ViewGroup.LayoutParams.MATCH_PARENT,0,1f
  ))
  setContentView(root)
  if (savedInstanceState == null) web.loadUrl("https://m.youtube.com/")
  else web.restoreState(savedInstanceState)
 }

 override fun onSaveInstanceState(outState: Bundle) {
  if (::web.isInitialized) web.saveState(outState)
  super.onSaveInstanceState(outState)
 }

 @Deprecated("Deprecated in Android")
 override fun onBackPressed() {
  if (fullscreenView != null) {
   chrome.onHideCustomView()
  } else if (::web.isInitialized && web.canGoBack()) {
   web.goBack()
  } else {
   super.onBackPressed()
  }
 }

 override fun onDestroy() {
  if (::web.isInitialized) {
   web.stopLoading()
   web.loadUrl("about:blank")
   web.removeAllViews()
   web.destroy()
  }
  super.onDestroy()
 }
}
