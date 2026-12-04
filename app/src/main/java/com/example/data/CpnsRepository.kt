package com.example.data

import android.content.Context
import com.example.R
import com.example.engine.SpacedRepetitionEngine
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.SpacedCardProgress
import com.example.model.StudySessionRecord
import com.example.model.UserStudyProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CpnsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses Firestore.")
    }

    fun observeProfile(userId: String): Flow<UserStudyProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna berubah." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserStudyProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeSpacedCards(userId: String): Flow<List<SpacedCardProgress>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna berubah." }
        val path = "users/$uid/spacedCards"
        emitAll(
            db.collection("users").document(uid).collection("spacedCards")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SpacedCardProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.nextDueEpochDay }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeStudySessions(userId: String): Flow<List<StudySessionRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna berubah." }
        val path = "users/$uid/studySessions"
        emitAll(
            db.collection("users").document(uid).collection("studySessions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudySessionRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureInitialSetup(displayName: String): Result<Unit> {
        var currentPath = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            currentPath = userRef.path
            val snapshot = userRef.get().await()
            if (!snapshot.exists()) {
                val initialProfile = UserStudyProfile(
                    userId = uid,
                    displayName = displayName.ifBlank { "Peserta CPNS 2026" },
                )
                userRef.set(initialProfile.toCreateMap(uid)).await()
            }

            val cardsRef = userRef.collection("spacedCards")
            currentPath = cardsRef.path
            val cardsSnap = cardsRef.limit(1).get().await()
            if (cardsSnap.isEmpty) {
                val batch = db.batch()
                SpacedRepetitionEngine.initialDeck(uid).forEach { card ->
                    val doc = cardsRef.document(card.topicId)
                    batch.set(doc, card.toCreateMap(uid))
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun saveProfile(profile: UserStudyProfile): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val exists = userRef.get().await().exists()
            if (exists) {
                userRef.update(profile.toProfileUpdateMap()).await()
            } else {
                userRef.set(profile.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDiagnosticAndProgress(
        skillTier: String,
        diagnosticDone: Boolean,
        studyMinutesToday: Long,
        streakDays: Long,
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "skillTier" to skillTier,
                    "diagnosticDone" to diagnosticDone,
                    "studyMinutesToday" to studyMinutesToday.coerceIn(0L, 600L),
                    "streakDays" to streakDays.coerceIn(0L, 1000L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSpacedCardReview(card: SpacedCardProgress): Result<Unit> {
        var path = "users/spacedCards"
        return try {
            val uid = requireUserId()
            val cardId = card.id.ifBlank { card.topicId }
            require(cardId.isNotBlank()) { "Card ID tidak boleh kosong" }
            val docRef = db.collection("users").document(uid)
                .collection("spacedCards").document(cardId)
            path = docRef.path
            if (docRef.get().await().exists()) {
                docRef.update(card.toReviewUpdateMap()).await()
            } else {
                docRef.set(card.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordStudySession(session: StudySessionRecord): Result<Unit> {
        var path = "users/studySessions"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("studySessions").document()
            path = docRef.path
            docRef.set(session.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
