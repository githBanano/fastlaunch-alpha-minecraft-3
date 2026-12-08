package app.contronect.tv
import android.app.Activity
import android.os.Bundle
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.view.Gravity
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import android.graphics.Color
class MainActivity:Activity(){
 private lateinit var root:LinearLayout
 private lateinit var status:TextView
 private lateinit var nsd:NsdManager
 private val discovered=linkedMapOf<String,NsdServiceInfo>()
 private var web:WebView?=null
 private val listener=object:NsdManager.DiscoveryListener{
  override fun onDiscoveryStarted(t:String){}
  override fun onServiceFound(s:NsdServiceInfo){if(s.serviceType.contains("_http._tcp"))nsd.resolveService(s,object:NsdManager.ResolveListener{
   override fun onResolveFailed(x:NsdServiceInfo,e:Int){}
   override fun onServiceResolved(x:NsdServiceInfo){runOnUiThread{discovered[x.serviceName]=x;renderDevices()}}
  })}
  override fun onServiceLost(s:NsdServiceInfo){runOnUiThread{discovered.remove(s.serviceName);renderDevices()}}
  override fun onDiscoveryStopped(t:String){}
  override fun onStartDiscoveryFailed(t:String,e:Int){nsd.stopServiceDiscovery(this)}
  override fun onStopDiscoveryFailed(t:String,e:Int){nsd.stopServiceDiscovery(this)}
 }
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;nsd=getSystemService(NSD_SERVICE) as NsdManager;showHome();nsd.discoverServices("_http._tcp.",NsdManager.PROTOCOL_DNS_SD,listener)}
 private fun showHome(){root=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(30,24,30,24);setBackgroundColor(Color.BLACK)}
  root.addView(TextView(this).apply{text="CONTRONECT TV";textSize=32f;setTextColor(Color.WHITE);gravity=Gravity.CENTER})
  status=TextView(this).apply{text="Procurando celulares na mesma rede Wi-Fi...";textSize=18f;setTextColor(0xffb8c7e8.toInt());gravity=Gravity.CENTER;setPadding(0,18,0,18)};root.addView(status);setContentView(root)}
 private fun renderDevices(){status.text=if(discovered.isEmpty())"Nenhum celular encontrado. Abra Contronect Mobile e inicie a transmissão." else "Selecione seu celular:";while(root.childCount>2)root.removeViewAt(2)
  discovered.values.forEach{s->root.addView(Button(this).apply{text="CONECTAR: ${s.serviceName}";textSize=18f;setOnClickListener{openStream(s)}})}
 }
 private fun openStream(s:NsdServiceInfo){try{nsd.stopServiceDiscovery(listener)}catch(_:Exception){};web=WebView(this).apply{settings.javaScriptEnabled=false;webViewClient=WebViewClient();loadUrl("http://${s.host.hostAddress}:${s.port}/")};setContentView(web)}
 override fun onDestroy(){try{nsd.stopServiceDiscovery(listener)}catch(_:Exception){};web?.destroy();super.onDestroy()}
}