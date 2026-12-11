package kz.detalka.market.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kz.detalka.market.AppViewModel
import kz.detalka.market.data.Part

const val APP_AUTHORS = "Максим (автор и разработчик)"
const val APP_VERSION = "1.0"

@Composable
fun CartScreen(vm: AppViewModel, onOrdered: () -> Unit) {
    val cart by vm.cart.collectAsState()
    var dialog by remember { mutableStateOf(false) }
    val total = cart.sumOf { it.price * it.qty }

    Column(Modifier.fillMaxSize()) {
        BackBar("Корзина")
        if (cart.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Корзина пуста", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            return
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(cart, key = { it.partId }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        PartImage(item.imageUrl, Modifier.size(64.dp))
                        Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                            Text(item.name, fontWeight = FontWeight.Medium)
                            Text(formatPrice(item.price))
                        }
                        TextButton(onClick = { vm.setQty(item, item.qty - 1) }) { Text("−") }
                        Text("${item.qty}")
                        TextButton(onClick = { vm.setQty(item, item.qty + 1) }) { Text("+") }
                        IconButton(onClick = { vm.setQty(item, 0) }) { Icon(Icons.Filled.Delete, "Удалить") }
                    }
                }
            }
        }
        HorizontalDivider()
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Итого", style = MaterialTheme.typography.bodySmall)
                Text(formatPrice(total), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Button(onClick = { dialog = true }) { Text("Оформить заказ") }
        }
    }

    if (dialog) {
        var address by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { dialog = false },
            title = { Text("Оформление заказа") },
            text = {
                Column {
                    OutlinedTextField(address, { address = it }, label = { Text("Адрес доставки") })
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        phone, { phone = it }, label = { Text("Телефон") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (address.isBlank() || phone.isBlank()) {
                        error = "Заполни адрес и телефон"
                    } else {
                        vm.placeOrder(address, phone) { err ->
                            if (err == null) { dialog = false; onOrdered() } else error = err
                        }
                    }
                }) { Text("Заказать") }
            },
            dismissButton = { TextButton(onClick = { dialog = false }) { Text("Отмена") } }
        )
    }
}

@Composable
fun OrdersScreen(vm: AppViewModel, onBack: () -> Unit) {
    val orders by vm.orders.collectAsState()
    val fmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
    Column(Modifier.fillMaxSize()) {
        BackBar("Мои заказы", onBack)
        if (orders.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Заказов пока нет") }
            return
        }
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(orders, key = { it.id }) { o ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(fmt.format(Date(o.createdAt)), fontWeight = FontWeight.Medium)
                            Text(o.status, color = Accent, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        o.items.forEach { Text("${it.name} × ${it.qty}") }
                        Spacer(Modifier.height(4.dp))
                        Text("Адрес: ${o.address}", style = MaterialTheme.typography.bodySmall)
                        Text("Итого: ${formatPrice(o.total)}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(vm: AppViewModel, onOrders: () -> Unit, onAbout: () -> Unit, onAdmin: () -> Unit) {
    val user by vm.user.collectAsState()
    val admin by vm.isAdmin.collectAsState()
    Column(Modifier.fillMaxSize()) {
        BackBar("Профиль")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(user?.displayName.orEmpty().ifBlank { "Покупатель" }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(user?.email.orEmpty())
            if (admin) Text("Роль: администратор", color = Accent)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onOrders, modifier = Modifier.fillMaxWidth()) { Text("Мои заказы") }
            if (admin) {
                Button(onClick = onAdmin, modifier = Modifier.fillMaxWidth()) { Text("Управление каталогом") }
            }
            OutlinedButton(onClick = onAbout, modifier = Modifier.fillMaxWidth()) { Text("О приложении") }
            OutlinedButton(onClick = { vm.logout() }, modifier = Modifier.fillMaxWidth()) { Text("Выйти") }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        BackBar("О приложении", onBack)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Detalka", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Ink)
            Text("Маркетплейс автозапчастей: каталог с поиском и фильтрами по марке и разделу, избранное, корзина и оформление заказов.")
            HorizontalDivider()
            LabelValue("Версия:", APP_VERSION)
            LabelValue("Авторы:", APP_AUTHORS)
            LabelValue("Курсовая работа:", "Разработка мобильных приложений")
            LabelValue("Технологии:", "Kotlin, Jetpack Compose, Firebase")
        }
    }
}

@Composable
fun AdminScreen(vm: AppViewModel, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var article by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var image by remember { mutableStateOf("") }
    var inStock by remember { mutableStateOf(true) }
    var msg by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        BackBar("Управление каталогом", onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { msg = "Загружаю…"; vm.seedDemo { msg = it ?: "Демо-данные добавлены" } }, modifier = Modifier.fillMaxWidth()) {
                Text("Добавить демо-запчасти")
            }
            HorizontalDivider()
            Text("Новая запчасть", fontWeight = FontWeight.Bold)
            Field("Название", name) { name = it }
            Field("Бренд", brand) { brand = it }
            Field("Артикул", article) { article = it }
            Field("Раздел (Тормоза, Фильтры…)", category) { category = it }
            Field("Марка авто", make) { make = it }
            Field("Модель авто", model) { model = it }
            OutlinedTextField(
                price, { price = it.filter(Char::isDigit) }, label = { Text("Цена, ₸") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Field("Ссылка на фото (необязательно)", image) { image = it }
            OutlinedTextField(desc, { desc = it }, label = { Text("Описание") }, modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("В наличии", modifier = Modifier.weight(1f))
                Switch(inStock, { inStock = it })
            }
            Button(
                onClick = {
                    if (name.isBlank() || price.isBlank()) { msg = "Нужны название и цена"; return@Button }
                    vm.savePart(
                        Part(
                            name = name.trim(), brand = brand.trim(), article = article.trim(),
                            category = category.trim(), carMake = make.trim(), carModel = model.trim(),
                            price = price.toLongOrNull() ?: 0, description = desc.trim(),
                            imageUrl = image.trim(), inStock = inStock
                        )
                    ) { err ->
                        msg = err ?: "Запчасть добавлена"
                        if (err == null) { name = ""; brand = ""; article = ""; price = ""; desc = ""; image = "" }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Add, null)
                Text(" Добавить")
            }
            msg?.let { Text(it, color = Accent) }
        }
    }
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth())
}
