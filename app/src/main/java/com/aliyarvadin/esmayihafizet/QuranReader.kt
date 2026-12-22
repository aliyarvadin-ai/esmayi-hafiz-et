package com.aliyarvadin.esmayihafizet

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val surahNames = listOf(
"Fâtiha","Bakara","Âl-i İmrân","Nisâ","Mâide","En'âm","A'râf","Enfâl","Tevbe","Yûnus",
"Hûd","Yûsuf","Ra'd","İbrâhîm","Hicr","Nahl","İsrâ","Kehf","Meryem","Tâhâ",
"Enbiyâ","Hac","Mü'minûn","Nûr","Furkân","Şuarâ","Neml","Kasas","Ankebût","Rûm",
"Lokmân","Secde","Ahzâb","Sebe","Fâtır","Yâsîn","Sâffât","Sâd","Zümer","Mü'min",
"Fussilet","Şûrâ","Zuhruf","Duhân","Câsiye","Ahkâf","Muhammed","Fetih","Hucurât","Kâf",
"Zâriyât","Tûr","Necm","Kamer","Rahmân","Vâkıa","Hadîd","Mücâdele","Haşr","Mümtehine",
"Saff","Cuma","Münâfikûn","Teğâbün","Talâk","Tahrîm","Mülk","Kalem","Hâkka","Meâric",
"Nûh","Cin","Müzzemmil","Müddessir","Kıyâme","İnsan","Mürselât","Nebe","Nâziât","Abese",
"Tekvîr","İnfitâr","Mutaffifîn","İnşikâk","Bürûc","Târık","A'lâ","Gâşiye","Fecr","Beled",
"Şems","Leyl","Duhâ","İnşirâh","Tîn","Alak","Kadr","Beyyine","Zilzâl","Âdiyât",
"Kâria","Tekâsür","Asr","Hümeze","Fîl","Kureyş","Mâûn","Kevser","Kâfirûn","Nasr",
"Tebbet","İhlâs","Felak","Nâs"
)

@Composable
fun QuranReaderScreen(back: () -> Unit) {
    var selected by remember { mutableIntStateOf(1) }
    var expanded by remember { mutableStateOf(false) }
    var showReader by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF111714)).padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text("‹  ANA SAYFA", color = Color(0xFFC5A46D), modifier = Modifier.clickable { back() }.padding(vertical = 8.dp))
        Text("KUR’AN-I KERİM", color = Color(0xFFC5A46D), fontSize = 11.sp)
        Text("114 sure • Arapça metin ve Türkçe anlam", color = Color(0xFFF1EBDD), fontSize = 21.sp)
        Text("Sureyi seçerek ayetleri aç. İçerik internet bağlantısıyla yüklenir.", color = Color(0xFFB5B4A9), fontSize = 12.sp, modifier = Modifier.padding(top=6.dp,bottom=12.dp))
        Box {
            OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth()) {
                Text("%03d  •  %s".format(selected,surahNames[selected-1]),color=Color(0xFFF1EBDD))
            }
            DropdownMenu(expanded=expanded,onDismissRequest={expanded=false},modifier=Modifier.heightIn(max=440.dp).background(Color(0xFF202923))) {
                surahNames.forEachIndexed { index, name ->
                    DropdownMenuItem(
                        text={Text("%03d  %s".format(index+1,name),color=Color(0xFFF1EBDD))},
                        onClick={selected=index+1;expanded=false;showReader=true}
                    )
                }
            }
        }
        Button(onClick={showReader=true},modifier=Modifier.fillMaxWidth().padding(top=8.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFC5A46D))) {
            Text("SUREYİ OKU",color=Color(0xFF111714))
        }
        if(showReader) {
            AndroidView(
                modifier=Modifier.fillMaxSize().padding(top=10.dp),
                factory={context->WebView(context).apply{
                    settings.javaScriptEnabled=true
                    settings.domStorageEnabled=true
                    webViewClient=WebViewClient()
                    loadUrl("https://quranenc.com/tr/browse/turkish_shahin/$selected")
                }},
                update={view->
                    val expected="https://quranenc.com/tr/browse/turkish_shahin/$selected"
                    if(view.tag!=expected){view.tag=expected;view.loadUrl(expected)}
                }
            )
        } else {
            LazyColumn(Modifier.weight(1f).padding(top=12.dp)) {
                itemsIndexed(surahNames) { index,name ->
                    Card(
                        modifier=Modifier.fillMaxWidth().padding(vertical=3.dp).clickable{selected=index+1;showReader=true},
                        colors=CardDefaults.cardColors(containerColor=Color(0xFF202923)),
                        shape=RoundedCornerShape(12.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(13.dp),horizontalArrangement=Arrangement.SpaceBetween) {
                            Text("%03d".format(index+1),color=Color(0xFFC5A46D))
                            Text(name,color=Color(0xFFF1EBDD),modifier=Modifier.weight(1f).padding(start=12.dp))
                            Text(if(index<1)"Mekkî" else "Sure",color=Color(0xFFB5B4A9),fontSize=11.sp)
                        }
                    }
                }
                item { Text("Meal kaynağı: QuranEnc — Türkçe çeviri (Ali Özek ve diğerleri). Çeviri, Kur’an’ın Arapça aslının yerine geçmez. QuranEnc yeniden yayımlama koşulları ve sürüm bilgisi geçerlidir.",color=Color(0xFFB5B4A9),fontSize=10.sp,modifier=Modifier.padding(vertical=12.dp)) }
            }
        }
    }
}
