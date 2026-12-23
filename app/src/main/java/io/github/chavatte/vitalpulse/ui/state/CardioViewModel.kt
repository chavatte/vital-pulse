package io.github.chavatte.vitalpulse.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.chavatte.vitalpulse.data.CardioRepository
import io.github.chavatte.vitalpulse.domain.CardioAnalyzer
import io.github.chavatte.vitalpulse.domain.ConditionInsight
import io.github.chavatte.vitalpulse.domain.MeasurementEvaluation
import io.github.chavatte.vitalpulse.model.ArmSide
import io.github.chavatte.vitalpulse.model.Measurement
import io.github.chavatte.vitalpulse.model.Posture
import io.github.chavatte.vitalpulse.model.UserThresholds
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

enum class ChartRange(val labelPt: String, val days: Int?) {
  WEEK("7 dias", 7),
  MONTH("30 dias", 30),
  ALL("Tudo", null),
}

data class TriggeredAlertEvent(
  val systolic: Int,
  val diastolic: Int,
  val heartRate: Int,
  val evaluation: MeasurementEvaluation,
)

class CardioViewModel(
  private val repository: CardioRepository,
  private val currentUserId: String,
) : ViewModel() {

  val measurementsState: StateFlow<UiState<List<Measurement>>> =
    repository.observeMeasurements(currentUserId)
      .map<List<Measurement>, UiState<List<Measurement>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing measurements", rootError)
        emit(UiState.Error(rootError.localizedMessage ?: "Falha ao carregar aferições."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val thresholdsState: StateFlow<UserThresholds> =
    repository.observeThresholds(currentUserId)
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Error observing thresholds", firestoreError ?: error)
        emit(UserThresholds(userId = currentUserId))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UserThresholds(userId = currentUserId),
      )

  val conditionInsights: StateFlow<List<ConditionInsight>> =
    combine(measurementsState, thresholdsState) { mState, thresholds ->
      val list = (mState as? UiState.Success)?.data ?: emptyList()
      CardioAnalyzer.analyzePossibleConditions(list, thresholds)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = emptyList(),
    )

  private val _chartRange = MutableStateFlow(ChartRange.MONTH)
  val chartRange: StateFlow<ChartRange> = _chartRange.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  private val _feedbackMessage = MutableStateFlow<String?>(null)
  val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

  private val _triggeredAlert = MutableStateFlow<TriggeredAlertEvent?>(null)
  val triggeredAlert: StateFlow<TriggeredAlertEvent?> = _triggeredAlert.asStateFlow()

  fun setChartRange(range: ChartRange) {
    _chartRange.value = range
  }

  fun dismissAlertModal() {
    _triggeredAlert.value = null
  }

  fun clearFeedback() {
    _feedbackMessage.value = null
  }

  fun addMeasurement(
    systolic: Int,
    diastolic: Int,
    heartRate: Int,
    arm: ArmSide,
    posture: Posture,
    symptoms: List<String>,
    notes: String?,
    onSuccessSaved: (TriggeredAlertEvent?) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val thresholds = thresholdsState.value
      val result = repository.addMeasurement(
        userId = currentUserId,
        systolic = systolic,
        diastolic = diastolic,
        heartRate = heartRate,
        arm = arm,
        posture = posture,
        symptoms = symptoms,
        notes = notes,
        thresholds = thresholds,
      )
      _isSaving.value = false
      result.onSuccess {
        val eval = CardioAnalyzer.evaluateMeasurement(systolic, diastolic, heartRate, thresholds)
        val alertEvent = if (eval.hasAlert && thresholds.alertsEnabled) {
          TriggeredAlertEvent(systolic, diastolic, heartRate, eval)
        } else {
          null
        }
        if (alertEvent != null) {
          _triggeredAlert.value = alertEvent
        } else {
          _feedbackMessage.value = "Aferição salva com sucesso."
        }
        onSuccessSaved(alertEvent)
      }.onFailure { err ->
        _feedbackMessage.value = err.localizedMessage ?: "Erro ao salvar aferição."
      }
    }
  }

  fun updateMeasurement(
    measurementId: String,
    systolic: Int,
    diastolic: Int,
    heartRate: Int,
    arm: ArmSide,
    posture: Posture,
    symptoms: List<String>,
    notes: String?,
    onSuccessUpdated: (TriggeredAlertEvent?) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val thresholds = thresholdsState.value
      val result = repository.updateMeasurement(
        userId = currentUserId,
        measurementId = measurementId,
        systolic = systolic,
        diastolic = diastolic,
        heartRate = heartRate,
        arm = arm,
        posture = posture,
        symptoms = symptoms,
        notes = notes,
        thresholds = thresholds,
      )
      _isSaving.value = false
      result.onSuccess {
        val eval = CardioAnalyzer.evaluateMeasurement(systolic, diastolic, heartRate, thresholds)
        val alertEvent = if (eval.hasAlert && thresholds.alertsEnabled) {
          TriggeredAlertEvent(systolic, diastolic, heartRate, eval)
        } else {
          null
        }
        if (alertEvent != null) {
          _triggeredAlert.value = alertEvent
        } else {
          _feedbackMessage.value = "Aferição atualizada."
        }
        onSuccessUpdated(alertEvent)
      }.onFailure { err ->
        _feedbackMessage.value = err.localizedMessage ?: "Erro ao atualizar aferição."
      }
    }
  }

  fun acknowledgeAlert(measurementId: String) {
    viewModelScope.launch {
      val result = repository.acknowledgeAlert(currentUserId, measurementId)
      result.onSuccess {
        _feedbackMessage.value = "Alerta marcado como verificado."
      }.onFailure { err ->
        _feedbackMessage.value = err.localizedMessage ?: "Não foi possível atualizar o alerta."
      }
    }
  }

  fun deleteMeasurement(measurementId: String) {
    viewModelScope.launch {
      val result = repository.deleteMeasurement(currentUserId, measurementId)
      result.onSuccess {
        _feedbackMessage.value = "Registro excluído."
      }.onFailure { err ->
        _feedbackMessage.value = err.localizedMessage ?: "Erro ao excluir registro."
      }
    }
  }

  fun saveThresholds(updated: UserThresholds) {
    viewModelScope.launch {
      _isSaving.value = true
      val result = repository.saveThresholds(currentUserId, updated)
      _isSaving.value = false
      result.onSuccess {
        _feedbackMessage.value = "Limites de alerta salvos."
      }.onFailure { err ->
        _feedbackMessage.value = err.localizedMessage ?: "Erro ao salvar limites."
      }
    }
  }

  private companion object {
    const val TAG = "CardioViewModel"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
