package com.example.studentscdulingapp.presentation.Screen

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studentscdulingapp.Domain.Model.Detail
import com.example.studentscdulingapp.Domain.Model.UserDetailParent
import com.example.studentscdulingapp.presentation.ViewModel.ProjectViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.studentscdulingapp.presentation.Navigation.Routes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: ProjectViewModel = hiltViewModel(),
    navController: NavController
) {
    val context = LocalContext.current
    val showAllDataState by viewModel.showalldataState.collectAsStateWithLifecycle()

    // Load data when screen is first composed
    LaunchedEffect(Unit) {
        viewModel.showalldata()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Documents related to garbage",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick ={ navController.navigate(Routes.HomeScreen) {
                        popUpTo(Routes.HomeScreen) { inclusive = true }
                    }}) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = _root_ide_package_.androidx.compose.ui.graphics.Color(
                        0xFF056208
                    ),
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                showAllDataState.isLoading -> {
                    LoadingState()
                }

                showAllDataState.error != null -> {
                    DetailedErrorState(
                        error = showAllDataState.error!!,
                        onRetry = { viewModel.showalldata() }
                    )
                }

                showAllDataState.data.isEmpty() -> {
                    EmptyState()
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(showAllDataState.data) { userDetailParent ->
                            UserDocumentSection(
                                userDetailParent = userDetailParent,
                                onDocumentClick = { fileUrl ->
                                    openFile(context, fileUrl)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserDocumentSection(
    userDetailParent: UserDetailParent,
    onDocumentClick: (String) -> Unit
) {
    val userData = userDetailParent.userData
    val hasDocuments = userData.detail.isNotEmpty()

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = _root_ide_package_.androidx.compose.ui.graphics.Color(0xFFD2ECD3)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            if (hasDocuments) {


                userData.detail.forEach { detail ->
                    DetailFileCard(
                        detail = detail,
                        onCardClick = {
                            onDocumentClick(detail.file)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            } else {
                Text(
                    text = "No documents available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun DetailFileCard(
    detail: Detail,
    onCardClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // File type icon
            Card(
                modifier = Modifier.size(40.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = getFileTypeIcon(detail.file),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // File info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = detail.title.ifEmpty { "Untitled Document" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (detail.file.isNotEmpty()) {
                    Text(
                        text = getFileTypeFromUrl(detail.file),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Text(
                        text = "File not available",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Arrow icon
            Icon(
                imageVector = Icons.Default.OpenInNew,
                contentDescription = "Open file",
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Loading user documents...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun DetailedErrorState(
    error: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Error Loading Data",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )

            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Retry")
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FolderOpen,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No Users Found",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Text(
                text = "There are no users with documents available",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// Helper function to get file type icon
private fun getFileTypeIcon(fileUrl: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when {
        fileUrl.lowercase().contains(".pdf") -> Icons.Default.PictureAsPdf
        fileUrl.lowercase().contains(".doc") ||
                fileUrl.lowercase().contains(".docx") -> Icons.Default.Description
        fileUrl.lowercase().contains(".xls") ||
                fileUrl.lowercase().contains(".xlsx") -> Icons.Default.TableChart
        fileUrl.lowercase().contains(".ppt") ||
                fileUrl.lowercase().contains(".pptx") -> Icons.Default.Slideshow
        fileUrl.lowercase().contains(".txt") -> Icons.Default.TextSnippet
        fileUrl.lowercase().contains(".jpg") ||
                fileUrl.lowercase().contains(".jpeg") ||
                fileUrl.lowercase().contains(".png") ||
                fileUrl.lowercase().contains(".gif") -> Icons.Default.Image
        else -> Icons.Default.InsertDriveFile
    }
}

// Helper function to get file type text
private fun getFileTypeFromUrl(fileUrl: String): String {
    return when {
        fileUrl.lowercase().contains(".pdf") -> "PDF Document"
        fileUrl.lowercase().contains(".doc") ||
                fileUrl.lowercase().contains(".docx") -> "Word Document"
        fileUrl.lowercase().contains(".xls") ||
                fileUrl.lowercase().contains(".xlsx") -> "Excel Spreadsheet"
        fileUrl.lowercase().contains(".ppt") ||
                fileUrl.lowercase().contains(".pptx") -> "PowerPoint Presentation"
        fileUrl.lowercase().contains(".txt") -> "Text File"
        fileUrl.lowercase().contains(".jpg") ||
                fileUrl.lowercase().contains(".jpeg") ||
                fileUrl.lowercase().contains(".png") ||
                fileUrl.lowercase().contains(".gif") -> "Image File"
        else -> "Document"
    }
}
private fun openFile(context: Context, fileUrl: String) {
    try {
        if (fileUrl.isEmpty()) {
            Toast.makeText(context, "File URL is empty", Toast.LENGTH_SHORT).show()
            return
        }

        if (fileUrl.startsWith("http")) {
            // Case 1: Firebase Storage or public HTTP/HTTPS link → DownloadManager
            val uri = Uri.parse(fileUrl)
            val request = DownloadManager.Request(uri)
                .setTitle("Downloading document")
                .setDescription("Please wait…")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "downloadedFile.pdf")

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)

            Toast.makeText(context, "Downloading… check notifications", Toast.LENGTH_SHORT).show()

        } else {
            // Case 2: Base64 string from Firestore → decode and open immediately
            val pdfBytes = android.util.Base64.decode(fileUrl, android.util.Base64.DEFAULT)
            val file = File(context.cacheDir, "temp_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { it.write(pdfBytes) }

            val uri = FileProvider.getUriForFile(
                context,
                context.packageName + ".provider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(intent)
        }

    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Unable to open file", Toast.LENGTH_SHORT).show()
    }
}
