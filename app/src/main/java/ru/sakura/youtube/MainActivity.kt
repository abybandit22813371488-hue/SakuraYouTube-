package ru.sakura.youtube

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.content.SharedPreferences
import android.util.Base64
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class MainActivity : Activity() {
 private lateinit var web: WebView
 private lateinit var root: LinearLayout
 private lateinit var header: LinearLayout
 private lateinit var prefs: SharedPreferences
 private var fullscreenView: View? = null
 private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null
 private lateinit var chrome: WebChromeClient

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  prefs = getSharedPreferences("sakura_private", MODE_PRIVATE)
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
   setPadding(12,8,12,8)
   setBackgroundColor(Color.rgb(255,214,228))
  }
  val title = TextView(this).apply {
   text = "🌸 Sakura YouTube"
   textSize = 19f
   setTextColor(Color.rgb(83,35,70))
   typeface = Typeface.DEFAULT_BOLD
  }
  header.addView(title, LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
  header.addView(Button(this).apply {
   text = "Подписка"
   setTextColor(Color.rgb(83,35,70))
   setOnClickListener { showSubscriptionSettings() }
  })
  header.addView(Button(this).apply {
   text = "Автовыбор"
   setTextColor(Color.rgb(83,35,70))
   setOnClickListener { selectFastestNode() }
  })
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

 private fun selectFastestNode() {
  val subscription = decrypt(prefs.getString("subscription_blob", null))
  if (subscription.isNullOrBlank()) {
   android.widget.Toast.makeText(this, "Сначала добавьте подписку", android.widget.Toast.LENGTH_SHORT).show()
   showSubscriptionSettings()
   return
  }
  android.widget.Toast.makeText(this, "Проверяю серверы…", android.widget.Toast.LENGTH_SHORT).show()
  Thread {
   val result = runCatching {
    val nodes = ServerSelector.loadNodes(subscription)
    if (nodes.isEmpty()) null else ServerSelector.chooseFastest(nodes)
   }.getOrNull()
   runOnUiThread {
    if (isFinishing || isDestroyed) return@runOnUiThread
    if (result == null) {
     android.widget.Toast.makeText(this, "Не удалось найти доступные VLESS-серверы", android.widget.Toast.LENGTH_LONG).show()
    } else {
     val (node, latency) = result
     encrypt(node.uri)?.let { prefs.edit().putString("selected_node_blob", it).apply() }
     android.widget.Toast.makeText(this, "Лучший узел: ${node.name} · TCP ${latency} мс", android.widget.Toast.LENGTH_LONG).show()
    }
   }
  }.start()
 }

 private fun showSubscriptionSettings() {
  val input = EditText(this).apply {
   hint = "Вставьте ссылку подписки VLESS"
   inputType = android.text.InputType.TYPE_CLASS_TEXT or
    android.text.InputType.TYPE_TEXT_VARIATION_URI
   setSingleLine(false)
   minLines = 2
   setTextColor(Color.rgb(83,35,70))
   setHintTextColor(Color.rgb(145,105,130))
   setText(decrypt(prefs.getString("subscription_blob", null)).orEmpty())
  }
  val content = LinearLayout(this).apply {
   orientation = LinearLayout.VERTICAL
   setPadding(22,12,22,4)
   addView(input)
   addView(TextView(this@MainActivity).apply {
    text = "Ссылка хранится локально на устройстве. Не отправляйте её другим людям."
    textSize = 12f
    setTextColor(Color.DKGRAY)
    setPadding(0,10,0,0)
   })
   addView(TextView(this@MainActivity).apply {
    text = "Автовыбор сервера и автоподключение появятся после интеграции VPN-службы."
    textSize = 12f
    setTextColor(Color.rgb(125,65,95))
    setPadding(0,8,0,0)
   })
  }
  AlertDialog.Builder(this)
   .setTitle("Подписка VPN")
   .setView(content)
   .setNegativeButton("Отмена", null)
   .setNeutralButton("Удалить") { _, _ ->
    prefs.edit().remove("subscription_blob").apply()
    android.widget.Toast.makeText(this, "Подписка удалена", android.widget.Toast.LENGTH_SHORT).show()
   }
   .setPositiveButton("Сохранить") { _, _ ->
    val value = input.text.toString().trim()
    if (value.isBlank()) {
     android.widget.Toast.makeText(this, "Вставьте ссылку подписки", android.widget.Toast.LENGTH_SHORT).show()
    } else {
     val encrypted = encrypt(value)
     if (encrypted != null) {
      prefs.edit().putString("subscription_blob", encrypted).apply()
      android.widget.Toast.makeText(this, "Подписка сохранена на устройстве", android.widget.Toast.LENGTH_SHORT).show()
     } else {
      android.widget.Toast.makeText(this, "Не удалось безопасно сохранить ссылку", android.widget.Toast.LENGTH_LONG).show()
     }
    }
   }
   .show()
 }

 private fun getSecretKey(): SecretKey {
  val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
  val existing = store.getKey("sakura_subscription_key", null) as? SecretKey
  if (existing != null) return existing
  val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
  generator.init(KeyGenParameterSpec.Builder(
   "sakura_subscription_key",
   KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
  ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
   .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
   .setRandomizedEncryptionRequired(true)
   .build())
  return generator.generateKey()
 }

 private fun encrypt(value: String): String? = try {
  val cipher = Cipher.getInstance("AES/GCM/NoPadding")
  cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
  val encrypted = cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8))
  Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
 } catch (_: Exception) { null }

 private fun decrypt(value: String?): String? {
  if (value.isNullOrBlank()) return null
  return try {
   val bytes = Base64.decode(value, Base64.NO_WRAP)
   if (bytes.size <= 12) return null
   val iv = bytes.copyOfRange(0, 12)
   val encrypted = bytes.copyOfRange(12, bytes.size)
   val cipher = Cipher.getInstance("AES/GCM/NoPadding")
   cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), GCMParameterSpec(128, iv))
   String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
  } catch (_: Exception) { null }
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
