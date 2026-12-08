package app.contronect.mobile
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.view.Gravity
import android.widget.*
class MainActivity:Activity(){
 private val capture=410
 private lateinit var status:TextView
 private lateinit var action:TextView
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun panel(c:Int,r:Int)=GradientDrawable().apply{setColor(c);cornerRadius=dp(r).toFloat()}
 private fun txt(s:String,z:Float,c:Int,b:Boolean=false)=TextView(this).apply{text=s;textSize=z;setTextColor(c);if(b)typeface=Typeface.DEFAULT_BOLD}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);showLibrary()}
 private fun showLibrary(){
  requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
  val root=LinearLayout(this).apply{orientation=1;setPadding(dp(22),dp(28),dp(22),dp(14));setBackgroundColor(0xff0a0e19.toInt())}
  root.addView(txt("CONTRONECT",13f,0xff8da8ff.toInt(),true))
  root.addView(txt("Sua biblioteca.",30f,Color.WHITE,true).apply{setPadding(0,dp(5),0,0)})
  root.addView(txt("Escolha o que quer jogar na TV.",14f,0xffaab5ca.toInt()).apply{setPadding(0,dp(3),0,dp(18))})
  val hero=LinearLayout(this).apply{orientation=1;setPadding(dp(18),dp(17),dp(18),dp(17));background=panel(0xff18243d.toInt(),20)}
  hero.addView(txt("SESSÃO COM A TV",11f,0xff9db5ff.toInt(),true))
  hero.addView(txt("Transforme seu celular\nem um console.",21f,Color.WHITE,true).apply{setPadding(0,dp(8),0,dp(5))})
  status=txt("TV e celular precisam estar na mesma rede Wi-Fi.",13f,0xffc2cce0.toInt());hero.addView(status)
  action=txt("INICIAR TRANSMISSÃO",14f,Color.WHITE,true).apply{gravity=Gravity.CENTER;setPadding(dp(15),dp(13),dp(15),dp(13));background=panel(0xff526fff.toInt(),13);setOnClickListener{val mgr=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager;startActivityForResult(mgr.createScreenCaptureIntent(),capture)}}
  hero.addView(action,LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(14)});root.addView(hero)
  root.addView(txt("SEUS APLICATIVOS",12f,0xff8da8ff.toInt(),true).apply{setPadding(dp(2),dp(22),0,dp(9))})
  val list=LinearLayout(this).apply{orientation=1};val pm=packageManager
  val apps=pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),PackageManager.MATCH_ALL).filter{it.activityInfo.packageName!=packageName}.distinctBy{it.activityInfo.packageName}.sortedBy{it.loadLabel(pm).toString().lowercase()}
  apps.forEach{app->
   val row=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(12),dp(10),dp(12),dp(10));background=panel(0xff151d2d.toInt(),14);isClickable=true;isFocusable=true;setOnClickListener{pm.getLaunchIntentForPackage(app.activityInfo.packageName)?.let{status.text="Abrindo ${app.loadLabel(pm)}.";startActivity(it)}}}
   row.addView(ImageView(this).apply{setImageDrawable(app.loadIcon(pm));scaleType=ImageView.ScaleType.FIT_CENTER},LinearLayout.LayoutParams(dp(42),dp(42)))
   row.addView(txt(app.loadLabel(pm).toString(),15f,Color.WHITE,true),LinearLayout.LayoutParams(0,-2,1f).apply{leftMargin=dp(12)})
   row.addView(txt("›",25f,0xff8295c1.toInt()))
   list.addView(row,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(7)})
  }
  if(apps.isEmpty())list.addView(txt("Nenhum aplicativo encontrado.",14f,0xffaab5ca.toInt()))
  root.addView(ScrollView(this).apply{addView(list)},LinearLayout.LayoutParams(-1,0,1f));setContentView(root)
 }
 @Deprecated("Deprecated in Android API")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==capture&&resultCode==RESULT_OK&&data!=null){val i=Intent(this,CaptureService::class.java).putExtra("code",resultCode).putExtra("data",data);if(android.os.Build.VERSION.SDK_INT>=26)startForegroundService(i)else startService(i);status.text="Transmissão ativa. Abra Contronect TV para conectar.";action.text="TRANSMISSÃO INICIADA"}else if(requestCode==capture)status.text="Autorização de captura cancelada."}
}