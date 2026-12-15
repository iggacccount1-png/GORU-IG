package com.goru.ig
import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import java.util.UUID

class MainActivity : Activity() {
 private lateinit var web: WebView
 private lateinit var address: EditText
 private lateinit var status: TextView
 private var profile = 0
 private var session = UUID.randomUUID().toString().take(8)
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 @SuppressLint("SetJavaScriptEnabled")
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor=Color.rgb(18,24,38); window.navigationBarColor=Color.BLACK
  val root=LinearLayout(this).apply { orientation=1; setBackgroundColor(Color.rgb(12,17,29)); setPadding(dp(12),dp(10),dp(12),dp(8)) }
  root.addView(TextView(this).apply { text="GORU IG"; textSize=23f; setTextColor(Color.WHITE); typeface=Typeface.DEFAULT_BOLD; setPadding(dp(4),dp(4),dp(4),dp(10)) })
  val bar=LinearLayout(this).apply { orientation=0; gravity=Gravity.CENTER_VERTICAL }
  address=EditText(this).apply { hint="Enter website or search"; setSingleLine(true); textSize=14f; setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); setPadding(dp(10),0,dp(8),0); setBackgroundColor(Color.rgb(35,45,63)); imeOptions=EditorInfo.IME_ACTION_GO }
  bar.addView(address,LinearLayout.LayoutParams(0,dp(48),1f)); bar.addView(btn("GO"){ loadAddress() },LinearLayout.LayoutParams(dp(64),dp(48)).apply { leftMargin=dp(6) }); root.addView(bar)
  val nav=LinearLayout(this).apply { orientation=0 }
  nav.addView(btn("BACK"){ if(web.canGoBack()) web.goBack() },LinearLayout.LayoutParams(0,dp(42),1f))
  nav.addView(btn("FORWARD"){ if(web.canGoForward()) web.goForward() },LinearLayout.LayoutParams(0,dp(42),1f))
  nav.addView(btn("REFRESH"){ web.reload() },LinearLayout.LayoutParams(0,dp(42),1f)); root.addView(nav)
  web=WebView(this).apply {
   setBackgroundColor(Color.WHITE); settings.javaScriptEnabled=true; settings.domStorageEnabled=true; settings.loadsImagesAutomatically=true; settings.useWideViewPort=true; settings.loadWithOverviewMode=true
   webChromeClient=WebChromeClient()
   webViewClient=object:WebViewClient() {
    override fun onPageStarted(v:WebView?,url:String?,icon:android.graphics.Bitmap?) { address.setText(url ?: ""); status.text="Loading…" }
    override fun onPageFinished(v:WebView?,url:String?) { address.setText(url ?: ""); status.text="Test session $session • Ready" }
   }
  }
  root.addView(web,LinearLayout.LayoutParams(-1,0,1f))
  status=TextView(this).apply { text="Test session $session"; textSize=11f; setTextColor(Color.LTGRAY); setPadding(dp(2),dp(6),dp(2),dp(6)) }; root.addView(status)
  val actions=LinearLayout(this).apply { orientation=0 }
  actions.addView(btn("NEW TEST PROFILE"){ newProfile() },LinearLayout.LayoutParams(0,dp(48),1f).apply { rightMargin=dp(5) })
  actions.addView(btn("CLEAR ALL DATA"){ clearAll() },LinearLayout.LayoutParams(0,dp(48),1f)); root.addView(actions)
  setContentView(root)
  address.setOnEditorActionListener { _,a,_ -> if(a==EditorInfo.IME_ACTION_GO){loadAddress();true}else false }
  web.loadUrl("https://www.google.com")
 }
 private fun btn(label:String,action:()->Unit)=Button(this).apply { text=label; textSize=11f; isAllCaps=false; setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(39,105,190)); setOnClickListener{action()} }
 private fun loadAddress() {
  val value=address.text.toString().trim(); if(value.isEmpty())return
  val url=when { value.startsWith("https://")||value.startsWith("http://")->value; value.contains(".")&&!value.contains(" ")->"https://$value"; else->"https://www.google.com/search?q="+java.net.URLEncoder.encode(value,"UTF-8") }
  web.loadUrl(url)
 }
 private fun clearWebData(done:()->Unit) {
  CookieManager.getInstance().removeAllCookies { CookieManager.getInstance().flush(); web.clearCache(true); web.clearHistory(); web.clearFormData(); WebStorage.getInstance().deleteAllData(); done() }
 }
 private fun newProfile() {
  profile=(profile+1)%3; session=UUID.randomUUID().toString().take(8)
  clearWebData { status.text="Compatibility profile ${profile+1} • Session $session"; web.loadUrl("about:blank"); Toast.makeText(this,"New test profile created",Toast.LENGTH_SHORT).show() }
 }
 private fun clearAll() {
  clearWebData { session=UUID.randomUUID().toString().take(8); address.setText(""); status.text="All browser data cleared • Session $session"; web.loadUrl("about:blank"); Toast.makeText(this,"All browser data cleared",Toast.LENGTH_SHORT).show() }
 }
 @Deprecated("Deprecated in Android") override fun onBackPressed(){ if(::web.isInitialized&&web.canGoBack())web.goBack() else super.onBackPressed() }
 override fun onDestroy(){ if(::web.isInitialized)web.destroy(); super.onDestroy() }
}
