package com.id8nxt.fieldvisit.presentation.visits

import android.net.Uri
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.id8nxt.fieldvisit.domain.model.SyncStatus
import com.id8nxt.fieldvisit.domain.model.Visit
import java.io.File
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.produceState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitListScreen(visits: List<Visit>, onAddVisit: () -> Unit) {
    val listState = rememberLazyListState()
    LaunchedEffect(visits.firstOrNull()?.id) {
        if (visits.isNotEmpty()) listState.animateScrollToItem(0)
    }
    Scaffold(topBar = { TopAppBar(title = { Text("Today's visits") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Button(onClick = onAddVisit, modifier = Modifier.fillMaxWidth()) { Text("Log a visit") }
            Spacer(Modifier.padding(6.dp))
            if (visits.isEmpty()) Text("No visits today. Add your first shop visit.")
            LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(visits, key = Visit::id) { visit -> VisitCard(visit) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitFormScreen(
    isSaving: Boolean,
    errorMessage: String?,
    onCancel: () -> Unit,
    onSave: (String, String, String, String?) -> Unit
) {
    val context = LocalContext.current
    var shop by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var photoFile by remember { mutableStateOf<File?>(null) }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
    var photoError by remember { mutableStateOf<String?>(null) }
    val photoCapture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        if (captured) {
            photoFile?.takeIf { it != pendingPhotoFile }?.delete()
            photoUri = pendingPhotoUri?.toString()
            photoFile = pendingPhotoFile
            photoError = null
        } else {
            pendingPhotoFile?.delete()
        }
        pendingPhotoUri = null
        pendingPhotoFile = null
    }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Log a visit") }) },
        bottomBar = {
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = {
                    photoFile?.delete()
                    pendingPhotoFile?.delete()
                    onCancel()
                }, enabled = !isSaving) { Text("Cancel") }
                Button(
                    onClick = { onSave(shop, outcome, note, photoUri) },
                    enabled = shop.isNotBlank() && outcome.isNotBlank() && !isSaving
                ) {
                    if (isSaving) CircularProgressIndicator()
                    else Text("Save visit")
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(shop, { shop = it }, label = { Text("Shop name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(outcome, { outcome = it }, label = { Text("Outcome") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(note, { note = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        try {
                            val directory = File(context.filesDir, "visit_photos").apply { mkdirs() }
                            val file = File.createTempFile("visit_", ".jpg", directory)
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            pendingPhotoFile = file
                            pendingPhotoUri = uri
                            photoCapture.launch(uri)
                        } catch (exception: Exception) {
                            pendingPhotoFile?.delete()
                            pendingPhotoFile = null
                            pendingPhotoUri = null
                            photoError = exception.message ?: "Couldn't open the camera"
                        }
                    },
                    enabled = !isSaving
                ) { Text(if (photoUri == null) "Take shop photo" else "Retake photo") }
                if (photoUri != null) {
                    OutlinedButton(onClick = {
                        photoFile?.delete()
                        photoFile = null
                        photoUri = null
                    }, enabled = !isSaving) { Text("Remove photo") }
                }
            }
            photoUri?.let { VisitPhoto(it, Modifier.fillMaxWidth().height(180.dp)) }
            (photoError ?: errorMessage)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun VisitCard(visit: Visit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(visit.shopName, style = MaterialTheme.typography.titleMedium)
            Text(visit.outcome, style = MaterialTheme.typography.bodyMedium)
            if (visit.note.isNotBlank()) Text(visit.note, style = MaterialTheme.typography.bodyMedium)
            Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(visit.createdAt)))
            Text(if (visit.syncStatus == SyncStatus.SYNCED) "Synced" else "Waiting to sync")
            visit.photoUri?.let { VisitPhoto(it, Modifier.fillMaxWidth().height(180.dp)) }
        }
    }
}

@Composable
private fun VisitPhoto(photoUri: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by produceState<PhotoLoadState>(PhotoLoadState.Loading, photoUri) {
        value = withContext(Dispatchers.IO) {
            runCatching { loadSampledBitmap(context, Uri.parse(photoUri)) }
                .fold(
                    onSuccess = { bitmap -> bitmap?.let(PhotoLoadState::Loaded) ?: PhotoLoadState.Failed },
                    onFailure = { PhotoLoadState.Failed }
                )
        }
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        when (val photo = state) {
            PhotoLoadState.Loading -> CircularProgressIndicator()
            is PhotoLoadState.Loaded -> Image(
                bitmap = photo.bitmap.asImageBitmap(),
                contentDescription = "Shop front photo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            PhotoLoadState.Failed -> Text("Photo unavailable", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private sealed interface PhotoLoadState {
    data object Loading : PhotoLoadState
    data class Loaded(val bitmap: Bitmap) : PhotoLoadState
    data object Failed : PhotoLoadState
}

private fun loadSampledBitmap(context: Context, uri: Uri): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    val boundsStream = context.contentResolver.openInputStream(uri) ?: return null
    boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (maxOf(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > 1_200) sampleSize *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}

@Preview(showBackground = true, name = "Today's visits")
@Composable
private fun VisitListPreview() {
    MaterialTheme {
        VisitListScreen(
            visits = listOf(
                Visit("sample-1", "Green Market", "Order placed", "Restock next week", System.currentTimeMillis(), SyncStatus.SYNCED),
                Visit("sample-2", "Corner Shop", "Owner unavailable", "Try again tomorrow", System.currentTimeMillis() - 60_000, SyncStatus.PENDING)
            ),
            onAddVisit = {}
        )
    }
}

@Preview(showBackground = true, name = "Log a visit")
@Composable
private fun VisitFormPreview() {
    MaterialTheme { VisitFormScreen(isSaving = false, errorMessage = null, onCancel = {}, onSave = { _, _, _, _ -> }) }
}
