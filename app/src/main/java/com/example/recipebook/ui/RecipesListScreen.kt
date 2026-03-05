package com.example.recipebook.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun RecipesListScreen(
    authVm: AuthViewModel,
    vm: RecipesViewModel,
    onOpen: (String) -> Unit,
    onCreate: () -> Unit
) {
    val state by vm.state.collectAsState()

    val availableCategories = remember(state.recipes, state.categories) {
        (state.recipes.mapNotNull { it.id }.map { state.categories[it] ?: "Без категории" } + "Без категории")
            .distinct()
            .sorted()
    }

    val filtered = remember(state) {
        state.recipes
            .filter { r ->
                val id = r.id
                if (state.showOnlyFavorites && (id == null || !state.favoriteIds.contains(id))) return@filter false
                true
            }
            .filter { r ->
                val id = r.id ?: return@filter true
                val cat = state.categories[id] ?: "Без категории"
                state.selectedCategory == null || state.selectedCategory == cat
            }
    }

    LaunchedEffect(Unit) { vm.load() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Рецепты", style = MaterialTheme.typography.headlineMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { vm.toggleOnlyFavorites() }) {
                    Icon(
                        imageVector = if (state.showOnlyFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Избранное"
                    )
                }
                TextButton(onClick = { authVm.signOut() }) { Text("Выйти") }
            }
        }

        OutlinedTextField(
            value = state.search,
            onValueChange = { vm.setSearch(it) },
            label = { Text("Поиск по названию") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.load() }, enabled = !state.loading) { Text("Найти") }
            OutlinedButton(onClick = onCreate) { Text("+ Добавить") }
        }

        Spacer(Modifier.height(10.dp))

        // Categories (local only)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.selectedCategory == null,
                onClick = { vm.setCategory(null) },
                label = { Text("Все") }
            )
            availableCategories.forEach { c ->
                FilterChip(
                    selected = state.selectedCategory == c,
                    onClick = { vm.setCategory(c) },
                    label = { Text(c) }
                )
            }
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }

        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { r ->
                val id = r.id
                Card(Modifier.fillMaxWidth().clickable { if (id != null) onOpen(id) }) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (!r.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = r.imageUrl,
                                contentDescription = "Фото",
                                modifier = Modifier.size(72.dp)
                            )
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(r.title, style = MaterialTheme.typography.titleMedium)
                            val cat = id?.let { state.categories[it] } ?: "Без категории"
                            Text(cat, style = MaterialTheme.typography.labelMedium)
                            if (r.description.isNotBlank()) Text(r.description, maxLines = 2)
                        }

                        if (id != null) {
                            Column(horizontalAlignment = Alignment.End) {
                                IconButton(onClick = { vm.toggleFavorite(id) }) {
                                    Icon(
                                        imageVector = if (state.favoriteIds.contains(id)) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Избранное"
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { vm.like(id) }) {
                                        Icon(Icons.Default.ThumbUp, contentDescription = "Лайк")
                                    }
                                    Text((state.likes[id] ?: 0).toString())
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
