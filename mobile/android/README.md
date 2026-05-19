# MyCaller Android Client

This is a minimal Android scaffold for contact contribution.

It requests `READ_CONTACTS` only when the user taps the sync button, reads contact display names and phone numbers through `ContactsContract`, hashes normalized phone numbers with SHA-256, and uploads only hashes plus labels to the Spring Boot backend.

For the Android emulator, the backend URL is `http://10.0.2.2:8080`. For a physical phone, replace it with your machine LAN IP and keep the Spring Boot server running.

Open `mobile/android` in Android Studio to build and run it.
