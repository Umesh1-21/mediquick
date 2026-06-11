package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PharmacyRepository(private val db: AppDatabase) {

    val allMedicines: Flow<List<Medicine>> = db.medicineDao().getAllMedicines()
    val cartItems: Flow<List<CartItem>> = db.cartDao().getCartItems()
    val allPrescriptions: Flow<List<Prescription>> = db.prescriptionDao().getAllPrescriptions()
    val allOrders: Flow<List<Order>> = db.orderDao().getAllOrders()

    fun getMedicinesByCategory(category: String): Flow<List<Medicine>> {
        return db.medicineDao().getMedicinesByCategory(category)
    }

    fun searchMedicines(query: String): Flow<List<Medicine>> {
        return db.medicineDao().searchMedicines(query)
    }

    suspend fun insertMedicine(medicine: Medicine) {
        db.medicineDao().insertAll(listOf(medicine))
    }

    // Initialize seed data if database is empty
    suspend fun checkAndSeedDatabase() {
        val list = db.medicineDao().getAllMedicines().first()
        if (list.isEmpty()) {
            val seedMedicines = listOf(
                Medicine(
                    name = "Paracetamol 500mg",
                    dosage = "500 mg",
                    category = "Fever / Pain",
                    price = 4.50,
                    description = "Pain & Fever relief",
                    imageUrl = "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400&q=80",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "Immune Support",
                    dosage = "1 Tablet Daily",
                    category = "Vitamins & Calcium",
                    price = 12.00,
                    description = "Daily Multivitamins",
                    imageUrl = "https://images.unsplash.com/photo-1584017911766-d451b3d0e843?w=400&q=80",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "Antiseptic Liquid",
                    dosage = "250ml",
                    category = "Cold & Cough",
                    price = 6.75,
                    description = "Wound cleaning 250ml",
                    imageUrl = "https://images.unsplash.com/photo-1607619275048-24722480f875?w=400&q=80",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "Cold & Flu Relief",
                    dosage = "12pk",
                    category = "Cold & Cough",
                    price = 8.25,
                    description = "Max Strength, 12pk",
                    imageUrl = "https://images.unsplash.com/photo-1512290923902-8a9f81dc236c?w=400&q=80",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "Pantoprazole (Pan-D)",
                    dosage = "40 mg",
                    category = "Stomach / Acidity",
                    price = 5.20,
                    description = "Relieves acid reflux, heartburn, indigestion, and burning sensation in the stomach.",
                    imageUrl = "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400&q=80",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "Metformin (Glycomet)",
                    dosage = "500 mg",
                    category = "Diabetes",
                    price = 15.00,
                    description = "Helps control blood sugar levels for diabetes patients. Pharmacist verification is mandatory.",
                    imageUrl = "https://images.unsplash.com/photo-1584017911766-d451b3d0e843?w=400&q=80",
                    requiresPrescription = true
                ),
                Medicine(
                    name = "Amlodipine (Amlong)",
                    dosage = "5 mg",
                    category = "Blood Pressure",
                    price = 11.50,
                    description = "Helps maintain normal blood pressure levels and prevents cardiovascular complications.",
                    imageUrl = "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400&q=80",
                    requiresPrescription = true
                )
            )
            db.medicineDao().insertAll(seedMedicines)
        }
    }

    // Cart Operations
    suspend fun addToCart(medicine: Medicine, qty: Int = 1) {
        val existing = db.cartDao().getCartItems().first().find { it.medicineId == medicine.id }
        if (existing != null) {
            db.cartDao().insertOrUpdate(existing.copy(quantity = existing.quantity + qty))
        } else {
            db.cartDao().insertOrUpdate(
                CartItem(
                    medicineId = medicine.id,
                    name = medicine.name,
                    dosage = medicine.dosage,
                    price = medicine.price,
                    quantity = qty,
                    requiresPrescription = medicine.requiresPrescription
                )
            )
        }
    }

    suspend fun updateCartQuantity(medicineId: Int, newQty: Int) {
        if (newQty <= 0) {
            db.cartDao().deleteById(medicineId)
        } else {
            val existing = db.cartDao().getCartItems().first().find { it.medicineId == medicineId }
            if (existing != null) {
                db.cartDao().insertOrUpdate(existing.copy(quantity = newQty))
            }
        }
    }

    suspend fun removeFromCart(medicineId: Int) {
        db.cartDao().deleteById(medicineId)
    }

    suspend fun clearCart() {
        db.cartDao().clearCart()
    }

    // Prescription Operations
    suspend fun insertPrescription(prescription: Prescription) {
        db.prescriptionDao().insert(prescription)
    }

    suspend fun updatePrescription(prescription: Prescription) {
        db.prescriptionDao().update(prescription)
    }

    // Order Operations
    suspend fun placeOrder(deliveryAddress: String): Order? {
        val items = cartItems.first()
        if (items.isEmpty()) return null

        val summary = items.joinToString(", ") { "${it.name} x${it.quantity}" }
        val grandTotal = items.sumOf { it.price * it.quantity }
        val hasPrescriptionNeeded = items.any { it.requiresPrescription }

        val newOrder = Order(
            timestamp = System.currentTimeMillis(),
            status = "Received",
            deliveryText = "Order received! Pharmacist checking details.",
            isPrescriptionVerified = !hasPrescriptionNeeded, // automatically verified if no prescription needed
            medicinesSummary = summary,
            totalAmount = grandTotal,
            address = deliveryAddress
        )

        db.orderDao().insert(newOrder)
        db.cartDao().clearCart()
        return newOrder
    }

    // Convenience directly add order with specific items
    suspend fun placeDirectOrder(order: Order) {
        db.orderDao().insert(order)
    }
}
