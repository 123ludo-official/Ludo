package com.example.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException

enum class OperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

fun handleFirestoreError(
    error: Throwable,
    operation: OperationType,
    path: String
): String {
    val auth = try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Throwable) {
        null
    }
    val code = (error as? FirebaseFirestoreException)?.code?.name ?: "UNKNOWN"
    Log.e(
        "FirestoreError",
        "op=$operation path=$path uid=${auth?.uid ?: "none"} code=$code msg=${error.message}",
        error
    )
    return when ((error as? FirebaseFirestoreException)?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Permission denied updating your ledger. Please re-authenticate if this persists."
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
            "Connection interrupted. Changes will sync when back online."
        else -> error.localizedMessage ?: "Cloud sync encountered an unexpected error."
    }
}
