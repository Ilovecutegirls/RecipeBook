package com.example.recipebook.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun CreateRecipeScreen(
    vm: RecipesViewModel,
    onBack: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var imageUrl by rememberSaveable { mutableStateOf("") }

    // Динамические списки
    val ingredients = remember { mutableStateListOf<Pair<String, String>>() }
    val steps = remember { mutableStateListOf<String>() }

    // Поля "добавить ингредиент/шаг"
    var ingName by rememberSaveable { mutableStateOf("") }
    var ingAmount by rememberSaveable { mutableStateOf("") }
    var stepText by rememberSaveable { mutableStateOf("") }

    // Ошибка/состояние
    var localError by remember { mutableStateOf<String?>(null) }

    val state by vm.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Добавить рецепт")

        if (state.error != null) {
            Text(state.error ?: "")
        }
        if (localError != null) {
            Text(localError ?: "")
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Название") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Описание") },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Категория (можно пусто)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("Ссылка на картинку (необязательно)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )

        Spacer(Modifier.height(6.dp))
        Text("Ингредиенты")

        Row(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = ingName,
                onValueChange = { ingName = it },
                label = { Text("Название") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(
                value = ingAmount,
                onValueChange = { ingAmount = it },
                label = { Text("Кол-во") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Button(
            onClick = {
                localError = null
                val n = ingName.trim()
                val a = ingAmount.trim()
                if (n.isEmpty() || a.isEmpty()) {
                    localError = "Заполни ингредиент и количество"
                } else {
                    ingredients.add(n to a)
                    ingName = ""
                    ingAmount = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.loading
        ) {
            Text("+ Добавить ингредиент")
        }

        // Список ингредиентов
        ingredients.forEachIndexed { index, pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${index + 1}. ${pair.first} — ${pair.second}")
                Button(
                    onClick = { ingredients.removeAt(index) },
                    enabled = !state.loading
                ) { Text("Удалить") }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text("Шаги")

        OutlinedTextField(
            value = stepText,
            onValueChange = { stepText = it },
            label = { Text("Текст шага") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                localError = null
                val s = stepText.trim()
                if (s.isEmpty()) {
                    localError = "Введите текст шага"
                } else {
                    steps.add(s)
                    stepText = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.loading
        ) {
            Text("+ Добавить шаг")
        }

        // Список шагов
        steps.forEachIndexed { index, s ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${index + 1}. $s")
                Button(
                    onClick = { steps.removeAt(index) },
                    enabled = !state.loading
                ) { Text("Удалить") }
            }
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                localError = null

                val t = title.trim()
                val d = description.trim()
                val c = category.trim() // у тебя String, можно пусто

                if (t.isEmpty()) {
                    localError = "Введите название"
                    return@Button
                }
                if (d.isEmpty()) {
                    localError = "Введите описание"
                    return@Button
                }

                vm.createRecipe(
                    title = t,
                    description = d,
                    category = c,
                    imageUrl = imageUrl.trim().ifEmpty { null },
                    ingredients = ingredients.toList(),
                    steps = steps.toList(),
                    onDone = onBack
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.loading
        ) {
            Text(if (state.loading) "Сохраняю..." else "Добавить")
        }

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.loading
        ) {
            Text("Назад")
        }
    }
}

/**
 * У тебя в проекте может не быть collectAsStateWithLifecycle().
 * Чтобы не ловить ошибки, делаем безопасный хелпер.
 */
@Composable
private fun RecipesViewModel.stateCollect(): RecipesState {
    val s by state.collectAsState()
    return s
}

@Composable
private fun RecipesViewModel.collectAsStateWithLifecycleSafe(): androidx.compose.runtime.State<RecipesState> {
    // если у тебя подключен lifecycle-runtime-compose — можно заменить на collectAsStateWithLifecycle()
    return state.collectAsState()
}