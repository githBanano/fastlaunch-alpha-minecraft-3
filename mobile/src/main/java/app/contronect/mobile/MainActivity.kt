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
  status=TextView(this).apply{text="1. Abra Contronect TV na televisão.\n2. Autorize a captura da tela.\n3. Escolha um jogo na lista.";setTextColor(-1);textSize=15f;setPadding(0,8,0,14)}
  root.addView(status)
  root.addView(Button(this).apply{text="AUTORIZAR CAPTURA DE TELA";setOnClickListener{val m=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager;startActivityForResult(m.createScreenCaptureIntent(),capture)}})
  root.addView(TextView(this).apply{text="APLICATIVOS DO CELULAR";setTextColor(0xff8ca7ff.toInt());setPadding(0,18,0,8)})
  val list=LinearLayout(this).apply{orientation=1}
  val pm=packageManager
  val apps=pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),PackageManager.MATCH_ALL).sortedBy{it.loadLabel(pm).toString().lowercase()}
  apps.forEach{app->
   val label=app.loadLabel(pm).toString()
   list.addView(Button(this).apply{gravity=Gravity.START or Gravity.CENTER_VERTICAL;text="  $label";setOnClickListener{val i=pm.getLaunchIntentForPackage(app.activityInfo.packageName);if(i!=null){status.text="Abrindo $label.";startActivity(i)}}})
  }
  root.addView(ScrollView(this).apply{addView(list)},LinearLayout.LayoutParams(-1,0,1f));setContentView(root)
 }
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==capture){status.text=if(resultCode==RESULT_OK)"Permissão de captura concedida. A transmissão de vídeo ainda precisa ser ligada ao receptor TV." else "Captura não autorizada."}}
}