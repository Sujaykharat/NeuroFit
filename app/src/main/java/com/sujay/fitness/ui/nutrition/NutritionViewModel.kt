package com.sujay.fitness.ui.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujay.fitness.data.*
import com.sujay.fitness.data.FitnessProgressManager
import com.sujay.fitness.utils.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NutritionUiState(
    val mealPlan: List<Meal> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRateLimited: Boolean = false,
    val fitnessProgress: FitnessProgressManager.FitnessProgress? = null,
    val userProfile: Map<String, String> = emptyMap()
)

@HiltViewModel
class NutritionViewModel @Inject constructor(
    private val planRepository: PlanRepository,
    private val aiRequestManager: AiRequestManager,
    private val fitnessProgressManager: FitnessProgressManager,
    private val nutritionManager: NutritionManager,
    private val progressManager: NutritionProgressManager,
    private val userPrefs: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(NutritionUiState())
    val uiState: StateFlow<NutritionUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        combine(
            fitnessProgressManager.progress,
            userPrefs.userProfile,
            aiRequestManager.isRateLimited
        ) { progress, profile, rateLimited ->
            _uiState.update { it.copy(
                fitnessProgress = progress,
                userProfile = profile,
                isRateLimited = rateLimited
            ) }

            if (_uiState.value.mealPlan.isEmpty() && profile.isNotEmpty()) {
                loadPlan()
            }
        }.launchIn(viewModelScope)

        viewModelScope.launch {
            fitnessProgressManager.checkAndAdvanceDay()
        }
    }

    fun loadPlan(force: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val plan = planRepository.getNutritionPlan(force)
                _uiState.update { it.copy(mealPlan = plan, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun toggleMealCompletion(mealName: String, completed: Boolean) {
        viewModelScope.launch {
            val updatedMeals = nutritionManager.toggleMealCompletion(mealName, completed)
            _uiState.update { it.copy(mealPlan = updatedMeals) }
        }
    }

    fun completeToday(currentDay: Int) {
        viewModelScope.launch {
            fitnessProgressManager.setNutritionDone(currentDay)
            // Still call nutrition specific progress for history
            progressManager.completeToday(_uiState.value.mealPlan, currentDay)
            _uiState.update { it.copy(mealPlan = emptyList()) } // Trigger reload for next day
        }
    }

    fun replaceIngredient(mealName: String, oldName: String, newFood: FoodItem) {
        viewModelScope.launch {
            val updatedMeals = progressManager.replaceIngredient(mealName, oldName, newFood)
            _uiState.update { it.copy(mealPlan = updatedMeals) }
        }
    }
}
