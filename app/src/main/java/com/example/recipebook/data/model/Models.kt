package com.example.recipebook.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Recipe(
    val id: String? = null,
    @SerialName("user_id") val userId: String? = null,
    val title: String,
    val description: String = "",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class RecipeIngredient(
    val id: String? = null,
    @SerialName("recipe_id") val recipeId: String,
    val name: String,
    val amount: String = "",
    val position: Int = 0
)

@Serializable
data class RecipeStep(
    val id: String? = null,
    @SerialName("recipe_id") val recipeId: String,
    val position: Int,
    val text: String
)

data class RecipeFull(
    val recipe: Recipe,
    val ingredients: List<RecipeIngredient>,
    val steps: List<RecipeStep>
)
