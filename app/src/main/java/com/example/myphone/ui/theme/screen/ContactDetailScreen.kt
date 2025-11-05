//  FIX 1: Corrected the package to match the file's directory path.
package com.example.myphone.ui.theme.screen

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.CallLog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.myphone.R
// ✅ FIX 2: Added the import statement for your PermissionGuard composable.
import com.example.myphone.ui.theme.permissions.PermissionGuard
import com.example.myphone.viewmodel.ContactViewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(contactViewModel: ContactViewModel = viewModel()) {
    // This line will no longer cause an error.
    PermissionGuard {
        var name by remember { mutableStateOf("") }
        var phoneNumber by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var imageUri by remember { mutableStateOf<Uri?>(null) }
        var showDialog by remember { mutableStateOf(false) }

        val context = LocalContext.current

        // Create a URI for profile photo capture
        val cameraLauncherForPhoto = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicture(),
            onResult = { success ->
                if (!success) imageUri = null
            }
        )

        // Camera launcher for text (phone number) detection
        val cameraLauncherForTextRecognition = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicturePreview(),
            onResult = { bitmap ->
                bitmap?.let {
                    val inputImage = InputImage.fromBitmap(it, 0)
                    val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                    recognizer.process(inputImage)
                        .addOnSuccessListener { visionText ->
                            val rawDetected = visionText.textBlocks.joinToString(" ") { it.text }
                            val detectedNumber = extractValidPhoneNumber(rawDetected)
                            phoneNumber = detectedNumber ?: "No valid number found"
                        }
                }
            }
        )

        val callLogLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult(),
            onResult = { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.data?.let { uri ->
                        val cursor = context.contentResolver.query(uri, null, null, null, null)
                        cursor?.use {
                            if (it.moveToFirst()) {
                                val numberIndex = it.getColumnIndex(CallLog.Calls.NUMBER)
                                if (numberIndex != -1) {
                                    phoneNumber = it.getString(numberIndex)
                                }
                            }
                        }
                    }
                }
            }
        )

        // UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile picture display
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
            ) {
                Image(
                    painter = if (imageUri != null) rememberAsyncImagePainter(imageUri)
                    else painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Contact Photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Take profile picture button
            Button(onClick = {
                val file = createImageFile(context)
                val uri = FileProvider.getUriForFile(
                    context,
                    "com.example.myphone.provider",
                    file
                )
                imageUri = uri
                cameraLauncherForPhoto.launch(uri)
            }) {
                Text("Take Profile Picture")
            }

            // Phone Number field
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = {
                    // Allow only digits, + and whitespace
                    if (it.matches(Regex("^[+\\d\\s-]*\$"))) {
                        phoneNumber = it
                    }
                },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    Row {
                        IconButton(onClick = { cameraLauncherForTextRecognition.launch(null) }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Scan Number")
                        }
                        IconButton(onClick = {
                            val callLogIntent = Intent(Intent.ACTION_PICK).apply {
                                type = CallLog.Calls.CONTENT_TYPE
                            }
                            callLogLauncher.launch(callLogIntent)
                        }) {
                            Icon(Icons.Default.Dialpad, contentDescription = "Pick from Call Log")
                        }
                    }
                }
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email (Optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { if (isValidPhoneNumber(phoneNumber)) showDialog = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = isValidPhoneNumber(phoneNumber)
            ) {
                Text("Choose Action")
            }
        }

        // Action Dialog
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Action for: $phoneNumber") },
                text = { Text("What would you like to do?") },
                confirmButton = {
                    TextButton(
                        enabled = name.isNotBlank(),
                        onClick = {
                            showDialog = false
                            contactViewModel.addContact(name, phoneNumber, email, imageUri?.toString())
                            name = ""; phoneNumber = ""; email = ""; imageUri = null
                        }
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Contact")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDialog = false
                            val callIntent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:$phoneNumber")
                            }
                            context.startActivity(callIntent)
                        }
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Call")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Call")
                    }
                }
            )
        }
    }
}

// Helper: Extract valid mobile number from OCR text
fun extractValidPhoneNumber(text: String): String? {
    val regex = Pattern.compile("""(\+?\d{7,15})""")
    val matcher = regex.matcher(text.replace("\\s+".toRegex(), ""))
    return if (matcher.find()) matcher.group(1) else null
}

// Helper: Validate number (supports Ghana +233 and global)
fun isValidPhoneNumber(number: String): Boolean {
    val clean = number.replace("\\s+".toRegex(), "")
    val pattern = Regex("^((\\+\\d{7,15})|(0\\d{9}))\$")
    return pattern.matches(clean)
}

// Create image file for profile picture
private fun createImageFile(context: android.content.Context): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val storageDir: File? = context.externalCacheDir
    return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
}
