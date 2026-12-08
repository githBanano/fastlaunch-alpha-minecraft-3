package app.contronect.mobile
import android.app.*
import android.content.*
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.*
import android.media.ImageReader
import android.media.projection.*
import android.net.nsd.*
import android.os.*
import java.io.*
import java.net.*
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference

class CaptureService:Service(){
 private var projection:MediaProjection?=null
 private var reader:ImageReader?=null
 private var display:VirtualDisplay?=null
 private var server:ServerSocket?=null
 private var nsd:NsdManager?=null
 private var registration:NsdManager.RegistrationListener?=null
 private val frame=AtomicReference<ByteArray?>()
 @Volatile private var active=true
 private val pool=Executors.newCachedThreadPool()
 override fun onStartCommand(i:Intent?,flags:Int,startId:Int):Int{
  createNotification()
  val code=i?.getIntExtra("code",Activity.RESULT_CANCELED)?:Activity.RESULT_CANCELED
  @Suppress("DEPRECATION") val data=i?.getParcelableExtra<Intent>("data")
  if(data==null){stopSelf();return START_NOT_STICKY}
  val mgr=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
  projection=mgr.getMediaProjection(code,data)
  val metrics=resources.displayMetrics
  val w=metrics.widthPixels.coerceAtMost(1280);val h=(w.toFloat()*metrics.heightPixels/metrics.widthPixels).toInt();val dpi=metrics.densityDpi
  reader=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,3)
  reader?.setOnImageAvailableListener({src->
   val image=src.acquireLatestImage()?:return@setOnImageAvailableListener
   try{
    val plane=image.planes[0];val raw=Bitmap.createBitmap(plane.rowStride/plane.pixelStride,image.height,Bitmap.Config.ARGB_8888)
    raw.copyPixelsFromBuffer(plane.buffer)
    val crop=Bitmap.createBitmap(raw,0,0,w.coerceAtMost(raw.width),h.coerceAtMost(raw.height))
    val out=ByteArrayOutputStream();crop.compress(Bitmap.CompressFormat.JPEG,55,out);frame.set(out.toByteArray())
    raw.recycle();crop.recycle()
   }catch(_:Exception){}finally{image.close()}
  },Handler(Looper.getMainLooper()))
  display=projection?.createVirtualDisplay("ContronectCapture",w,h,dpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader?.surface,null,null)
  projection?.registerCallback(object:MediaProjection.Callback(){override fun onStop(){stopSelf()}},Handler(Looper.getMainLooper()))
  startServer();return START_NOT_STICKY
 }
 private fun createNotification(){
  val channel="contronect_capture"
  if(Build.VERSION.SDK_INT>=26)getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(channel,"Contronect",NotificationManager.IMPORTANCE_LOW))
  val builder=if(Build.VERSION.SDK_INT>=26)Notification.Builder(this,channel) else Notification.Builder(this)
  startForeground(15,builder.setContentTitle("Contronect transmitindo").setContentText("Compartilhando a tela na rede local").setSmallIcon(android.R.drawable.presence_video_online).build())
 }
 private fun startServer(){pool.execute{try{server=ServerSocket(0);publish(server!!.localPort);while(active){val s=server!!.accept();pool.execute{serve(s)}}}catch(_:Exception){stopSelf()}}}
 private fun publish(port:Int){
  nsd=getSystemService(NSD_SERVICE) as NsdManager
  val info=NsdServiceInfo().apply{serviceName="Contronect-${Build.MODEL.take(12)}";serviceType="_contronect._tcp.";setPort(port)}
  registration=object:NsdManager.RegistrationListener{
   override fun onServiceRegistered(s:NsdServiceInfo){}
   override fun onRegistrationFailed(s:NsdServiceInfo,e:Int){}
   override fun onServiceUnregistered(s:NsdServiceInfo){}
   override fun onUnregistrationFailed(s:NsdServiceInfo,e:Int){}
  };nsd?.registerService(info,NsdManager.PROTOCOL_DNS_SD,registration)
 }
 private fun serve(s:Socket){
  try{
   val input=BufferedReader(InputStreamReader(s.getInputStream()));val request=input.readLine()?:return
   while(input.readLine()?.isNotEmpty()==true){}
   val path=request.split(" ").getOrNull(1)?: "/";val out=s.getOutputStream()
   if(path=="/"){val html="<html><body style='margin:0;background:black'><img style='width:100vw;height:100vh;object-fit:contain' src='/stream'></body></html>".toByteArray();out.write("HTTP/1.1 200 OK\r\nContent-Type: text/html\r\nContent-Length: ${html.size}\r\nConnection: close\r\n\r\n".toByteArray());out.write(html)}
   else if(path=="/stream"){out.write("HTTP/1.1 200 OK\r\nCache-Control: no-cache\r\nConnection: close\r\nContent-Type: multipart/x-mixed-replace; boundary=frame\r\n\r\n".toByteArray());while(active&&!s.isClosed){val bytes=frame.get();if(bytes!=null){out.write("--frame\r\nContent-Type: image/jpeg\r\nContent-Length: ${bytes.size}\r\n\r\n".toByteArray());out.write(bytes);out.write("\r\n".toByteArray());out.flush()};Thread.sleep(100)}}
   else out.write("HTTP/1.1 404 Not Found\r\nContent-Length:0\r\n\r\n".toByteArray())
  }catch(_:Exception){}finally{try{s.close()}catch(_:Exception){}}
 }
 override fun onDestroy(){active=false;try{registration?.let{nsd?.unregisterService(it)}}catch(_:Exception){};try{server?.close()}catch(_:Exception){};display?.release();reader?.close();projection?.stop();pool.shutdownNow();super.onDestroy()}
 override fun onBind(i:Intent?)=null
}