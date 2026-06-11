package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. ENTITIES
// ==========================================

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dosage: String,
    val category: String,
    val price: Double,
    val description: String,
    val imageUrl: String,
    val inStock: Boolean = true,
    val requiresPrescription: Boolean = false
)

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey val medicineId: Int,
    val name: String,
    val dosage: String,
    val price: Double,
    val quantity: Int,
    val requiresPrescription: Boolean = false
)

@Entity(tableName = "prescriptions")
data class Prescription(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imageUri: String, // String representation of selected URI or virtual uri
    val timestamp: Long,
    val status: String, // "Pending", "Verified", "Delivered"
    val notes: String = "",
    val extractedMedicines: String = "" // List of medicines extracted by pharm/Gemini
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val orderId: Int = 0,
    val timestamp: Long,
    val status: String, // "Received", "Preparing", "Out for Delivery", "Delivered"
    val deliveryText: String,
    val isPrescriptionVerified: Boolean,
    val medicinesSummary: String, // e.g. "Paracetamol (500mg) x 2"
    val totalAmount: Double,
    val address: String = "Village Center, Ward 3"
)

// ==========================================
// 2. DAOs
// ==========================================

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE category = :category")
    fun getMedicinesByCategory(category: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE name LIKE '%' || :query || '%'")
    fun searchMedicines(query: String): Flow<List<Medicine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(medicines: List<Medicine>)
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(cartItem: CartItem)

    @Update
    suspend fun update(cartItem: CartItem)

    @Delete
    suspend fun delete(cartItem: CartItem)

    @Query("DELETE FROM cart_items WHERE medicineId = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

@Dao
interface PrescriptionDao {
    @Query("SELECT * FROM prescriptions ORDER BY timestamp DESC")
    fun getAllPrescriptions(): Flow<List<Prescription>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(prescription: Prescription)

    @Update
    suspend fun update(prescription: Prescription)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: Order)
}

// ==========================================
// 3. DATABASE
// ==========================================

@Database(
    entities = [Medicine::class, CartItem::class, Prescription::class, Order::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun cartDao(): CartDao
    abstract fun prescriptionDao(): PrescriptionDao
    abstract fun orderDao(): OrderDao
}
