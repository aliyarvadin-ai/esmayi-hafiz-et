package com.aliyarvadin.esmayihafizet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private data class BukhariEntry(val number:Int,val book:Int,val bookTitle:String,val text:String)

private suspend fun loadBukhariSelection():List<BukhariEntry> = withContext(Dispatchers.IO) {
    val connection = (URL("https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/tur-bukhari.min.json").openConnection() as HttpURLConnection).apply {
        connectTimeout=20000
        readTimeout=45000
        requestMethod="GET"
        setRequestProperty("User-Agent","BirIlimMedrese/2.0")
    }
    try {
        val body=connection.inputStream.bufferedReader(Charsets.UTF_8).use{it.readText()}
        val root=JSONObject(body)
        val sections=root.getJSONObject("metadata").getJSONObject("sections")
        val all=root.getJSONArray("hadiths")
        val out=ArrayList<BukhariEntry>(700)
        for(i in 0 until all.length()) {
            val item=all.getJSONObject(i)
            val number=item.optInt("hadithnumber",0)
            if(number in 1..700) {
                val reference=item.optJSONObject("reference")
                val book=reference?.optInt("book",0) ?: 0
                val title=sections.optString(book.toString(),"Kitap $book")
                val text=item.optString("text","").trim()
                if(text.isNotBlank()) out.add(BukhariEntry(number,book,title,text))
            }
        }
        out.sortedBy{it.number}.take(700)
    } finally {
        connection.disconnect()
    }
}

@Composable
fun HadithLibraryScreen(back:()->Unit) {
    var entries by remember{mutableStateOf(emptyList<BukhariEntry>())}
    var loading by remember{mutableStateOf(true)}
    var error by remember{mutableStateOf("")}
    var query by remember{mutableStateOf("")}
    var expanded by remember{mutableIntStateOf(-1)}
    var reloadKey by remember{mutableIntStateOf(0)}
    LaunchedEffect(reloadKey) {
        try {
            entries=loadBukhariSelection()
            if(entries.size<600) error="Kaynak 1–700 numara aralığında ${entries.size} kayıt döndürdü; eksik numaralar veri kaynağında bulunmuyor."
        } catch(e:Exception) {
            error="Hadis verisi yüklenemedi. İnternet bağlantısını kontrol edip tekrar deneyebilirsin."
        } finally { loading=false }
    }
    val filtered=remember(entries,query) {
        if(query.isBlank()) entries else entries.filter {
            it.number.toString().contains(query) || it.text.contains(query,true) || it.bookTitle.contains(query,true)
        }
    }
    Column(Modifier.fillMaxSize().background(Color(0xFF111714)).padding(horizontal=14.dp,vertical=8.dp)) {
        Text("‹  ANA SAYFA",color=Color(0xFFC5A46D),modifier=Modifier.clickable{back()}.padding(vertical=8.dp))
        Text("SAHİH-İ BUHÂRÎ",color=Color(0xFFC5A46D),fontSize=11.sp)
        Text("Hadis kütüphanesi",color=Color(0xFFF1EBDD),fontSize=24.sp)
        Text("İlk 700 numaralı kayıt • Kaynak ve hadis numarasıyla",color=Color(0xFFB5B4A9),fontSize=12.sp,modifier=Modifier.padding(top=4.dp,bottom=10.dp))
        OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Hadis no, kitap veya metinde ara")})
        if(loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(top=14.dp),color=Color(0xFFC5A46D))
            Text("Hadis kayıtları yükleniyor…",color=Color(0xFFB5B4A9),modifier=Modifier.padding(top=10.dp))
        } else if(entries.isEmpty()) {
            Text(error.ifBlank{"Hadis kaydı bulunamadı."},color=Color(0xFFF1EBDD),modifier=Modifier.padding(top=16.dp))
            TextButton(onClick={loading=true;error="";reloadKey++}) { Text("YENİDEN DENE",color=Color(0xFFC5A46D)) }
        } else {
            Text("${filtered.size} / ${entries.size} hadis kaydı gösteriliyor",color=Color(0xFFC5A46D),fontSize=11.sp,modifier=Modifier.padding(vertical=8.dp))
            if(error.isNotBlank()) Text(error,color=Color(0xFFE0B878),fontSize=11.sp,modifier=Modifier.padding(bottom=6.dp))
            LazyColumn(Modifier.weight(1f)) {
                items(filtered,key={it.number}) { entry ->
                    val isOpen=expanded==entry.number
                    Card(
                        Modifier.fillMaxWidth().padding(vertical=4.dp).clickable{expanded=if(isOpen)-1 else entry.number},
                        colors=CardDefaults.cardColors(containerColor=Color(0xFF202923)),
                        shape=RoundedCornerShape(14.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text("SAHİH-İ BUHÂRÎ  •  HADİS ${entry.number}",color=Color(0xFFC5A46D),fontSize=10.sp)
                            Text(entry.bookTitle,color=Color(0xFFB5B4A9),fontSize=11.sp,modifier=Modifier.padding(top=3.dp,bottom=7.dp))
                            Text(entry.text,color=Color(0xFFF1EBDD),fontSize=14.sp,lineHeight=22.sp,maxLines=if(isOpen) Int.MAX_VALUE else 4)
                            if(!isOpen) Text("TAMAMINI OKU  ›",color=Color(0xFFC5A46D),fontSize=10.sp,modifier=Modifier.padding(top=8.dp))
                            else Text("Kaynak: Sahih al-Bukhari, hadis no. ${entry.number}; kitap: ${entry.bookTitle}.",color=Color(0xFFC5A46D),fontSize=10.sp,modifier=Modifier.padding(top=10.dp))
                        }
                    }
                }
                item {
                    Text(
                        "Veri kaynağı: fawazahmed0/hadith-api, tur-bukhari edisyonu (sürüm 1). Kaynak: https://github.com/fawazahmed0/hadith-api . Bu edisyonun tercüman bilgisi kaynak metaverisinde belirtilmemiştir; Türkçe metinler bu nedenle bağımsız ilmî tahkik edilmiş tercüme olarak sunulmaz. Uygulama 1–700 hadis numarası aralığını gösterir; bu, Sahih-i Buhârî’nin tamamı değildir. Rivayetler farklı bablarda tekrar edebilir. Fıkhî hüküm yalnız tek bir hadisten çıkarılmamalıdır; şerh ve diğer deliller birlikte değerlendirilmelidir.",
                        color=Color(0xFFB5B4A9),fontSize=10.sp,lineHeight=16.sp,modifier=Modifier.padding(vertical=14.dp)
                    )
                }
            }
        }
    }
}
