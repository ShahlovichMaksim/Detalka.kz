package kz.detalka.market.data

data class Part(
    val id: String = "",
    val name: String = "",
    val brand: String = "",
    val article: String = "",
    val category: String = "",
    val carMake: String = "",
    val carModel: String = "",
    val price: Long = 0,
    val description: String = "",
    val imageUrl: String = "",
    val inStock: Boolean = true
)

data class CartItem(
    val partId: String = "",
    val name: String = "",
    val price: Long = 0,
    val imageUrl: String = "",
    val qty: Int = 1
)

data class Order(
    val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val items: List<CartItem> = emptyList(),
    val total: Long = 0,
    val address: String = "",
    val phone: String = "",
    val status: String = "Новый",
    val createdAt: Long = 0
)
