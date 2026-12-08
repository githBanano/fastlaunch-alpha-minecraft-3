from pathlib import Path
p=Path("vendor/androidremote/app/src/main/kotlin/dev/haris/atvremote/MainActivity.kt")
s=p.read_text()
s=s.replace("import android.os.Bundle","""import android.os.Bundle
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp""")
old="""                    val screen by viewModel.screen.collectAsStateWithLifecycle()
                    when (val current = screen) {
                        is Screen.Devices -> DevicesScreen(viewModel)
                        is Screen.Pairing -> PairingScreen(viewModel, current)
                        is Screen.Remote -> RemoteScreen(viewModel, current.device)
                    }"""
new="""                    var connectionMethod by rememberSaveable { mutableStateOf<String?>(null) }
                    if (connectionMethod == null) {
                        ConnectionMethodScreen { connectionMethod = it }
                    } else {
                        val screen by viewModel.screen.collectAsStateWithLifecycle()
                        Column(Modifier.fillMaxSize()) {
                            Row(Modifier.fillMaxWidth().background(Color(0xFF111827)).padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("CONTRONECT  •  ${connectionMethod}", color = Color(0xFF74B7FF), fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { connectionMethod = null }) { Text("Trocar conexão") }
                            }
                            Box(Modifier.weight(1f)) {
                                when (val current = screen) {
                                    is Screen.Devices -> DevicesScreen(viewModel)
                                    is Screen.Pairing -> PairingScreen(viewModel, current)
                                    is Screen.Remote -> RemoteScreen(viewModel, current.device)
                                }
                            }
                        }
                    }"""
if old not in s: raise SystemExit("MainActivity target block not found")
s=s.replace(old,new)
s += """

@Composable
private fun ConnectionMethodScreen(onChoose: (String) -> Unit) {
    val context = LocalContext.current
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val caps = cm.getNetworkCapabilities(cm.activeNetwork)
    val ethernet = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
    Surface(Modifier.fillMaxSize(), color = Color(0xFF0B1220)) {
        Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("CONTRONECT", color = Color(0xFF74B7FF), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("Como você quer conectar?", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Escolha novamente sempre que abrir o Contronect.", color = Color(0xFFB7C4D6))
            ConnectionChoice("Wi-Fi automático", "Encontrar Android TVs na rede local", "Busca mDNS e conecta diretamente à TV.") { onChoose("Wi-Fi") }
            ConnectionChoice("IP manual", "Você informa o endereço da TV", "Na próxima tela, use Adicionar TV e digite o IP exibido nas configurações de rede da televisão.") { onChoose("IP manual") }
            ConnectionChoice("Cabo / Ethernet", if (ethernet) "Ethernet detectada no celular" else "Usar adaptador USB-C para Ethernet", "O celular e a TV precisam estar na mesma rede. Cabo USB comum não funciona como conexão remota.") { onChoose("Ethernet") }
            Spacer(Modifier.weight(1f))
            Text("Conexão local direta • Sem nuvem • Pareamento protegido por código na TV", color = Color(0xFF8FA3BC), fontSize = 12.sp)
        }
    }
}

@Composable
private fun ConnectionChoice(title: String, subtitle: String, detail: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color(0xFF172438), RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color(0xFF74B7FF), fontSize = 13.sp)
        Text(detail, color = Color(0xFFB7C4D6), fontSize = 12.sp)
    }
}
"""
p.write_text(s)
m=Path("vendor/androidremote/app/src/main/AndroidManifest.xml")
ms=m.read_text().replace('android:name=".MainActivity"','android:name=".MainActivity"\n            android:screenOrientation="landscape"')
m.write_text(ms)
st=Path("vendor/androidremote/app/src/main/res/values/strings.xml")
st.write_text('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <string name="app_name">Contronect</string>\n</resources>\n')

# Keep the Android compile SDK aligned with the stable SDK package installed by CI.
g=Path("vendor/androidremote/app/build.gradle.kts")
gs=g.read_text()
gs=gs.replace("compileSdk = 37\\n    compileSdkMinor = 1", "compileSdk = 36")
g.write_text(gs)
