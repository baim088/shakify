package com.shakify.app.data.repository

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.shakify.app.data.local.ShakifyDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class BackupRepository(
    private val context: Context,
    private val database: ShakifyDatabase
) {
    suspend fun exportDatabaseToUri(destinationUri: Uri): Result<Long> = withContext(Dispatchers.IO) {
        try {
            // Flush WAL changes into the main SQLite file before copying bytes.
            database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { cursor ->
                cursor.moveToFirst()
            }
            val dbFile = context.getDatabasePath(ShakifyDatabase.DATABASE_NAME)
            if (!dbFile.exists()) {
                return@withContext Result.failure(IllegalStateException("File database belum tersedia."))
            }
            val outputStream = context.contentResolver.openOutputStream(destinationUri)
                ?: return@withContext Result.failure(IllegalStateException("Tidak dapat menulis ke lokasi tujuan."))
            outputStream.use { out ->
                dbFile.inputStream().use { input ->
                    input.copyTo(out)
                }
                out.flush()
            }
            Result.success(dbFile.length())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreDatabaseFromUri(sourceUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "restore_preview.db")
        try {
            val inputStream = context.contentResolver.openInputStream(sourceUri)
                ?: return@withContext Result.failure(IllegalStateException("Gagal membaca file backup."))
            inputStream.use { input ->
                tempFile.outputStream().use { out ->
                    input.copyTo(out)
                }
            }

            if (!isValidShakifySqlite(tempFile)) {
                return@withContext Result.failure(
                    IllegalArgumentException("File yang dipilih bukan backup database Shakify yang valid.")
                )
            }

            database.close()

            val dbFile = context.getDatabasePath(ShakifyDatabase.DATABASE_NAME)
            File("${dbFile.absolutePath}-wal").delete()
            File("${dbFile.absolutePath}-shm").delete()
            dbFile.parentFile?.mkdirs()

            tempFile.inputStream().use { input ->
                dbFile.outputStream().use { out ->
                    input.copyTo(out)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            tempFile.delete()
        }
    }

    private fun isValidShakifySqlite(file: File): Boolean {
        if (!file.exists() || file.length() < 100L) return false
        val header = ByteArray(16)
        file.inputStream().use { stream ->
            if (stream.read(header) < 16) return false
        }
        val headerText = String(header, Charsets.US_ASCII)
        if (!headerText.startsWith("SQLite format 3")) return false

        return try {
            val sqlite = SQLiteDatabase.openDatabase(
                file.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            sqlite.use { db ->
                val requiredTables = listOf("customers", "products", "transactions", "inventory_items")
                val foundTables = mutableSetOf<String>()
                db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table'",
                    null
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        foundTables.add(cursor.getString(0))
                    }
                }
                requiredTables.all { it in foundTables }
            }
        } catch (_: Exception) {
            false
        }
    }
}
