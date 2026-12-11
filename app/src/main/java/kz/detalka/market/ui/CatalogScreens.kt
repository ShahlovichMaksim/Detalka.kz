package kz.detalka.market.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kz.detalka.market.AppViewModel
import kz.detalka.market.data.Part

@Composable
fun CatalogScreen(vm: AppViewModel, onOpen: (String) -> Unit) {
    val parts by vm.parts.collectAsState()
    val favs by vm.favorites.collectAsState()
    var query by remember { mutableStateOf("") }
    var make by remember { mutableStateOf<String?>(null) }
    var category by remember { mutableStateOf<String?>(null) }

    val makes = parts.map { it.carMake }.filter { it.isNotBlank() }.distinct().sorted()
    val categories = parts.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
    val filtered = parts.filter { p ->
        (make == null || p.carMake == make || p.carMake == "Универсальная") &&
            (category == null || p.category == category) &&
            (query.isBlank() ||
                p.name.contains(query, true) || p.article.contains(query, true) ||
                p.brand.contains(query, true) || p.carModel.contains(query, true))
    }

    Column(Modifier.fillMaxSize()) {
        BackBar("Detalka")
        OutlinedTextField(
            query, { query = it },
            placeholder = { Text("Название, артикул, бренд, модель") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
        )
        ChipRow("Марка", makes, make) { make = it }
        ChipRow("Раздел", categories, category) { category = it }
        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (parts.isEmpty()) "Каталог пока пуст" else "Ничего не найдено",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            PartGrid(filtered, favs, vm, onOpen)
        }
    }
}

@Composable
private fun ChipRow(title: String, options: List<String>, selected: String?, onSelect: (String?) -> Unit) {
    if (options.isEmpty()) return
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { FilterChip(selected == null, { onSelect(null) }, label = { Text("$title: все") }) }
        items(options) { s ->
            FilterChip(selected == s, { onSelect(if (selected == s) null else s) }, label = { Text(s) })
        }
    }
}

@Composable
fun PartGrid(list: List<Part>, favs: Set<String>, vm: AppViewModel, onOpen: (String) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(list, key = { it.id }) { p ->
            PartCard(p, p.id in favs, { vm.toggleFavorite(p.id) }) { onOpen(p.id) }
        }
    }
}

@Composable
fun PartCard(p: Part, fav: Boolean, onFav: () -> Unit, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(10.dp)) {
            Box {
                PartImage(p.imageUrl, Modifier.fillMaxWidth().aspectRatio(1.3f))
                IconButton(onClick = onFav, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(
                        if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        "Избранное", tint = Accent
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(p.name, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
            Text(p.brand, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Text(formatPrice(p.price), color = Ink, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FavoritesScreen(vm: AppViewModel, onOpen: (String) -> Unit) {
    val parts by vm.parts.collectAsState()
    val favs by vm.favorites.collectAsState()
    val list = parts.filter { it.id in favs }
    Column(Modifier.fillMaxSize()) {
        BackBar("Избранное")
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Пока ничего не добавлено", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        } else {
            PartGrid(list, favs, vm, onOpen)
        }
    }
}

@Composable
fun PartDetailScreen(vm: AppViewModel, id: String, onBack: () -> Unit) {
    val parts by vm.parts.collectAsState()
    val favs by vm.favorites.collectAsState()
    val p = parts.firstOrNull { it.id == id }
    Column(Modifier.fillMaxSize()) {
        BackBar("Запчасть", onBack)
        if (p == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Загрузка…") }
            return
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            PartImage(p.imageUrl, Modifier.fillMaxWidth().aspectRatio(1.4f))
            Spacer(Modifier.height(12.dp))
            Text(p.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(formatPrice(p.price), style = MaterialTheme.typography.titleLarge, color = Accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LabelValue("Бренд:", p.brand)
            LabelValue("Артикул:", p.article)
            LabelValue("Раздел:", p.category)
            LabelValue("Автомобиль:", "${p.carMake} ${p.carModel}".trim())
            LabelValue("Наличие:", if (p.inStock) "В наличии" else "Нет в наличии")
            Spacer(Modifier.height(8.dp))
            Text(p.description)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { vm.addToCart(p) }, enabled = p.inStock, modifier = Modifier.weight(1f)) {
                    Text("В корзину")
                }
                IconButton(onClick = { vm.toggleFavorite(p.id) }) {
                    Icon(
                        if (p.id in favs) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        "Избранное", tint = Accent
                    )
                }
            }
        }
    }
}
