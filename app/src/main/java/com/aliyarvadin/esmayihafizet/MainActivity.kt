package com.aliyarvadin.esmayihafizet

import android.os.Bundle
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green = Color(0xFF073B32)
private val Dark = Color(0xFF052B25)
private val Gold = Color(0xFFE2B85B)
private val Ivory = Color(0xFFF7F0DF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(5,43,37)
        window.navigationBarColor = android.graphics.Color.rgb(5,43,37)
        setContent { EsmaApp() }
    }
}

data class Question(val text:String, val options:List<String>, val answer:Int, val note:String)
private val questions = listOf(
 Question("Kur’an-ı Kerim’in ilk suresi hangisidir?", listOf("Bakara","Fâtiha","İhlâs","Nâs"),1,"Fâtiha suresi Mushaf’ın ilk suresidir."),
 Question("İslam’ın şartı kaçtır?", listOf("Dört","Beş","Altı","Yedi"),1,"İslam’ın beş şartı vardır."),
 Question("Son peygamber kimdir?", listOf("Hz. İsa","Hz. Musa","Hz. Muhammed","Hz. İbrahim"),2,"İslam inancına göre son peygamber Hz. Muhammed’dir."),
 Question("Kur’an hangi ayda indirilmeye başlanmıştır?", listOf("Muharrem","Recep","Ramazan","Şevval"),2,"Kur’an’ın indirilmeye başlanması Ramazan ayındadır."),
 Question("Günde kaç vakit namaz farzdır?", listOf("Üç","Dört","Beş","Altı"),2,"Müslümanlara beş vakit namaz farzdır.")
)

@Composable fun EsmaApp() {
 var page by remember { mutableStateOf("home") }
 var name by remember { mutableStateOf("Misafir") }
 var score by remember { mutableIntStateOf(0) }
 var index by remember { mutableIntStateOf(0) }
 var choice by remember { mutableIntStateOf(-1) }
 var checked by remember { mutableStateOf(false) }
 MaterialTheme(colorScheme = darkColorScheme(primary=Gold, secondary=Gold, background=Dark, surface=Green, onPrimary=Dark, onSecondary=Dark, onBackground=Ivory, onSurface=Ivory)) {
  Surface(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), color=Dark) {
   when(page) {
    "quiz" -> QuizPage(questions[index % questions.size], index+1, score, choice, checked,
      { if(!checked) choice=it },
      { if(!checked && choice>=0) { checked=true; if(choice==questions[index % questions.size].answer) { score+=10; ToneGenerator(AudioManager.STREAM_MUSIC,80).startTone(ToneGenerator.TONE_PROP_ACK,180) } else { ToneGenerator(AudioManager.STREAM_MUSIC,70).startTone(ToneGenerator.TONE_PROP_NACK,220) } } },
      { index++; choice=-1; checked=false }, { page="home" })
    "profile" -> ProfilePage(name, score, { name=it }, { page="home" })
    "soon" -> CenterPage("Bu bölüm hazırlanıyor", "Yeni içerikler sırayla eklenecek.") { page="home" }
    else -> HomePage(name, score, { page="quiz" }, { page="profile" }, { page="soon" })
   }
  }
 }
}

@Composable fun HomePage(name:String, score:Int, quiz:()->Unit, profile:()->Unit, soon:()->Unit) {
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
   Column { Text("BİRİLİM MEDRESE", color=Gold, fontSize=13.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp); Text("İlimle güzelleşen bir yolculuk", color=Ivory.copy(.7f), fontSize=12.sp) }
   Text("✦", color=Gold, fontSize=32.sp)
  }
  Spacer(Modifier.height(26.dp))
  Card(colors=CardDefaults.cardColors(containerColor=Green), shape=RoundedCornerShape(24.dp)) {
   Column(Modifier.fillMaxWidth().padding(22.dp)) {
    Text("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", color=Gold, fontSize=23.sp)
    Spacer(Modifier.height(14.dp))
    Text("İlim yolculuğuna hoş geldin", color=Ivory, fontSize=23.sp, fontWeight=FontWeight.Bold)
    Text("Oku, anla, öğren ve hayatına taşı.", color=Ivory.copy(.75f), modifier=Modifier.padding(top=8.dp))
    Spacer(Modifier.height(18.dp))
    Row(horizontalArrangement=Arrangement.spacedBy(9.dp)) { Pill("PUAN",score.toString()); Pill("SERİ","0 gün"); Pill("SEVİYE","1") }
   }
  }
  Spacer(Modifier.height(24.dp))
  Text("YOLCULUĞUN", color=Gold, fontSize=12.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
  Spacer(Modifier.height(10.dp))
  Tile("📖","İlim Medresesi","İslami bilgi sorularını cevapla",quiz)
  Tile("🌙","Hafızlık Odası","Sureleri ve ayetleri ezberle",soon)
  Tile("🕌","30 Cüz Yolculuğu","Hafızlık haritanda ilerle",soon)
  Tile("🌿","Maneviyat Bahçesi","Günlük dua ve güzel alışkanlıklar",soon)
  Tile("🏅","Başarılarım","Rozetlerini ve gelişimini gör",soon)
  Tile("⚖️","Mezhepler ve Fıkıh","Hanefî, Şâfiî, Mâlikî ve Hanbelî hükümleri",soon)
  Tile("🕌","İbadet Rehberi","Abdest, namaz, oruç, zekât ve hac",soon)
  Tile("📜","Hadis ve Sünnet","Hadis kavramları ve güzel ahlak",soon)
  Tile("🌙","Peygamberler Tarihi","Peygamberlerin hayatı ve kıssalar",soon)
  Tile("🏛️","Siyer ve İslam Tarihi","Asr-ı saadet ve İslam medeniyeti",soon)
  Tile("🤝","Sahabe","Örnek şahsiyetler ve hayatları",soon)
  Tile("✨","Esmaül Hüsna","Allah’ın güzel isimleri",soon)
  Tile("🤲","Dua ve Sureler","Okunuş, anlam ve tekrar",soon)
  Tile("🌿","Ahlak ve Adap","Kul hakkı ve günlük hayat",soon)
  OutlinedButton(onClick=profile, modifier=Modifier.fillMaxWidth().padding(top=12.dp), colors=ButtonDefaults.outlinedButtonColors(contentColor=Gold)) { Text("PROFİLİM · $name") }
  Text("İlim, sabır ve güzel niyetle…", color=Gold.copy(.75f), modifier=Modifier.align(Alignment.CenterHorizontally).padding(top=18.dp))
 }
}
@Composable fun Pill(label:String,value:String) {
 Column(Modifier.background(Dark, RoundedCornerShape(12.dp)).padding(horizontal=13.dp, vertical=9.dp)) {
  Text(label,color=Gold,fontSize=9.sp,fontWeight=FontWeight.Bold); Text(value,color=Ivory,fontSize=16.sp,fontWeight=FontWeight.Bold)
 }
}
@Composable fun Tile(icon:String,title:String,sub:String,action:()->Unit) {
 Card(Modifier.fillMaxWidth().padding(vertical=5.dp).clickable { action() }, colors=CardDefaults.cardColors(containerColor=Green), shape=RoundedCornerShape(15.dp)) {
  Row(Modifier.padding(15.dp), verticalAlignment=Alignment.CenterVertically) {
   Text(icon,fontSize=25.sp); Spacer(Modifier.width(13.dp))
   Column(Modifier.weight(1f)) { Text(title,color=Ivory,fontWeight=FontWeight.Bold,fontSize=16.sp); Text(sub,color=Ivory.copy(.65f),fontSize=12.sp) }
   Text("›",color=Gold,fontSize=28.sp)
  }
 }
}
@Composable fun QuizPage(q:Question,number:Int,score:Int,choice:Int,checked:Boolean,onChoice:(Int)->Unit,onCheck:()->Unit,onNext:()->Unit,onBack:()->Unit) {
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
  Text("‹  ANA SAYFA",color=Gold,modifier=Modifier.clickable { onBack() })
  Spacer(Modifier.height(22.dp)); Text("İLİM MEDRESESİ",color=Gold,fontSize=12.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
  Text("Soru $number · $score puan",color=Ivory.copy(.7f)); Spacer(Modifier.height(18.dp))
  Card(colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(20.dp)) { Text(q.text,color=Ivory,fontSize=22.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(22.dp)) }
  Spacer(Modifier.height(14.dp))
  q.options.forEachIndexed { i,opt ->
   Card(Modifier.fillMaxWidth().padding(vertical=5.dp).clickable { onChoice(i) },colors=CardDefaults.cardColors(containerColor=if(choice==i) Gold.copy(.22f) else Green),shape=RoundedCornerShape(13.dp)) {
    Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically) { Text("${'A'+i}",color=Gold,fontWeight=FontWeight.Bold); Spacer(Modifier.width(12.dp)); Text(opt,color=Ivory) }
   }
  }
  if(checked) {
   val correct=choice==q.answer
   Text(if(correct) "✓ Tebrikler, doğru cevap!" else "Doğru cevap: ${q.options[q.answer]}",color=if(correct) Gold else Color(0xFFFFB4A9),fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=12.dp))
   Text(q.note,color=Ivory.copy(.8f),modifier=Modifier.padding(top=6.dp))
   Button(onClick=onNext,modifier=Modifier.fillMaxWidth().padding(top=12.dp)) { Text("SONRAKİ SORU") }
  } else Button(onClick=onCheck,enabled=choice>=0,modifier=Modifier.fillMaxWidth().padding(top=14.dp)) { Text("CEVABI KONTROL ET") }
 }
}
@Composable fun ProfilePage(name:String,score:Int,onName:(String)->Unit,onBack:()->Unit) {
 var draft by remember(name) { mutableStateOf(name) }
 Column(Modifier.fillMaxSize().padding(20.dp)) {
  Text("‹ GERİ",color=Gold,modifier=Modifier.clickable { onBack() }); Spacer(Modifier.height(25.dp))
  Text("OYUNCU PROFİLİ",color=Gold,fontWeight=FontWeight.Bold)
  Text("Yolculuğundaki adını belirle",color=Ivory,fontSize=22.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(vertical=18.dp))
  OutlinedTextField(value=draft,onValueChange={draft=it},label={Text("Adın")},singleLine=true)
  Button(onClick={onName(draft.ifBlank { "Misafir" });onBack()},modifier=Modifier.fillMaxWidth().padding(top=14.dp)) { Text("KAYDET") }
  Text("Toplam puan: $score",color=Gold,modifier=Modifier.padding(top=24.dp))
 }
}
@Composable fun CenterPage(title:String,subtitle:String,onBack:()->Unit) {
 val topics = listOf("Hanefî, Şâfiî, Mâlikî ve Hanbelî mezhepleri","Abdest, namaz, oruç, zekât ve hac hükümleri","Kur’an sureleri ve temel kavramlar","Hadis ve sünnet bilgisi","Peygamberler tarihi ve siyer","Sahabe hayatları","Esmaül Hüsna ve dualar","Ahlak, adap ve kul hakkı")
 Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp)) {
  Text("‹ ANA SAYFA",color=Gold,modifier=Modifier.clickable { onBack() })
  Text(title,color=Gold,fontSize=21.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=20.dp))
  Text("Bu bölümün öğrenme başlıkları",color=Ivory,fontSize=19.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(vertical=12.dp))
  topics.forEachIndexed { i, item -> Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(14.dp)){Text((i+1).toString()+".  "+item,color=Ivory,modifier=Modifier.padding(15.dp))} }
  Text("Ders metinleri ve kaynaklı soru havuzu bu alanlara sırayla eklenecek.",color=Ivory.copy(.7f),modifier=Modifier.padding(vertical=12.dp))
  Button(onClick=onBack,modifier=Modifier.fillMaxWidth()) { Text("ANA SAYFAYA DÖN") }
 }
}