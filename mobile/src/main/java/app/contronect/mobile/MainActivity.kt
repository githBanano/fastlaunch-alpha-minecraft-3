package app.contronect.mobile

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.projection.MediaProjectionManager
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import java.net.InetAddress

class MainActivity:Activity(){
 private enum class Stage{METHOD,CONNECT,APPS}
 private var stage=Stage.METHOD
 private var mode="Wi-Fi"
 private var host:String?=null
 private var port=45871
 private lateinit var root:LinearLayout
 private lateinit var nsd:NsdManager
 private val devices=linkedMapOf<String,NsdServiceInfo>()
 private val serviceType="_contronect._tcp."
 private var discovery:NsdManager.DiscoveryListener?=null
 private var selectedPackage:String?=null
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun panel(c:Int,r:Int)=GradientDrawable().apply{setColor(c);cornerRadius=dp(r).toFloat()}
 private fun txt(s:String,z:Float,c:Int,b:Boolean=false)=TextView(this).apply{text=s;textSize=z;setTextColor(c);if(b)typeface=Typeface.DEFAULT_BOLD}
 private fun button(s:String,click:()->Unit)=TextView(this).apply{text=s;textSize=15f;setTextColor(Color.WHITE);typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER;setPadding(dp(16),dp(15),dp(16),dp(15));background=panel(0xff293958.toInt(),14);isClickable=true;isFocusable=true;setOnClickListener{click()}}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;nsd=getSystemService(NSD_SERVICE) as NsdManager;showMethod()}
 private fun base(title:String,subtitle:String){root=LinearLayout(this).apply{orientation=1;setPadding(dp(24),dp(30),dp(24),dp(20));setBackgroundColor(0xff0a0e19.toInt())};root.addView(txt("CONTRONECT",12f,0xff8da8ff.toInt(),true));root.addView(txt(title,29f,Color.WHITE,true).apply{setPadding(0,dp(9),0,dp(5))});root.addView(txt(subtitle,14f,0xffaab5ca.toInt()).apply{setPadding(0,0,0,dp(22))});setContentView(root)}
 private fun showMethod(){stage=Stage.METHOD;base("Como deseja conectar?","Escolha como o celular vai se comunicar com a TV.")
  root.addView(button("Wi-Fi\nEncontrar a TV automaticamente"){mode="Wi-Fi";showConnect()})
  root.addView(button("Endereço IP\nInformar o endereço da TV manualmente"){mode="IP";showConnect()},LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(12)})
  root.addView(button("Cabo USB / rede cabeada\nConexão por rede USB ou Ethernet"){mode="Cabo";showConnect()},LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(12)})
  root.addView(txt("O Contronect TV precisa estar aberto na televisão.",13f,0xff7888a6.toInt()).apply{setPadding(0,dp(22),0,0)})
 }
 private fun showConnect(){stage=Stage.CONNECT;base("Conectar por $mode",when(mode){"Wi-Fi"->"Procurando TVs com Contronect na mesma rede.";"IP"->"Digite o IP exibido nas configurações do Contronect TV." ;else->"Conecte os aparelhos por USB tethering ou Ethernet e informe o IP da TV."})
  if(mode=="Wi-Fi"){
   val list=LinearLayout(this).apply{orientation=1};root.addView(txt("DISPOSITIVOS ENCONTRADOS",11f,0xff8da8ff.toInt(),true));root.addView(ScrollView(this).apply{addView(list)},LinearLayout.LayoutParams(-1,0,1f))
   val listener=object:NsdManager.DiscoveryListener{
    override fun onDiscoveryStarted(t:String){}
    override fun onServiceFound(s:NsdServiceInfo){if(s.serviceType.equals(serviceType,true))nsd.resolveService(s,object:NsdManager.ResolveListener{override fun onResolveFailed(x:NsdServiceInfo,e:Int){};override fun onServiceResolved(x:NsdServiceInfo){runOnUiThread{devices[x.serviceName]=x;list.removeAllViews();devices.values.forEach{d->list.addView(button(d.serviceName){host=d.host.hostAddress;port=d.port;stopDiscovery();showApps()})}}}})}
    override fun onServiceLost(s:NsdServiceInfo){runOnUiThread{devices.remove(s.serviceName);list.removeAllViews();devices.values.forEach{d->list.addView(button(d.serviceName){host=d.host.hostAddress;port=d.port;stopDiscovery();showApps()})}}}
    override fun onDiscoveryStopped(t:String){}
    override fun onStartDiscoveryFailed(t:String,e:Int){runOnUiThread{list.addView(txt("Falha na busca. Tente IP manual.",14f,Color.WHITE))}}
    override fun onStopDiscoveryFailed(t:String,e:Int){}
   };discovery=listener;nsd.discoverServices(serviceType,NsdManager.PROTOCOL_DNS_SD,listener)
   root.addView(button("ATUALIZAR BUSCA"){stopDiscovery();devices.clear();showConnect()})
  }else{
   val ip=EditText(this).apply{hint="Ex.: 192.168.1.50";setSingleLine();textSize=17f;setTextColor(Color.WHITE);setHintTextColor(0xff8995aa.toInt());setPadding(dp(14),dp(14),dp(14),dp(14));background=panel(0xff18243d.toInt(),12)}
   root.addView(ip)
   root.addView(button("CONECTAR À TV"){val value=ip.text.toString().trim();if(value.isBlank()){ip.error="Informe o IP da TV";return@button};host=value;port=45871;testConnection()})
  }
  root.addView(button("VOLTAR"){stopDiscovery();showMethod()},LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(12)})
 }
 private fun testConnection(){Thread{try{java.net.Socket().use{it.connect(java.net.InetSocketAddress(host,port),2500)};runOnUiThread{showApps()}}catch(e:Exception){runOnUiThread{Toast.makeText(this,"Não foi possível conectar à TV. Confira o IP e se o Contronect TV está aberto.",Toast.LENGTH_LONG).show()}}}.start()}
 private fun stopDiscovery(){try{discovery?.let{nsd.stopServiceDiscovery(it)}}catch(_:Exception){};discovery=null}
 private fun showApps(){stage=Stage.APPS;base("Escolha um aplicativo","A conexão com a TV está configurada. Escolha o que deseja transmitir.")
  root.addView(txt("APLICATIVOS INSTALADOS",11f,0xff8da8ff.toInt(),true))
  val list=LinearLayout(this).apply{orientation=1};val pm=packageManager
  val apps=pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),PackageManager.MATCH_ALL).filter{it.activityInfo.packageName!=packageName}.distinctBy{it.activityInfo.packageName}.sortedBy{it.loadLabel(pm).toString().lowercase()}
  apps.forEach{app->val row=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(12),dp(10),dp(12),dp(10));background=panel(0xff151d2d.toInt(),13);isClickable=true;setOnClickListener{selectedPackage=app.activityInfo.packageName;requestCaptureAndLaunch()}}
   row.addView(ImageView(this).apply{setImageDrawable(app.loadIcon(pm))},LinearLayout.LayoutParams(dp(42),dp(42)))
   row.addView(txt(app.loadLabel(pm).toString(),15f,Color.WHITE,true),LinearLayout.LayoutParams(0,-2,1f).apply{leftMargin=dp(12)})
   row.addView(txt("ABRIR ›",12f,0xff9db5ff.toInt(),true));list.addView(row,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(8)})}
  root.addView(ScrollView(this).apply{addView(list)},LinearLayout.LayoutParams(-1,0,1f));root.addView(button("TROCAR CONEXÃO"){showMethod()})
 }
 private fun requestCaptureAndLaunch(){val mgr=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager;startActivityForResult(mgr.createScreenCaptureIntent(),410)}
 @Deprecated("Deprecated in Android API")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==410&&resultCode==RESULT_OK&&data!=null){val i=Intent(this,CaptureService::class.java).putExtra("code",resultCode).putExtra("data",data).putExtra("host",host).putExtra("port",port);if(android.os.Build.VERSION.SDK_INT>=26)startForegroundService(i)else startService(i);packageManager.getLaunchIntentForPackage(selectedPackage!!)?.let{startActivity(it);Toast.makeText(this,"Transmitindo para a TV",Toast.LENGTH_SHORT).show()}}}
 override fun onDestroy(){stopDiscovery();super.onDestroy()}
}