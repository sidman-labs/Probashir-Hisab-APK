package com.sidmansolution.probashirhisab.ui.printreport

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidmansolution.probashirhisab.data.Txn
import com.sidmansolution.probashirhisab.data.UserRow
import com.sidmansolution.probashirhisab.pdf.PdfReportGenerator
import com.sidmansolution.probashirhisab.pdf.ReportOptions
import com.sidmansolution.probashirhisab.ui.components.ToastType
import com.sidmansolution.probashirhisab.ui.components.border1
import com.sidmansolution.probashirhisab.ui.forms.AppTextField
import com.sidmansolution.probashirhisab.ui.forms.FooterText
import com.sidmansolution.probashirhisab.ui.theme.AppPalette
import com.sidmansolution.probashirhisab.ui.theme.HindSiliguri
import com.sidmansolution.probashirhisab.ui.theme.Nunito
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PrintReportScreen(
    palette: AppPalette,
    txns: List<Txn>,
    user: UserRow,
    currency: String,
    onToast: (String, ToastType) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }

    var incOn by remember { mutableStateOf(true) }
    var expOn by remember { mutableStateOf(true) }
    var remOn by remember { mutableStateOf(true) }
    var savOn by remember { mutableStateOf(true) }
    var detOn by remember { mutableStateOf(true) }
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 24.dp)
    ) {
        // Purple hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF7B1FA2), Color(0xFF4A148C))))
                .padding(24.dp)
        ) {
            Column {
                Text("🖨️ রিপোর্ট প্রিন্ট করুন", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text("পিডিএফ ডাউনলোড বা প্রিন্ট করুন", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f), fontFamily = HindSiliguri)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Options card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface)
                .border1(palette)
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Tune, contentDescription = null, tint = Color(0xFF7B1FA2), modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("রিপোর্টে কী অন্তর্ভুক্ত করবেন?", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.text2, fontFamily = HindSiliguri)
            }
            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CheckTile(palette, "💰 মোট আয়", incOn, Modifier.weight(1f)) { incOn = !incOn }
                CheckTile(palette, "💸 মোট খরচ", expOn, Modifier.weight(1f)) { expOn = !expOn }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CheckTile(palette, "🌍 মোট রেমিট্যান্স", remOn, Modifier.weight(1f)) { remOn = !remOn }
                CheckTile(palette, "🏦 নেট সঞ্চয়", savOn, Modifier.weight(1f)) { savOn = !savOn }
            }
            Spacer(Modifier.height(8.dp))
            CheckTile(palette, "📋 বিস্তারিত লেনদেন তালিকা", detOn, Modifier.fillMaxWidth()) { detOn = !detOn }

            Spacer(Modifier.height(14.dp))
            Text("তারিখ পরিসীমা", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.text2, fontFamily = HindSiliguri)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("শুরুর তারিখ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, modifier = Modifier.padding(bottom = 6.dp))
                    AppTextField(palette, from, { from = it }, "", isDate = true)
                }
                Column(Modifier.weight(1f)) {
                    Text("শেষ তারিখ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, modifier = Modifier.padding(bottom = 6.dp))
                    AppTextField(palette, to, { to = it }, "", isDate = true)
                }
            }
            Text(
                "ℹ খালি রাখলে সব লেনদেন অন্তর্ভুক্ত হবে",
                fontSize = 11.sp, color = palette.text3, fontFamily = HindSiliguri,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(Modifier.height(16.dp))

            // Generate button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF9C27B0), Color(0xFF7B1FA2))))
                    .clickable(enabled = !busy) {
                        if (from.isNotBlank() && to.isNotBlank() && from > to) {
                            onToast("শুরুর তারিখ শেষ তারিখের পরে হতে পারে না!", ToastType.ERROR)
                            return@clickable
                        }
                        busy = true
                        scope.launch {
                            val file = withContext(Dispatchers.IO) {
                                PdfReportGenerator.generate(
                                    context, user, txns,
                                    ReportOptions(
                                        includeIncome = incOn,
                                        includeExpense = expOn,
                                        includeRemit = remOn,
                                        includeSavings = savOn,
                                        includeDetails = detOn,
                                        fromDate = from.ifBlank { null },
                                        toDate = to.ifBlank { null }
                                    )
                                )
                            }
                            busy = false
                            onToast("📄 রিপোর্ট তৈরি হয়েছে!", ToastType.SUCCESS)
                            withContext(Dispatchers.Main) {
                                PdfReportGenerator.share(context, file)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (busy) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("📄 রিপোর্ট তৈরি করুন ও প্রিন্ট করুন", color = Color.White, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        FooterText(palette)
    }
}

@Composable
private fun CheckTile(palette: AppPalette, label: String, checked: Boolean, modifier: Modifier = Modifier, onToggle: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (checked) palette.blueBg else palette.surface2)
            .border(1.5.dp, if (checked) palette.primary else palette.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(if (checked) palette.primary else Color.Transparent)
                .border(1.5.dp, if (checked) palette.primary else palette.text3, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (checked) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (checked) palette.primary else palette.text2,
            fontFamily = HindSiliguri
        )
    }
}
