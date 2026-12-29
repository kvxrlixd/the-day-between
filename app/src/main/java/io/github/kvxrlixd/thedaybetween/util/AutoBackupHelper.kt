package io.github.kvxrlixd.thedaybetween.util

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import io.github.kvxrlixd.thedaybetween.data.DayEntry

/** Writes a JSON backup to a user-selected SAF folder without extra dependencies. */
object AutoBackupHelper {
    private const val BACKUP_FILENAME = "the-day-between-backup.json"

    fun writeBackup(context: Context, treeUriString: String, entries: List<DayEntry>): Boolean =
        runCatching {
            val treeUri = Uri.parse(treeUriString)
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)

            var targetUri: Uri? = null
            context.contentResolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                ),
                null,
                null,
                null,
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    if (cursor.getString(1) == BACKUP_FILENAME) {
                        targetUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, cursor.getString(0))
                        break
                    }
                }
            }

            if (targetUri == null) {
                targetUri = DocumentsContract.createDocument(
                    context.contentResolver,
                    parentDocUri,
                    "application/json",
                    BACKUP_FILENAME,
                )
            }

            val uri = targetUri ?: return@runCatching false
            val json = JournalExporter.toJson(entries)
            context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                out.write(json.toByteArray())
            }
            true
        }.getOrDefault(false)
}
