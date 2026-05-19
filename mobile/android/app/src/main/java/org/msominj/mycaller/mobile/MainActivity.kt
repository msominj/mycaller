package org.msominj.mycaller.mobile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val contactReader by lazy { ContactReader(contentResolver) }
    private val api by lazy { MyCallerApi("http://10.0.2.2:8080") }
    private lateinit var status: TextView

    private val contactsPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            syncContacts()
        } else {
            status.text = "Contacts permission denied"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        status = TextView(this).apply {
            text = "Contact sync requires explicit permission."
            textSize = 16f
        }
        val button = Button(this).apply {
            text = "Allow contact sync"
            setOnClickListener { requestContactSync() }
        }
        setContentView(
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(32, 48, 32, 32)
                addView(status)
                addView(button)
            }
        )
    }

    private fun requestContactSync() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            syncContacts()
            return
        }
        contactsPermission.launch(Manifest.permission.READ_CONTACTS)
    }

    private fun syncContacts() {
        status.text = "Reading contacts..."
        Thread {
            val contacts = contactReader.readContacts().take(1000)
            api.updateConsent("demo-user", true)
            val response = api.uploadContacts("demo-user", contacts)
            runOnUiThread {
                status.text = "Uploaded ${response.accepted} contacts. Total contributed: ${response.totalContributed}"
            }
        }.start()
    }
}
