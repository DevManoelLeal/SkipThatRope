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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val PAGE_SIZE = 9

@Composable
fun HistoryScreen(
    workouts: List<WorkoutResult>, // newest first
    page: Int,
    onPageChange: (Int) -> Unit,
    onOpenWorkout: (index: Int) -> Unit, // index in the full list
    onBackToHome: () -> Unit,
) {
    val totalPages = maxOf(1, (workouts.size + PAGE_SIZE - 1) / PAGE_SIZE)
    val currentPage = page.coerceIn(0, totalPages - 1)
    val firstIndex = currentPage * PAGE_SIZE
    val pageItems = workouts.drop(firstIndex).take(PAGE_SIZE)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBlue)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp)) {
            HamburgerMenu(listOf("Back to home" to onBackToHome))
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "PREVIOUS WORKOUTS",
            fontFamily = DisplayFont,
            fontSize = 36.sp,
            color = Color.Black,
        )

        Spacer(Modifier.height(16.dp))

        // The list of date (only the date is shown)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 36.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (pageItems.isEmpty()) {
                Text(
                    text = "NO WORKOUTS YET",
                    fontFamily = DisplayFont,
                    fontSize = 28.sp,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 32.dp).align(Alignment.CenterHorizontally),
                )
            }
            pageItems.forEachIndexed { i, workout ->
                Button(
                    onClick = { onOpenWorkout(firstIndex + i) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SlateGray, contentColor = Color.Black),
                ) {
                    Text(formatDate(workout.timestamp), fontFamily = BodyFont, fontSize = 16.sp)
                }
            }
        }

        // Previous and next page buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PageButton("PREVIOUS PAGE", enabled = currentPage > 0) { onPageChange(currentPage - 1) }
            Text("${currentPage + 1} / $totalPages", fontFamily = BodyFont, color = Color.Black)
            PageButton("NEXT PAGE", enabled = currentPage < totalPages - 1) { onPageChange(currentPage + 1) }
        }
    }
}

@Composable
private fun PageButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = SlateGray,
            contentColor = Color.Black,
            disabledContainerColor = SlateGray.copy(alpha = 0.5f),
            disabledContentColor = Color.Black.copy(alpha = 0.4f),
        ),
    ) {
        Text(text, fontFamily = BodyFont, fontSize = 14.sp)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun HistoryScreenPreview() {
    val sample = List(12) { i ->
        WorkoutResult(300 + i * 20, 50, 600, System.currentTimeMillis() - i * 86_400_000L, 70f)
    }
    HistoryScreen(sample, page = 0, onPageChange = {}, onOpenWorkout = {}, onBackToHome = {})
}
