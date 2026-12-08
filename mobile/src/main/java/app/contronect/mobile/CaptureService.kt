package app.contronect.mobile
import android.app.*
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.*
import android.media.ImageReader
import android.media.projection.*
import android.os.*
import java.io.*
import java.net.Socket
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference

class CaptureService:Service(){
 private var projection:MediaProjection?=null
 private var reader:ImageReader?=null
 private var display:VirtualDisplay?=null
 private val latest=AtomicReference<ByteArray?>()
 @Volatile private var active=true
 private val pool=Executors.newSingleThreadExecutor()
 override fun onStartCommand(i:Intent?,flags:Int,startId:Int):Int{
  notification()
  val code=i?.getIntExtra("code",Activity.RESULT_CANCELED)?:Activity.RESULT_CANCELED
  @Suppress("DEPRECATION") val data=i?.getParcelableExtra<Intent>("data")
  val host=i?.getStringExtra("host")?:run{stopSelf();return START_NOT_STICKY}
  val port=i.getIntExtra("port",45871)
  if(data==null){stopSelf();return START_NOT_STICKY}
  projection=(getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager).getMediaProjection(code,data)
  val dm=resources.displayMetrics;val w=dm.widthPixels.coerceAtMost(1280);val h=(w.toFloat()*dm.heightPixels/dm.widthPixels).toInt()
  reader=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,3)
  reader?.setOnImageAvailableListener({src->val image=src.acquireLatestImage()?:return@setOnImageAvailableListener;try{val p=image.planes[0];val bmp=Bitmap.createBitmap(p.rowStride/p.pixelStride,image.height,Bitmap.Config.ARGB_8888);bmp.copyPixelsFromBuffer(p.buffer);val crop=Bitmap.createBitmap(bmp,0,0,w.coerceAtMost(bmp.width),h.coerceAtMost(bmp.height));val out=ByteArrayOutputStream();crop.compress(Bitmap.CompressFormat.JPEG,55,out);latest.set(out.toByteArray());bmp.recycle();crop.recycle()}catch(_:Exception){}finally{image.close()}},Handler(Looper.getMainLooper()))
  display=projection?.createVirtualDisplay("Contronect",w,h,dm.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader?.surface,null,null)
  projection?.registerCallback(object:MediaProjection.Callback(){override fun onStop(){stopSelf()}},Handler(Looper.getMainLooper()))
  pool.execute{sendFrames(host,port)}
  return START_NOT_STICKY
 }
 private fun notification(){val id="contronect";if(Build.VERSION.SDK_INT>=26)getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(id,"Contronect",NotificationManager.IMPORTANCE_LOW));val b=if(Build.VERSION.SDK_INT>=26)Notification.Builder(this,id)else Notification.Builder(this);startForeground(15,b.setContentTitle("Contronect ativo").setContentText("Transmitindo a tela para a TV").setSmallIcon(android.R.drawable.presence_video_online).build())}
 private fun sendFrames(host:String,port:Int){try{Socket(host,port).use{s->val out=DataOutputStream(BufferedOutputStream(s.getOutputStream()));while(active){val frame=latest.get();if(frame!=null){out.writeInt(frame.size);out.write(frame);out.flush()};Thread.sleep(70)}}}catch(_:Exception){stopSelf()}}
 override fun onDestroy(){active=false;display?.release();reader?.close();projection?.stop();pool.shutdownNow();super.onDestroy()}
 override fun onBind(i:Intent?)=null
}