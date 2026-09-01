package com.sidmansolution.probashirhisab.ui.report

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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidmansolution.probashirhisab.data.Txn
import com.sidmansolution.probashirhisab.ui.components.ToastType
import com.sidmansolution.probashirhisab.ui.components.border1
import com.sidmansolution.probashirhisab.ui.forms.AppTextField
import com.sidmansolution.probashirhisab.ui.forms.FooterText
import com.sidmansolution.probashirhisab.ui.theme.AppPalette
import com.sidmansolution.probashirhisab.ui.theme.HindSiliguri
import com.sidmansolution.probashirhisab.ui.theme.Nunito
import com.sidmansolution.probashirhisab.util.BanglaDigits
import com.sidmansolution.probashirhisab.util.CurrencyUtil
import com.sidmansolution.probashirhisab.util.DateUtil

@Composable
fun ReportScreen(
    palette: AppPalette,
    txns: List<Txn>,
    currency: String,
    onClearAll: () -> Unit,
    onToast: (String, ToastType) -> Unit
) {
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    var appliedFrom by remember { mutableStateOf<String?>(null) }
    var appliedTo by remember { mutableStateOf<String?>(null) }

    val filtered = txns.filter { t ->
        (appliedFrom == null || t.date >= appliedFrom!!) &&
        (appliedTo == null || t.date <= appliedTo!!)
    }
    val inc = filtered.filter { it.type == "income" }
    val exp = filtered.filter { it.type == "expense" }
    val rem = filtered.filter { it.type == "remittance" }
    val incSum = inc.sumOf { it.amount }
    val expSum = exp.sumOf { it.amount }
    val remSum = rem.sumOf { it.amount }
    val net = incSum - expSum - remSum

    val periodBadge = if (appliedFrom != null || appliedTo != null) {
        val f = appliedFrom?.let { DateUtil.fmtShort(it) } ?: "শুরু"
        val t = appliedTo?.let { DateUtil.fmtShort(it) } ?: "আজ"
        "$f — $t"
    } else "সব সময়"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 24.dp)
    ) {
        // Gold hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFFFB300), Color(0xFFFF8F00))))
                .padding(24.dp)
        ) {
            Column {
                Text("📊 আর্থিক রিপোর্ট", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text("আপনার সামগ্রিক আর্থিক অবস্থা", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f), fontFamily = HindSiliguri)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(periodBadge, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White, fontFamily = HindSiliguri)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Date filter card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface)
                .border1(palette)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = palette.primary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("তারিখ ফিল্টার করুন", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.text2, fontFamily = HindSiliguri)
            }
            Spacer(Modifier.height(12.dp))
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
            Spacer(Modifier.height(10.dp))
            // Apply
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.primary)
                    .clickable {
                        if (from.isNotBlank() && to.isNotBlank() && from > to) {
                            onToast("শুরুর তারিখ শেষ তারিখের পরে হতে পারে না!", ToastType.ERROR)
                        } else {
                            appliedFrom = from.ifBlank { null }
                            appliedTo = to.ifBlank { null }
                            if (from.isNotBlank() || to.isNotBlank()) {
                                val f = from.ifBlank { "শুরু" }.let { if (from.isBlank()) it else DateUtil.fmtShort(it) }
                                val t = to.ifBlank { "এখন" }.let { if (to.isBlank()) it else DateUtil.fmtShort(it) }
                                onToast("📅 $f থেকে $t", ToastType.INFO)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("🔍 ফিল্টার প্রয়োগ করুন", color = Color.White, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.height(6.dp))
            // Reset
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, palette.border, RoundedCornerShape(10.dp))
                    .clickable {
                        from = ""; to = ""; appliedFrom = null; appliedTo = null
                        onToast("🔄 ফিল্টার রিসেট হয়েছে", ToastType.INFO)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("সব রিসেট করুন", color = palette.text2, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Stat rows
        ReportRow(palette, Icons.Filled.ArrowDownward, palette.greenBg, palette.greenD, "মোট আয়", "${currency}${CurrencyUtil.fmt(incSum)}", "${BanglaDigits.count(inc.size)}")
        Spacer(Modifier.height(12.dp))
        ReportRow(palette, Icons.Filled.ArrowUpward, palette.redBg, palette.redD, "মোট খরচ", "${currency}${CurrencyUtil.fmt(expSum)}", "${BanglaDigits.count(exp.size)}")
        Spacer(Modifier.height(12.dp))
        ReportRow(palette, Icons.Filled.Send, palette.blueBg, palette.primary, "মোট রেমিট্যান্স", "${currency}${CurrencyUtil.fmt(remSum)}", "${BanglaDigits.count(rem.size)}")
        Spacer(Modifier.height(12.dp))
        ReportRow(palette, Icons.Filled.Savings, palette.goldBg, palette.gold, "নেট সঞ্চয়", "${currency}${CurrencyUtil.fmt(net)}", "${BanglaDigits.count(filtered.size)} মোট")

        Spacer(Modifier.height(20.dp))

        // Clear all
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(2.dp, palette.redBg, RoundedCornerShape(14.dp))
                .clickable {
                    if (txns.isEmpty()) {
                        onToast("কোনো লেনদেন নেই!", ToastType.INFO)
                    } else {
                        onClearAll()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text("🗑️ সব লেনদেন মুছুন", color = palette.redD, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(Modifier.height(20.dp))
        FooterText(palette)
    }
}

@Composable
private fun ReportRow(
    palette: AppPalette,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    label: String,
    value: String,
    count: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
            .border1(palette)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 13.sp, color = palette.text2, fontFamily = HindSiliguri, fontWeight = FontWeight.Medium)
            Text(value, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 20.sp, color = iconTint, modifier = Modifier.padding(top = 2.dp))
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(palette.surface2)
                .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(count, fontSize = 11.sp, color = palette.text3, fontWeight = FontWeight.SemiBold, fontFamily = HindSiliguri)
        }
    }
}
