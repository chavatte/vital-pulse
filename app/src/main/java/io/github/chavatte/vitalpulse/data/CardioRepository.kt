package io.github.chavatte.vitalpulse.data

import io.github.chavatte.vitalpulse.domain.CardioAnalyzer
import io.github.chavatte.vitalpulse.model.ArmSide
import io.github.chavatte.vitalpulse.model.Measurement
import io.github.chavatte.vitalpulse.model.Posture
import io.github.chavatte.vitalpulse.model.UserThresholds
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CardioRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private fun requireUserId(expectedUid: String? = null): String {
    val uid = auth.currentUser?.uid
      ?: throw IllegalStateException("Usuário deve estar autenticado com Google.")
    if (expectedUid != null) {
      check(uid == expectedUid) { "Conta alterada; recusando operação cruzada." }
    }
    return uid
  }

  fun observeMeasurements(userId: String): Flow<List<Measurement>> = flow {
    if (userId.isBlank() || auth.currentUser?.uid != userId) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$userId/measurements"
    emitAll(
      db.collection("users").document(userId).collection("measurements")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            Measurement::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeThresholds(userId: String): Flow<UserThresholds> = flow {
    if (userId.isBlank() || auth.currentUser?.uid != userId) {
      emit(UserThresholds(userId = userId))
      return@flow
    }
    val path = "users/$userId"
    emitAll(
      db.collection("users").document(userId)
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              UserThresholds::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ) ?: UserThresholds(userId = userId)
          } else {
            UserThresholds(userId = userId)
          }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  suspend fun addMeasurement(
    userId: String,
    systolic: Int,
    diastolic: Int,
    heartRate: Int,
    arm: ArmSide,
    posture: Posture,
    symptoms: List<String>,
    notes: String?,
    thresholds: UserThresholds,
  ): Result<Measurement> {
    var docPath = "users/$userId/measurements"
    return try {
      val uid = requireUserId(userId)
      require(systolic in 50..300) { "Pressão sistólica deve estar entre 50 e 300 mmHg." }
      require(diastolic in 30..200) { "Pressão diastólica deve estar entre 30 e 200 mmHg." }
      require(diastolic < systolic) { "A diastólica deve ser menor que a sistólica." }
      require(heartRate in 25..250) { "Frequência cardíaca deve estar entre 25 e 250 bpm." }

      val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(300)
      val cleanSymptoms = symptoms.distinct().take(8)
      val eval = CardioAnalyzer.evaluateMeasurement(systolic, diastolic, heartRate, thresholds)

      val docRef = db.collection("users").document(uid).collection("measurements").document()
      docPath = docRef.path

      val payload = mutableMapOf<String, Any>(
        "userId" to uid,
        "systolic" to systolic.toLong(),
        "diastolic" to diastolic.toLong(),
        "heartRate" to heartRate.toLong(),
        "arm" to arm.name,
        "posture" to posture.name,
        "symptoms" to cleanSymptoms,
        "severity" to eval.severity.name,
        "hrStatus" to eval.hrStatus.name,
        "hasAlert" to eval.hasAlert,
        "alertAcknowledged" to false,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (cleanNotes != null) {
        payload["notes"] = cleanNotes
      }

      docRef.set(payload).await()
      Result.success(
        Measurement(
          id = docRef.id,
          userId = uid,
          systolic = systolic.toLong(),
          diastolic = diastolic.toLong(),
          heartRate = heartRate.toLong(),
          arm = arm.name,
          posture = posture.name,
          notes = cleanNotes,
          symptoms = cleanSymptoms,
          severity = eval.severity.name,
          hrStatus = eval.hrStatus.name,
          hasAlert = eval.hasAlert,
          alertAcknowledged = false,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateMeasurement(
    userId: String,
    measurementId: String,
    systolic: Int,
    diastolic: Int,
    heartRate: Int,
    arm: ArmSide,
    posture: Posture,
    symptoms: List<String>,
    notes: String?,
    thresholds: UserThresholds,
  ): Result<Unit> {
    var docPath = "users/$userId/measurements/$measurementId"
    return try {
      val uid = requireUserId(userId)
      require(measurementId.isNotBlank()) { "ID da aferição inválido." }
      require(systolic in 50..300) { "Pressão sistólica deve estar entre 50 e 300 mmHg." }
      require(diastolic in 30..200) { "Pressão diastólica deve estar entre 30 e 200 mmHg." }
      require(diastolic < systolic) { "A diastólica deve ser menor que a sistólica." }
      require(heartRate in 25..250) { "Frequência cardíaca deve estar entre 25 e 250 bpm." }

      val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(300)
      val cleanSymptoms = symptoms.distinct().take(8)
      val eval = CardioAnalyzer.evaluateMeasurement(systolic, diastolic, heartRate, thresholds)

      val docRef = db.collection("users").document(uid)
        .collection("measurements").document(measurementId)
      docPath = docRef.path

      val updates = mutableMapOf<String, Any>(
        "systolic" to systolic.toLong(),
        "diastolic" to diastolic.toLong(),
        "heartRate" to heartRate.toLong(),
        "arm" to arm.name,
        "posture" to posture.name,
        "symptoms" to cleanSymptoms,
        "severity" to eval.severity.name,
        "hrStatus" to eval.hrStatus.name,
        "hasAlert" to eval.hasAlert,
        "alertAcknowledged" to false,
        "notes" to (cleanNotes ?: FieldValue.delete()),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun acknowledgeAlert(userId: String, measurementId: String): Result<Unit> {
    var docPath = "users/$userId/measurements/$measurementId"
    return try {
      val uid = requireUserId(userId)
      require(measurementId.isNotBlank()) { "ID inválido." }
      val docRef = db.collection("users").document(uid)
        .collection("measurements").document(measurementId)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "alertAcknowledged" to true,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteMeasurement(userId: String, measurementId: String): Result<Unit> {
    var docPath = "users/$userId/measurements/$measurementId"
    return try {
      val uid = requireUserId(userId)
      require(measurementId.isNotBlank()) { "ID inválido." }
      val docRef = db.collection("users").document(uid)
        .collection("measurements").document(measurementId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun saveThresholds(userId: String, thresholds: UserThresholds): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId(userId)
      require(thresholds.systolicHighLimit in 110L..200L)
      require(thresholds.systolicLowLimit in 70L..110L)
      require(thresholds.systolicLowLimit < thresholds.systolicHighLimit)
      require(thresholds.diastolicHighLimit in 70L..130L)
      require(thresholds.diastolicLowLimit in 40L..75L)
      require(thresholds.diastolicLowLimit < thresholds.diastolicHighLimit)
      require(thresholds.heartRateHighLimit in 80L..160L)
      require(thresholds.heartRateLowLimit in 35L..70L)
      require(thresholds.heartRateLowLimit < thresholds.heartRateHighLimit)

      val docRef = db.collection("users").document(uid)
      val existingSnapshot = docRef.get().await()

      if (existingSnapshot.exists()) {
        docRef.update(
          mapOf(
            "systolicHighLimit" to thresholds.systolicHighLimit,
            "systolicLowLimit" to thresholds.systolicLowLimit,
            "diastolicHighLimit" to thresholds.diastolicHighLimit,
            "diastolicLowLimit" to thresholds.diastolicLowLimit,
            "heartRateHighLimit" to thresholds.heartRateHighLimit,
            "heartRateLowLimit" to thresholds.heartRateLowLimit,
            "alertsEnabled" to thresholds.alertsEnabled,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "systolicHighLimit" to thresholds.systolicHighLimit,
            "systolicLowLimit" to thresholds.systolicLowLimit,
            "diastolicHighLimit" to thresholds.diastolicHighLimit,
            "diastolicLowLimit" to thresholds.diastolicLowLimit,
            "heartRateHighLimit" to thresholds.heartRateHighLimit,
            "heartRateLowLimit" to thresholds.heartRateLowLimit,
            "alertsEnabled" to thresholds.alertsEnabled,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }
}
