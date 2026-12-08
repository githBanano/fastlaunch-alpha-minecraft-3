package app.contronect.tv
import android.app.Activity
import android.os.Bundle
import android.content.pm.ActivityInfo
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.view.Gravity
import android.widget.*
import java.io.*
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.Executors

class MainActivity:Activity(){
 private val port=45871
 private val serviceType="_contronect._tcp."
 private var server:ServerSocket?=null
 private var nsd:NsdManager?=null
 private var registration:NsdManager.RegistrationListener?=null
 private val pool=Executors.newCachedThreadPool()
 private lateinit var status:TextView
 private lateinit var image:ImageView
 private lateinit var image:ImageView
 private fun txt(s:String,z:Float,c:Int,b:Boolean=false)=TextView(this).apply{text=s;textSize=z;setTextColor(c);if(b)typeface=Typeface.DEFAULT_BOLD}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;home();startReceiver()}
 private fun home(){image=ImageView(this).apply{scaleType=ImageView.ScaleType.FIT_CENTER};val root=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(35,20,35,20);setBackgroundColor(0xff0a0e19.toInt())};root.addView(txt("CONTRONECT TV",13f,0xff8da8ff.toInt(),true));root.addView(txt("Pronto para conectar",30f,Color.WHITE,true).apply{setPadding(0,12,0,8)});status=txt("Abra o Contronect no celular e escolha Wi-Fi ou IP.",16f,0xffaab5ca.toInt());root.addView(status);root.addView(txt("IP DA TV: ${localIp()}:$port",15f,0xff9db5ff.toInt(),true).apply{setPadding(0,18,0,0)});setContentView(root)}
 private fun localIp():String{try{java.util.Collections.list(java.net.NetworkInterface.getNetworkInterfaces()).forEach{ni->java.util.Collections.list(ni.inetAddresses).forEach{a->if(!a.isLoopbackAddress&&a is java.net.Inet4Address)return a.hostAddress?: "—"}}}catch(_:Exception){};return "Consulte o roteador"}
 private fun startReceiver(){pool.execute{try{server=ServerSocket(port);advertise();while(!isFinishing){val s=server!!.accept();pool.execute{receive(s)}}}catch(_:Exception){runOnUiThread{status.text="Falha ao iniciar receptor na porta $port"}}}}
 private fun advertise(){nsd=getSystemService(NSD_SERVICE) as NsdManager;val info=NsdServiceInfo().apply{serviceName="Contronect-TV";serviceType=this@MainActivity.serviceType;setPort(port)};registration=object:NsdManager.RegistrationListener{override fun onServiceRegistered(s:NsdServiceInfo){};override fun onRegistrationFailed(s:NsdServiceInfo,e:Int){};override fun onServiceUnregistered(s:NsdServiceInfo){};override fun onUnregistrationFailed(s:NsdServiceInfo,e:Int){}};nsd?.registerService(info,NsdManager.PROTOCOL_DNS_SD,registration)}
 private fun receive(socket:Socket){try{socket.use{s->val input=DataInputStream(BufferedInputStream(s.getInputStream()));runOnUiThread{status.text="Celular conectado — recebendo transmissão"};while(!s.isClosed){val size=try{input.readInt()}catch(_:EOFException){break};if(size<=0||size>8_000_000)break;val bytes=ByteArray(size);input.readFully(bytes);val bmp=BitmapFactory.decodeByteArray(bytes,0,bytes.size)?:continue;runOnUiThread{showFrame(bmp)}}}}catch(_:Exception){runOnUiThread{status.text="Aguardando o celular…"}}}
 private fun showFrame(bmp:android.graphics.Bitmap){if(image.parent==null){val frame=LinearLayout(this).apply{setBackgroundColor(Color.BLACK);addView(image,LinearLayout.LayoutParams(-1,-1))};setContentView(frame)};image.setImageBitmap(bmp)}
 override fun onDestroy(){try{registration?.let{nsd?.unregisterService(it)}}catch(_:Exception){};try{server?.close()}catch(_:Exception){};pool.shutdownNow();super.onDestroy()}
}