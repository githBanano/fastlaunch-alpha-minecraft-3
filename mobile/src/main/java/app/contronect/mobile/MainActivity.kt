package app.contronect.mobile
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import android.graphics.Typeface
class MainActivity:Activity(){
 private val capture=410
 private lateinit var status:TextView
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);library()}
 private fun library(){
  requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
  val root=LinearLayout(this).apply{orientation=1;setPadding(24,32,24,20);setBackgroundColor(0xff101522.toInt())}
  root.addView(TextView(this).apply{text="CONTRONECT";textSize=28f;setTextColor(-1);typeface=Typeface.DEFAULT_BOLD})
  root.addView(TextView(this).apply{text="Seu celular, seu console de duas telas";textSize=15f;setTextColor(0xffaab5ca.toInt());setPadding(0,4,0,16)})
  status=TextView(this).apply{text="1. Mantenha a TV e o celular no mesmo Wi-Fi.\n2. Toque em transmitir e autorize a captura.\n3. Na TV, selecione seu celular.";setTextColor(-1);textSize=15f;setPadding(0,8,0,14)};root.addView(status)
  root.addView(Button(this).apply{text="INICIAR TRANSMISSÃO";setOnClickListener{val m=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager;startActivityForResult(m.createScreenCaptureIntent(),capture)}})
  root.addView(TextView(this).apply{text="APLICATIVOS DO CELULAR";setTextColor(0xff8ca7ff.toInt());setPadding(0,18,0,8)})
  val list=LinearLayout(this).apply{orientation=1};val pm=packageManager
  val apps=pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),PackageManager.MATCH_ALL).sortedBy{it.loadLabel(pm).toString().lowercase()}
  apps.forEach{app->val label=app.loadLabel(pm).toString();list.addView(Button(this).apply{gravity=Gravity.START or Gravity.CENTER_VERTICAL;text="  $label";setOnClickListener{val i=pm.getLaunchIntentForPackage(app.activityInfo.packageName);if(i!=null){status.text="Abrindo $label. A captura continua em segundo plano.";startActivity(i)}}})}
  root.addView(ScrollView(this).apply{addView(list)},LinearLayout.LayoutParams(-1,0,1f));setContentView(root)
 }
 @Deprecated("Deprecated in Android API")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==capture&&resultCode==RESULT_OK&&data!=null){val i=Intent(this,CaptureService::class.java).putExtra("code",resultCode).putExtra("data",data);if(android.os.Build.VERSION.SDK_INT>=26)startForegroundService(i) else startService(i);status.text="Transmitindo! Na TV, abra Contronect TV e escolha este celular."}else if(requestCode==capture)status.text="Você cancelou a autorização de captura."}
}