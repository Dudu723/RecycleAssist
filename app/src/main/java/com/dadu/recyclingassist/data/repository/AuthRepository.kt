package com.dadu.recyclingassist.data.repository

import com.dadu.recyclingassist.domain.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private val userCollection = firestore.collection("users")

    fun getCurrentUser(): Flow<User?> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            val firebaseUser = auth.currentUser
            if (firebaseUser != null) {
                // Get user data from Firestore
                userCollection.document(firebaseUser.uid)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            trySend(null)
                            return@addSnapshotListener
                        }

                        if (snapshot != null && snapshot.exists()) {
                            val user = snapshot.toObject(User::class.java)?.copy(id = firebaseUser.uid)
                            trySend(user)
                        } else {
                            // Create new user document if it doesn't exist
                            val newUser = User(
                                id = firebaseUser.uid,
                                email = firebaseUser.email ?: "",
                                displayName = firebaseUser.displayName ?: "Anonymous User"
                            )
                            trySend(newUser)
                        }
                    }
            } else {
                trySend(null)
            }
        }

        firebaseAuth.addAuthStateListener(authStateListener)
        awaitClose { firebaseAuth.removeAuthStateListener(authStateListener) }
    }

    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                // Ensure user document exists
                ensureUserDocumentExists(user)
                Result.success(user)
            } ?: Result.failure(Exception("Sign in failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createUserWithEmailAndPassword(email: String, password: String, displayName: String): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                // Create user document in Firestore
                val newUser = User(
                    id = user.uid,
                    email = email,
                    displayName = displayName
                )
                userCollection.document(user.uid).set(newUser).await()
                Result.success(user)
            } ?: Result.failure(Exception("Account creation failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        firebaseAuth.signOut()
    }

    suspend fun updateUserStats(materialType: String) {
        val currentUser = firebaseAuth.currentUser ?: return
        val userDoc = userCollection.document(currentUser.uid)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(userDoc)
            val currentUser = snapshot.toObject(User::class.java) ?: return@runTransaction

            val today = System.currentTimeMillis()
            val oneDayMs = 24 * 60 * 60 * 1000
            val isConsecutiveDay = today - currentUser.lastScanDate <= oneDayMs

            val newMaterialStats = currentUser.materialStats.toMutableMap()
            newMaterialStats[materialType] = (newMaterialStats[materialType] ?: 0) + 1

            val updatedUser = currentUser.copy(
                totalScans = currentUser.totalScans + 1,
                totalRecycledItems = currentUser.totalRecycledItems + 1,
                streakDays = if (isConsecutiveDay) currentUser.streakDays + 1 else 1,
                lastScanDate = today,
                materialStats = newMaterialStats
            )

            transaction.set(userDoc, updatedUser)
        }.await()
    }

    private suspend fun ensureUserDocumentExists(firebaseUser: FirebaseUser) {
        val userDoc = userCollection.document(firebaseUser.uid)
        val snapshot = userDoc.get().await()

        if (!snapshot.exists()) {
            val newUser = User(
                id = firebaseUser.uid,
                email = firebaseUser.email ?: "",
                displayName = firebaseUser.displayName ?: "Anonymous User"
            )
            userDoc.set(newUser).await()
        }
    }
}