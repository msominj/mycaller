package org.msominj.mycaller.mobile

import android.content.ContentResolver
import android.provider.ContactsContract
import java.security.MessageDigest

class ContactReader(private val contentResolver: ContentResolver) {

    fun readContacts(): List<ContactContribution> {
        val contacts = mutableListOf<ContactContribution>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )

        contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            null
        )?.use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (cursor.moveToNext()) {
                val label = cursor.getString(nameIndex)?.trim().orEmpty()
                val number = cursor.getString(numberIndex)?.trim().orEmpty()
                val normalized = number.filter { it.isDigit() || it == '+' }
                if (label.isNotBlank() && normalized.length >= 7) {
                    contacts.add(ContactContribution(phoneHash = normalized.sha256Hex(), label = label))
                }
            }
        }

        return contacts.distinctBy { it.phoneHash }
    }

    private fun String.sha256Hex(): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
