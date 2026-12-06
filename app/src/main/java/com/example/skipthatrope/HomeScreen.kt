package com.example.skipthatrope

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    userName: String,
    weightKg: Float,
    lastWorkout: WorkoutResult?,
    profileImage: Bitmap?,
    onPhotoPicked: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onSaveProfile: (name: String, weightKg: Float) -> Unit,
    onStartWorkout: () -> Unit,
    onMoreInfo: () -> Unit,
) {
    // With no login, ask for name and weight once, the first time the app opens
    var showProfileDialog by remember { mutableStateOf(userName.isBlank()) }

    // Opens the system photo picker (no storage permission NEEDED)
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPhotoPicked(uri)
    }
    val launchPicker = {
        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBlue)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Hamburger menu (top-left)
        Row(Modifier.fillMaxWidth().padding(start = 8.dp)) {
            val menuItems = buildList<Pair<String, () -> Unit>> {
                add("Edit profile" to { showProfileDialog = true })
                add("Change photo" to { launchPicker() })
                if (profileImage != null) add("Remove photo" to onRemovePhoto)
            }
            HamburgerMenu(menuItems)
        }

        // Profile photo: tap it to choose one from the gallery
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(SlateGray)
                .clickable { launchPicker() },
            contentAlignment = Alignment.Center,
        ) {
            if (profileImage != null) {
                val imageBitmap = remember(profileImage) { profileImage.asImageBitmap() }
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Profile photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Text(
                    text = "TAP TO ADD PHOTO",
                    fontFamily = DisplayFont,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = userName.ifBlank { "YOUR NAME" }.uppercase(),
            fontFamily = DisplayFont,
            fontSize = 40.sp,
            color = Color.Black,
        )

        Spacer(Modifier.height(32.dp))

        // Last workout summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "LAST WORKOUT:",
                fontFamily = DisplayFont,
                fontSize = 32.sp,
                color = Color.Black,
            )

            val rows = listOf(
                "TIME" to (lastWorkout?.let { formatTime(it.seconds) } ?: "--"),
                "CALORIES BURNT" to (lastWorkout?.let { "${it.calories} KCAL" } ?: "--"),
                "NUMBER OF JUMPS" to (lastWorkout?.jumps?.toString() ?: "--"),
            )
            rows.forEach { (label, value) ->
                Row(
                    modifier = Modifier.padding(start = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(10.dp).background(Color.Black, CircleShape))
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = "$label: $value",
                        fontFamily = DisplayFont,
                        fontSize = 24.sp,
                        color = Color.Black,
                    )
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = onMoreInfo,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = SlateGray, contentColor = Color.Black),
                ) {
                    Text("MORE INFO", fontFamily = BodyFont)
                }
            }
        }

        // Push button towards the bottom
        Spacer(Modifier.weight(1f))

        Button(
            onClick = onStartWorkout,
            modifier = Modifier.size(width = 220.dp, height = 200.dp),
            shape = RoundedCornerShape(40.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SlateGray, contentColor = Color.Black),
        ) {
            Text(
                text = "START NEW WORKOUT",
                fontFamily = DisplayFont,
                fontSize = 34.sp,
                lineHeight = 36.sp,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(32.dp))
    }

    if (showProfileDialog) {
        ProfileDialog(
            initialName = userName,
            initialWeight = weightKg,
            onSave = { name, weight ->
                onSaveProfile(name, weight)
                showProfileDialog = false
            },
            onDismiss = { showProfileDialog = false },
        )
    }
}

@Composable
private fun ProfileDialog(
    initialName: String,
    initialWeight: Float,
    onSave: (String, Float) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var weight by remember {
        mutableStateOf(if (initialWeight % 1f == 0f) initialWeight.toInt().toString() else initialWeight.toString())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Your profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                Text(
                    text = "Your weight is used to estimate the calories you burn.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsedWeight = weight.replace(',', '.').toFloatOrNull() ?: initialWeight
                onSave(name.trim(), parsedWeight.coerceIn(20f, 250f))
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenPreview() {
    HomeScreen(
        userName = "Me",
        weightKg = 80f,
        lastWorkout = WorkoutResult(seconds = 323, calories = 52, jumps = 640, timestamp = 0L, weightKg = 80f),
        profileImage = null,
        onPhotoPicked = {},
        onRemovePhoto = {},
        onSaveProfile = { _, _ -> },
        onStartWorkout = {},
        onMoreInfo = {},
    )
}