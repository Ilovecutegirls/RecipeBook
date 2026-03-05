package com.example.recipebook.data.repo

import com.example.recipebook.data.SupabaseProvider
import com.example.recipebook.data.model.*
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
class RecipeRepository {
    private val supabase = SupabaseProvider.client

    suspend fun listRecipes(search: String? = null): List<Recipe> {
        return supabase.from("recipes").select {
            if (!search.isNullOrBlank()) filter { ilike("title", "%$search%") }
        }.decodeList()
    }

    suspend fun getRecipeFull(recipeId: String): RecipeFull {
        val recipe = supabase.from("recipes").select { filter { eq("id", recipeId) } }.decodeSingle<Recipe>()
        val ingredients = supabase.from("recipe_ingredients").select {
            // Default ordering is ascending; avoid depending on enum names that differ across library versions.
            filter { eq("recipe_id", recipeId) }
            order("position", order = Order.ASCENDING)
        }.decodeList<RecipeIngredient>()
        val steps = supabase.from("recipe_steps").select {
            filter { eq("recipe_id", recipeId) }
            order("position", order = Order.ASCENDING)
        }.decodeList<RecipeStep>()
        return RecipeFull(recipe, ingredients, steps)
    }

    suspend fun createRecipe(title: String, description: String, imageUrl: String?, userId: String): Recipe {
        return supabase.from("recipes").insert(
            Recipe(title = title, description = description, imageUrl = imageUrl, userId = userId)
        ) { select() }.decodeSingle()
    }

    suspend fun setIngredients(recipeId: String, items: List<Pair<String, String>>) {
        supabase.from("recipe_ingredients").delete { filter { eq("recipe_id", recipeId) } }
        val payload = items.mapIndexed { idx, (name, amount) ->
            RecipeIngredient(recipeId = recipeId, name = name, amount = amount, position = idx)
        }
        if (payload.isNotEmpty()) supabase.from("recipe_ingredients").insert(payload)
    }

    suspend fun setSteps(recipeId: String, steps: List<String>) {
        supabase.from("recipe_steps").delete { filter { eq("recipe_id", recipeId) } }
        val payload = steps.mapIndexed { idx, text -> RecipeStep(recipeId = recipeId, position = idx, text = text) }
        if (payload.isNotEmpty()) supabase.from("recipe_steps").insert(payload)
    }

    suspend fun deleteRecipe(recipeId: String) {
        supabase.from("recipes").delete { filter { eq("id", recipeId) } }
    }
}
