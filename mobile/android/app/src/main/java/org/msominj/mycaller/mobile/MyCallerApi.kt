package org.msominj.mycaller.mobile

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

data class ContactContribution(val phoneHash: String, val label: String)
data class ContactUploadResult(val accepted: Int, val totalContributed: Long)

class MyCallerApi(private val baseUrl: String) {

    private val client = OkHttpClient()
    private val json = "application/json; charset=utf-8".toMediaType()

    fun updateConsent(userId: String, granted: Boolean) {
        val body = """{"granted":$granted}""".toRequestBody(json)
        val request = Request.Builder()
            .url("$baseUrl/api/contacts/consent")
            .header("X-User-Id", userId)
            .put(body)
            .build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Consent update failed: ${response.code}" }
        }
    }

    fun uploadContacts(userId: String, contacts: List<ContactContribution>): ContactUploadResult {
        val contactsJson = contacts.joinToString(",") {
            """{"phoneHash":"${it.phoneHash}","label":${JSONObject.quote(it.label)}}"""
        }
        val body = """{"contacts":[$contactsJson]}""".toRequestBody(json)
        val request = Request.Builder()
            .url("$baseUrl/api/contacts/contributions")
            .header("X-User-Id", userId)
            .post(body)
            .build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Contact upload failed: ${response.code}" }
            val payload = JSONObject(response.body?.string().orEmpty())
            return ContactUploadResult(
                accepted = payload.getInt("accepted"),
                totalContributed = payload.getLong("totalContributed")
            )
        }
    }
}
