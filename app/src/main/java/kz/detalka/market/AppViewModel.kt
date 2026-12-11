package kz.detalka.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.detalka.market.data.CartItem
import kz.detalka.market.data.Order
import kz.detalka.market.data.Part
import kz.detalka.market.data.Repo

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel : ViewModel() {

    val user: StateFlow<FirebaseUser?> =
        Repo.authState().stateIn(viewModelScope, SharingStarted.Eagerly, Repo.currentUser())

    val parts: StateFlow<List<Part>> = user
        .flatMapLatest { if (it == null) flowOf(emptyList()) else Repo.parts() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val cart: StateFlow<List<CartItem>> = user
        .flatMapLatest { if (it == null) flowOf(emptyList()) else Repo.cart(it.uid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favorites: StateFlow<Set<String>> = user
        .flatMapLatest { if (it == null) flowOf(emptySet()) else Repo.favorites(it.uid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val orders: StateFlow<List<Order>> = user
        .flatMapLatest { if (it == null) flowOf(emptyList()) else Repo.orders(it.uid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val isAdmin: StateFlow<Boolean> = user
        .flatMapLatest { if (it == null) flowOf(false) else Repo.isAdmin(it.uid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun addToCart(part: Part) {
        val u = user.value ?: return
        viewModelScope.launch { runCatching { Repo.addToCart(u.uid, part) } }
    }

    fun setQty(item: CartItem, qty: Int) {
        val u = user.value ?: return
        viewModelScope.launch { runCatching { Repo.setQty(u.uid, item, qty) } }
    }

    fun toggleFavorite(partId: String) {
        val u = user.value ?: return
        val isFav = partId in favorites.value
        viewModelScope.launch { runCatching { Repo.toggleFavorite(u.uid, partId, isFav) } }
    }

    fun placeOrder(address: String, phone: String, onResult: (String?) -> Unit) {
        val u = user.value ?: return
        val items = cart.value
        viewModelScope.launch {
            try {
                Repo.placeOrder(u, items, address, phone)
                onResult(null)
            } catch (e: Exception) {
                onResult(e.localizedMessage ?: "Ошибка оформления заказа")
            }
        }
    }

    fun savePart(part: Part, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                Repo.savePart(part)
                onResult(null)
            } catch (e: Exception) {
                onResult(e.localizedMessage ?: "Ошибка сохранения")
            }
        }
    }

    fun seedDemo(onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                Repo.seedDemo()
                onResult(null)
            } catch (e: Exception) {
                onResult(e.localizedMessage ?: "Ошибка")
            }
        }
    }

    fun logout() = Repo.logout()
}
