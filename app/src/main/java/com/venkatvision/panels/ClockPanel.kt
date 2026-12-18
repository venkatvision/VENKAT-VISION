package com.venkatvision.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.venkatvision.ui.theme.Ink
import com.venkatvision.ui.theme.InkDim
import kotlinx.coroutines.delay
import java.time.ZonedDateTime

/** Live clock. Re-aligns to the next whole second so the seconds digit never lags. */
@Composable
fun ClockPanel() {
    val now by produceState(ZonedDateTime.now()) {
        while (true) {
            value = ZonedDateTime.now()
            delay(1000L - (System.currentTimeMillis() % 1000L))
        }
    }
    val d = ClockFormatter.format(now)
    Column(
        Modifier.fillMaxSize().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(d.time, color = Ink, fontSize = 56.sp, fontWeight = FontWeight.Bold)
            Text(
                "${d.seconds} ${d.period}".trim(),
                color = InkDim, fontSize = 18.sp,
                modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
            )
        }
        Text(d.date, color = Ink, fontSize = 15.sp)
        Text(d.zone, color = InkDim, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        Text(d.weekDay, color = InkDim, fontSize = 12.sp)
    }
}
