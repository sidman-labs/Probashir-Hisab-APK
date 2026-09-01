package com.sidmansolution.probashirhisab.ui.dashboard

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidmansolution.probashirhisab.data.TYPE_EXPENSE
import com.sidmansolution.probashirhisab.data.TYPE_INCOME
import com.sidmansolution.probashirhisab.data.TYPE_REMITTANCE
import com.sidmansolution.probashirhisab.data.UserRow
import com.sidmansolution.probashirhisab.ui.Page
import com.sidmansolution.probashirhisab.ui.components.EmptyState
import com.sidmansolution.probashirhisab.ui.components.SectionTitle
import com.sidmansolution.probashirhisab.ui.components.TxnItem
import com.sidmansolution.probashirhisab.ui.components.border1
import com.sidmansolution.probashirhisab.ui.theme.AppPalette
import com.sidmansolution.probashirhisab.ui.theme.HindSiliguri
import com.sidmansolution.probashirhisab.ui.theme.Nunito
import com.sidmansolution.probashirhisab.util.BanglaDigits
import com.sidmansolution.probashirhisab.util.CurrencyUtil

@Composable
fun DashboardScreen(
    palette: AppPalette,
    txns: List<com.sidmansolution.probashirhisab.data.Txn>,
    currency: String,
    user: UserRow,
    onNav: (Page) -> Unit,
    onDelete: (Long) -> Unit
) {
    val inc = txns.filter { it.type == TYPE_INCOME }.sumOf { it.amount }
    val exp = txns.filter { it.type == TYPE_EXPENSE }.sumOf { it.amount }
    val rem = txns.filter { it.type == TYPE_REMITTANCE }.sumOf { it.amount }
    val savings = inc - exp - rem
    val year = BanglaDigits.to(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 24.dp)
    ) {
        // ── Balance hero ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(palette.primaryDark, palette.primary, palette.accent)
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    "💰 মোট সঞ্চয়",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.75f),
                    fontFamily = HindSiliguri
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        currency,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.75f),
                        fontFamily = Nunito,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                    Text(
                        CurrencyUtil.fmt(savings),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontFamily = Nunito,
                        letterSpacing = (-1).sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "আয় − খরচ − রেমিট্যান্স",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    fontFamily = HindSiliguri
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HeroStat(currency, inc, "💰 আয়", Modifier.weight(1f))
                    HeroStat(currency, exp, "💸 খরচ", Modifier.weight(1f))
                    HeroStat(currency, rem, "🌍 রেমিট্যান্স", Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // ── Quick actions ──
        SectionTitle("দ্রুত যোগ করুন", palette)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickAction(palette, Icons.Filled.Add, "আয়", palette.greenBg, palette.greenD, Modifier.weight(1f)) { onNav(Page.INCOME) }
            QuickAction(palette, Icons.Filled.Remove, "খরচ", palette.redBg, palette.redD, Modifier.weight(1f)) { onNav(Page.EXPENSE) }
            QuickAction(palette, Icons.Filled.Send, "পাঠান", palette.blueBg, palette.primary, Modifier.weight(1f)) { onNav(Page.REMIT) }
            QuickAction(palette, Icons.Filled.BarChart, "রিপোর্ট", palette.goldBg, palette.gold, Modifier.weight(1f)) { onNav(Page.REPORT) }
        }

        Spacer(Modifier.height(22.dp))

        // ── Recent transactions ──
        SectionTitle("সাম্প্রতিক লেনদেন", palette, "সব দেখুন →") { onNav(Page.TRANSACTIONS) }
        if (txns.isEmpty()) {
            EmptyState(palette)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                txns.take(5).forEach { t ->
                    TxnItem(
                        txn = t, palette = palette, currency = currency,
                        showEdit = false,
                        onDelete = { onDelete(t.id) }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "© $year প্রবাসীর হিসাব | Developed by: SidMan Solution",
            fontSize = 11.sp,
            color = palette.text3,
            fontFamily = Nunito,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun HeroStat(currency: String, value: Double, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
            .padding(vertical = 11.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "$currency${CurrencyUtil.fmt(value)}",
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = Color.White
        )
        Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.65f), fontFamily = HindSiliguri, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun QuickAction(
    palette: AppPalette,
    icon: ImageVector,
    label: String,
    iconBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
            .border1(palette)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, maxLines = 1)
    }
}
