package ru.sakura.youtube

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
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
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor = Color.rgb(255,214,228)
  window.navigationBarColor = Color.rgb(255,231,239)
  window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
  val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(255,231,239)) }
  val header = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=android.view.Gravity.CENTER_VERTICAL; setPadding(16,8,16,8); setBackgroundColor(Color.rgb(255,214,228)) }
  val title = TextView(this).apply { text="🌸 Sakura YouTube"; textSize=20f; setTextColor(Color.rgb(83,35,70)); typeface=Typeface.DEFAULT_BOLD }
  header.addView(title, LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
  header.addView(Button(this).apply { text="Обновить"; setTextColor(Color.rgb(83,35,70)); setOnClickListener { web.reload() } })
  root.addView(header)
  web=WebView(this)
  web.settings.javaScriptEnabled=true
  web.settings.domStorageEnabled=true
  web.settings.mediaPlaybackRequiresUserGesture=false
  web.webViewClient=WebViewClient()
  web.webChromeClient=WebChromeClient()
  root.addView(web,LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f))
  setContentView(root)
  if(savedInstanceState==null) web.loadUrl("https://m.youtube.com/") else web.restoreState(savedInstanceState)
 }
 override fun onSaveInstanceState(outState: Bundle) { web.saveState(outState); super.onSaveInstanceState(outState) }
 @Deprecated("Deprecated in Android")
 override fun onBackPressed() { if(::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed() }
 override fun onDestroy() { if(::web.isInitialized) web.destroy(); super.onDestroy() }
}
