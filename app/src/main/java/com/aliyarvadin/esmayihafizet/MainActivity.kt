package com.aliyarvadin.esmayihafizet

import android.os.Bundle
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.content.Context
import java.util.Locale
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green=Color(0xFF29251F)
private val Deep=Color(0xFF11110F)
private val Gold=Color(0xFFC6A56A)
private val Cream=Color(0xFFF2EBDD)
private val Muted=Color(0xFFB8B0A0)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  window.statusBarColor=android.graphics.Color.rgb(17,17,15)
  window.navigationBarColor=android.graphics.Color.rgb(17,17,15)
  setContent{Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)){BirIlimApp()}}
 }
}
data class Lesson(val title:String,val text:String,val source:String)
data class Course(val icon:String,val title:String,val subtitle:String,val lessons:List<Lesson>)
data class Question(val topic:String,val text:String,val options:List<String>,val answer:Int,val note:String,val source:String)
private fun l(t:String,b:String,s:String="Kur’an-ı Kerim ve temel İslami ilimler kaynakları")=Lesson(t,b,s)
private val courses=listOf(
 Course("📖","Kur’an-ı Kerim","Sureler, ayetler ve Kur’an ilimleri",listOf(
  l("Kur’an’a giriş","Kur’an-ı Kerim, İslam inancına göre Allah’ın Cebrâil aracılığıyla Hz. Muhammed’e vahyettiği son ilahî kitaptır. 114 sureden oluşur; Müslümanlar onu okur, anlamaya çalışır ve hayatlarına rehber edinir.","Bakara 2:2; İsrâ 17:9"),
  l("Fâtiha Suresi","Fâtiha; hamd, kulluk, yardım dileme ve doğru yola hidayet isteme temalarını taşır. Namazda okunan temel suredir. Ayetleri anlamıyla birlikte öğrenmek, kulluk bilincini güçlendirir.","Fâtiha 1:1-7"),
  l("Bakara Suresi","Bakara suresi iman, ibadet, ahlak, aile ve toplum hayatına dair hükümler içerir. İlk ayetleri Kur’an’ın takva sahipleri için hidayet rehberi olduğunu bildirir.","Bakara 2:1-5"),
  l("Kur’an’ı anlama yöntemi","Ayetleri anlamada bağlam, sure bütünlüğü, nüzul ortamı, Arapça dil özellikleri ve güvenilir tefsirler önemlidir. Ayetler bağlamından koparılarak hüküm çıkarılmamalıdır.","Usûlü’t-tefsir")
 )),
 Course("📜","Hadis ve Sünnet","Hadisler, açıklamalar ve hadis ilimleri",listOf(
  l("Hadis ve sünnet nedir?","Hadis, Hz. Peygamber’e nispet edilen söz, fiil, takrir ve özelliklerdir. Sünnet onun dinî rehberliğini ve örnek yaşayışını ifade eder. Rivayetler sened ve metin yönünden incelenir.","Hadis usulü"),
  l("Niyet hadisi","“Ameller niyetlere göredir.” Bu hadis, ibadet ve davranışların değerinde niyetin belirleyici olduğunu öğretir. İhlas, işi Allah rızası için yapmaya yönelmektir.","Buhârî, Bed’ü’l-vahy 1; Müslim, İmâre 155"),
  l("Merhamet ve kolaylık","Peygamberî öğretide insanlara kolaylaştırıcı ve merhametli davranmak teşvik edilir. Kolaylaştırmak, dinin açık hükümlerini yok saymak değil, doğruyu güzel üslupla anlatmaktır.","Buhârî, İlim 11; Müslim, Cihâd 6"),
  l("Hadis dereceleri","Hadis usulünde sahih, hasen ve zayıf gibi terimler kullanılır. Rivayetin derecesi ravilerin güvenilirliği, senedin devamlılığı ve metin incelemesi gibi ölçütlerle değerlendirilir.","İbnü’s-Salâh, Ulûmü’l-hadîs"),
  l("Sened ve metin","Sened, rivayeti nakleden râvî zinciridir; metin ise rivayetin sözlü içeriğidir. Hadis tenkidinde ikisi birlikte incelenir.","Hadis usulü kaynakları"),
  l("Mütevatir ve âhâd","Mütevatir haber, yalan üzerinde birleşmeleri aklen mümkün görülmeyen çok sayıda râvî tarafından aktarılan haberdir. Âhâd haber bu yaygınlık derecesine ulaşmayan rivayetler için kullanılır.","Hadis usulü kaynakları"),
  l("Kütüb-i Sitte","Kütüb-i Sitte, Sünnî gelenekte öne çıkan altı hadis kitabı için kullanılan addır. Buhârî ve Müslim’in Sahih’leri bu külliyatın en bilinen iki eseridir.","Hadis literatürü"),
  l("Râvî güvenilirliği","Râvîlerin doğruluğu, hafızası ve rivayet ehliyeti cerh ve ta‘dîl ilmiyle değerlendirilir. Bir hadisin sıhhati tek bir ölçüte indirgenmez.","Cerh ve ta‘dîl literatürü"),
  l("Hadisle amel ve bağlam","Bir rivayeti anlamada konu bütünlüğü, diğer rivayetler, Kur’an’la ilişkisi, sıhhat derecesi ve fıkıh yorumları birlikte ele alınır.","Hadis şerhleri ve fıkıh usulü")
 )),
 Course("✨","Esmaül Hüsna","Allah’ın güzel isimleri ve anlamları",listOf(
  l("Er-Rahmân","Rahmeti bütün varlıkları kuşatan anlamındadır. Bu ismi tanımak, Allah’ın rahmetinden ümit kesmemeyi ve insanlara, hayvanlara merhametle davranmayı hatırlatır.","Fâtiha 1:3; Haşr 59:22"),
  l("Er-Rahîm","Rahmeti sürekli ve özel şekilde tecelli eden anlamındadır. Besmele ve Fâtiha’da Rahmân ismiyle birlikte anılır.","Fâtiha 1:3"),
  l("El-Melik","Mülkün ve hükümranlığın gerçek sahibinin Allah olduğunu ifade eder. İnsana sahip olduğu imkânların emanet olduğunu hatırlatır.","Haşr 59:23"),
  l("El-Kuddûs","Allah’ın her türlü eksiklikten münezzeh olduğunu bildirir. Kulda arınma, temiz niyet ve saygı bilincini besler.","Haşr 59:23"),
  l("Es-Selâm","Esenlik ve selamet kaynağı olan, eksiklikten uzak bulunan demektir. Müslüman selamı yayarak güven ve barışa katkı sunar.","Haşr 59:23"),
  l("El-Alîm ve El-Hakîm","El-Alîm her şeyi bilen; El-Hakîm ise hüküm ve işlerinde hikmet sahibi olan anlamındadır. Bu isimler Allah’ın ilim ve hikmetini hatırlatır.","Bakara 2:32; Haşr 59:24")
 )),
 Course("⚖️","Mezhepler ve Fıkıh","Hanefî, Şâfiî, Mâlikî, Hanbelî ve fıkıh",listOf(
  l("Fıkıh nedir?","Fıkıh, amelî dinî hükümleri delillerinden anlama ilmidir. Kur’an, sünnet, icmâ ve kıyas gibi delillerin yorumlanmasını ve günlük hayata uygulanmasını inceler.","Klasik fıkıh usulü eserleri"),
  l("Hanefî mezhebi","İmam Ebû Hanîfe’nin ilmî birikimi etrafında oluşmuştur. Ebû Yûsuf ve Muhammed eş-Şeybânî gibi öğrencileri mezhebin sistemleşmesinde önemli rol oynamıştır.","Serahsî, el-Mebsût; Kâsânî, Bedâi‘"),
  l("Şâfiî mezhebi","İmam Muhammed b. İdrîs eş-Şâfiî’nin içtihat yöntemi etrafında gelişmiştir. İmam Şâfiî fıkıh usulünün sistemleşmesine önemli katkı sağlamıştır.","Şâfiî, el-Ümm; er-Risâle"),
  l("Mâlikî mezhebi","İmam Mâlik’in ilmî mirasına dayanır. Medine ehlinin uygulamasına verdiği önemle tanınır.","Mâlik, el-Muvatta; Sahnûn, el-Müdevvene"),
  l("Hanbelî mezhebi","İmam Ahmed b. Hanbel’in hadis ve fıkıh birikimi etrafında şekillenmiştir. Rivayetlere ve naslara bağlılık mezhebin belirgin özelliklerindendir.","İbn Kudâme, el-Muğnî"),
  l("Mezhep farklılıkları","Mezhepler birçok amelî meselenin delillerini yorumlama ve hüküm çıkarma yöntemlerinde farklılaşır. Bir görüş aktarılırken hangi mezhebe ait olduğu belirtilmelidir. Kişisel meselelerde ehil uzmana danışılmalıdır.","Dört mezhebin temel fıkıh kaynakları"),
  l("Fıkhın temel delilleri","Kur’an ve sünnet temel naklî delillerdir. İcmâ ve kıyas da klasik Sünnî fıkıh usulünde önemli deliller arasında değerlendirilir; ayrıntılı kullanım yöntemleri mezheplere göre ele alınır.","Fıkıh usulü eserleri"),
  l("İçtihat ve taklit","İçtihat, ehil âlimin şer‘î delillerden hüküm çıkarma çabasıdır. Taklit ise kişinin delilleri kendisi değerlendiremeyip ehil bir müctehidin görüşüyle amel etmesidir.","Fıkıh usulü eserleri"),
  l("Abdestte mezhep yaklaşımları","Abdestin farzları ve bazı bozucu durumlar mezhepler arasında farklı tasnif edilebilir. Öğrenci, kendi mezhebinin muteber ilmihalinden adım adım öğrenmelidir.","Dört mezhebin abdest bahisleri"),
  l("Namazda mezhep farklılıkları","Namazın bazı uygulama ayrıntılarında mezheplerin delil değerlendirmesine bağlı farklılıklar bulunur. Bu farklılıklar ibadetin temel amacını ortadan kaldırmaz.","Dört mezhebin salât bahisleri"),
  l("Oruçta mazeret hükümleri","Hastalık, yolculuk, gebelik ve benzeri mazeretlerin oruca etkisi şartlara göre değerlendirilir. Kaza, fidye ve ruhsat hükümleri kişisel duruma ve mezhebe göre öğrenilmelidir.","Dört mezhebin savm bahisleri"),
  l("Fetva ve soru sorma adabı","Fetva, dinî bir mesele hakkında ehil merciin açıklamasıdır. Soru sorarken olayın şartları eksiksiz anlatılmalı; farklı mezheplerin hükümleri birbirine karıştırılmamalıdır.","Fetva usulü ve ilmihal kaynakları")
 )),
 Course("🕌","İbadet Rehberi","Abdest, gusül, namaz, oruç, zekât, hac",listOf(
  l("Abdest","Abdest, belirli organların usulüne uygun yıkanması ve mesh edilmesiyle yapılan hükmî temizliktir. Namaz gibi ibadetler için şarttır. Ayrıntılı hükümler mezheplere göre incelenir.","Mâide 5:6"),
  l("Gusül","Gusül, gerekli durumlarda yapılan büyük hükmî temizliktir. Gerektiren durumlar ve geçerlilik şartları fıkıh kitaplarında açıklanır.","Nisâ 4:43; Mâide 5:6"),
  l("Namaz","Namaz, Müslümanın Allah ile bağını canlı tutan temel ibadettir. Vakitleri, şartları ve rükünleri fıkıh ilminde ayrıntılı biçimde öğretilir.","Ankebût 29:45; Nisâ 4:103"),
  l("Oruç","Ramazan orucu, tan yerinin ağarmasından güneşin batışına kadar niyet ederek yeme, içme ve orucu bozan davranışlardan uzak durmaktır. Hastalık ve yolculuk gibi mazeretlerin hükümleri ayrıca ele alınır.","Bakara 2:183-185"),
  l("Zekât ve hac","Zekât, şartları oluşan malın belirli kısmını hak sahiplerine vermektir. Hac, gücü yeten Müslümanın ömründe bir kez yerine getirmesi gereken ibadettir.","Tevbe 9:60; Âl-i İmrân 3:97")
 )),
 Course("🌙","Peygamberler Tarihi","Kur’an’da adı geçen peygamberler ve kıssalar",listOf(
  l("Peygamberlik","Peygamberler Allah’ın mesajını insanlara bildirmekle görevlendirilen elçilerdir. Kur’an kıssaları tevhid, sabır, adalet ve ibret bilinci kazandırır.","Bakara 2:136; Enbiyâ 21:25"),
  l("Hz. Âdem","Kur’an’da Hz. Âdem’in yaratılışı, kendisine isimlerin öğretilmesi, imtihanı ve tövbesi anlatılır. Kıssa, hata karşısında pişmanlık ve Allah’a yönelişi öğretir.","Bakara 2:30-39"),
  l("Hz. Nuh","Hz. Nuh kavmini uzun süre Allah’a kulluğa çağırmış, sabır ve kararlılığın örneği olmuştur.","Hûd 11:25-49"),
  l("Hz. İbrahim","Tevhid mücadelesi, teslimiyeti ve Kâbe’nin inşasındaki rolüyle anılır. Kur’an onu hanif ve Allah’a yönelen bir örnek olarak tanıtır.","Bakara 2:124-129"),
  l("Hz. Musa ve Hz. İsa","Hz. Musa’nın Firavun karşısındaki mücadelesi ve Hz. İsa’nın mucizeleri Kur’an’da anlatılır. Her ikisi de Allah’ın elçileridir.","Kasas 28; Âl-i İmrân 3:45-55")
 )),
 Course("🏛️","Siyer ve İslam Tarihi","Hz. Muhammed’in hayatı ve İslam tarihi",listOf(
  l("Mekke dönemi","Peygamberliğin başlamasından hicrete kadar geçen dönemdir. Tevhid çağrısı, ilk Müslümanlar, baskılar ve Habeşistan hicreti bu dönemin konularıdır.","İbn Hişâm, es-Sîre"),
  l("Hicret ve Medine","Hicret Mekke’den Medine’ye göçtür. Medine’de kardeşlik, toplumsal düzen ve farklı topluluklarla ilişkiler siyerin temel konularındandır.","İbn Hişâm; Medine Vesikası"),
  l("Hudeybiye","Hudeybiye Antlaşması barış ortamı ve tebliğ imkânı oluşturmuştur. Olay, uzun vadeli sonuçlarıyla siyerin önemli dönüm noktalarındandır.","İbn Hişâm; Buhârî, Megâzî"),
  l("Veda Hutbesi","Veda Hutbesi rivayetleri can, mal ve onurun dokunulmazlığı, emanet, aile sorumluluğu ve kardeşlik ilkelerini içerir. Farklı rivayet lafızlarına dikkat edilmelidir.","Hadis ve siyer kaynakları")
 )),
 Course("🤝","Sahabe Hayatı","İlk Müslümanlar ve örnek şahsiyetler",listOf(
  l("Sahabe kimdir?","Sahabe, Hz. Peygamber’e iman ederek onu görmüş ve Müslüman olarak vefat etmiş kimseler için kullanılan terimdir. Kur’an’ın anlaşılması ve sünnetin aktarılmasında önemli yere sahiptir.","Hadis ve siyer usulü"),
  l("Hz. Ebû Bekir","İlk halifedir ve Hz. Peygamber’in yakın dostudur. Hicret yol arkadaşlığı ve Kur’an’ın mushaf hâline getirilmesi sürecindeki rolüyle tanınır.","Taberî, Târîh"),
  l("Hz. Ömer","İkinci halifedir. Yönetim, adalet ve kamu düzeni alanındaki uygulamaları İslam tarihi kaynaklarında geniş yer tutar.","Taberî; İbn Sa‘d"),
  l("Hz. Osman ve Hz. Ali","Hz. Osman döneminde mushaf nüshalarının çoğaltılması önemli bir gelişmedir. Hz. Ali ilmi, cesareti ve halifeliğiyle tanınır.","Buhârî, Fedâilü’l-Kur’ân; tarih kaynakları"),
  l("Bilâl-i Habeşî","İnancı uğruna gördüğü eziyetlere sabretmesi ve ilk müezzinlerden olmasıyla tanınır. Hayatı sebat ve teslimiyet örneğidir.","Siyer ve tabakât kaynakları")
 )),
 Course("🤲","Dua ve Sureler","Günlük dualar, kısa sureler ve anlamları",listOf(
  l("Dua adabı","Dua, kulun Allah’a yönelip ihtiyaçlarını O’na arz etmesidir. Samimiyet, hamd, salavat, helal lokma ve güzel beklenti dua adabında zikredilir.","Bakara 2:186; Mü’min 40:60"),
  l("Rabbenâ âtinâ","رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ — Rabbimiz, bize dünyada da ahirette de iyilik ver ve bizi ateş azabından koru.","Bakara 2:201"),
  l("İhlâs Suresi","İhlâs suresi Allah’ın birliğini ve hiçbir şeye muhtaç olmadığını bildirir. Tevhid inancının özlü ifadelerindendir.","İhlâs 112:1-4"),
  l("Felak ve Nâs","Felak ve Nâs sureleri kötülüklerden ve vesveseden Allah’a sığınmayı öğretir.","Felak 113; Nâs 114")
 )),
 Course("🌿","Ahlak ve Adap","Güzel ahlak, kul hakkı ve günlük hayat",listOf(
  l("Doğruluk","Doğruluk söz ve davranışta gerçeğe bağlı kalmaktır. Güvenilirlik, insanların haklarını korumayı ve emanete riayet etmeyi gerektirir.","Tevbe 9:119; Ahzâb 33:70"),
  l("Kul hakkı","Kul hakkı, başka insanların maddi veya manevi haklarını ihlal etmektir. Haksızlık yapan kişi tövbenin yanında mümkünse hakkı iade etmeli ve helallik istemelidir.","Nisâ 4:29; Müslim, Birr 58"),
  l("Gıybet ve iftira","Gıybet, kişinin arkasından hoşlanmayacağı bir özelliğini doğru olsa bile anmaktır. İftira ise gerçek olmayan bir şeyi isnat etmektir.","Hucurât 49:12"),
  l("Aile ve komşuluk","Aileye iyi davranmak, komşuya eziyet etmemek, ihtiyaç sahibini gözetmek ve güzel söz söylemek temel ahlak ilkelerindendir.","Nisâ 4:36")
 )),
 Course("🔤","Arapça ve Tecvid","Harfler, harekeler ve Kur’an okuma",listOf(
  l("Arapça harfleri","Kur’an Arapçasını öğrenmeye harflerin mahreç ve sıfatlarını tanıyarak başlanır. Harflerin kelime başı, ortası ve sonundaki yazılışları değişebilir.","Elifba ve tecvid kaynakları"),
  l("Hareke ve med","Fetha, kesra ve damme kısa sesleri; med işaretleri uzatmaları gösterir. Doğru okuma için sesli tekrar ve hoca düzeltmesi önemlidir.","Temel tecvid kaynakları"),
  l("Tecvid","Tecvid, Kur’an harflerini mahreç ve sıfatlarına uygun okumayı öğretir. Dinleme, taklit ve ehil bir hocadan düzeltme almak öğrenmeyi destekler.","İbnü’l-Cezerî, el-Mukaddime")
 )),
 Course("🕊️","İman ve Akaid","İman esasları ve temel kavramlar",listOf(
  l("İmanın şartları","İman esasları Allah’a, meleklere, kitaplara, peygamberlere, ahiret gününe ve kadere iman başlıklarıyla öğretilir.","Müslim, Îmân 1"),
  l("Tevhid","Tevhid, Allah’ın bir ve eşsiz olduğuna inanmaktır. İhlâs suresi bu inancı özlü biçimde ifade eder.","İhlâs Suresi"),
  l("Ahiret inancı","Ahiret inancı ölümden sonra diriliş, hesap, mizan, cennet ve cehennem konularını kapsar. İnsana sorumluluk ve hesap bilinci kazandırır.","Zilzâl 99; Kâria 101")
 )),
 Course("🏡","Aile ve Günlük Hayat Fıkhı","Aile, alışveriş, helal ve haram",listOf(
  l("Aile sorumluluğu","Aile hayatında karşılıklı haklar, merhamet, danışma ve sorumluluk esastır. Nikâh, mehir, nafaka ve boşanma hükümleri mezheplere göre uzmanlık gerektirir.","Nisâ 4:19; Rûm 30:21"),
  l("Alışveriş ahlakı","Alışverişte karşılıklı rıza, açık bilgi, ölçü ve tartıda doğruluk esastır. Aldatma ve haksız kazanç fıkıhta ayrıca incelenir.","Nisâ 4:29; Mutaffifîn 83:1-3"),
  l("Helal ve haram","Helal ve haram hükümleri güvenilir delillere dayanarak öğrenilmelidir. Şüpheli konularda acele hüküm vermek yerine uzman kaynaklara başvurulmalıdır.","Bakara 2:168; Buhârî, Îmân 39")
 )),
 Course("📚","İslam Medeniyeti","İlim, eğitim ve medeniyet tarihi",listOf(
  l("İlim geleneği","Camiler, medreseler, kütüphaneler ve ilim halkaları eğitim hayatının merkezleri olmuştur. Matematik, tıp, astronomi ve dil alanlarında önemli çalışmalar yapılmıştır.","İslam bilim tarihi araştırmaları"),
  l("Medreseler","Medreseler, İslam dünyasında ilimlerin düzenli biçimde öğretildiği kurumlardır. Eğitim programları dönem ve bölgeye göre farklılaşmıştır.","İslam eğitim tarihi"),
  l("İlim insanları","Hârizmî matematik, İbn Sînâ tıp ve felsefe, Bîrûnî astronomi ve coğrafya alanlarında etkili eserler vermiştir. İsimler tarihsel bağlamları içinde incelenmelidir.","Bilim tarihi kaynakları")
 ))
) + listOf(
 Course("✧","Abdest ve Gusül Akademisi","Temizlik, farzlar, sünnetler ve uygulama sırası",listOf(
  l("Abdestin anlamı ve hazırlığı","Abdest, namaz gibi bazı ibadetler için gerekli olan hükmî temizliktir. Önce kalben niyet edilir; eller, ağız ve burun temizliği için su kullanılır. Su temiz ve kullanılabilir olmalı; uzuvlarda suyun deriye ulaşmasını engelleyen tabaka bulunmamalıdır. Bu hazırlık anlatımı Hanefî ilmihalindeki yaygın uygulamayı esas alır.","Mâide 5:6; Diyanet İlmihali, Tahâret"),
  l("Abdest nasıl alınır? Sıralı anlatım","Besmele ve niyetle başlanır. Eller bileklere kadar üç kez yıkanır; ağız üç kez çalkalanır; buruna üç kez su verilip temizlenir. Yüz saç bitiminden çene altına ve iki kulak arası yıkanır. Önce sağ, sonra sol kol dirseklerle birlikte üçer kez yıkanır. Başın en az dörtte biri mesh edilir; kulaklar mesh edilir. Önce sağ, sonra sol ayak topuklarla birlikte üçer kez yıkanır. Parmak araları ihmal edilmez. Sıra ve tekrar sayıları sünnet uygulamalarıyla birlikte öğretilir.","Mâide 5:6; Hanefî ilmihal kaynakları"),
  l("Abdestin farzları","Hanefî mezhebinde abdestin dört farzı vardır: yüzü yıkamak; iki kolu dirseklerle beraber yıkamak; başın dörtte birini mesh etmek; iki ayağı topuklarla beraber yıkamak. Şâfiî mezhebinde niyet ve tertip de farzlar arasında sayılır; diğer mezheplerde tasnif farklılaşır. Bu sebeple mezhep belirtilmeden tek liste bütün Müslümanlara genellenmemelidir.","Mâide 5:6; el-Mezâhibü’l-erbaa, Tahâret"),
  l("Abdestin sünnetleri ve adabı","Besmeleyle başlamak, niyet etmek, misvak kullanmak, elleri başta yıkamak, ağzı ve burnu temizlemek, uzuvları üçer kez yıkamak, sağdan başlamak, başın tamamını mesh etmek ve uzuvları ara vermeden yıkamak Hanefî kaynaklarında sünnet/adap kapsamında anlatılır. Suyun israf edilmemesi ve başkasını rahatsız etmemek de gözetilir.","Diyanet İlmihali, Tahâret; Merâkı’l-felâh"),
  l("Abdesti bozan durumlar","Ön ve arka yollardan çıkan şeyler, akıcı kan ve benzeri durumlar, ağız dolusu kusma, bayılma ve sarhoşluk gibi hâller Hanefî mezhebinde abdesti bozan durumlar arasında sayılır. Uyku ve temas gibi konularda mezhepler arasında ayrıntı farkları vardır. Her belirtiyi mezhep ayrımını gözetmeden kesin hüküm gibi sunmamak gerekir.","Hanefî fıkıh kaynakları; el-Mezâhibü’l-erbaa"),
  l("Gusül ne zaman gerekir?","Gusül, cünüplük, hayızın sona ermesi ve nifasın sona ermesi gibi fıkıhta açıklanan hâllerde gerekli olan büyük temizliktir. Gusül gerektiren durumlar kişinin özel hâline göre değerlendirilir; tereddüt edilen meselelerde güvenilir ilmihale veya ehil din görevlisine danışılmalıdır.","Nisâ 4:43; Mâide 5:6; Diyanet İlmihali"),
  l("Gusül nasıl alınır? Adım adım","Önce gusle niyet edilir ve besmele çekilir. Eller yıkanır; bedende kir veya meni gibi bir kalıntı varsa temizlenir. Namaz abdesti gibi abdest alınır. Ardından başa, sağ omuza ve sol omuza su dökülerek bütün beden yıkanır. Saç dipleri, kulak kıvrımları, göbek, koltuk altı, parmak araları ve suyun ulaşması zor bölgeler kontrol edilir. Hanefî uygulamasında ağız ve buruna su vermek guslün farzlarındandır. Oje, su geçirmeyen boya veya yapışkan tabaka gibi engeller giderilmelidir.","Mâide 5:6; Buhârî, Gusül; Hanefî ilmihal kaynakları"),
  l("Guslün farzları, sünnetleri ve dikkat edilecekler","Hanefî mezhebinde guslün üç farzı vardır: ağza su vermek, burna su vermek ve bütün bedeni kuru yer kalmayacak şekilde yıkamak. Niyet, besmele, önce elleri ve avret yerini yıkamak, namaz abdesti almak ve yıkamaya baştan başlamak sünnetler arasında sayılır. Şâfiî mezhebinde niyet ve bedenin tamamını yıkama temel farzlardandır; mezheplerin tasnifleri farklıdır.","Hanefî ve Şâfiî tahâret bahisleri")
 )),
 Course("⚖️","32 Farz ve Farzlar Rehberi","İman, ibadet ve temizlik farzlarını tasnifiyle öğren",listOf(
  l("32 farz listesi nasıl tasnif edilir?","Türkiye'de yaygın Hanefî ilmihal öğretiminde 32 farz; imanın 6 şartı, İslam'ın 5 şartı, namazın 12 farzı, abdestin 4 farzı, guslün 3 farzı ve teyemmümün 2 farzı şeklinde öğretilir. Bu bir öğretim tasnifidir; farzların sayılması ve alt başlıklara ayrılması kaynaklarda farklı anlatılabilir.","Diyanet İlmihali; temel Hanefî ilmihalleri"),
  l("İmanın altı şartı","Allah'a, meleklere, kitaplara, peygamberlere, ahiret gününe, hayır ve şerrin Allah'ın yaratmasıyla olduğuna iman. Kader konusu insanın iradesi ve sorumluluğuyla birlikte ele alınmalıdır; cebirci veya kaderi inkâr eden indirgemeci açıklamalardan kaçınılır.","Müslim, Îmân 1; Bakara 2:285"),
  l("İslam'ın beş şartı","Kelime-i şehadet getirmek, namaz kılmak, zekât vermek, Ramazan orucunu tutmak ve gücü yeten için hacca gitmek. Bu esasların her biri kendi şartları ve hükümleriyle ayrıca öğrenilmelidir.","Buhârî, Îmân 1; Müslim, Îmân 5"),
  l("Namazın on iki farzı","Yaygın Hanefî tasnifinde namazın dışındaki şartlar: hadesten taharet, necasetten taharet, setr-i avret, istikbal-i kıble, vakit ve niyet. İçindeki rükünler: iftitah tekbiri, kıyam, kıraat, rükû, secde ve ka'de-i ahîre. Bu liste namazın geçerlilik şartlarını ve rükünlerini öğretmek için kullanılır.","Hanefî ilmihal kaynakları"),
  l("Abdest, gusül ve teyemmüm farzları","Yaygın Hanefî tasnifinde abdestin dört, guslün üç, teyemmümün iki farzı bulunur. Teyemmümün iki farzı niyet ve temiz toprak cinsi bir maddeyle yüzü ve kolları mesh etmektir. Teyemmümün şartları, hangi hâllerde su yerine geçerli olduğu ve uygulama ayrıntıları ayrıca öğrenilmelidir.","Mâide 5:6; Hanefî tahâret bahisleri"),
  l("52 farz ve 54 farz listeleri hakkında kaynak notu","Halk arasında 52 farz veya 54 farz adıyla dolaşan listeler farklı ilmihal ve öğretim geleneklerinde değişik biçimlerde aktarılabilir. Kaynağı ve tasnifi belirtilmeyen bir listeyi tek ve ittifak edilmiş dinî sayım gibi sunmak doğru değildir. Bu bölümde her liste, dayandığı eser ve baskı bilgisi doğrulandıktan sonra ayrı ayrı gösterilmelidir; doğrulanmamış maddeler uydurulmayacaktır.","Karşılaştırmalı ilmihal kaynakları; kaynak ve baskı doğrulaması gerekli"),

   l("32 farzın tamamı — madde madde","1) Allah'a iman. 2) Meleklere iman. 3) Kitaplara iman. 4) Peygamberlere iman. 5) Ahiret gününe iman. 6) Kadere, hayır ve şerrin Allah'ın ilmi ve yaratması dâhilinde olduğuna iman. 7) Kelime-i şehadet. 8) Namaz. 9) Zekât. 10) Ramazan orucu. 11) Gücü yetene hac. 12) Hadesten taharet. 13) Necasetten taharet. 14) Setr-i avret. 15) Kıbleye yönelmek. 16) Vakit. 17) Niyet. 18) İftitah tekbiri. 19) Kıyam. 20) Kıraat. 21) Rükû. 22) Secde. 23) Son oturuş. 24) Yüzü yıkamak. 25) Kolları dirseklerle yıkamak. 26) Başın bir kısmını mesh etmek. 27) Ayakları topuklarla yıkamak. 28) Gusülde ağza su vermek. 29) Burna su vermek. 30) Bütün bedeni yıkamak. 31) Teyemmüme niyet etmek. 32) Temiz toprak cinsi maddeyle yüzü ve kolları mesh etmek. Bu yaygın Hanefî öğretim tasnifidir; namaz ve abdest farzlarının bazı mezheplerde sayımı farklıdır.","Mâide 5:6; Müslim, Îmân 1; Diyanet Namaz İlmihali"),
   l("54 farz — Mızraklı İlmihal'deki tarihî liste","Mızraklı İlmihal'de aktarılan 54 maddelik tarihî öğretim listesi özetle şöyledir: 1 Allah'ın birliğine inanıp zikretmek; 2 helal yiyip içmek; 3 abdest almak; 4 beş vakit namaz; 5 gusül; 6 rızkın Allah'tan olduğunu bilmek; 7 helal ve temiz giyinmek; 8 tevekkül; 9 kanaat; 10 şükür; 11 kazaya rıza; 12 sabır; 13 tövbe; 14 ihlasla ibadet; 15 şeytanı düşman bilmek; 16 Kur'an'ı rehber kabul etmek; 17 ölümü hak bilmek; 18 Allah'ın sevdiğini sevmek ve yasaklarından kaçınmak; 19 anne-babaya iyilik; 20 iyiliği emredip kötülükten sakındırmak; 21 akrabayı ziyaret; 22 emanete riayet; 23 Allah'a karşı sorumluluk bilinci; 24 Allah'a ve Resulüne itaat; 25 günahtan kaçınmak; 26 yöneticiye itaat (tarihî bağlamda değerlendirilir; zulüm ve günah emrinde itaat anlamına gelmez); 27 ibretle bakmak; 28 tefekkür; 29 dili kötü sözden korumak; 30 kalbi arındırmak; 31 kimseyi alaya almamak; 32 harama bakmamak; 33 doğru sözlü olmak; 34 kulağı kötülükten korumak; 35 ilim öğrenmek; 36 ölçü ve tartıda adalet; 37 Allah'ın azabından emin olmamak; 38 yoksula yardım; 39 Allah'ın rahmetinden ümit kesmemek; 40 nefsin kötü arzularına uymamak; 41 Allah rızası için yemek yedirmek; 42 yeterli ve helal rızık aramak; 43 zekât vermek; 44 hayız ve nifas döneminde cinsel ilişkiden kaçınmak; 45 kalbi günahtan temizlemeye çalışmak; 46 kibirden sakınmak; 47 yetimin malını korumak; 48 çocukları istismar ve zarardan korumak; 49 beş vakit namazı korumak; 50 başkasının malını haksız almamak; 51 şirkten kaçınmak; 52 zinadan kaçınmak; 53 sarhoş edicilerden kaçınmak; 54 yersiz ve yalan yere yemin etmemek. Bu, Mızraklı İlmihal'in tarihî halk ilmihali tasnifidir; Kur'an veya hadiste sayısı 54 olarak sabitlenmiş kapalı bir farz listesi değildir. Tarihî ifadeler günümüz ahlak ve hukuk ilkeleriyle açıklanmalı, özellikle yöneticiye itaat maddesi mutlak itaate dönüştürülmemelidir.","Mızraklı İlmihal, 54 Farz bölümü; İsmail Kara'nın yayına hazırladığı metin; Keşkül, 32 ve 54 Farz"),
   l("52 farz sayımı hakkında açıklama","Türkiye'de yaygın tarihî halk ilmihali listesi 54 farz olarak aktarılır; 32 farz ise iman, İslam, namaz, abdest, gusül ve teyemmüm başlıklarının sayıldığı başka bir öğretim fihristidir. 52 sayısını tek ve üzerinde uzlaşılmış bir liste gibi sunan güvenilir bir kaynak doğrulanmadan 54 maddelik listeyi 52 diye değiştirmek doğru olmaz. Bu uygulamada 52 adıyla karşılaşılan nüsha veya eser ayrıca tespit edildiğinde kendi kaynağıyla eklenecektir.","Mızraklı İlmihal; Keşkül, 32 ve 54 Farz; Diyanet Namaz İlmihali"), )),
 Course("🕌","Beş Vakit Namaz Akademisi","Rekâtlar, sıralama, kıraat ve namazın uygulanışı",listOf(
  l("Namazdan önce hazırlık","Namaz için vaktin girmiş olması, hadesten ve necasetten temizlik, avretin örtülmesi, kıbleye yönelme ve niyet gibi şartlar öğrenilir. Cemaat, sefer, hastalık ve özür hâllerinin hükümleri ayrıca ele alınır. Aşağıdaki rekât örnekleri yaygın Hanefî uygulamasına göredir.","Nisâ 4:103; Mâide 5:6; Hanefî ilmihali"),
  l("Sabah namazı nasıl kılınır?","Yaygın Hanefî uygulamasında önce iki rekât sünnet, ardından iki rekât farz kılınır. Her iki namazda kıyamda Fâtiha ve zamm-ı sure okunur; rükû, doğrulma, iki secde ve ikinci rekâtta oturuş sırasıyla tamamlanır. Farz namaz cemaatle kılınıyorsa imama uyma hükümleri gözetilir.","Hanefî ilmihali, Salât"),
  l("Öğle namazı nasıl kılınır?","Yaygın Hanefî uygulamasında dört rekât ilk sünnet, dört rekât farz ve iki rekât son sünnet bulunur. Dört rekâtlı namazlarda ilk oturuşta Ettehiyyâtü okunur; son oturuşta Ettehiyyâtü, Salli-Bârik ve Rabbena duaları okunarak selam verilir. Farzın cemaatle kılınışında kıraat hükümleri farklıdır.","Hanefî ilmihali, Salât"),
  l("İkindi namazı nasıl kılınır?","Yaygın Hanefî uygulamasında dört rekât gayr-i müekked sünnet ve dört rekât farz kılınır. Sünnetin ilk oturuşunda Ettehiyyâtü ile birlikte Salli-Bârik okunması, üçüncü rekâta kalkınca Sübhaneke ile başlanması gibi ayrıntılar öğretilir. Mezhebe göre sünnet tasnifleri farklılaşabilir.","Hanefî ilmihali, Salât"),
  l("Akşam namazı nasıl kılınır?","Akşam namazının farzı üç rekâttır; ardından iki rekât sünnet kılınır. İlk iki rekâtta kıraat yapılır, ikinci rekât sonunda oturulur; üçüncü rekâtta Fâtiha okunur ve son oturuşta dualarla namaz tamamlanır. Cemaatle kılınışın ayrıntıları ayrıca gösterilmelidir.","Hanefî ilmihali, Salât"),
  l("Yatsı namazı ve vitir","Yaygın Hanefî uygulamasında dört rekât ilk sünnet, dört rekât farz, iki rekât son sünnet ve üç rekât vitir namazı bulunur. Vitirde kunut duaları ve tekbirin yeri öğretilir. Diğer mezheplerde vitrin hükmü ve rekât uygulaması farklıdır.","Hanefî ilmihali, Salât; dört mezhep fıkıh kaynakları"),
  l("Namazın içindeki sıra ve rükünler","İftitah tekbiriyle namaza başlanır; kıyamda kıraat yapılır; rükûya gidilir ve doğrulunur; ardından iki secde yapılır. Rekât sayısına göre oturuşlar gerçekleştirilir. Ta'dîl-i erkân, rükû ve secdeleri acele etmeden yerli yerinde yapmaktır. Hangi duaların nerede okunacağı ayrı ezber kartlarıyla çalışılmalıdır.","Buhârî, Ezân; Müslim, Salât; Hanefî ilmihali")
 )),
 Course("🤲","Günlük Dualar","Arapça metin, okunuş, anlam ve kaynak",listOf(
  l("Sabah uyanınca dua","الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ — Okunuş: Elhamdü lillâhillezî ahyânâ ba‘de mâ emâtenâ ve ileyhin-nüşûr. Anlamı: Bizi öldürdükten sonra dirilten Allah'a hamdolsun; dönüş O'nadır.","Buhârî, Deavât; Sahih hadis"),
  l("Yemekten önce ve sonra","Yemeğe başlarken besmele çekilir. Unutulursa hatırlanınca “Bismillâhi evvelehû ve âhireh” denir. Yemekten sonra Allah'a hamd edilir. Bu dualar nimetin Allah'tan olduğunu hatırlatır; israf etmemek ve paylaşmak da yeme adabının parçasıdır.","Ebû Dâvûd, Et'ime; Tirmizî, Et'ime"),
  l("Eve girerken ve çıkarken","Eve girerken Allah'ı anmak ve selam vermek; çıkarken Allah'a tevekkül ve korunma duası okumak tavsiye edilen adaplardandır. Rivayetlerin lafızları kaynaklara göre değişebileceğinden metinler hadis kaydıyla birlikte gösterilmelidir.","Ebû Dâvûd, Edeb; Tirmizî, Deavât"),
  l("Tuvalete girerken ve çıkarken","Tuvalete girerken “Allahümme innî eûzü bike mine'l-hubsi ve'l-habâis” duası okunur. Çıkınca “Ğufrâneke” denir. Okunuş, anlam ve rivayet bilgisi ezber kartında ayrı ayrı gösterilmelidir.","Buhârî, Vudû; Müslim, Hayz"),
  l("Sıkıntı ve üzüntü anında","Allah'a yönelmek, sabır ve yardım istemek Kur'an'ın öğrettiği dua bilincidir. “Hasbiyallâhu lâ ilâhe illâ hüve aleyhi tevekkeltü ve hüve rabbü'l-arşi'l-azîm” ifadesi Tevbe suresinin 129. ayetinde yer alır.","Tevbe 9:129"),
  l("Uyumadan önce","Âyetü'l-Kürsî, İhlâs, Felak ve Nâs sureleri ile yatma duası sahih rivayetlerde yer alan gece zikirlerindendir. Uygulamada her metin Arapça, okunuş, meal ve kaynakla birlikte sunulmalıdır.","Bakara 2:255; Buhârî, Fedâilü'l-Kur'ân; Müslim, Zikir")
 )),
 Course("🌿","Günlük Virdler ve Zikir","Sabah-akşam ezkârı, tesbihat ve kaynaklı tekrarlar",listOf(
  l("Vird nedir?","Vird, kişinin düzenli olarak okumayı alışkanlık hâline getirdiği dua, Kur'an veya zikir bölümüdür. Her virdin belirli sayıda okunmasının sünnet olduğu iddia edilmemelidir; sayı ve vakit için sahih dayanak varsa kaynak gösterilmelidir.","Kur'an ve sahih hadislerdeki ezkâr"),
  l("Namaz sonrası tesbihat","Farz namazlardan sonra tesbih, tahmid ve tekbir rivayetleri vardır. Yaygın uygulamalardan biri 33 defa Sübhanallah, 33 defa Elhamdülillah, 33 defa Allahu ekber ve ardından tehlil getirmektir. Rivayetlerde farklı sahih sayım biçimleri de bulunur.","Müslim, Mesâcid 142-146"),
  l("Sabah ve akşam zikirleri","Sabah-akşam okunacak zikirler güvenilir hadis derlemelerinden seçilmeli; her birinin Arapçası, okunuşu, anlamı, vakti ve hadis derecesi belirtilmelidir. Kaynağı doğrulanmayan uzun listeler sahih sünnet diye sunulmamalıdır.","Ebû Dâvûd, Tirmizî, Nesâî; sahih ezkâr derlemeleri"),
  l("Salavat ve istiğfar","Salavat, Hz. Peygamber'e dua ve esenlik dilemektir. İstiğfar, Allah'tan bağışlanma istemektir. Bunlar günlük manevi hayatın önemli parçalarıdır; belirli sayıların fazileti aktarılırken rivayet kaynağı kontrol edilmelidir.","Ahzâb 33:56; Nûh 71:10-12; Buhârî, Deavât"),
  l("Kur'an'dan günlük okuma düzeni","Kişi gücüne uygun, sürdürülebilir bir Kur'an okuma programı belirleyebilir. Az da olsa devamlı amel teşvik edilmiştir. Uygulama hedef belirleme, kaldığı yeri kaydetme ve hatırlatma imkânı sunmalıdır.","Buhârî, Rikāk 18; Müslim, Salâtü'l-müsâfirîn 216")
 )),
 Course("📜","Siyer: Hz. Muhammed'in Hayatı","Kronolojik anlatım, dönemler ve tarihî kaynaklar",listOf(
  l("Doğumu ve ailesi","Hz. Muhammed'in Mekke'de Kureyş'in Hâşimoğulları kolunda dünyaya gelişi, babası Abdullah'ın doğumundan önce vefatı ve annesi Âmine'nin onu küçük yaşta kaybetmesi siyerin başlangıç başlıklarıdır. Dedesi Abdülmuttalib ve amcası Ebû Tâlib'in himayesi, çocukluk ve gençlik yıllarını anlamak için önemlidir. Erken dönem ayrıntılarının bir kısmı siyer rivayetlerine dayanır; rivayetlerin kuvvet dereceleri aynı değildir.","İbn Hişâm, es-Sîre; İbn Sa'd, et-Tabakât; TDV İslâm Ansiklopedisi"),
  l("Gençliği, evliliği ve güvenilirliği","Gençlik döneminde ticaretle meşgul olması, doğruluğu ve güvenilirliği sebebiyle el-Emin diye tanınması, Hz. Hatice ile evliliği ve aile hayatı siyerin önemli konularıdır. Kâbe hakemliği olayı, Mekke toplumunda kendisine duyulan güveni gösteren meşhur bir rivayettir.","İbn Hişâm, es-Sîre; İbn Sa'd, et-Tabakât"),
  l("İlk vahiy ve gizli-açık davet","Hira'da ilk vahyin gelişiyle peygamberlik görevi başlamıştır. İlk Müslümanların iman etmesi, Darü'l-Erkam dönemi ve tevhid çağrısının açıkça duyurulması Mekke döneminin temel aşamalarıdır. Vahyin gelişiyle ilgili rivayetler Buhârî'nin Bed'ü'l-vahy bölümünde aktarılır.","Alak 96:1-5; Buhârî, Bed'ü'l-vahy 1; İbn Hişâm"),
  l("Mekke'de baskılar ve Habeşistan hicreti","Müslümanların inançları sebebiyle baskıya uğramaları, bazı sahabilerin Habeşistan'a göç etmesi ve Necaşî'nin himayesi siyerin önemli gelişmeleridir. Boykot yılları ve Hz. Hatice ile Ebû Tâlib'in vefatları, Peygamber'in yaşadığı zorlukları artırmıştır. Olayların tarih ve ayrıntıları kaynaklar arasında farklı aktarılabilir.","İbn Hişâm; İbn Sa'd; TDV İslâm Ansiklopedisi"),
  l("Akabe biatları ve hicret","Yesrib'den gelenlerle Akabe'de yapılan biatlar, Medine'de Müslüman topluluğun oluşmasına zemin hazırladı. Hicret, yalnızca bir yer değiştirme değil, yeni bir toplumsal hayatın başlangıcıdır. Sevr mağarası ve yolculuk anlatısı kaynaklarıyla birlikte okunmalıdır.","Tevbe 9:40; İbn Hişâm, es-Sîre"),
  l("Medine toplumu ve kardeşlik","Medine'ye varıştan sonra mescidin inşası, muhacir-ensar kardeşliği, Medine'deki toplumsal düzen ve farklı gruplarla yapılan anlaşmalar ele alınır. Medine Vesikası'nın metni ve tarihsel yorumu akademik kaynaklarla incelenmelidir.","İbn Hişâm; Ebû Ubeyd, Kitâbü'l-Emvâl; modern siyer araştırmaları"),
  l("Hudeybiye'den Veda Haccı'na","Hudeybiye Antlaşması, Hayber, Mekke'nin fethi, Huneyn, Tebük, Veda Haccı ve Hz. Peygamber'in vefatı kronolojik bir bütün içinde işlenmelidir. Her olayın sebep-sonuç ilişkisi, Kur'an ayetleri ve hadis/siyer kaynaklarıyla birlikte değerlendirilmelidir.","Fetih 48; Buhârî, Megâzî; İbn Hişâm; İbn Kesîr, el-Bidâye ve'n-Nihâye")
 )),
 Course("🤝","Sahabe Biyografileri","Öncü Müslümanların hayatları, hizmetleri ve kaynaklar",listOf(
  l("Hz. Ebû Bekir es-Sıddîk","Hz. Ebû Bekir'in İslam'ı ilk kabul edenlerden olması, Mekke döneminde Müslümanlara desteği, hicrette Hz. Peygamber'e yol arkadaşlığı ve ilk halife olarak üstlendiği sorumluluklar ele alınır. Ridde olayları ve Kur'an'ın cem'i sürecindeki rolü, erken İslam tarihinin temel konularıdır. Tarihî anlatımlar kaynak ve rivayet derecesiyle birlikte okunmalıdır.","Buhârî, Fedâilü ashâbi'n-nebî; İbn Sa'd, et-Tabakât; Taberî, Târîh"),
  l("Hz. Ömer b. el-Hattâb","Hz. Ömer'in Müslüman oluşu, Hz. Peygamber dönemindeki hizmetleri, ikinci halife olarak yönetimi, adalet anlayışı ve kurumlaşma sürecindeki rolü incelenir. Fetihlerin tarihî bağlamı, idari düzenlemeler ve şahsi hayatına dair rivayetler ayrı başlıklarda kaynaklandırılmalıdır.","Buhârî, Fedâilü ashâbi'n-nebî; İbn Sa'd; Taberî"),
  l("Hz. Osman b. Affân","Hz. Osman'ın erken Müslümanlardan oluşu, hicretleri, Hz. Peygamber'in iki kızıyla evliliği sebebiyle Zinnûreyn diye anılması, cömertliği ve halifeliği dönemindeki mushaf istinsahı anlatılır. Dönemindeki siyasi olaylar tek taraflı ve basitleştirilmiş bir dille değil, tarih kaynakları karşılaştırılarak ele alınmalıdır.","Buhârî, Fedâilü ashâbi'n-nebî; İbn Sa'd; Belâzürî, Ensâbü'l-eşrâf"),
  l("Hz. Ali b. Ebî Tâlib","Hz. Ali'nin çocuk yaşta İslam'ı kabul etmesi, Hz. Peygamber'in yanında yetişmesi, ilmi, aile hayatı ve dördüncü halife olarak dönemi anlatılır. Cemel ve Sıffîn gibi fitne dönemleri, Müslümanların tarihî ihtilaflarını saygılı ve kaynak temelli biçimde incelemeyi gerektirir.","Tirmizî, Menâkıb; İbn Sa'd; Taberî"),
  l("Hz. Hatice ve Hz. Âişe","Hz. Hatice'nin ilk vahiy dönemindeki desteği, İslam tarihindeki öncü yeri ve aile hayatı; Hz. Âişe'nin hadis, fıkıh ve ilim aktarımındaki rolü ayrı biyografilerle incelenir. Her iki şahsiyetin hayatına dair rivayetler hadis ve siyer kaynaklarıyla desteklenmelidir.","Buhârî, Menâkıbü'l-ensâr ve Fedâilü ashâbi'n-nebî; Müslim, Fedâilü's-sahâbe"),
  l("Bilâl-i Habeşî, Mus'ab b. Umeyr ve Selmân-ı Fârisî","Bilâl'in inancı uğruna sabrı ve ezanla ilişkisi; Mus'ab b. Umeyr'in Medine'ye öğretmen olarak gönderilmesi ve İslam'ın yayılmasındaki hizmeti; Selmân-ı Fârisî'nin hakikat arayışı ve Hendek Savaşı'ndaki görüşü biyografik olarak ele alınır. Menkıbe ile tarihî bilgi ayrılmalıdır.","İbn Sa'd, et-Tabakât; İbn Hişâm, es-Sîre; hadis ve tabakât kaynakları"),
   l("Hz. Hamza b. Abdülmuttalib","Hz. Hamza, Hz. Peygamber'in amcası ve erken Müslümanlardandır. Uhud Savaşı'nda şehit olması sebebiyle Seyyidü'ş-Şühedâ diye anılır. Cesareti ve İslam toplumunun ilk yıllarındaki yeri siyer ve tabakât kaynaklarında ele alınır.","İbn Hişâm, es-Sîre; İbn Sa'd, et-Tabakât"),
   l("Hz. Ca'fer b. Ebî Tâlib","Ca'fer, Habeşistan hicretine katılmış ve Necaşî'nin huzurunda Müslümanları temsil ederek Meryem suresinden ayetler okumuştur. Mûte Savaşı'nda şehit olması ve Habeşistan'daki muhacirlere desteği hayatının öne çıkan yönleridir.","İbn Hişâm, es-Sîre; Buhârî, Megâzî"),
   l("Hz. Abdurrahman b. Avf","Abdurrahman b. Avf, aşere-i mübeşşereden sayılan sahabilerdendir. Hicret sonrasında Medine'de ticaretini yeniden kurmuş, servetini infak ve toplumsal dayanışma için kullanmıştır. Ticaret ahlakı ve cömertliği kaynaklarda anlatılır.","İbn Sa'd, et-Tabakât; Tirmizî, Menâkıb"),
   l("Hz. Sa'd b. Ebî Vakkas","Sa'd, İslam'ı ilk kabul edenlerden ve okçuluğuyla tanınan sahabilerdendir. Kadisiyye Savaşı'ndaki komutanlığı ve erken İslam fetihlerindeki rolü tarih kaynaklarında yer alır. Siyasi ve askerî olaylar dönemin bağlamı içinde değerlendirilmelidir.","İbn Sa'd, et-Tabakât; Taberî, Târîh"),
   l("Hz. Talha b. Ubeydullah","Talha, Uhud'da Hz. Peygamber'i korumak için gösterdiği fedakârlıkla tanınır ve aşere-i mübeşşere arasında sayılır. Hayatının son dönemindeki Cemel vakası, erken dönem siyasi ihtilaflarını incelerken tarafgirlikten kaçınmayı gerektirir.","Buhârî, Fedâilü ashâbi'n-nebî; İbn Sa'd"),
   l("Hz. Zübeyr b. Avvâm","Zübeyr, Hz. Peygamber'in yakın çevresindeki sahabilerden ve aşere-i mübeşşeredendir. İlk Müslümanlar arasında yer almış, hicretlere ve önemli mücadelelere katılmıştır. Cemel vakasındaki rolü, erken İslam tarihinin ihtilaflı dönemi içinde kaynak karşılaştırmasıyla anlatılmalıdır.","Buhârî, Fedâilü ashâbi'n-nebî; İbn Sa'd; Taberî"),
   l("Hz. Ümmü Seleme","Ümmü Seleme, Habeşistan ve Medine hicretlerine katılmış, Hz. Peygamber'in eşlerinden ve hadis rivayet eden ilim sahibi sahabiyelerdendir. Hudeybiye'de verdiği görüşün siyer kaynaklarında anlatılması, istişare ve hikmetli yaklaşım bakımından önemlidir.","Müslim, Fedâilü's-sahâbe; İbn Hişâm, es-Sîre"),
   l("Hz. Esmâ bint Ebî Bekir","Esmâ, hicret sırasında gösterdiği hizmet ve cesaretiyle tanınır; Zâtü'n-Nitâkayn lakabıyla anılır. Hz. Ebû Bekir'in kızı ve Abdullah b. Zübeyr'in annesidir. Hicret anlatısındaki rolü, kadın sahabilerin toplumsal katkılarını gösterir.","Buhârî, Menâkıbü'l-Ensâr; İbn Sa'd, et-Tabakât"),
   l("Hz. Sümeyye bint Hayyât","Sümeyye, İslam'ın ilk döneminde inancı sebebiyle ağır işkenceye uğrayan ve şehit edilen ilk Müslüman kadın olarak anılır. Hayatına dair ayrıntılar sınırlı erken dönem siyer rivayetlerine dayanır; anlatımda menkıbe ile tarihî kayıt ayrılmalıdır.","İbn Hişâm, es-Sîre; İbn Sa'd, et-Tabakât")
 ))

,
 Course("🌙","25 Peygamberin Hayatı","Kur’an'da adı geçen peygamberler ve kıssalarının kronolojisi",listOf(
  l("1. Hz. Âdem","Kur’an, Âdem'in yaratılışını, Allah'ın ona isimleri öğretmesini, meleklere secde emrini ve İblis'in kibir sebebiyle karşı çıkışını anlatır. Âdem ve eşinin yasaklanan ağaca yaklaşmaları, ardından tövbe etmeleri insanın hata, pişmanlık ve ilahî rahmete yönelişini öğretir. Kur'an ayrıntılı bir biyografik kronoloji vermez; sonradan aktarılan ayrıntılar rivayet olarak değerlendirilmelidir.","Bakara 2:30-39; A'râf 7:11-27; Tâhâ 20:115-123"),
  l("2. Hz. İdris","Kur’an, İdris'i dosdoğru bir peygamber olarak anar ve yüksek bir makama yükseltildiğini bildirir. Hayatının tarihî ayrıntıları Kur’an'da sınırlıdır; bu nedenle ona atfedilen meslek, icat veya uzun biyografiler kesin bilgi gibi sunulmamalıdır.","Meryem 19:56-57; Enbiyâ 21:85"),
  l("3. Hz. Nûh","Nûh, kavmini uzun yıllar gece gündüz tevhid inancına çağırmış; açık ve gizli öğüt yollarını kullanmıştır. Kavminin büyük kısmı inkârda direnince tufan gerçekleşmiş, Allah'ın emriyle gemiye iman edenler kurtulmuştur. Kur’an onun sabrını ve tebliğ mücadelesini farklı surelerde ayrıntılı biçimde anlatır.","Nûh 71:1-28; Hûd 11:25-49; Mü'minûn 23:23-30"),
  l("4. Hz. Hûd","Hûd, güçlü ve gösterişli yapılarıyla övünen Âd kavmine gönderilmiştir. Kavmini Allah'a kulluğa, kibirden ve zulümden vazgeçmeye çağırmış; inkârda ısrar eden kavim şiddetli bir rüzgârla cezalandırılmıştır. Kıssanın merkezinde güç ve servetin insanı ilahî hesaptan kurtaramayacağı uyarısı bulunur.","A'râf 7:65-72; Hûd 11:50-60; Hâkka 69:6-8"),
  l("5. Hz. Sâlih","Sâlih, Semûd kavmine gönderilmiş; kavmini tevhid ve adalete çağırmıştır. Dişi deve, kavme verilen açık bir işaret ve imtihan olarak anlatılır. Devenin öldürülmesi ve uyarıların reddedilmesi ardından kavmin helâkiyle sonuçlanır; kıssa nimete nankörlük ve toplumsal zorbalık konusunda ibret taşır.","A'râf 7:73-79; Hûd 11:61-68; Şems 91:11-15"),
  l("6. Hz. İbrâhim","İbrahim, putperestliğe karşı tevhid mücadelesi vermiş; yıldız, ay ve güneşin batıp kaybolmasından hareketle yaratılmış varlıkların ilah olamayacağını kavmine göstermiştir. Putları kırması ve ateşe atılması, ardından hicreti, Hacer ve İsmail ile ilgili imtihanlar ve Kâbe'nin temellerini yükseltmesi hayatının temel dönüm noktalarıdır. Kur’an onu hanif, teslimiyet sahibi ve tevhid önderi olarak tanıtır.","En'âm 6:74-83; Enbiyâ 21:51-70; Sâffât 37:99-113; Bakara 2:124-129"),
  l("7. Hz. Lût","Lût, ahlaki sınırları aşan ve misafirlerine saldırmaya kalkışan bir topluma gönderilmiştir. Kavmini kötülükten vazgeçmeye çağırmış; ilahî elçilerin gelişiyle iman edenler kurtarılmış, zulümde ısrar edenler helâk edilmiştir. Kıssa, ahlaki sorumluluk, misafir hakkı ve peygamber uyarısını dikkate alma konularında ele alınır.","Hûd 11:69-83; Hicr 15:57-77; Şuarâ 26:160-175"),
  l("8. Hz. İsmâil","İsmail, İbrahim'in oğludur. Kur’an onu sözünde duran ve ailesine namazı ve zekâtı emreden bir peygamber olarak anar. İbrahim ile Kâbe'nin temellerini yükseltmesi ve kurban imtihanı kıssası, teslimiyet ve baba-oğul arasındaki iman bağını gösterir. Kur’an kurban kıssasında oğlun adını açıkça vermez; İsmail olduğu yorumu İslam geleneğinde yaygındır.","Meryem 19:54-55; Bakara 2:125-129; Sâffât 37:100-107"),
  l("9. Hz. İshak","İshak, İbrahim ve eşine müjdelenen peygamberdir; Kur’an onu salihlerden ve bereketli kılınanlardan sayar. Oğlu Yakub üzerinden peygamberlik geleneği devam eder. İshak'ın hayatına dair Kur’an'daki bilgiler sınırlı olduğundan ayrıntılı tarih anlatımları siyer ve tarih rivayetleriyle karıştırılmamalıdır.","Hûd 11:69-73; Sâffât 37:112-113; Enbiyâ 21:72"),
  l("10. Hz. Ya'kûb","Ya'kub, İshak'ın oğlu ve Yusuf'un babasıdır. Yusuf'un kaybı karşısında derin üzüntü yaşamasına rağmen Allah'ın rahmetinden ümit kesmemiş, sabr-ı cemil göstermiştir. Oğullarına Allah'a yönelmeyi öğütlemiş ve yıllar sonra Yusuf'a kavuşmuştur. Kıssa aile ilişkileri, sabır ve tevekkül bakımından önemlidir.","Yûsuf 12:4-18; 12:83-101; Bakara 2:132-133"),
  l("11. Hz. Yûsuf","Yusuf'un çocukluk rüyası, kardeşlerinin kıskançlığı, kuyuya bırakılması, Mısır'da köle olarak satılması, iftiraya uğrayıp zindana girmesi ve rüyaları yorumlaması Kur’an'da tek bir surede bütünlüklü anlatılır. İktidar ve imkân sahibi olduğunda kardeşlerini affetmesi, iffet, sabır, adalet ve bağışlamanın örneğidir.","Yûsuf 12:1-111"),
  l("12. Hz. Eyyûb","Eyyûb, ağır bir imtihan karşısında Rabbine yönelen ve sabreden peygamber olarak anılır. Kur’an hastalığının ayrıntılarını veya süresini vermez; bu nedenle halk arasında anlatılan her ayrıntı sahih bilgi kabul edilmemelidir. Duası ve Allah'ın ona şifa ve ailesini yeniden lütfetmesi rahmet ve sabır konusunu öne çıkarır.","Enbiyâ 21:83-84; Sâd 38:41-44"),
  l("13. Hz. Şuayb","Şuayb, Medyen halkını Allah'a kulluğa, ölçü ve tartıda dürüstlüğe, insanların haklarını eksiltmemeye çağırmıştır. Kavmin ekonomik hileleri ve toplumsal bozgunculuğu eleştirilmiş; inkâr ve zulümde ısrar edenler cezalandırılmıştır. Kıssa ticaret ahlakı ve kul hakkı bakımından doğrudan dersler içerir.","A'râf 7:85-93; Hûd 11:84-95; Şuarâ 26:176-191"),
  l("14. Hz. Mûsâ","Musa'nın Firavun'un sarayında büyümesi, annesinin onu nehre bırakması, Medyen'e gidişi, Tûr'da vahiy alması ve Harun'la birlikte Firavun'u tevhid çağrısına davet etmesi Kur’an'da geniş yer tutar. Denizin yarılmasıyla İsrailoğulları kurtarılmış; Tur'da Tevrat verilmiş; kavmin buzağıya tapması büyük bir imtihan olmuştur. Musa kıssası zulme karşı duruş, sabır ve vahye bağlılık örneğidir.","Kasas 28:3-46; Tâhâ 20:9-98; A'râf 7:103-156"),
  l("15. Hz. Hârûn","Harun, Musa'nın kardeşi ve yardımcısıdır. Musa, tebliğ görevinde kendisine destek olması için Harun'un da görevlendirilmesini istemiştir. Musa'nın Tur'a gittiği sırada kavminin buzağıya yönelmesini engellemeye çalışmış, fakat toplumsal baskı ve kargaşayla karşılaşmıştır. Kur’an onu peygamberlik görevinde Musa'nın yanında anar.","Tâhâ 20:29-36; A'râf 7:142-150; Meryem 19:53"),
  l("16. Hz. Zülkifl","Zülkifl, Kur’an'da sabreden ve salih kullardan biri olarak anılır. Onun kimliği, yaşadığı dönem ve hayatının ayrıntıları hakkında farklı görüşler vardır. Bu nedenle kesin olmayan soy, şehir veya mucize anlatıları doğrulanmış biyografi olarak sunulmamalıdır.","Enbiyâ 21:85-86; Sâd 38:48"),
  l("17. Hz. Dâvûd","Dâvûd, Câlût'a karşı mücadele eden topluluk içinde öne çıkmış, ardından kendisine hükümranlık ve hikmet verilmiştir. Zebur'un verildiği, dağların ve kuşların onunla tesbih ettiği, demirin onun için yumuşatıldığı bildirilir. Hüküm verirken adaletli olma ve Allah'a yönelme öğütleri kıssasının önemli parçalarıdır.","Bakara 2:251; Enbiyâ 21:78-80; Sebe 34:10-11; Sâd 38:17-26"),
  l("18. Hz. Süleyman","Süleyman, Dâvûd'un oğlu olarak hükümranlık ve hikmetle donatılmıştır. Kuşların dilini anlama, karınca vadisindeki uyarıyı fark etme ve Sebe melikesiyle yaşanan olaylar Kur’an'da anlatılır. Büyük imkânların şükür ve adalet sorumluluğu doğurduğunu vurgulamış, gücün kendinden değil Allah'ın lütfundan olduğunu ifade etmiştir.","Neml 27:15-44; Enbiyâ 21:78-82; Sebe 34:12-14"),
  l("19. Hz. İlyâs","İlyas, kavmini Ba'l adlı puttan uzaklaştırıp âlemlerin Rabbi olan Allah'a kulluğa çağırmıştır. Kur’an onun tebliğini ve Allah'ın seçkin kullarından oluşunu bildirir; biyografik ayrıntılar sınırlıdır. Kıssa, toplumun alışkanlık hâline getirdiği yanlış inançlara karşı tevhid çağrısının önemini gösterir.","Sâffât 37:123-132; En'âm 6:85"),
  l("20. Hz. Elyesa","Elyesa, Kur’an'da peygamberler arasında adı geçen ve seçkin kılınan salih kullardandır. Hayatının olay örgüsü, yaşadığı yer ve dönemi hakkında Kur’an ayrıntı vermez. Bu bölümde sınırlı Kur’an bilgisi ile sonraki tarihî rivayetler birbirinden ayrılmalıdır.","En'âm 6:86; Sâd 38:48"),
  l("21. Hz. Yûnus","Yunus kavminden ayrıldıktan sonra gemi ve balık kıssasıyla anılır. Balığın karnındaki karanlıklarda yaptığı dua, Allah'ı tesbih ve tövbe etmenin önemini gösterir. Kavmi sonunda iman etmiş ve azap ertelenmiştir; Kur’an bu yönüyle toplu tövbe ve rahmet örneği sunar.","Enbiyâ 21:87-88; Sâffât 37:139-148; Yûnus 10:98"),
  l("22. Hz. Zekeriyyâ","Zekeriyya, yaşlılık döneminde kendisine hayırlı bir evlat verilmesi için dua etmiş; Allah ona Yahya'yı müjdelemiştir. Meryem'in himayesi ve onun yanında gördüğü nimetler de kıssada yer alır. Dua, ümit ve Allah'ın kudretine güven bu anlatının merkezindedir.","Âl-i İmrân 3:37-41; Meryem 19:2-11; Enbiyâ 21:89-90"),
  l("23. Hz. Yahyâ","Yahya, Zekeriyya'ya müjdelenen oğuldur. Kur’an ona çocuk yaşta hikmet verildiğini, temiz kalpli ve anne-babasına iyi davranan biri olduğunu bildirir. İsa'nın peygamberliğini doğrulayan bir peygamber olarak anılır; hayatının sonuna ilişkin ayrıntılar Kur’an'da anlatılmaz.","Âl-i İmrân 3:39; Meryem 19:12-15; En'âm 6:85"),
  l("24. Hz. Îsâ","İsa, Meryem'e babasız olarak verilen müjdeyle dünyaya gelmiş; beşikte konuşması ve Allah'ın izniyle çeşitli mucizeler göstermesi Kur’an'da anlatılmıştır. Kendisine İncil verilmiş, İsrailoğullarını tevhid ve kulluğa çağırmıştır. İslam inancında Allah'ın kulu ve elçisidir; ilah veya ilahın oğlu kabul edilmez. Çarmıha gerilme iddiası Kur’an'ın anlatımıyla uyuşmaz.","Âl-i İmrân 3:45-59; Mâide 5:110-120; Nisâ 4:157-158"),
  l("25. Hz. Muhammed","Hz. Muhammed son peygamberdir. Mekke'de doğumu, ilk vahiy, Mekke dönemi tebliği, hicret, Medine'de toplumun inşası, Hudeybiye, Mekke'nin fethi, Veda Haccı ve vefatı ayrı ve ayrıntılı 'Siyer: Hz. Muhammed'in Hayatı' bölümünde kronolojik olarak anlatılır. Bu kart o kapsamlı siyer bölümüne giriş ve yönlendirme niteliğindedir.","Ahzâb 33:40; Fetih 48; İbn Hişâm, es-Sîre; Buhârî, Megâzî")
 ))

)
private val asmaQuestions = asmaNames.mapIndexed { i, item ->
 val distractors = listOf(
  asmaNames[(i+11)%asmaNames.size].meaning,
  asmaNames[(i+29)%asmaNames.size].meaning,
  asmaNames[(i+47)%asmaNames.size].meaning
 ).distinct().take(3)
 val options = (distractors + item.meaning).sortedBy { it.hashCode() xor i }
 Question("Esmaül Hüsna", "${item.name} ismi ne anlama gelir?", options, options.indexOf(item.meaning),
  "${item.name}: ${item.meaning}. İsimlerin anlamları kaynak ve tercüme geleneğine göre küçük ifade farklılıkları gösterebilir.",
  "Esmaül Hüsna açıklamaları; Kur’an ve şerh geleneği")
}
private val questions=listOf(
 Question("Kur’an","Kur’an-ı Kerim kaç sureden oluşur?",listOf("110","112","114","116"),2,"Kur’an 114 sureden oluşur.","Kur’an-ı Kerim"),
 Question("Kur’an","Mushaf’ın ilk suresi hangisidir?",listOf("Bakara","Fâtiha","İhlâs","Nâs"),1,"Mushaf Fâtiha suresiyle başlar.","Fâtiha Suresi"),
 Question("Kur’an","En uzun sure hangisidir?",listOf("Âl-i İmrân","Nisâ","Bakara","Mâide"),2,"En uzun sure Bakara suresidir.","Kur’an-ı Kerim"),
 Question("İman","İmanın şartı kaçtır?",listOf("Dört","Beş","Altı","Yedi"),2,"Cibrîl hadisinde altı iman esası sayılır.","Müslim, Îmân 1"),
 Question("İbadet","Günde kaç vakit farz namaz vardır?",listOf("Üç","Dört","Beş","Altı"),2,"Farz namazlar beş vakittir.","Nisâ 4:103"),
 Question("Hadis","Amellerin değerinde belirleyici unsur nedir?",listOf("Niyet","Yaş","Mekân","Zenginlik"),0,"Niyet hadisi amellerin niyetlere bağlı olduğunu bildirir.","Buhârî, Bed’ü’l-vahy 1"),
 Question("Esmaül Hüsna","Er-Rahmân ne anlama gelir?",listOf("Mutlak hükümran","Engin merhamet sahibi","Her şeyi bilen","Rızık veren"),1,"Er-Rahmân rahmeti bütün varlıkları kuşatan anlamındadır.","Fâtiha 1:3"),
 Question("Fıkıh","Dört yaygın Sünnî fıkıh mezhebi hangileridir?",listOf("Hanefî, Şâfiî, Mâlikî, Hanbelî","Caferî, Zeydî, İbâzî, Hanefî","Şâfiî, Eş’arî, Mâtürîdî, Hanbelî","Hanefî, Selefî, Mâlikî, Caferî"),0,"Yaygın dört Sünnî fıkıh mezhebi bu dört mezheptir.","Fıkıh tarihi"),
 Question("Siyer","Hicret hangi şehirden hangi şehre yapılmıştır?",listOf("Medine’den Mekke’ye","Mekke’den Medine’ye","Taif’ten Mekke’ye","Kudüs’ten Medine’ye"),1,"Müslümanlar Mekke’den Medine’ye hicret etmiştir.","Siyer kaynakları"),
 Question("Peygamberler","Kur’an’da adı en çok geçen peygamber kimdir?",listOf("İbrahim","İsa","Musa","Nuh"),2,"Kur’an’da Hz. Musa’nın kıssası birçok yerde anlatılır.","Kur’an-ı Kerim"),
 Question("Sahabe","İlk halife kimdir?",listOf("Ömer","Osman","Ali","Ebû Bekir"),3,"Hz. Ebû Bekir ilk halifedir.","İslam tarihi"),
 Question("Dua","Rabbenâ âtinâ duası hangi surededir?",listOf("Bakara","Yâsîn","Meryem","Rahmân"),0,"Dua Bakara suresinin 201. ayetindedir.","Bakara 2:201"),
 Question("Ahlak","Bir kişinin arkasından hoşlanmayacağı özelliğini anmaya ne denir?",listOf("Şükür","Gıybet","İnfak","Tevekkül"),1,"Bu davranış gıybettir.","Hucurât 49:12"),
 Question("İbadet","Oruç hükümleri hangi surede açıklanır?",listOf("Bakara","Fâtiha","Enfâl","Kehf"),0,"Oruç hükümleri Bakara 183-185. ayetlerde yer alır.","Bakara 2:183-185"),
 Question("Kur’an","Kur’an’ın son suresi hangisidir?",listOf("Felak","İhlâs","Nâs","Kevser"),2,"Mushaf’ın son suresi Nâs’tır.","Kur’an-ı Kerim"),
 Question("Hadis","Hadis ilminde sened neyi ifade eder?",listOf("Rivayet zinciri","Ayetin meali","Kitabın bölümü","Şairin adı"),0,"Sened, hadisi nakleden raviler zinciridir.","Hadis usulü"),
 Question("Peygamberler","Kâbe’nin temellerini yükselten peygamberler kimlerdir?",listOf("Âdem ve Nuh","Musa ve Harun","İbrahim ve İsmail","Dâvûd ve Süleyman"),2,"Kur’an’da İbrahim ve İsmail’in Kâbe’nin temellerini yükselttiği bildirilir.","Bakara 2:127"),
 Question("İman","Tevhid ne demektir?",listOf("Allah’ın birliğine inanmak","Çok tanrılı inanç","Tarih bilmek","Dünyayı terk etmek"),0,"Tevhid Allah’ın bir ve eşsiz olduğuna inanmaktır.","İhlâs Suresi"),
 Question("Sahabe","İlk müezzin olarak tanınan sahabi kimdir?",listOf("Bilâl-i Habeşî","Hâlid b. Velîd","Selmân-ı Fârisî","Zeyd b. Sâbit"),0,"Bilâl-i Habeşî ilk müezzin olarak tanınır.","Siyer kaynakları"),
 Question("Kur’an","Kur’an’da adı açıkça geçen kadın kimdir?",listOf("Âsiye","Meryem","Hatice","Fâtıma"),1,"Hz. Meryem Kur’an’da adıyla anılır.","Meryem Suresi"),
 Question("İbadet","Hac ibadeti hangi şehirde yerine getirilir?",listOf("Medine","Kudüs","Mekke","Taif"),2,"Hac Mekke ve çevresindeki belirlenmiş kutsal mekânlarda yapılır.","Âl-i İmrân 3:97")
)
private val asmaRecognitionQuestions = asmaNames.mapIndexed { i, item ->
 val options = listOf(item.name, asmaNames[(i+17)%asmaNames.size].name, asmaNames[(i+37)%asmaNames.size].name, asmaNames[(i+59)%asmaNames.size].name)
  .distinct().sortedBy { it.hashCode() xor (i*3) }
 Question("Esmaül Hüsna", "${item.meaning} anlamına gelen güzel isim hangisidir?", options, options.indexOf(item.name),
  "${item.name}: ${item.meaning}. İsimlerin anlamları tercüme ve şerh geleneğine göre farklı ifadelerle aktarılabilir.",
  "Esmaül Hüsna açıklamaları; Kur’an ve klasik şerhler")
}
private val allQuestions = questions + asmaQuestions + asmaRecognitionQuestions


@Composable fun BirIlimApp(){
 val context=LocalContext.current
 val prefs=remember{context.getSharedPreferences("birilim_progress",Context.MODE_PRIVATE)}
 var page by remember{mutableStateOf("home")}
 var selected by remember{mutableStateOf(courses.first())}
 var search by remember{mutableStateOf("")}
 var name by remember{mutableStateOf(prefs.getString("student_name","Misafir") ?: "Misafir")}
 var score by remember{mutableIntStateOf(prefs.getInt("score",0))}
 var qi by remember{mutableIntStateOf(0)}
 var choice by remember{mutableIntStateOf(-1)}
 var checked by remember{mutableStateOf(false)}
 var completed by remember{mutableIntStateOf(prefs.getInt("completed",0))}
 LaunchedEffect(name,score,completed){prefs.edit().putString("student_name",name).putInt("score",score).putInt("completed",completed).apply()}
 MaterialTheme(colorScheme=darkColorScheme(primary=Gold,secondary=Gold,background=Deep,surface=Green,onPrimary=Deep,onBackground=Cream,onSurface=Cream)){
  Surface(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),color=Deep){
   when(page){
    "course"->CourseScreen(selected,{page="home"},{completed++})
    "library"->LibraryScreen(search,{search=it},{selected=it;page="course"},{page="home"})
    "quiz"->QuizScreen(allQuestions[qi%allQuestions.size],qi+1,score,choice,checked,{choice=it},{if(!checked&&choice>=0){checked=true;if(choice==allQuestions[qi%allQuestions.size].answer)score+=10}},{qi++;choice=-1;checked=false},{page="home"})
    "profile"->ProfileScreen(name,score,completed,{name=it},{page="home"})
    "about"->AboutScreen({page="home"})
    "quran"->QuranReaderScreen({page="home"})
    else->HomeScreen(name,score,completed,{selected=it;page="course"},{page="quiz"},{page="library"},{page="profile"},{page="about"},{page="quran"})
   }
  }
 }
}
@Composable fun HomeScreen(name:String,score:Int,done:Int,open:(Course)->Unit,quiz:()->Unit,library:()->Unit,profile:()->Unit,about:()->Unit,quran:()->Unit){
 Column(Modifier.fillMaxSize().background(Deep)){
  Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal=18.dp)){
   Row(Modifier.fillMaxWidth().padding(top=14.dp,bottom=18.dp),verticalAlignment=Alignment.CenterVertically){
    Box(Modifier.size(48.dp).background(Gold,RoundedCornerShape(16.dp)),contentAlignment=Alignment.Center){Text("ب",color=Deep,fontSize=30.sp,fontWeight=FontWeight.Bold)}
    Spacer(Modifier.width(12.dp))
    Column(Modifier.weight(1f)){Text("BİRİLİM",color=Cream,fontWeight=FontWeight.ExtraBold,fontSize=19.sp,letterSpacing=2.sp);Text("MEDRESE • İLİM YOLCULUĞU",color=Gold,fontSize=9.sp,letterSpacing=1.5.sp)}
    Text("☾",color=Gold,fontSize=30.sp)
   }
   Card(colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(26.dp),modifier=Modifier.fillMaxWidth()){
    Box{
     Column(Modifier.fillMaxWidth().padding(21.dp)){
      Text("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",color=Gold,fontSize=20.sp)
      Text("İlim yolculuğuna\nhoş geldin, $name",color=Cream,fontSize=25.sp,lineHeight=31.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=16.dp))
      Text("Her gün bir ayet, bir hadis, bir hikmet.",color=Muted,fontSize=13.sp,modifier=Modifier.padding(top=8.dp))
      Row(Modifier.fillMaxWidth().padding(top=20.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
       Stat("PUAN",score.toString());Stat("DERS",done.toString());Stat("İLİM ALANI",courses.size.toString())
      }
     }
    }
   }
   Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF25211B)),shape=RoundedCornerShape(20.dp),modifier=Modifier.fillMaxWidth().padding(top=14.dp)){
    Column(Modifier.padding(17.dp)){
     Row(verticalAlignment=Alignment.CenterVertically){Text("✦",color=Gold,fontSize=20.sp);Text("  GÜNÜN HATIRLATMASI",color=Gold,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)}
     Text("“Rabbinin yoluna hikmetle ve güzel öğütle çağır.”",color=Cream,fontSize=16.sp,fontWeight=FontWeight.SemiBold,lineHeight=23.sp,modifier=Modifier.padding(top=10.dp))
     Text("Nahl Suresi • 125. ayet",color=Muted,fontSize=11.sp,modifier=Modifier.padding(top=6.dp))
    }
   }
   Text("BUGÜN NE ÖĞRENMEK İSTERSİN?",color=Gold,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.3.sp,modifier=Modifier.padding(top=24.dp,bottom=10.dp))
   Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
    QuickCard("✧","Bilgini sına","Soru-cevap",Modifier.weight(1f),quiz)
    QuickCard("⌕","Kütüphaneyi aç","Konulara göz at",Modifier.weight(1f),library)
   }
   QuickCard("✦","Hakkımızda","Birİlim Medrese ve geliştirici",Modifier.fillMaxWidth().padding(top=10.dp),about)
   QuickCard("۞","Kur’an-ı Kerim","114 sure • Arapça metin ve meal",Modifier.fillMaxWidth().padding(top=10.dp),quran)
   Row(Modifier.fillMaxWidth().padding(top=24.dp,bottom=10.dp),verticalAlignment=Alignment.CenterVertically){Text("İLİM YOLCULUĞU",color=Gold,fontWeight=FontWeight.Bold,fontSize=12.sp,letterSpacing=1.3.sp,modifier=Modifier.weight(1f));Text("${courses.size} bölüm",color=Muted,fontSize=11.sp)}
   courses.forEach{c->CourseTile(c){open(c)}}
   Card(colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth().padding(top=10.dp,bottom=18.dp).clickable{profile()}){
    Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text("♙",color=Gold,fontSize=26.sp);Column(Modifier.weight(1f).padding(start=12.dp)){Text("Öğrenci profilin",color=Cream,fontWeight=FontWeight.Bold);Text("İlerlemeni ve puanlarını görüntüle",color=Muted,fontSize=11.sp)};Text("›",color=Gold,fontSize=25.sp)}
   }
  }
  Row(Modifier.fillMaxWidth().background(Color(0xFF0B0A09)).padding(horizontal=8.dp, vertical=10.dp),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){
   NavItem("⌂","Ana Sayfa",true){}
   NavItem("▦","Kütüphane",false,library)
   NavItem("✧","Soru Çöz",false,quiz)
   NavItem("♙","Profil",false,profile)
  }
 }
}
@Composable fun NavItem(icon:String,label:String,active:Boolean,onClick:()->Unit){
 Column(Modifier.clickable{onClick()}.padding(horizontal=10.dp,vertical=3.dp),horizontalAlignment=Alignment.CenterHorizontally){Text(icon,color=if(active)Gold else Muted,fontSize=20.sp);Text(label,color=if(active)Gold else Muted,fontSize=10.sp,fontWeight=if(active)FontWeight.Bold else FontWeight.Normal)}
}
@Composable fun Stat(label:String,value:String){Column{Text(label,color=Gold,fontSize=9.sp,fontWeight=FontWeight.Bold);Text(value,color=Cream,fontSize=18.sp,fontWeight=FontWeight.Bold)}}
@Composable fun QuickCard(icon:String,title:String,sub:String,modifier:Modifier,action:()->Unit){
 Card(modifier.clickable{action()},colors=CardDefaults.cardColors(containerColor=Color(0xFF302A21)),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(14.dp)){Text(icon,fontSize=25.sp);Text(title,color=Cream,fontWeight=FontWeight.Bold);Text(sub,color=Muted,fontSize=11.sp)}}
}
@Composable fun CourseTile(c:Course,onClick:()->Unit){
 Card(Modifier.fillMaxWidth().padding(vertical=4.dp).clickable{onClick()},colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(16.dp)){
  Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
   Box(Modifier.size(44.dp).background(Deep,RoundedCornerShape(13.dp)),contentAlignment=Alignment.Center){Text(c.icon,fontSize=22.sp)}
   Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(c.title,color=Cream,fontWeight=FontWeight.Bold);Text(c.subtitle,color=Muted,fontSize=11.sp)}
   Text("›",color=Gold,fontSize=27.sp)
  }
 }
}
@Composable fun CourseScreen(c:Course,back:()->Unit,complete:()->Unit){
 val context=LocalContext.current
 var voiceReady by remember { mutableStateOf(false) }
 var voiceWarning by remember { mutableStateOf("Türkçe erkek ses kontrol ediliyor…") }
 var isSpeaking by remember { mutableStateOf(false) }
 var isPaused by remember { mutableStateOf(false) }
 var currentChunk by remember { mutableIntStateOf(0) }
 var chunks by remember { mutableStateOf(emptyList<String>()) }
 val engineHolder=remember { arrayOfNulls<TextToSpeech>(1) }
 val tts=remember { TextToSpeech(context) { status ->
  if(status==TextToSpeech.SUCCESS){
   val engine=engineHolder[0]
   val maleVoice=engine?.voices.orEmpty().firstOrNull { v ->
    v.locale.language=="tr" && Regex("(^|[^a-z])(male|erkek)([^a-z]|$)",RegexOption.IGNORE_CASE).containsMatchIn(v.name)
   }
   if(maleVoice!=null){
    try {
     val languageResult=engine?.setLanguage(Locale("tr","TR")) ?: TextToSpeech.LANG_NOT_SUPPORTED
     engine?.voice=maleVoice
     voiceReady=languageResult>=TextToSpeech.LANG_AVAILABLE
     voiceWarning=if(voiceReady) "Doğrulanmış Türkçe erkek sesi hazır." else "Türkçe ses paketi kullanıma hazır değil. Kadın ses kullanılmayacak."
    } catch(_:Exception){ voiceReady=false; voiceWarning="Erkek ses başlatılamadı. Kadın ses kullanılmayacak." }
   } else { voiceReady=false; voiceWarning="Bu cihazda adı erkek sesi olarak doğrulanabilen Türkçe TTS sesi bulunamadı. Kadın ses kullanılmayacak." }
  } else { voiceReady=false; voiceWarning="Metin okuma motoru başlatılamadı." }
 } }
 engineHolder[0]=tts
 val lessonItems=if(c.title=="Esmaül Hüsna") asmaNames.map{Lesson(it.name,it.arabic+"\\n\\n"+it.meaning+" Bu ismi öğrenirken anlamını, Kur’an’daki kullanımını ve kulun hayatına yansıyan ahlaki yönünü birlikte düşün.", "Esmaül Hüsna kaynakları; Kur’an ayetleri ve klasik şerhler")} else c.lessons
 var activeText by remember { mutableStateOf("") }

 fun speakFrom(index:Int){
  if(!voiceReady || index>=chunks.size) return
  isSpeaking=true; isPaused=false
  chunks.drop(index).forEachIndexed { offset, part ->
   val actual=index+offset
   tts.speak(part,if(offset==0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,null,"birilim_chunk_$actual")
  }
 }
 DisposableEffect(tts){
  tts.setOnUtteranceProgressListener(object:UtteranceProgressListener(){
   override fun onStart(utteranceId:String?){}
   override fun onDone(utteranceId:String?){
    val n=utteranceId?.substringAfterLast("_")?.toIntOrNull()
    if(n!=null){
     currentChunk=n+1
     if(n+1>=chunks.size){isSpeaking=false;isPaused=false;currentChunk=0}
    }
   }
   @Deprecated("Deprecated in Java")
   override fun onError(utteranceId:String?){isSpeaking=false;isPaused=false}
   override fun onError(utteranceId:String?,errorCode:Int){isSpeaking=false;isPaused=false}
  })
  onDispose{tts.stop();tts.shutdown()}
 }
 LaunchedEffect(c.title){tts.stop();isSpeaking=false;isPaused=false;currentChunk=0}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)){
  Text("‹  KÜTÜPHANE",color=Gold,modifier=Modifier.clickable{tts.stop();back()})
  Card(colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(22.dp),modifier=Modifier.padding(vertical=16.dp)){
   Column(Modifier.padding(20.dp)){Text(c.icon,fontSize=32.sp);Text(c.title,color=Cream,fontSize=24.sp,fontWeight=FontWeight.Bold);Text(c.subtitle,color=Muted);Text("${lessonItems.size} konu • Okuma ve dinleme",color=Gold,fontSize=12.sp,modifier=Modifier.padding(top=10.dp))}
  }
  Text(if(c.title=="Esmaül Hüsna")"99 GÜZEL İSİM" else "DERSLER VE OKUMA NOTLARI",color=Gold,fontWeight=FontWeight.Bold)
  lessonItems.forEachIndexed{i,item->
   var expanded by remember(c.title,i){mutableStateOf(i==0)}
   Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(15.dp)){
    Column(Modifier.fillMaxWidth().clickable{expanded=!expanded}.padding(15.dp)){
     Row(verticalAlignment=Alignment.CenterVertically){Text("${i+1}.",color=Gold);Spacer(Modifier.width(8.dp));Text(item.title,color=Cream,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));Text(if(expanded)"−" else "+",color=Gold,fontSize=22.sp)}
     if(expanded){
      Text(item.text,color=Cream,fontSize=14.sp,lineHeight=22.sp,modifier=Modifier.padding(top=12.dp))
      Text("KAYNAK: ${item.source}",color=Gold,fontSize=11.sp,modifier=Modifier.padding(top=10.dp))
      if(activeText=="${item.title}. ${item.text}"){
       Text(voiceWarning,color=Muted,fontSize=11.sp,modifier=Modifier.padding(top=8.dp))
       Row(verticalAlignment=Alignment.CenterVertically){
        TextButton(enabled=voiceReady&&!isSpeaking&&!isPaused,onClick={activeText="${item.title}. ${item.text}";chunks=activeText.split(Regex("(?<=[.!?؟])\\s+")).filter{it.isNotBlank()};currentChunk=0;speakFrom(0)}){Text("▶ DİNLE",color=Gold)}
        TextButton(enabled=isSpeaking,onClick={tts.stop();isSpeaking=false;isPaused=true}){Text("Ⅱ DURAKLAT",color=Gold)}
        TextButton(enabled=isPaused&&voiceReady,onClick={speakFrom(currentChunk)}){Text("▶ DEVAM",color=Gold)}
        TextButton(enabled=isSpeaking||isPaused,onClick={tts.stop();isSpeaking=false;isPaused=false;currentChunk=0}){Text("■ DURDUR",color=Gold)}
       }
      } else {
       TextButton(onClick={
        tts.stop();isSpeaking=false;isPaused=false;currentChunk=0
        activeText="${item.title}. ${item.text}"
        chunks=activeText.split(Regex("(?<=[.!?؟])\\s+")).filter{it.isNotBlank()}
        if(voiceReady) speakFrom(0)
       }){Text("🔊 DİNLE",color=Gold)}
       Text(voiceWarning,color=Muted,fontSize=10.sp)
      }
      TextButton(onClick=complete){Text("✓ OKUDUM",color=Gold)}
     }
    }
   }
  }
  Button(onClick={tts.stop();back()},modifier=Modifier.fillMaxWidth().padding(top=12.dp)){Text("ANA SAYFAYA DÖN")}
 }
}
@Composable fun LibraryScreen(search:String,onSearch:(String)->Unit,open:(Course)->Unit,back:()->Unit){
 Column(Modifier.fillMaxSize().padding(18.dp)){
  Text("‹  ANA SAYFA",color=Gold,modifier=Modifier.clickable{back()})
  Text("İlim Kütüphanesi",color=Cream,fontSize=25.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(vertical=14.dp))
  OutlinedTextField(value=search,onValueChange=onSearch,modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Konu veya ders ara")})
  Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top=10.dp)){courses.filter{it.title.contains(search,true)||it.subtitle.contains(search,true)||it.lessons.any{x->x.title.contains(search,true)}||(it.title=="Esmaül Hüsna"&&asmaNames.any{x->x.name.contains(search,true)||x.meaning.contains(search,true)})}.forEach{c->CourseTile(c){open(c)}}}
 }
}
@Composable fun QuizScreen(q:Question,n:Int,score:Int,choice:Int,checked:Boolean,onChoice:(Int)->Unit,onCheck:()->Unit,next:()->Unit,back:()->Unit){
 val tone=remember{ToneGenerator(AudioManager.STREAM_MUSIC,85)}
 DisposableEffect(tone){onDispose{tone.release()}}
 LaunchedEffect(checked,choice,n){if(checked){tone.startTone(if(choice==q.answer)ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK,220)}}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)){
  Text("‹  ANA SAYFA",color=Gold,modifier=Modifier.clickable{back()})
  Text("BİLGİ YARIŞMASI",color=Gold,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=22.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("Soru $n / ${allQuestions.size}",color=Muted);Text("$score puan",color=Gold)}
  LinearProgressIndicator(progress={(n%allQuestions.size).toFloat()/allQuestions.size},modifier=Modifier.fillMaxWidth().padding(vertical=12.dp),color=Gold,trackColor=Green)
  Text(q.topic.uppercase(),color=Gold,fontSize=11.sp,fontWeight=FontWeight.Bold)
  Card(colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(20.dp),modifier=Modifier.padding(vertical=12.dp)){Text(q.text,color=Cream,fontSize=21.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(20.dp))}
  q.options.forEachIndexed{i,o->
   val selected=choice==i
   Card(Modifier.fillMaxWidth().padding(vertical=5.dp).clickable{if(!checked)onChoice(i)},colors=CardDefaults.cardColors(containerColor=if(selected)Gold.copy(.22f)else Green),shape=RoundedCornerShape(13.dp)){
    Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text("${'A'+i}",color=Gold,fontWeight=FontWeight.Bold);Spacer(Modifier.width(12.dp));Text(o,color=Cream,modifier=Modifier.weight(1f));if(selected)Text("●",color=Gold)}
   }
  }
  AnimatedVisibility(visible=checked,enter=fadeIn()+scaleIn()){
   Column{
    val ok=choice==q.answer
    Text(if(ok)"✓ DOĞRU CEVAP!" else "DOĞRU CEVAP: ${q.options[q.answer]}",color=if(ok)Gold else Color(0xFFFFB4A9),fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=12.dp))
    Text(q.note,color=Cream,modifier=Modifier.padding(top=8.dp))
    Text("Kaynak: ${q.source}",color=Gold,fontSize=11.sp)
    Button(onClick=next,modifier=Modifier.fillMaxWidth().padding(top=12.dp)){Text("SONRAKİ SORU")}
   }
  }
  if(!checked)Button(onClick=onCheck,enabled=choice>=0,modifier=Modifier.fillMaxWidth().padding(top=14.dp)){Text("CEVABI KONTROL ET")}
 }
}
@Composable fun ProfileScreen(name:String,score:Int,done:Int,onName:(String)->Unit,back:()->Unit){
 var draft by remember(name){mutableStateOf(name)}
 Column(Modifier.fillMaxSize().padding(20.dp)){Text("‹ GERİ",color=Gold,modifier=Modifier.clickable{back()});Text("ÖĞRENCİ PROFİLİ",color=Gold,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=24.dp));Text("İlim yolculuğun",color=Cream,fontSize=24.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(vertical=16.dp));OutlinedTextField(value=draft,onValueChange={draft=it},label={Text("Adın")},singleLine=true);Button(onClick={onName(draft.ifBlank{"Misafir"});back()},modifier=Modifier.fillMaxWidth().padding(top=12.dp)){Text("KAYDET")};Row(Modifier.fillMaxWidth().padding(top=28.dp),horizontalArrangement=Arrangement.SpaceEvenly){Stat("TOPLAM PUAN",score.toString());Stat("TAMAMLANAN DERS",done.toString())}}
}

@Composable fun AboutScreen(back:()->Unit){
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)){
  Text("‹  ANA SAYFA",color=Gold,modifier=Modifier.clickable{back()})
  Text("HAKKIMIZDA",color=Gold,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp,modifier=Modifier.padding(top=28.dp))
  Text("Birİlim Medrese",color=Cream,fontSize=30.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=8.dp))
  Text("Dijital ilim yolculuğu",color=Gold,fontSize=15.sp,modifier=Modifier.padding(top=5.dp))
  Card(colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(22.dp),modifier=Modifier.fillMaxWidth().padding(top=22.dp)){
   Column(Modifier.padding(20.dp)){
    Text("MİSYONUMUZ",color=Gold,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
    Text("Birİlim Medrese; Kur’an-ı Kerim’i, temel İslami ilimleri, ibadetleri, siyer ve İslam tarihini düzenli, anlaşılır ve kaynak bilinciyle öğrenmeye yardımcı olmak amacıyla tasarlanan bir eğitim uygulamasıdır.",color=Cream,fontSize=15.sp,lineHeight=24.sp,modifier=Modifier.padding(top=10.dp))
    Text("İçeriklerde mezhep farklılıklarının belirtilmesi, rivayetlerin kaynaklarının gösterilmesi ve dinî konularda güvenilir eserlerden yararlanılması temel ilkelerimizdir.",color=Muted,fontSize=13.sp,lineHeight=21.sp,modifier=Modifier.padding(top=12.dp))
   }
  }
  Card(colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(22.dp),modifier=Modifier.fillMaxWidth().padding(top=14.dp)){
   Column(Modifier.padding(20.dp)){
    Text("GELİŞTİRİCİ",color=Gold,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
    Text("Muhammed Ali Karadağ",color=Cream,fontSize=21.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=10.dp))
    Text("Birİlim Medrese • Türkiye",color=Muted,fontSize=13.sp,modifier=Modifier.padding(top=5.dp))
   }
  }
  Text("Bilgi notu: Uygulamadaki eğitim içerikleri kişisel fetva yerine geçmez. Özel dinî meselelerde ehil ve güvenilir mercilere başvurulmalıdır.",color=Muted,fontSize=12.sp,lineHeight=19.sp,modifier=Modifier.padding(top=18.dp))
  Button(onClick=back,modifier=Modifier.fillMaxWidth().padding(top=18.dp)){Text("GERİ DÖN")}
 }
}

data class QuranSurah(val number:Int,val name:String,val englishName:String,val ayahCount:Int,val revelation:String)
data class QuranAyah(val number:Int,val arabic:String,val translation:String,val audioUrl:String)
private fun fetchJson(url:String):JSONObject{
 val connection=URL(url).openConnection() as HttpURLConnection
 connection.connectTimeout=15000;connection.readTimeout=20000;connection.requestMethod="GET"
 return try { JSONObject(connection.inputStream.bufferedReader(Charsets.UTF_8).use{it.readText()}) } finally { connection.disconnect() }
}
private suspend fun fetchSurahList(): List<QuranSurah> {
 return withContext(Dispatchers.IO) {
  val data = fetchJson("https://api.alquran.cloud/v1/surah").getJSONArray("data")
  (0 until data.length()).map { i ->
   val o = data.getJSONObject(i)
   QuranSurah(o.getInt("number"), o.getString("name"), o.getString("englishName"), o.getInt("numberOfAyahs"), o.getString("revelationType"))
  }
 }
}
private suspend fun fetchSurahAyahs(number: Int): List<QuranAyah> {
 return withContext(Dispatchers.IO) {
  val data = fetchJson("https://api.alquran.cloud/v1/surah/$number/editions/quran-uthmani,tr.diyanet,ar.alafasy").getJSONArray("data")
  val arabic = data.getJSONObject(0).getJSONArray("ayahs")
  val turkish = data.getJSONObject(1).getJSONArray("ayahs")
  val recitation = data.getJSONObject(2).getJSONArray("ayahs")
  (0 until arabic.length()).map { i ->
   QuranAyah(arabic.getJSONObject(i).getInt("numberInSurah"), arabic.getJSONObject(i).getString("text"), turkish.getJSONObject(i).getString("text"), recitation.getJSONObject(i).optString("audio"))
  }
 }
}
@Composable fun QuranReaderScreen(back:()->Unit){
 var surahs by remember { mutableStateOf(emptyList<QuranSurah>()) }
 var selected by remember { mutableStateOf<QuranSurah?>(null) }
 var ayahs by remember { mutableStateOf(emptyList<QuranAyah>()) }
 var search by remember { mutableStateOf("") }
 var loading by remember { mutableStateOf(false) }
 var error by remember { mutableStateOf("") }
 var audioPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
 var activeAyah by remember { mutableIntStateOf(0) }
 var audioLoading by remember { mutableStateOf(false) }
 var audioPlaying by remember { mutableStateOf(false) }
 var audioPaused by remember { mutableStateOf(false) }
 fun stopRecitation(){
  try{audioPlayer?.stop()}catch(_:Exception){}
  audioPlayer?.release();audioPlayer=null;audioLoading=false;audioPlaying=false;audioPaused=false;activeAyah=0
 }
 fun playRecitation(ayah:QuranAyah){
  stopRecitation()
  if(ayah.audioUrl.isBlank()) return
  val player=MediaPlayer()
  audioPlayer=player;activeAyah=ayah.number;audioLoading=true
  try{
   player.setDataSource(ayah.audioUrl)
   player.setOnPreparedListener{it.start();audioLoading=false;audioPlaying=true;audioPaused=false}
   player.setOnCompletionListener{it.release();if(audioPlayer===it)audioPlayer=null;audioLoading=false;audioPlaying=false;audioPaused=false}
   player.setOnErrorListener{mp,_,_->mp.release();audioPlayer=null;audioLoading=false;audioPlaying=false;audioPaused=false;true}
   player.prepareAsync()
  }catch(_:Exception){player.release();audioPlayer=null;audioLoading=false;audioPlaying=false;audioPaused=false}
 }
 DisposableEffect(Unit){onDispose{audioPlayer?.release()}}
 LaunchedEffect(Unit){
  loading=true;error=""
  try{surahs=fetchSurahList();if(surahs.size!=114) error="Sure listesi eksik geldi; bağlantıyı yenileyin."}
  catch(e:Exception){error="Kur’an verisi alınamadı. İnternet bağlantınızı kontrol edip yeniden deneyin."}
  loading=false
 }
 LaunchedEffect(selected?.number){
  val current=selected
  if(current!=null){
   loading=true;error="";ayahs=emptyList()
   try{ayahs=fetchSurahAyahs(current.number)}
   catch(e:Exception){error="Bu surenin Arapça metni ve meali yüklenemedi. Yeniden deneyin."}
   loading=false
  }
 }
 Column(Modifier.fillMaxSize().background(Deep).padding(18.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){
   Text(if(selected==null)"‹  ANA SAYFA" else "‹  SURE LİSTESİ",color=Gold,modifier=Modifier.clickable{stopRecitation();if(selected!=null){selected=null;ayahs=emptyList()}else back()})
   Spacer(Modifier.weight(1f))
   Text("KUR’AN-I KERİM",color=Gold,fontSize=11.sp,fontWeight=FontWeight.Bold)
  }
  if(selected==null){
   Text("Sureler",color=Cream,fontSize=27.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=18.dp,bottom=12.dp))
   OutlinedTextField(value=search,onValueChange={search=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Sure adı veya numarası ara")})
   if(loading) CircularProgressIndicator(color=Gold,modifier=Modifier.padding(20.dp))
   if(error.isNotBlank()) Text(error,color=Color(0xFFFFC2B8),modifier=Modifier.padding(10.dp))
   Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top=8.dp)){
    surahs.filter{it.name.contains(search,true)||it.englishName.contains(search,true)||it.number.toString()==search.trim()}.forEach{surah->
     Card(Modifier.fillMaxWidth().padding(vertical=4.dp).clickable{selected=surah},colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(14.dp)){
      Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
       Box(Modifier.size(38.dp).background(Deep,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){Text(surah.number.toString(),color=Gold,fontWeight=FontWeight.Bold)}
       Column(Modifier.weight(1f).padding(start=12.dp)){Text(surah.name,color=Cream,fontSize=19.sp,fontWeight=FontWeight.SemiBold);Text("${surah.englishName} • ${surah.ayahCount} ayet • ${surah.revelation}",color=Muted,fontSize=11.sp)}
       Text("›",color=Gold,fontSize=24.sp)
      }
     }
    }
   }
   Text("Sure bilgileri ve ayet metinleri çevrimiçi AlQuran Cloud hizmetinden alınır.",color=Muted,fontSize=10.sp,modifier=Modifier.padding(top=8.dp))
  }else{
   val chosen=selected!!
   Text(chosen.name,color=Cream,fontSize=26.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=18.dp))
   Text("${chosen.englishName} • ${chosen.ayahCount} ayet • ${chosen.revelation}",color=Muted,fontSize=12.sp)
   if(loading) CircularProgressIndicator(color=Gold,modifier=Modifier.padding(20.dp))
   if(error.isNotBlank()) Text(error,color=Color(0xFFFFC2B8),modifier=Modifier.padding(10.dp))
   Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top=10.dp)){
    ayahs.forEach{ayah->
     Card(Modifier.fillMaxWidth().padding(vertical=6.dp),colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(16.dp)){
      Column(Modifier.padding(16.dp)){
       Text(ayah.number.toString(),color=Gold,fontSize=11.sp,fontWeight=FontWeight.Bold)
       Text(ayah.arabic,color=Cream,fontSize=25.sp,lineHeight=43.sp,textAlign=androidx.compose.ui.text.style.TextAlign.End,modifier=Modifier.fillMaxWidth().padding(top=10.dp))
       Divider(color=Gold.copy(alpha=.3f),modifier=Modifier.padding(vertical=12.dp))
       Text(ayah.translation,color=Cream,fontSize=15.sp,lineHeight=24.sp)
       Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.padding(top=8.dp)){
        TextButton(onClick={playRecitation(ayah)}){Text("▶ TİLAVET",color=Gold)}
        if(activeAyah==ayah.number){
         if(audioLoading) Text("Yükleniyor…",color=Muted,fontSize=11.sp)
         if(audioPlaying) TextButton(onClick={audioPlayer?.pause();audioPlaying=false;audioPaused=true}){Text("Ⅱ DURAKLAT",color=Gold)}
         if(audioPaused) TextButton(onClick={audioPlayer?.start();audioPlaying=true;audioPaused=false}){Text("▶ DEVAM",color=Gold)}
         if(audioPlaying||audioPaused||audioLoading) TextButton(onClick={stopRecitation()}){Text("■ DURDUR",color=Gold)}
        }
       }
      }
     }
    }
   }
   Text("Arapça metin: Quran Uthmani • Türkçe meal: Diyanet İşleri • Tilavet: Mishary Rashid Alafasy. Çevrimiçi kaynak kullanılır.",color=Muted,fontSize=10.sp,modifier=Modifier.padding(top=8.dp))
  }
 }
}
