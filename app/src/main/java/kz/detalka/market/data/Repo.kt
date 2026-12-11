package kz.detalka.market.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

object Repo {
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()

    fun currentUser(): FirebaseUser? = auth.currentUser

    fun authState(): Flow<FirebaseUser?> = callbackFlow {
        val l = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(l)
        awaitClose { auth.removeAuthStateListener(l) }
    }

    suspend fun login(email: String, pass: String) {
        auth.signInWithEmailAndPassword(email.trim(), pass).await()
    }

    suspend fun register(name: String, email: String, pass: String) {
        val res = auth.createUserWithEmailAndPassword(email.trim(), pass).await()
        val user = res.user ?: return
        user.updateProfile(userProfileChangeRequest { displayName = name.trim() }).await()
        db.collection("users").document(user.uid)
            .set(mapOf("name" to name.trim(), "email" to email.trim(), "role" to "user"))
            .await()
    }

    fun logout() = auth.signOut()

    fun isAdmin(uid: String): Flow<Boolean> = callbackFlow {
        val l = db.collection("users").document(uid).addSnapshotListener { s, _ ->
            trySend(s?.getString("role") == "admin")
        }
        awaitClose { l.remove() }
    }

    fun parts(): Flow<List<Part>> = callbackFlow {
        val l = db.collection("parts").addSnapshotListener { s, _ ->
            if (s != null) {
                trySend(s.documents.mapNotNull { d ->
                    d.toObject(Part::class.java)?.copy(id = d.id)
                })
            }
        }
        awaitClose { l.remove() }
    }

    fun cart(uid: String): Flow<List<CartItem>> = callbackFlow {
        val l = db.collection("users").document(uid).collection("cart")
            .addSnapshotListener { s, _ ->
                if (s != null) trySend(s.documents.mapNotNull { it.toObject(CartItem::class.java) })
            }
        awaitClose { l.remove() }
    }

    fun favorites(uid: String): Flow<Set<String>> = callbackFlow {
        val l = db.collection("users").document(uid).collection("favorites")
            .addSnapshotListener { s, _ ->
                if (s != null) trySend(s.documents.map { it.id }.toSet())
            }
        awaitClose { l.remove() }
    }

    fun orders(uid: String): Flow<List<Order>> = callbackFlow {
        val l = db.collection("orders").whereEqualTo("userId", uid)
            .addSnapshotListener { s, _ ->
                if (s != null) {
                    trySend(
                        s.documents.mapNotNull { d -> d.toObject(Order::class.java)?.copy(id = d.id) }
                            .sortedByDescending { it.createdAt }
                    )
                }
            }
        awaitClose { l.remove() }
    }

    suspend fun addToCart(uid: String, part: Part) {
        val ref = db.collection("users").document(uid).collection("cart").document(part.id)
        val snap = ref.get().await()
        val qty = (snap.getLong("qty") ?: 0L).toInt() + 1
        ref.set(CartItem(part.id, part.name, part.price, part.imageUrl, qty)).await()
    }

    suspend fun setQty(uid: String, item: CartItem, qty: Int) {
        val ref = db.collection("users").document(uid).collection("cart").document(item.partId)
        if (qty <= 0) ref.delete().await() else ref.set(item.copy(qty = qty)).await()
    }

    suspend fun toggleFavorite(uid: String, partId: String, isFav: Boolean) {
        val ref = db.collection("users").document(uid).collection("favorites").document(partId)
        if (isFav) ref.delete().await() else ref.set(mapOf("addedAt" to System.currentTimeMillis())).await()
    }

    suspend fun placeOrder(user: FirebaseUser, items: List<CartItem>, address: String, phone: String) {
        val order = Order(
            userId = user.uid,
            userEmail = user.email.orEmpty(),
            items = items,
            total = items.sumOf { it.price * it.qty },
            address = address.trim(),
            phone = phone.trim(),
            createdAt = System.currentTimeMillis()
        )
        db.collection("orders").add(order).await()
        val batch = db.batch()
        items.forEach { batch.delete(db.collection("users").document(user.uid).collection("cart").document(it.partId)) }
        batch.commit().await()
    }

    suspend fun savePart(part: Part) {
        db.collection("parts").add(part.copy(id = "")).await()
    }

    suspend fun seedDemo() {
        demoParts.forEach { savePart(it) }
    }

    private val demoParts = listOf(
        Part(name = "Тормозные колодки передние", brand = "Brembo", article = "P85020", category = "Тормоза", carMake = "Audi", carModel = "A4 B5", price = 18500, description = "Комплект передних дисковых колодок. Низкая пыльность, ресурс около 40 000 км.", imageUrl = "res:p_brake_pads"),
        Part(name = "Тормозной диск передний", brand = "ATE", article = "24.0122", category = "Тормоза", carMake = "Audi", carModel = "A4 B5", price = 21000, description = "Вентилируемый тормозной диск, цена за 1 шт.", imageUrl = "res:p_brake_disc"),
        Part(name = "Масляный фильтр", brand = "Mann", article = "W719/30", category = "Фильтры", carMake = "Audi", carModel = "A4 B5", price = 3200, description = "Масляный фильтр для бензиновых двигателей 1.6–2.8.", imageUrl = "res:p_oil_filter"),
        Part(name = "Воздушный фильтр", brand = "Bosch", article = "F026400", category = "Фильтры", carMake = "Volkswagen", carModel = "Passat B5", price = 4100, description = "Воздушный фильтр двигателя.", imageUrl = "res:p_air_filter"),
        Part(name = "Свечи зажигания (4 шт.)", brand = "NGK", article = "BKR6E", category = "Двигатель", carMake = "Toyota", carModel = "Camry 40", price = 6800, description = "Комплект свечей зажигания, 4 штуки.", imageUrl = "res:p_spark_plugs"),
        Part(name = "Ремень ГРМ", brand = "Gates", article = "5569XS", category = "Двигатель", carMake = "Volkswagen", carModel = "Passat B5", price = 9500, description = "Зубчатый ремень ГРМ повышенного ресурса.", imageUrl = "res:p_timing_belt"),
        Part(name = "Амортизатор передний", brand = "Sachs", article = "314 871", category = "Подвеска", carMake = "Toyota", carModel = "Camry 40", price = 24500, description = "Газомасляный передний амортизатор, цена за 1 шт.", imageUrl = "res:p_shock"),
        Part(name = "Рычаг передний нижний", brand = "Lemforder", article = "27 011 01", category = "Подвеска", carMake = "Audi", carModel = "A4 B5", price = 27800, description = "Нижний передний рычаг подвески в сборе с сайлентблоками.", imageUrl = "res:p_control_arm"),
        Part(name = "Аккумулятор 60 Ач", brand = "Varta", article = "E43", category = "Электрика", carMake = "Универсальная", carModel = "Любая", price = 38000, description = "Аккумулятор 12В 60Ач, пусковой ток 540А.", imageUrl = "res:p_battery"),
        Part(name = "Лампа H7 (2 шт.)", brand = "Osram", article = "64210NL", category = "Электрика", carMake = "Универсальная", carModel = "Любая", price = 4500, description = "Галогенные лампы H7 12В 55Вт, комплект 2 шт.", imageUrl = "res:p_bulbs"),
        Part(name = "Масло моторное 5W-30 4л", brand = "Castrol", article = "EDGE-5W30", category = "Масла", carMake = "Универсальная", carModel = "Любая", price = 22000, description = "Синтетическое моторное масло, канистра 4 литра.", imageUrl = "res:p_oil"),
        Part(name = "Щётки стеклоочистителя", brand = "Bosch", article = "AM462S", category = "Кузов", carMake = "Универсальная", carModel = "Любая", price = 7200, description = "Комплект бескаркасных щёток 600/450 мм.", imageUrl = "res:p_wipers")
    )
}
