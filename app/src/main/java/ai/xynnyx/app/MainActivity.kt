package ai.xynnyx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val workspaceAccess = WorkspaceAccess(this)
        val initialWorkspace = workspaceAccess.load()
        setContent {
            MaterialTheme {
                XynnyxApp(
                    workspaceAccess = workspaceAccess,
                    initialWorkspace = initialWorkspace,
                )
            }
        }
    }
}

private enum class DashboardTab(val label: String, val icon: ImageVector) {
    Overview("Overview", Icons.Outlined.Home),
    Projects("Projects", Icons.Outlined.Star),
    Tools("Tools", Icons.Outlined.Build),
}

@Composable
private fun XynnyxApp(
    workspaceAccess: WorkspaceAccess,
    initialWorkspace: WorkspaceSnapshot,
) {
    var selectedTab by rememberSaveable { mutableStateOf(DashboardTab.Overview) }
    var showPlanningNotice by rememberSaveable { mutableStateOf(false) }
    var selectedWorkspaceUri by remember(initialWorkspace.uri) {
        mutableStateOf(initialWorkspace.uri)
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                DashboardTab.entries.forEach { tab ->
                    NavigationBarItem(
                        modifier = Modifier.testTag("tab-${tab.name.lowercase()}"),
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                            )
                        },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { contentPadding ->
        when (selectedTab) {
            DashboardTab.Overview -> OverviewScreen(
                contentPadding = contentPadding,
                onNewTask = { showPlanningNotice = true },
                workspaceSelected = selectedWorkspaceUri != null,
            )

            DashboardTab.Projects -> ProjectsScreen(
                contentPadding = contentPadding,
                workspaceAccess = workspaceAccess,
                selectedUri = selectedWorkspaceUri,
                initialAccessWasRevoked = initialWorkspace.accessWasRevoked,
                onSelectedUriChange = { selectedWorkspaceUri = it },
            )

            DashboardTab.Tools -> PlaceholderScreen(
                contentPadding = contentPadding,
                title = "Tools",
                message = "Terminal and other tools will be optional. This starter does not run commands.",
            )
        }
    }

    if (showPlanningNotice) {
        AlertDialog(
            onDismissRequest = { showPlanningNotice = false },
            title = { Text("Planning is not connected yet") },
            text = {
                Text("This starter screen does not read project files, contact a model, or run commands.")
            },
            confirmButton = {
                TextButton(onClick = { showPlanningNotice = false }) {
                    Text("Got it")
                }
            },
        )
    }
}

@Composable
private fun OverviewScreen(
    contentPadding: PaddingValues,
    onNewTask: () -> Unit,
    workspaceSelected: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("xynnyx.ai", style = MaterialTheme.typography.labelLarge)
        Text("Your overview", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Projects, tasks, and tools will live here. You choose what to connect.",
            style = MaterialTheme.typography.bodyLarge,
        )

        Button(
            onClick = onNewTask,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("New task")
        }

        OverviewCard(
            title = "Needs your attention",
            message = "No plans or edits are waiting for approval.",
        )
        OverviewCard(
            title = "Projects",
            message = if (workspaceSelected) {
                "A workspace is selected with read-only access. Manage it in Projects."
            } else {
                "No workspace selected. Choose a folder in Projects to grant read-only access."
            },
        )
        OverviewCard(
            title = "Up next",
            message = "Task plans and reminders will appear here.",
        )
        OverviewCard(
            title = "Tools",
            message = "Terminal is one optional tool; this starter does not execute commands.",
        )
        Text(
            "Local starter - no account, model, or network connection",
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun OverviewCard(
    title: String,
    message: String,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun PlaceholderScreen(
    contentPadding: PaddingValues,
    title: String,
    message: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}
