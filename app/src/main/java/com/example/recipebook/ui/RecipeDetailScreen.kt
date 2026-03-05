package com.example.recipebook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun RecipeDetailScreen(vm: RecipesViewModel, recipeId: String, onBack: () -> Unit) {
    val state by vm.state.collectAsState()
    LaunchedEffect(recipeId) { vm.open(recipeId) }
    val full = state.selected

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("← Назад") }
            TextButton(onClick = { vm.deleteRecipe(recipeId); onBack() }) { Text("Удалить") }
        }

        if (full == null) {
            if (state.loading) CircularProgressIndicator()
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            return
        }

        val id = full.recipe.id

        if (!full.recipe.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = full.recipe.imageUrl,
                contentDescription = "Фото",
                modifier = Modifier.fillMaxWidth().height(220.dp)
            )
            Spacer(Modifier.height(10.dp))
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(full.recipe.title, style = MaterialTheme.typography.headlineMedium)
                val cat = id?.let { state.categories[it] } ?: "Без категории"
                Text(cat, style = MaterialTheme.typography.labelLarge)
            }
            if (id != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.toggleFavorite(id) }) {
                        Icon(
                            imageVector = if (state.favoriteIds.contains(id)) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Избранное"
                        )
                    }
                    IconButton(onClick = { vm.like(id) }) { Icon(Icons.Default.ThumbUp, contentDescription = "Лайк") }
                    Text((state.likes[id] ?: 0).toString())
                }
            }
        }
        if (full.recipe.description.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(full.recipe.description)
        }

        Spacer(Modifier.height(16.dp))
        Text("Ингредиенты", style = MaterialTheme.typography.titleLarge)
        full.ingredients.forEach { Text("• ${it.name}${if (it.amount.isNotBlank()) " — ${it.amount}" else ""}") }

        Spacer(Modifier.height(16.dp))
        Text("Шаги", style = MaterialTheme.typography.titleLarge)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(full.steps.size) { idx ->
                val s = full.steps[idx]
                Card(Modifier.fillMaxWidth()) { Text("${idx + 1}. ${s.text}", Modifier.padding(12.dp)) }
            }
        }
    }
}
