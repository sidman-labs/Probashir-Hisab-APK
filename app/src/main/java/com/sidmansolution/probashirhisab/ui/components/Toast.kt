package com.sidmansolution.probashirhisab.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidmansolution.probashirhisab.ui.theme.HindSiliguri

enum class ToastType { SUCCESS, ERROR, INFO }

data class ToastData(val msg: String, val type: ToastType)

/** Toast stack matching the demo's #toastBox (bottom, pill, colored left edge). */
@Composable
fun ToastHost(toasts: List<ToastData>, onExpire: (ToastData) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 90.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        toasts.forEach { t ->
            key(t) {
                LaunchedEffect(t) {
                    kotlinx.coroutines.delay(2800)
                    onExpire(t)
                }
            }
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically(tween(300)) { it / 2 } + fadeIn(tween(300)),
                exit = slideOutVertically(tween(300)) { it / 4 } + fadeOut(tween(300))
            ) {
                val edge = when (t.type) {
                    ToastType.SUCCESS -> Color(0xFF00C853)
                    ToastType.ERROR -> Color(0xFFF44336)
                    ToastType.INFO -> Color(0xFF00ACC1)
                }
                Row(
                    modifier = Modifier
                        .widthIn(max = 340.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1A2340))
                        .padding(start = 0.dp)
                ) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(topStart = 50.dp, bottomStart = 50.dp))
                            .background(edge)
                            .padding(horizontal = 2.dp)
                    ) {}
                    androidx.compose.material3.Text(
                        text = t.msg,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = HindSiliguri,
                        modifier = Modifier
                            .padding(start = 10.dp, end = 20.dp, top = 13.dp, bottom = 13.dp)
                    )
                }
            }
        }
    }
}
