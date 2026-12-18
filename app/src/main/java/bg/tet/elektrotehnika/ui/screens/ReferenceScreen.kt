package bg.tet.elektrotehnika.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bg.tet.elektrotehnika.data.CurriculumRepository
import bg.tet.elektrotehnika.data.StudyProgressStore
import bg.tet.elektrotehnika.ui.components.BulgariaPowerGridSimulatorCard
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.RedAlert

@Composable
fun ReferenceScreen(
    store: StudyProgressStore,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Формули", "Ел. мрежа БГ", "12-седм. план", "Дневник", "Речник")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Справочник и Дневник", style = MaterialTheme.typography.headlineSmall)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }

        when (tab) {
            0 -> {
                item {
                    Text("Константи и материали", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
                items(CurriculumRepository.constantsTable) { (name, value, note) ->
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                Text(note, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(value, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Цветове на проводници (БДС HD 308)", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
                items(CurriculumRepository.bdsWireColors) { (role, colorName, hex) ->
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(26.dp).clip(CircleShape).background(Color(hex)))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(role, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(colorName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Медни кабели: сечения (mm²) и вид жило", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("*Многожилен („плетен“) под винт винаги с кримпната гилза!", style = MaterialTheme.typography.labelMedium, color = RedAlert)
                }
                items(CurriculumRepository.copperCableGuide) { (sizeSpec, ampSpec, usage) ->
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(sizeSpec, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                Text(ampSpec, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(usage, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("12 V автомобилни предпазители (ISO 8820)", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("Размери: Micro2 (9 mm) · Mini (11 mm) · Standard ATO (19 mm) · Maxi (29 mm)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(CurriculumRepository.carFuses12VGuide) { (ampColor, wirePower, usage) ->
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(ampColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                Text(wirePower, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(usage, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Всички основни формули по уроци", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
                val allFormulas = CurriculumRepository.lessons.flatMap { l -> l.formulas.map { l.moduleBadge to it } }
                items(allFormulas) { (badge, f) ->
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Text("$badge · ${f.title} [${f.units}]", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.height(3.dp))
                            Text(f.formula, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            1 -> {
                item {
                    Text("Справочник: Електроенергийната система на България", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "Как токът стига от АЕЦ, ТЕЦ, ФЕЦ, ВяЕЦ и ВЕЦ през 400/110/20 kV подстанции, BESS батерии и ENTSO-E внос/износ до контакта у дома.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item {
                    BulgariaPowerGridSimulatorCard()
                }
                item {
                    val quickFacts = listOf(
                        "Производство (Централи)" to "АЕЦ „Козлодуй“ (~2 000 MW база) · ТЕЦ Марица Изток (регулируеми) · ФЕЦ соларни (>3 500 MW дневен пик) · ВяЕЦ Добруджа (~700 MW) · ВЕЦ хидро (бърз резерв).",
                        "Пренос и Подстанции" to "Генератор (15–24 kV) → Повишаващ трафопост → ЕСО 400 kV пръстен (минимални I²R загуби) → Подст. 400→110 kV → Подст. ЕРП 110→20 kV → Квартален трафопост 20→0,4 kV (400/230 V).",
                        "Батерии (BESS) и ПАВЕЦ" to "Мегаватови LiFePO₄ батерии (BESS, <1 s реакция за 50,00 Hz) + ПАВЕЦ „Чаира“ (~864 MW водна батерия) поглъщат евтиния обеден соларен ток и го връщат вечер в пика (18–22 ч).",
                        "Внос / Износ (ENTSO-E)" to "400 kV синхронни далекопроводи с 5 съседи: Румъния (RO), Гърция (GR), Турция (TR), Сърбия (RS) и С. Македония (MK). Износ при излишък, внос при зимен пик — обща честота 50,00 Hz!"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ключов справочник за БГ мрежата", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        quickFacts.forEach { (title, desc) ->
                            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(desc, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                item {
                    val doneWeeks = store.completedWeeks.count { it.value }
                    Text("12-седмичен план ($doneWeeks / 12 завършени)", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("Отбелязвай всяка завършена седмица. Ако знаеш Модул 0 и 1 добре, спестяваш 2 седмици.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(CurriculumRepository.studyPlan12Weeks, key = { it.week }) { plan ->
                    val checked = store.completedWeeks[plan.week] == true
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = checked, onCheckedChange = { store.toggleWeekDone(plan.week) })
                            Spacer(Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Седмица ${plan.week} · ${plan.moduleFocus}", fontWeight = FontWeight.Bold, color = if (checked) GreenSuccess else MaterialTheme.colorScheme.onSurface)
                                Text(plan.topics, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            3 -> {
                item {
                    ErrorJournalEditor(store = store)
                }
                if (store.errorJournal.isEmpty()) {
                    item {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Дневникът на грешките е празен. Добавяй всяка сгрешена задача оттук или директно от уроците и тестовете — преглеждай го всяка неделя!",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(store.errorJournal, key = { it.id }) { entry ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.taskRef, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    if (entry.mistake.isNotBlank()) {
                                        Text("Сбъркано: ${entry.mistake}", style = MaterialTheme.typography.bodyMedium, color = RedAlert)
                                    }
                                    if (entry.correction.isNotBlank()) {
                                        Text("Правилно: ${entry.correction}", style = MaterialTheme.typography.bodyMedium, color = GreenSuccess)
                                    }
                                }
                                IconButton(onClick = { store.removeErrorEntry(entry.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Изтрий", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    Text("Речник Български ↔ English", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
                items(CurriculumRepository.glossaryBgEn) { (bg, en) ->
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(bg, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            Text(en, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorJournalEditor(store: StudyProgressStore) {
    var taskRef by remember { mutableStateOf("") }
    var mistake by remember { mutableStateOf("") }
    var correction by remember { mutableStateOf("") }

    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Нов запис в Дневника на грешките", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = taskRef, onValueChange = { taskRef = it }, label = { Text("Задача / Тема (напр. Задача 2.17)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = mistake, onValueChange = { mistake = it }, label = { Text("Какво сбърках") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = correction, onValueChange = { correction = it }, label = { Text("Как е правилно") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (taskRef.isNotBlank() || mistake.isNotBlank()) {
                        store.addErrorEntry(taskRef, mistake, correction)
                        taskRef = ""; mistake = ""; correction = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Запази в дневника")
            }
        }
    }
}
