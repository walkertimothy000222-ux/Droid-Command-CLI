package ai.xynnyx.app

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.io.FileNotFoundException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ProjectsScreen(
    contentPadding: PaddingValues,
    workspaceAccess: WorkspaceAccess,
    selectedUri: Uri?,
    initialAccessWasRevoked: Boolean,
    onSelectedUriChange: (Uri?) -> Unit,
) {
    var listedItems by remember { mutableStateOf<List<String>>(emptyList()) }
    var statusMessage by remember {
        mutableStateOf(
            if (initialAccessWasRevoked) {
                "Access revoked. Choose again."
            } else {
                null
            },
        )
    }
    var isLoading by remember { mutableStateOf(false) }
    var requiresRestart by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val folderPicker = rememberLauncherForActivityResult(ReadOnlyTreePickerContract()) { uri ->
        if (uri == null) {
            statusMessage = null
        } else {
            try {
                workspaceAccess.persistReadOnlyAccess(uri)
                onSelectedUriChange(uri)
                listedItems = emptyList()
                statusMessage = null
            } catch (_: SecurityException) {
                statusMessage = "Can't grant read access."
            } catch (_: IllegalStateException) {
                requiresRestart = true
                statusMessage = "Restart to finish setup."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Projects", style = MaterialTheme.typography.headlineMedium)
        if (selectedUri == null) {
            Button(
                enabled = !isLoading && !requiresRestart,
                onClick = { folderPicker.launch(null) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Choose folder")
            }
        }

        selectedUri?.let { uri ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Workspace · Read-only", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        enabled = !isLoading,
                        onClick = {
                            scope.launch {
                                isLoading = true
                                statusMessage = null
                                try {
                                    listedItems = withContext(Dispatchers.IO) {
                                        workspaceAccess.listImmediateChildren(uri)
                                    }
                                    statusMessage = if (listedItems.isEmpty()) {
                                        "No items."
                                    } else {
                                        null
                                    }
                                } catch (_: SecurityException) {
                                    listedItems = emptyList()
                                    try {
                                        workspaceAccess.revokeReadOnlyAccess(uri)
                                        onSelectedUriChange(null)
                                        statusMessage = "Access revoked. Choose again."
                                    } catch (_: SecurityException) {
                                        statusMessage =
                                            "Can't read folder. Remove access or retry."
                                    } catch (_: IllegalStateException) {
                                        onSelectedUriChange(null)
                                        requiresRestart = true
                                        statusMessage = "Restart to finish removing access."
                                    }
                                } catch (_: FileNotFoundException) {
                                    statusMessage = "Folder unavailable."
                                } catch (_: IllegalArgumentException) {
                                    statusMessage = "Can't list folder."
                                } catch (_: UnsupportedOperationException) {
                                    statusMessage = "Can't list folder."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                    ) {
                        Text(if (isLoading) "Loading…" else "Browse items")
                    }
                    Button(
                        enabled = !isLoading,
                        onClick = {
                            try {
                                workspaceAccess.revokeReadOnlyAccess(uri)
                                onSelectedUriChange(null)
                                listedItems = emptyList()
                                statusMessage = null
                            } catch (_: SecurityException) {
                                statusMessage = "Can't remove access."
                            } catch (_: IllegalStateException) {
                                onSelectedUriChange(null)
                                requiresRestart = true
                                listedItems = emptyList()
                                statusMessage = "Restart to finish removing access."
                            }
                        },
                    ) {
                        Text("Remove access")
                    }
                }
            }
        }

        statusMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        listedItems.forEach { name ->
            Text(name, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
