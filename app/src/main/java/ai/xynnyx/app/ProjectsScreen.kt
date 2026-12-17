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
                "Saved folder access is no longer available. Choose the folder again."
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
            statusMessage = "Folder selection cancelled. Existing access is unchanged."
        } else {
            try {
                workspaceAccess.persistReadOnlyAccess(uri)
                onSelectedUriChange(uri)
                listedItems = emptyList()
                statusMessage = "Read-only access granted to the selected folder."
            } catch (_: SecurityException) {
                statusMessage = "Android could not retain read access. Choose the folder again."
            } catch (_: IllegalStateException) {
                requiresRestart = true
                statusMessage = "Workspace access could not be saved. Restart the app before trying again."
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
        Text(
            "Choose one folder using Android's system picker. Access is read-only and can be removed here.",
            style = MaterialTheme.typography.bodyLarge,
        )
        if (selectedUri == null) {
            Button(
                enabled = !isLoading && !requiresRestart,
                onClick = { folderPicker.launch(null) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Choose workspace folder")
            }
        }

        selectedUri?.let { uri ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Workspace selected", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Only read access is retained. The app does not read file contents or make changes. Remove this access before selecting a different folder.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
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
                                        "This folder has no visible items."
                                    } else {
                                        "Showing immediate names only; file contents were not read."
                                    }
                                } catch (_: SecurityException) {
                                    listedItems = emptyList()
                                    try {
                                        workspaceAccess.revokeReadOnlyAccess(uri)
                                        onSelectedUriChange(null)
                                        statusMessage = "Folder access was revoked. Choose the folder again."
                                    } catch (_: SecurityException) {
                                        statusMessage =
                                            "Folder access failed and could not be revoked. Remove access here or try again."
                                    } catch (_: IllegalStateException) {
                                        onSelectedUriChange(null)
                                        requiresRestart = true
                                        statusMessage =
                                            "Folder access was removed, but saved state needs reconciliation. Restart the app."
                                    }
                                } catch (_: FileNotFoundException) {
                                    statusMessage = "This folder is unavailable. Choose it again or remove access."
                                } catch (_: IllegalArgumentException) {
                                    statusMessage = "Android could not list this folder. Choose it again."
                                } catch (_: UnsupportedOperationException) {
                                    statusMessage = "This folder provider does not support listing."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                    ) {
                        Text(if (isLoading) "Loading…" else "List immediate items")
                    }
                    Button(
                        enabled = !isLoading,
                        onClick = {
                            try {
                                workspaceAccess.revokeReadOnlyAccess(uri)
                                onSelectedUriChange(null)
                                listedItems = emptyList()
                                statusMessage = "Workspace access removed."
                            } catch (_: SecurityException) {
                                statusMessage = "Android could not remove access. Try again."
                            } catch (_: IllegalStateException) {
                                onSelectedUriChange(null)
                                requiresRestart = true
                                listedItems = emptyList()
                                statusMessage =
                                    "Workspace access was removed, but saved state needs reconciliation. Restart the app."
                            }
                        },
                    ) {
                        Text("Remove workspace access")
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
