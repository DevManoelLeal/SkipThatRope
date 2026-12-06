package com.example.skipthatrope

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormat

@Composable
fun WorkoutDetailScreen(
    workout: WorkoutResult,
    onBackToList: () -> Unit,
    onBackToHome: () -> Unit,
) {
    val pace = if (workout.seconds > 0) workout.jumps * 60f / workout.seconds else 0f

    val details = listOf(
        "DATE" to formatDate(workout.timestamp, DateFormat.LONG),
        "FINISHED AT" to formatTimeOfDay(workout.timestamp),
        "DURATION" to "${formatTime(workout.seconds)} (MIN:SEC)",
        "NUMBER OF JUMPS" to workout.jumps.toString(),
        "CALORIES BURNT" to "${workout.calories} KCAL",
        "AVERAGE PACE" to "${pace.toInt()} JUMPS / MIN",
        "INTENSITY" to "${intensityLabel(pace)} (MET ${metFor(pace)})",
        "WEIGHT" to "${workout.weightKg.toInt()} KG",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBlue)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp)) {
            HamburgerMenu(
                listOf(
                    "Back to list" to onBackToList,
                    "Home" to onBackToHome,
                ),
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "PREVIOUS WORKOUTS",
            fontFamily = DisplayFont,
            fontSize = 36.sp,
            color = Color.Black,
        )

        Spacer(Modifier.height(16.dp))

        // Big card with every detail of the workout
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = 36.dp, end = 36.dp, bottom = 24.dp)
                .background(SlateGray, RoundedCornerShape(32.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                details.forEach { (label, value) ->
                    Column {
                        Text(label, fontFamily = BodyFont, fontSize = 13.sp, color = Color.Black.copy(alpha = 0.6f))
                        Text(value, fontFamily = BodyFont, fontSize = 22.sp, color = Color.Black)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun WorkoutDetailPreview() {
    WorkoutDetailScreen(
        workout = WorkoutResult(323, 52, 640, System.currentTimeMillis(), 70f),
        onBackToList = {},
        onBackToHome = {},
    )
}
