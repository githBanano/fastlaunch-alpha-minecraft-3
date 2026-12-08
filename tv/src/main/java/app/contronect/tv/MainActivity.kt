package app.contronect.tv
import android.app.Activity
import android.os.Bundle
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.view.Gravity
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
class MainActivity:Activity(){
 private lateinit var root:LinearLayout
 private lateinit var status:TextView
 private lateinit var nsd:NsdManager
 private val found=linkedMapOf<String,NsdServiceInfo>()
 private var web:WebView?=null
 private val type="_contronect._tcp."
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun txt(s:String,z:Float,c:Int,b:Boolean=false)=TextView(this).apply{text=s;textSize=z;setTextColor(c);if(b)typeface=Typeface.DEFAULT_BOLD}
 private val listener=object:NsdManager.DiscoveryListener{
  override fun onDiscoveryStarted(t:String){}
  override fun onServiceFound(s:NsdServiceInfo){if(!s.serviceType.equals(type,true)||!s.serviceName.startsWith("Contronect-",true))return;nsd.resolveService(s,object:NsdManager.ResolveListener{
   override fun onResolveFailed(x:NsdServiceInfo,e:Int){}
   override fun onServiceResolved(x:NsdServiceInfo){if(!x.serviceName.startsWith("Contronect-",true))return;runOnUiThread{found[x.serviceName]=x;render()}}
  })}
  override fun onServiceLost(s:NsdServiceInfo){if(s.serviceName.startsWith("Contronect-",true))runOnUiThread{found.remove(s.serviceName);render()}}
  override fun onDiscoveryStopped(t:String){}
  override fun onStartDiscoveryFailed(t:String,e:Int){try{nsd.stopServiceDiscovery(this)}catch(_:Exception){};runOnUiThread{status.text="Falha ao procurar dispositivos na rede."}}
  override fun onStopDiscoveryFailed(t:String,e:Int){try{nsd.stopServiceDiscovery(this)}catch(_:Exception){}}
 }
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;nsd=getSystemService(NSD_SERVICE) as NsdManager;home();nsd.discoverServices(type,NsdManager.PROTOCOL_DNS_SD,listener)}
 private fun home(){root=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(dp(48),dp(28),dp(48),dp(28));setBackgroundColor(0xff0a0e19.toInt())};root.addView(txt("CONTRONECT",13f,0xff8da8ff.toInt(),true));root.addView(txt("Conecte seu celular.",32f,Color.WHITE,true).apply{gravity=Gravity.CENTER;setPadding(0,dp(8),0,dp(5))});status=txt("Procurando dispositivos Contronect na rede Wi-Fi…",16f,0xffaab5ca.toInt()).apply{gravity=Gravity.CENTER;setPadding(0,dp(5),0,dp(18))};root.addView(status);setContentView(root)}
 private fun render(){status.text=if(found.isEmpty())"Nenhum celular Contronect encontrado. Abra o app no celular e inicie a transmissão." else "CELULARES DISPONÍVEIS";while(root.childCount>3)root.removeViewAt(3)
  found.values.forEach{s->val row=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(22),dp(15),dp(22),dp(15));background=GradientDrawable().apply{setColor(0xff18243d.toInt());cornerRadius=dp(16).toFloat()};isFocusable=true;isClickable=true;setOnClickListener{connect(s)}};row.addView(txt("▣",25f,0xff9db5ff.toInt(),true));row.addView(txt("  "+s.serviceName.removePrefix("Contronect-"),19f,Color.WHITE,true),LinearLayout.LayoutParams(0,-2,1f));row.addView(txt("CONECTAR  ›",13f,0xff9db5ff.toInt(),true));root.addView(row,LinearLayout.LayoutParams(dp(520),-2).apply{topMargin=dp(8)})}
 }
 private fun connect(s:NsdServiceInfo){val host=s.host?.hostAddress?:return;try{nsd.stopServiceDiscovery(listener)}catch(_:Exception){};web=WebView(this).apply{settings.javaScriptEnabled=false;webViewClient=WebViewClient();loadUrl("http://$host:${s.port}/")};setContentView(web)}
 override fun onDestroy(){try{nsd.stopServiceDiscovery(listener)}catch(_:Exception){};web?.destroy();super.onDestroy()}
}