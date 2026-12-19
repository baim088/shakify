package com.shakify.app.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.content.ContextCompat

data class PhoneContactEntry(
    val key: String,
    val name: String,
    val phone: String,
    val normalizedDigits: String
)

object PhoneContactLoader {

    fun hasReadContactsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun createSinglePhonePickIntent(): Intent {
        return Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
    }

    fun loadPhoneContacts(context: Context): List<PhoneContactEntry> {
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        val sortOrder = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} COLLATE NOCASE ASC"
        val result = ArrayList<PhoneContactEntry>()
        val seenKeys = HashSet<String>()

        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            if (nameIdx < 0 || numberIdx < 0) return emptyList()

            while (cursor.moveToNext()) {
                val rawName = cursor.getString(nameIdx)?.trim().orEmpty()
                val rawNumber = cursor.getString(numberIdx)?.trim().orEmpty()
                val cleanedPhone = formatContactPhone(rawNumber)
                val normalized = WhatsAppIntent.normalizePhoneNumber(cleanedPhone)
                if (rawName.isBlank() || normalized.isBlank()) continue

                val dedupKey = "${rawName.lowercase()}|$normalized"
                if (seenKeys.add(dedupKey)) {
                    result.add(
                        PhoneContactEntry(
                            key = dedupKey,
                            name = rawName,
                            phone = cleanedPhone,
                            normalizedDigits = normalized
                        )
                    )
                }
            }
        }
        return result
    }

    fun readSinglePickedContact(context: Context, contactUri: Uri): PhoneContactEntry? {
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        context.contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
            if (!cursor.moveToFirst()) return null
            val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            val rawName = if (nameIdx >= 0) cursor.getString(nameIdx)?.trim().orEmpty() else ""
            val rawNumber = if (numberIdx >= 0) cursor.getString(numberIdx)?.trim().orEmpty() else ""
            val cleanedPhone = formatContactPhone(rawNumber)
            val normalized = WhatsAppIntent.normalizePhoneNumber(cleanedPhone)
            if (rawName.isBlank() && cleanedPhone.isBlank()) return null
            return PhoneContactEntry(
                key = "${rawName.lowercase()}|$normalized",
                name = rawName,
                phone = cleanedPhone,
                normalizedDigits = normalized
            )
        }
        return null
    }

    /**
     * Converts phone strings like "+62 812-3456-7890" into clean digits ("081234567890")
     * while preserving non-Indonesian prefixes as digits.
     */
    fun formatContactPhone(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        return when {
            digits.startsWith("628") -> "0" + digits.drop(2)
            digits.startsWith("8") -> "0$digits"
            else -> digits
        }
    }
}
