package com.example.project_512.presentation.info
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class HelpItemData(
    val title: String,
    val content: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSheet(onDismiss: () -> Unit) {
    // Данные из вашего руководства пользователя
    val helpItems = listOf(
        HelpItemData(
            "Общие сведения",
            "Система «Аудиториум» автоматизирует управление расписанием. Вы можете вести справочники групп и преподавателей, составлять расписание с проверкой конфликтов и анализировать загрузку аудиторий."
        ),
        HelpItemData(
            "Управление справочниками",
            "Для добавления записи нажмите кнопку «+» в нужном разделе. Для редактирования или удаления используйте иконки на карточке элемента."
        ),
        HelpItemData(
            "Работа с расписанием",
            "Нажимайте на пустые слоты, чтобы создать занятие. Система автоматически проверит конфликты (занятость кабинета, преподавателя или группы). Если слот занят, вы увидите ошибку."
        ),
        HelpItemData(
            "Аналитика",
            "В разделе отчетов доступны тепловые карты занятости и статистика загрузки кабинетов. Красный цвет означает высокую загрузку (>80%), зеленый — низкую."
        ),
        HelpItemData(
            "Решение проблем",
            "• Кабинет занят? — Используйте поиск свободных кабинетов.\n" +
                    "• Ошибка сети? — Проверьте интернет.\n" +
                    "• Приложение зависло? — Перезапустите приложение."
        )
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
            Text(
                "Руководство пользователя",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(bottom = 40.dp)
            ) {
                items(helpItems) { item ->
                    HelpAccordionItem(item)
                }
            }
        }
    }
}

@Composable
fun HelpAccordionItem(item: HelpItemData) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null
                )
            }
            AnimatedVisibility(visible = expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}