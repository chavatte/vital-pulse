package io.github.chavatte.vitalpulse.data

import android.content.Context
import com.google.firebase.FirebaseApp

fun isFirebaseConfigured(context: Context): Boolean = try {
  FirebaseApp.getApps(context).isNotEmpty()
} catch (_: Exception) {
  false
}
