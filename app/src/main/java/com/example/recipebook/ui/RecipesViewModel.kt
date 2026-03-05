package com.example.recipebook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipebook.data.model.Recipe
import com.example.recipebook.data.model.RecipeFull
import com.example.recipebook.data.repo.AuthRepository
import com.example.recipebook.data.repo.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class RecipesState(
    val loading: Boolean = false,
    val error: String? = null,
    val search: String = "",
    val selectedCategory: String? = null,
    val showOnlyFavorites: Boolean = false,
    val recipes: List<Recipe> = emptyList(),
    val selected: RecipeFull? = null,
    // Local (client-side) reactions. We keep them in memory to avoid requiring DB schema changes.
    val favoriteIds: Set<String> = emptySet(),
    val likes: Map<String, Int> = emptyMap(),
    val categories: Map<String, String> = emptyMap()
)

class RecipesViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val repo: RecipeRepository = RecipeRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(RecipesState())
    val state: StateFlow<RecipesState> = _state

    fun load() = viewModelScope.launch {
        runCatching {
            _state.value = _state.value.copy(loading = true, error = null)
            val list = repo.listRecipes(search = _state.value.search)
            _state.value = _state.value.copy(loading = false, recipes = list)
        }.onFailure { _state.value = _state.value.copy(loading = false, error = ErrorMapper.map(it)) }
    }

    fun setSearch(text: String) { _state.value = _state.value.copy(search = text) }

    fun setCategory(category: String?) {
        _state.value = _state.value.copy(selectedCategory = category)
    }

    fun toggleOnlyFavorites() {
        _state.value = _state.value.copy(showOnlyFavorites = !_state.value.showOnlyFavorites)
    }

    fun toggleFavorite(recipeId: String) {
        val cur = _state.value.favoriteIds
        _state.value = if (cur.contains(recipeId)) {
            _state.value.copy(favoriteIds = cur - recipeId)
        } else {
            _state.value.copy(favoriteIds = cur + recipeId)
        }
    }

    fun like(recipeId: String) {
        val cur = _state.value.likes[recipeId] ?: 0
        _state.value = _state.value.copy(likes = _state.value.likes + (recipeId to (cur + 1)))
    }

    fun setLocalCategory(recipeId: String, category: String) {
        _state.value = _state.value.copy(categories = _state.value.categories + (recipeId to category))
    }

    fun open(recipeId: String) = viewModelScope.launch {
        runCatching {
            _state.value = _state.value.copy(loading = true, error = null)
            val full = repo.getRecipeFull(recipeId)
            _state.value = _state.value.copy(loading = false, selected = full)
        }.onFailure { _state.value = _state.value.copy(loading = false, error = ErrorMapper.map(it)) }
    }

    fun createRecipe(
        title: String,
        description: String,
        category: String,
        imageUrl: String?,
        ingredients: List<Pair<String, String>>,
        steps: List<String>,
        onDone: () -> Unit
    ) = viewModelScope.launch {
        runCatching {
            val userId = authRepo.currentUserId() ?: error("Not authorized")
            _state.value = _state.value.copy(loading = true, error = null)
            val recipe = repo.createRecipe(title, description, imageUrl, userId)
            recipe.id?.let { setLocalCategory(it, category) }
            repo.setIngredients(recipe.id!!, ingredients)
            repo.setSteps(recipe.id!!, steps)
            _state.value = _state.value.copy(loading = false)
            load()
            onDone()
        }.onFailure { _state.value = _state.value.copy(loading = false, error = ErrorMapper.map(it)) }
    }

    fun deleteRecipe(recipeId: String) = viewModelScope.launch {
        runCatching {
            _state.value = _state.value.copy(loading = true, error = null)
            repo.deleteRecipe(recipeId)
            _state.value = _state.value.copy(loading = false)
            load()
        }.onFailure { _state.value = _state.value.copy(loading = false, error = ErrorMapper.map(it)) }
    }
}
