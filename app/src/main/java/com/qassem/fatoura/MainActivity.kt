package com.qassem.fatoura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor

/** Two languages, one screen. Arabic is the default because that is who the app is for. */
/** Arabic digits for the big number, whatever font the device has. */
private val BigNumberFont = FontFamily(Font(R.font.noto_sans_arabic))

private object L {
  var ar by mutableStateOf(true)
  fun t(en: String, arText: String) = if (ar) arText else en
}

private fun money(v: Double): String {
  // One numeral system on the whole screen: Western digits with a dot for the decimal separator.
  // Mixing Arabic-Indic and Western digits looked wrong side by side, and a comma decimal mark reads
  // as a thousands separator to many people (115,50 -> eleven thousand five hundred and fifty).
  return String.format(Locale.US, "%.2f", v)
}

/** The one ad in the app: a banner at the bottom of the screen. */
private const val BANNER_UNIT = "ca-app-pub-9364958832360252/8186603314"

@Composable
private fun BannerAd() {
  // A fixed-height box: an AndroidView given only a width measures to nothing and then paints at the
  // top of the window, over the title. The box gives it real bounds where it belongs.
  Box(Modifier.fillMaxWidth().height(58.dp).padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
    AndroidView(
      modifier = Modifier.fillMaxWidth().fillMaxHeight(),
      factory = { context ->
        AdView(context).apply {
          adUnitId = BANNER_UNIT
          setAdSize(AdSize.BANNER)
          loadAd(AdRequest.Builder().build())
        }
      }
    )
  }
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF0F5132))) {
        val dir = if (L.ar) LayoutDirection.Rtl else LayoutDirection.Ltr
        CompositionLocalProvider(LocalLayoutDirection provides dir) {
          Surface(color = MaterialTheme.colorScheme.background) { BillScreen() }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillScreen() {
  val ctx = LocalContext.current
  var total by remember { mutableStateOf("") }
  var people by remember { mutableStateOf(2) }
  var tip by remember { mutableStateOf(10) }
  var discount by remember { mutableStateOf("") }
  var copied by remember { mutableStateOf(false) }

  val totalV = total.replace(',', '.').toDoubleOrNull() ?: 0.0
  val discountV = discount.replace(',', '.').toDoubleOrNull() ?: 0.0
  val afterDiscount = (totalV - discountV).coerceAtLeast(0.0)
  val tipV = afterDiscount * tip / 100.0
  val grand = afterDiscount + tipV
  val each = if (people > 0) grand / people else 0.0
  val eachUp = ceil(each)
  val extra = eachUp * people - grand

  Column(Modifier.fillMaxSize().safeDrawingPadding()) {
    // The banner is pinned above the scrolling content. Placed at the bottom of the column the ad view
    // drew itself at the top of the window instead, over the title, so it lives where it renders.
    BannerAd()
    // Keep a real gap between the banner and the first thing you can tap: an accidental tap on an ad
    // is a policy violation, and the language button sits at the top of the content.
    Spacer(Modifier.height(26.dp))
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, bottom = 18.dp)) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Text(L.t("Split the bill", "قسّم الفاتورة"), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      TextButton(onClick = { L.ar = !L.ar }) { Text(if (L.ar) "EN" else "ع") }
    }
    Text(L.t("Works offline. Your numbers stay on the phone.", "بيشتغل من غير إنترنت. أرقامك بتفضل على الموبايل."),
      fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)

    Spacer(Modifier.height(16.dp))
    OutlinedTextField(
      value = total, onValueChange = { total = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
      label = { Text(L.t("Bill total", "إجمالي الفاتورة")) }, singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())

    Spacer(Modifier.height(10.dp))
    OutlinedTextField(
      value = discount, onValueChange = { discount = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
      label = { Text(L.t("Discount (optional)", "خصم (اختياري)")) }, singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())

    Spacer(Modifier.height(16.dp))
    Text(L.t("People", "عدد الأشخاص"), fontWeight = FontWeight.Bold, fontSize = 15.sp)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      FilledTonalButton(onClick = { if (people > 1) people-- }) { Text("−", fontSize = 20.sp) }
      Text(people.toString(), fontSize = 22.sp, fontWeight = FontWeight.Bold)
      FilledTonalButton(onClick = { if (people < 50) people++ }) { Text("+", fontSize = 20.sp) }
    }

    Spacer(Modifier.height(16.dp))
    Text(L.t("Tip", "البقشيش"), fontWeight = FontWeight.Bold, fontSize = 15.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf(0, 5, 10, 12, 15).forEach { p ->
        FilterChip(selected = tip == p, onClick = { tip = p },
          label = { Text("$p%") })
      }
    }

    Spacer(Modifier.height(20.dp))
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
      Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(L.t("Each person pays", "نصيب كل واحد"), fontSize = 15.sp)
        // The number carries its own Arabic font: the system font turned the Arabic-Indic digits into empty
        // boxes at this size, so the app ships the glyphs instead of trusting the device.
        Text(money(each), fontSize = 34.sp, fontFamily = BigNumberFont, color = MaterialTheme.colorScheme.primary)
        Text(L.t("Total with tip: " + money(grand), "الإجمالي مع البقشيش: " + money(grand)), fontSize = 14.sp)
        Text(L.t("Tip: " + money(tipV), "البقشيش: " + money(tipV)), fontSize = 14.sp)
        if (extra > 0.004) Text(
          L.t("If everyone pays " + money(eachUp) + ", that is " + money(extra) + " more than the bill.",
              "لو كل واحد دفع " + money(eachUp) + "، يبقى زايد " + money(extra) + " عن الفاتورة."),
          fontSize = 13.sp, color = MaterialTheme.colorScheme.outline)
      }
    }

    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
      Button(onClick = {
        val txt = if (L.ar) "الفاتورة ${money(grand)} ÷ $people = ${money(each)} للفرد"
        else "Bill ${money(grand)} / $people = ${money(each)} each"
        try {
          val cm = ctx.getSystemService(android.content.ClipboardManager::class.java)
          cm.setPrimaryClip(android.content.ClipData.newPlainText("split", txt))
          copied = true
        } catch (e: Exception) { }
      }) { Text(L.t("Copy the result", "انسخ النتيجة")) }
      // "Start over" and not "Clear": next to "Copy the result" a two-letter difference read as the
      // same button, and one of them wipes what the user typed.
      OutlinedButton(onClick = { total = ""; discount = ""; people = 2; tip = 10; copied = false }) {
        Text(L.t("Start over", "ابدأ من جديد"))
      }
    }
    if (copied) Text(L.t("Copied.", "اتنسخت."), fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))

    Spacer(Modifier.height(18.dp))
    Text(L.t("Your numbers stay on this phone. The only thing that leaves the phone is the ad request itself, and that is what keeps the app free.",
             "أرقامك بتفضل على الموبايل. الحاجة الوحيدة اللي بتطلع من الموبايل هي طلب الإعلان نفسه — وهو اللي بيخلّي التطبيق مجاني."),
      fontSize = 12.sp, color = MaterialTheme.colorScheme.outline, textAlign = TextAlign.Start)
    // keep the last row clear of the system navigation bar
    Spacer(Modifier.height(40.dp))
    }
  }
}
