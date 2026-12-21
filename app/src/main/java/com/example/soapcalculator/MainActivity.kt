Package com.example.soapcalculator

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SoapCalculatorApp() }
    }
}

private fun number(value: String, fallback: Double): Double =
    value.replace(',', '.').toDoubleOrNull() ?: fallback

private fun fmt(value: Double): String =
    String.format(Locale.getDefault(), "%.1f", value)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoapCalculatorApp() {
    var oilKg by remember { mutableStateOf("6") }
    var sap by remember { mutableStateOf("0.190") }
    var superfat by remember { mutableFloatStateOf(5f) }
    var purity by remember { mutableFloatStateOf(90f) }
    var concentration by remember { mutableFloatStateOf(30f) }

    val oil = number(oilKg, 0.0)
    val sapValue = number(sap, 0.190)
    val valid = oil > 0 && sapValue > 0 && purity > 0 && concentration > 0 && concentration < 100
    val pureKoh = if (valid) oil * 1000.0 * sapValue * (1.0 - superfat / 100.0) else 0.0
    val commercialKoh = if (valid) pureKoh / (purity / 100.0) else 0.0
    val water = if (valid) commercialKoh * (100.0 - concentration) / concentration else 0.0

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF287A46),
            secondary = androidx.compose.ui.graphics.Color(0xFF527A60)
        )
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Soap Calculator", fontWeight = FontWeight.Bold)
                            Text("حاسبة صناعة الصابون", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("بيانات الوصفة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                NumberField("كمية زيت الزيتون (كغ)", oilKg) { oilKg = it }
                NumberField("عامل التصبن KOH (غ/غ)", sap) { sap = it }

                SliderField(
                    title = "فائض الزيت (Superfat)",
                    value = superfat,
                    range = 0f..10f,
                    suffix = "%"
                ) { superfat = it }

                SliderField(
                    title = "نقاوة هيدروكسيد البوتاسيوم",
                    value = purity,
                    range = 70f..100f,
                    suffix = "%"
                ) { purity = it }

                SliderField(
                    title = "تركيز محلول KOH",
                    value = concentration,
                    range = 20f..40f,
                    suffix = "%"
                ) { concentration = it }

                HorizontalDivider()

                Text("نتائج الحساب", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (valid) {
                    ResultCard("KOH التجاري المطلوب", "${fmt(commercialKoh)} غرام")
                    ResultCard("الماء المطلوب", "${fmt(water)} غرام")
                    ResultCard("KOH النقي المحسوب", "${fmt(pureKoh)} غرام")
                } else {
                    Text("يرجى إدخال قيم صحيحة وأكبر من الصفر.", color = MaterialTheme.colorScheme.error)
                }

                OutlinedButton(
                    onClick = {
                        oilKg = "6"
                        sap = "0.190"
                        superfat = 5f
                        purity = 90f
                        concentration = 30f
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("إعادة ضبط القيم") }

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("تنبيه سلامة مهم", fontWeight = FontWeight.Bold)
                        Text(
                            "KOH مادة كاوية تسبب حروقاً خطيرة. ارتدِ نظارات واقية وقفازات مناسبة واعمل بتهوية جيدة. أضف KOH ببطء إلى الماء، ولا تضف الماء إلى KOH. تحقّق من مواصفات الزيت ونقاوة المادة قبل التصنيع."
                        )
                    }
                }

                Text(
                    "تنبيه: النتائج تقديرية وتعتمد على عامل التصبن المدخل ونقاوة KOH. راجع القيم بمصدر موثوق أو حاسبة تصبن متخصصة قبل تصنيع دفعة فعلية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

@Composable
private fun SliderField(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    suffix: String,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontWeight = FontWeight.Medium)
            Text("${value.toInt()}$suffix", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

@Composable
private fun ResultCard(title: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}
