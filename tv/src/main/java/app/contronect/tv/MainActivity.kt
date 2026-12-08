package app.contronect.tv
import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import android.graphics.Color
import java.net.NetworkInterface
class MainActivity:Activity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
  val root=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setBackgroundColor(Color.BLACK);setPadding(32,24,32,24)}
  root.addView(TextView(this).apply{text="CONTRONECT TV";textSize=32f;setTextColor(Color.WHITE);gravity=Gravity.CENTER})
  root.addView(TextView(this).apply{text="Receptor instalado";textSize=21f;setTextColor(0xff9fb4ff.toInt());gravity=Gravity.CENTER;setPadding(0,18,0,8)})
  root.addView(TextView(this).apply{text="Celular e TV devem estar na mesma rede Wi-Fi.\nEste APK é a base inicial do receptor; a recepção de vídeo e o pareamento ainda não estão implementados.";textSize=17f;setTextColor(Color.LTGRAY);gravity=Gravity.CENTER})
  root.addView(TextView(this).apply{text="IP local da TV: ${localIp()}";textSize=22f;setTextColor(Color.WHITE);gravity=Gravity.CENTER;setPadding(0,24,0,0)})
  setContentView(root)
 }
 private fun localIp():String=try{NetworkInterface.getNetworkInterfaces().toList().flatMap{it.inetAddresses.toList()}.first{!it.isLoopbackAddress&&it.hostAddress?.contains(':')==false}.hostAddress?:"Não encontrado"}catch(_:Exception){"Não encontrado"}
}