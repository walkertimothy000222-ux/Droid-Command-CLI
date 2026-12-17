package ai.xynnyx.app

import android.app.Activity
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.os.Build
import androidx.activity.result.contract.ActivityResultContract
import java.io.FileNotFoundException

internal data class WorkspaceSnapshot(
    val uri: Uri?,
    val accessWasRevoked: Boolean = false,
)

internal class WorkspaceAccess(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val resolver: ContentResolver = appContext.contentResolver

    fun load(): WorkspaceSnapshot {
        val pendingUri = preferences.getString(PENDING_TREE_KEY, null)
        if (pendingUri != null) {
            val pending = Uri.parse(pendingUri)
            val pendingGrantExists = resolver.persistedUriPermissions.any {
                it.uri == pending && it.isReadPermission
            }
            val editor = preferences.edit()
            if (pendingGrantExists) {
                editor.putString(SELECTED_TREE_KEY, pendingUri)
            }
            if (!editor.remove(PENDING_TREE_KEY).commit()) {
                throw IllegalStateException("Could not reconcile saved workspace access.")
            }
        }

        val storedUri = preferences.getString(SELECTED_TREE_KEY, null) ?: return WorkspaceSnapshot(null)
        val uri = Uri.parse(storedUri)
        val hasReadGrant = resolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission
        }
        if (hasReadGrant) return WorkspaceSnapshot(uri)

        if (!preferences.edit().remove(SELECTED_TREE_KEY).commit()) {
            throw IllegalStateException("Could not clear revoked workspace access.")
        }
        return WorkspaceSnapshot(uri = null, accessWasRevoked = true)
    }

    fun persistReadOnlyAccess(uri: Uri) {
        check(preferences.getString(SELECTED_TREE_KEY, null) == null) {
            "Remove the current workspace access before selecting another folder."
        }
        if (!preferences.edit().putString(PENDING_TREE_KEY, uri.toString()).commit()) {
            throw IllegalStateException("Could not prepare to save workspace access.")
        }

        try {
            resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (error: SecurityException) {
            if (!preferences.edit().remove(PENDING_TREE_KEY).commit()) {
                throw IllegalStateException("Could not clear pending workspace state.", error)
            }
            throw error
        }

        if (!preferences.edit()
                .putString(SELECTED_TREE_KEY, uri.toString())
                .remove(PENDING_TREE_KEY)
                .commit()
        ) {
            try {
                resolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (cleanupError: SecurityException) {
                throw IllegalStateException("Could not save or clean up workspace access.", cleanupError)
            }
            throw IllegalStateException("Could not save workspace access.")
        }
    }

    fun revokeReadOnlyAccess(uri: Uri) {
        val hasReadGrant = resolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission
        }
        if (hasReadGrant) {
            resolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val storedUri = preferences.getString(SELECTED_TREE_KEY, null)
        if (storedUri == uri.toString() &&
            !preferences.edit().remove(SELECTED_TREE_KEY).commit()
        ) {
            throw IllegalStateException("Android access was removed, but saved state could not be updated.")
        }
    }

    fun listImmediateChildren(treeUri: Uri): List<String> {
        val rootDocumentId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, rootDocumentId)
        val projection = arrayOf(Document.COLUMN_DISPLAY_NAME)
        val cursor = resolver.query(childrenUri, projection, null, null, null)
            ?: throw FileNotFoundException("The folder provider returned no listing.")

        return cursor.use { result ->
            val nameColumn = result.getColumnIndexOrThrow(Document.COLUMN_DISPLAY_NAME)
            buildList {
                while (result.moveToNext() && size < MAX_LISTED_CHILDREN) {
                    add(result.getString(nameColumn) ?: "(unnamed item)")
                }
            }.sorted()
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "workspace_access"
        const val SELECTED_TREE_KEY = "selected_tree_uri"
        const val PENDING_TREE_KEY = "pending_tree_uri"
        const val MAX_LISTED_CHILDREN = 100
    }
}

internal class ReadOnlyTreePickerContract : ActivityResultContract<Uri?, Uri?>() {
    override fun createIntent(context: Context, input: Uri?): Intent =
        Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PREFIX_URI_PERMISSION,
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && input != null) {
                putExtra(DocumentsContract.EXTRA_INITIAL_URI, input)
            }
        }

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? =
        if (resultCode == Activity.RESULT_OK) intent?.data else null
}
