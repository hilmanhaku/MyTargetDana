package com.example.mytargetdana.repository

import com.example.mytargetdana.model.Deposit
import com.example.mytargetdana.model.Target
import com.example.mytargetdana.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions

class FirestoreRepository {

    private val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Throwable) {
            null
        }
    }

    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Throwable) {
            null
        }
    }

    var activeUserId: String? = null

    val currentUserId: String?
        get() = try {
            auth?.currentUser?.uid ?: activeUserId
        } catch (e: Throwable) {
            activeUserId
        }

    val isUserLoggedIn: Boolean
        get() = try {
            auth?.currentUser != null || activeUserId != null
        } catch (e: Throwable) {
            activeUserId != null
        }

    // AUTH & USER
    fun logout() {
        try {
            auth?.signOut()
        } catch (e: Throwable) {
            // ignore
        }
    }

    fun getUserProfile(userId: String, onResult: (User?) -> Unit) {
        if (userId == "guest_user_uid") {
            onResult(User(uid = "guest_user_uid", username = "Guest", displayName = "Tamu"))
            return
        }
        val database = db
        if (database == null) {
            onResult(null)
            return
        }
        try {
            database.collection("users").document(userId).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        try {
                            onResult(doc.toObject(User::class.java))
                        } catch (e: Throwable) {
                            onResult(null)
                        }
                    } else {
                        onResult(null)
                    }
                }
                .addOnFailureListener {
                    onResult(null)
                }
        } catch (e: Throwable) {
            onResult(null)
        }
    }

    fun updateUserProfile(userId: String, displayName: String, photoUrl: String, onComplete: (Boolean, String?) -> Unit) {
        val database = db
        if (database == null) {
            onComplete(false, "Database tidak tersedia")
            return
        }
        val updates = mapOf(
            "displayName" to displayName,
            "photoUrl" to photoUrl
        )
        try {
            database.collection("users").document(userId)
                .set(updates, SetOptions.merge())
                .addOnSuccessListener { onComplete(true, null) }
                .addOnFailureListener { e -> onComplete(false, e.message) }
        } catch (e: Throwable) {
            onComplete(false, e.message)
        }
    }

    // TARGETS
    fun getTargets(userId: String, onUpdate: (List<Target>) -> Unit): ListenerRegistration? {
        if (userId == "guest_user_uid") {
            onUpdate(emptyList())
            return null
        }
        val database = db
        if (database == null) {
            onUpdate(emptyList())
            return null
        }
        return try {
            database.collection("targets")
                .whereEqualTo("userId", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        onUpdate(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents?.mapNotNull { doc ->
                        try {
                            doc.toObject(Target::class.java)
                        } catch (e: Throwable) {
                            null
                        }
                    }?.sortedByDescending { it.createdAt } ?: emptyList()
                    onUpdate(list)
                }
        } catch (e: Throwable) {
            onUpdate(emptyList())
            null
        }
    }

    fun getTargetById(targetId: String, onResult: (Target?) -> Unit) {
        val database = db
        if (database == null) {
            onResult(null)
            return
        }
        try {
            database.collection("targets").document(targetId).get()
                .addOnSuccessListener { doc ->
                    try {
                        onResult(doc.toObject(Target::class.java))
                    } catch (e: Throwable) {
                        onResult(null)
                    }
                }
                .addOnFailureListener {
                    onResult(null)
                }
        } catch (e: Throwable) {
            onResult(null)
        }
    }

    fun addTarget(target: Target, onComplete: (Boolean, String?) -> Unit) {
        val database = db
        if (database == null) {
            onComplete(false, "Database tidak tersedia")
            return
        }
        try {
            val docRef = database.collection("targets").document()
            val targetWithId = target.copy(id = docRef.id)
            docRef.set(targetWithId)
                .addOnSuccessListener { onComplete(true, null) }
                .addOnFailureListener { e -> onComplete(false, e.message) }
        } catch (e: Throwable) {
            onComplete(false, e.message)
        }
    }

    fun updateTarget(target: Target, onComplete: (Boolean, String?) -> Unit) {
        val database = db
        if (database == null) {
            onComplete(false, "Database tidak tersedia")
            return
        }
        try {
            database.collection("targets").document(target.id).set(target)
                .addOnSuccessListener { onComplete(true, null) }
                .addOnFailureListener { e -> onComplete(false, e.message) }
        } catch (e: Throwable) {
            onComplete(false, e.message)
        }
    }

    fun deleteTarget(targetId: String, onComplete: (Boolean, String?) -> Unit) {
        val database = db
        if (database == null) {
            onComplete(false, "Database tidak tersedia")
            return
        }
        try {
            database.collection("targets").document(targetId).delete()
                .addOnSuccessListener { onComplete(true, null) }
                .addOnFailureListener { e -> onComplete(false, e.message) }
        } catch (e: Throwable) {
            onComplete(false, e.message)
        }
    }

    fun updateTargetReminder(targetId: String, frequency: String, active: Boolean, onComplete: (Boolean, String?) -> Unit) {
        val database = db
        if (database == null) {
            onComplete(false, "Database tidak tersedia")
            return
        }
        val updates = mapOf(
            "reminderFrequency" to frequency,
            "reminderActive" to active
        )
        try {
            database.collection("targets").document(targetId).update(updates)
                .addOnSuccessListener { onComplete(true, null) }
                .addOnFailureListener { e -> onComplete(false, e.message) }
        } catch (e: Throwable) {
            onComplete(false, e.message)
        }
    }

    // DEPOSITS (SETORAN)
    fun getDepositsByTarget(targetId: String, onUpdate: (List<Deposit>) -> Unit): ListenerRegistration? {
        val database = db
        if (database == null) {
            onUpdate(emptyList())
            return null
        }
        return try {
            database.collection("deposits")
                .whereEqualTo("targetId", targetId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        onUpdate(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents?.mapNotNull { doc ->
                        try {
                            doc.toObject(Deposit::class.java)
                        } catch (e: Throwable) {
                            null
                        }
                    }?.sortedByDescending { it.createdAt } ?: emptyList()
                    onUpdate(list)
                }
        } catch (e: Throwable) {
            onUpdate(emptyList())
            null
        }
    }

    fun getAllDeposits(userId: String, onUpdate: (List<Deposit>) -> Unit): ListenerRegistration? {
        if (userId == "guest_user_uid") {
            onUpdate(emptyList())
            return null
        }
        val database = db
        if (database == null) {
            onUpdate(emptyList())
            return null
        }
        return try {
            database.collection("deposits")
                .whereEqualTo("userId", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        onUpdate(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents?.mapNotNull { doc ->
                        try {
                            doc.toObject(Deposit::class.java)
                        } catch (e: Throwable) {
                            null
                        }
                    }?.sortedByDescending { it.createdAt } ?: emptyList()
                    onUpdate(list)
                }
        } catch (e: Throwable) {
            onUpdate(emptyList())
            null
        }
    }

    fun addDeposit(deposit: Deposit, onComplete: (Boolean, String?) -> Unit) {
        val database = db
        if (database == null) {
            onComplete(false, "Database tidak tersedia")
            return
        }
        try {
            val depositRef = database.collection("deposits").document()
            val depositWithId = deposit.copy(id = depositRef.id)
            val targetRef = database.collection("targets").document(deposit.targetId)

            database.runTransaction { transaction ->
                transaction.set(depositRef, depositWithId)
                transaction.update(targetRef, "currentAmount", FieldValue.increment(deposit.amount))
            }.addOnSuccessListener {
                onComplete(true, null)
            }.addOnFailureListener { e ->
                onComplete(false, e.message)
            }
        } catch (e: Throwable) {
            onComplete(false, e.message)
        }
    }

    fun deleteDeposit(depositId: String, targetId: String, amount: Double, onComplete: (Boolean, String?) -> Unit) {
        val database = db
        if (database == null) {
            onComplete(false, "Database tidak tersedia")
            return
        }
        try {
            val depositRef = database.collection("deposits").document(depositId)
            val targetRef = database.collection("targets").document(targetId)

            database.runTransaction { transaction ->
                transaction.delete(depositRef)
                transaction.update(targetRef, "currentAmount", FieldValue.increment(-amount))
            }.addOnSuccessListener {
                onComplete(true, null)
            }.addOnFailureListener { e ->
                onComplete(false, e.message)
            }
        } catch (e: Throwable) {
            onComplete(false, e.message)
        }
    }
}
