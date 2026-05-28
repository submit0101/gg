package com.example.project_512.presentation.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onLogoutClick: () -> Unit
) {
    var showHelp by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    if (showHelp) {
        HelpSheet(onDismiss = { showHelp = false })
    } else if (showAbout) {
        SettingsBottomSheetContent(
            isDarkTheme = isDarkTheme,
            onThemeChange = onThemeChange,
            onDismiss = onDismiss,
            onHelpClick = { showHelp = true },
            onAboutClick = { showAbout = true }
        )
        AboutAppDialog(onDismiss = { showAbout = false })
    } else {
        SettingsBottomSheetContent(
            isDarkTheme = isDarkTheme,
            onThemeChange = onThemeChange,
            onDismiss = onDismiss,
            onHelpClick = { showHelp = true },
            onAboutClick = { showAbout = true }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheetContent(
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onHelpClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 40.dp)
        ) {
            Text(
                text = "Настройки",
                fontSize = 20.sp,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            HorizontalDivider()

            SettingsItemSwitch(
                title = "Темная тема",
                description = "Переключить оформление приложения",
                icon = if (isDarkTheme) Icons.Filled.DarkMode else Icons.Outlined.DarkMode,
                isChecked = isDarkTheme,
                onCheckedChange = onThemeChange
            )

            SettingsItemInfo(
                title = "Справка",
                description = "Руководство пользователя",
                icon = Icons.Default.HelpOutline,
                onClick = onHelpClick
            )

            SettingsItemInfo(
                title = "О программе",
                description = "Версия, разработчик и стек",
                icon = Icons.Default.Info,
                onClick = onAboutClick
            )
        }
    }
}

data class HelpItemData(val title: String, val content: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSheet(onDismiss: () -> Unit) {
    val helpItems = listOf(
        HelpItemData(
            "Общие сведения",
            "Система «Аудиториум» автоматизирует управление расписанием. Основные функции: ведение справочников, составление расписания с проверкой конфликтов и анализ загрузки аудиторий."
        ),
        HelpItemData(
            "Управление справочниками",
            "Для добавления записи (группы, преподавателя и т.д.) нажмите кнопку «+» в нужном разделе. Для редактирования или удаления используйте иконки на карточке элемента."
        ),
        HelpItemData(
            "Работа с расписанием",
            "Нажимайте на пустые слоты, чтобы создать занятие. Система автоматически проверит конфликты (занятость кабинета, преподавателя или группы). Если слот занят, вы увидите ошибку."
        ),
        HelpItemData(
            "Аналитика и отчеты",
            "В разделе отчетов доступны тепловые карты занятости и статистика загрузки кабинетов. \nКрасный цвет — высокая загрузка (>80%).\nЗеленый цвет — низкая загрузка (<50%)."
        ),
        HelpItemData(
            "Возможные проблемы",
            "• Кабинет занят? — Используйте поиск свободных кабинетов.\n" +
                    "• Ошибка сети? — Проверьте интернет соединение.\n" +
                    "• Приложение зависло? — Перезапустите приложение."
        )
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
            Text(
                text = "Руководство пользователя",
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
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
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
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
}

@Composable
fun AboutAppDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "Logo",
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Аудиториум",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Версия 1.0.0 (Release)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Технологический стек",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))

                TechStackItem("Mobile", "Kotlin, Jetpack Compose")
                TechStackItem("Backend", "ASP.NET Core 7, EF Core")
                TechStackItem("Data", "MS SQL Server 2022, Redis")

                Spacer(modifier = Modifier.height(24.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Закрыть")
                }
            }
        }
    }
}

@Composable
fun TechStackItem(category: String, tech: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Code,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = category,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = tech,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SettingsItemSwitch(
    title: String,
    description: String,
    icon: ImageVector,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(checked = isChecked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun SettingsItemInfo(
    title: String,
    description: String,
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (tint == MaterialTheme.colorScheme.error) tint else Color.Unspecified
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = if (tint == MaterialTheme.colorScheme.error) tint.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}