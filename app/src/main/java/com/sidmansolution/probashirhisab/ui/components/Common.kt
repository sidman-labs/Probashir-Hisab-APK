package com.sidmansolution.probashirhisab.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidmansolution.probashirhisab.data.Txn
import com.sidmansolution.probashirhisab.ui.theme.AppPalette
import com.sidmansolution.probashirhisab.ui.theme.HindSiliguri
import com.sidmansolution.probashirhisab.ui.theme.Nunito
import com.sidmansolution.probashirhisab.util.BanglaDigits
import com.sidmansolution.probashirhisab.util.CurrencyUtil
import com.sidmansolution.probashirhisab.util.DateUtil

/** The gradient submit buttons (green/red/blue) like the demo. */
@Composable
fun GradientButton(
    text: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(gradient))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
    }
}

@Composable
fun SectionTitle(title: String, palette: AppPalette, seeAll: String? = null, onSeeAll: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = palette.text, modifier = Modifier.weight(1f))
        if (seeAll != null) {
            Text(
                seeAll,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.primary,
                fontFamily = HindSiliguri,
                modifier = Modifier.clickable(onClick = { onSeeAll?.invoke() })
            )
        }
    }
}

@Composable
fun EmptyState(palette: AppPalette, message: String = "কোনো লেনদেন পাওয়া যায়নি") {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("📭", fontSize = 52.sp, color = palette.text3.copy(alpha = 0.35f))
        Spacer(Modifier.height(12.dp))
        Text(message, fontSize = 14.sp, color = palette.text3, fontFamily = HindSiliguri)
    }
}

private fun typeIcon(type: String): ImageVector = when (type) {
    "income" -> Icons.Filled.ArrowDownward
    "expense" -> Icons.Filled.ArrowUpward
    else -> Icons.Filled.Send
}

/**
 * One transaction row — identical layout to the demo's .txn-item:
 * icon tile, name + date, amount + badge, optional edit/delete buttons.
 */
@Composable
fun TxnItem(
    txn: Txn,
    palette: AppPalette,
    currency: String,
    showEdit: Boolean = false,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val (iconBg, iconTint) = when (txn.type) {
        "income" -> palette.greenBg to palette.greenD
        "expense" -> palette.redBg to palette.redD
        else -> palette.blueBg to palette.primary
    }
    val (amtColor, badgeBg, badgeColor) = when (txn.type) {
        "income" -> Triple(palette.greenD, palette.greenBg, palette.greenD)
        "expense" -> Triple(palette.redD, palette.redBg, palette.redD)
        else -> Triple(palette.primary, palette.blueBg, palette.primary)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
            .border1(palette)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(typeIcon(txn.type), contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                buildString { append(txn.label); txn.sub?.let { append(" · ").append(it) } },
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.text,
                fontFamily = HindSiliguri,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                buildString {
                    append(DateUtil.fmtShort(txn.date))
                    txn.note?.takeIf { it.isNotBlank() }?.let { append(" · ").append(it) }
                },
                fontSize = 12.sp,
                color = palette.text3,
                fontFamily = HindSiliguri,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${txn.sign()}$currency${CurrencyUtil.fmt(txn.amount)}",
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = amtColor
            )
            Box(
                modifier = Modifier
                    .padding(top = 3.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(txn.typeLabel(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = badgeColor, fontFamily = HindSiliguri)
            }
        }
        if (showEdit || onDelete != null) {
            Spacer(Modifier.width(5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (showEdit) {
                    ActionBtn(palette.blueBg, palette.primary, Icons.Filled.Edit, onEdit)
                }
                ActionBtn(palette.redBg, palette.redD, Icons.Filled.Delete, onDelete)
            }
        }
    }
}

@Composable
private fun ActionBtn(bg: Color, tint: Color, icon: ImageVector, onClick: (() -> Unit)?) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(enabled = onClick != null, onClick = { onClick?.invoke() }),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
    }
}

/** 1.5dp border like the demo cards. */
fun Modifier.border1(palette: AppPalette): Modifier =
    this.border(1.5.dp, palette.border, RoundedCornerShape(12.dp))
