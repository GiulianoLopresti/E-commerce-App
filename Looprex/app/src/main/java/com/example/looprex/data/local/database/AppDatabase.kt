package com.example.looprex.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.looprex.data.local.model.address.AddressDao
import com.example.looprex.data.local.model.address.AddressEntity
import com.example.looprex.data.local.model.buy.BuyDao
import com.example.looprex.data.local.model.buy.BuyEntity
import com.example.looprex.data.local.model.category.CategoryDao
import com.example.looprex.data.local.model.category.CategoryEntity
import com.example.looprex.data.local.model.comuna.ComunaDao
import com.example.looprex.data.local.model.comuna.ComunaEntity
import com.example.looprex.data.local.model.detail.DetailDao
import com.example.looprex.data.local.model.detail.DetailEntity
import com.example.looprex.data.local.model.product.ProductDao
import com.example.looprex.data.local.model.product.ProductEntity
import com.example.looprex.data.local.model.region.RegionDao
import com.example.looprex.data.local.model.region.RegionEntity
import com.example.looprex.data.local.model.role.RoleDao
import com.example.looprex.data.local.model.role.RoleEntity
import com.example.looprex.data.local.model.status.StatusDao
import com.example.looprex.data.local.model.status.StatusEntity
import com.example.looprex.data.local.model.user.UserDao
import com.example.looprex.data.local.model.user.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class, RoleEntity::class, StatusEntity::class, RegionEntity::class,
        ComunaEntity::class, AddressEntity::class, CategoryEntity::class, ProductEntity::class,
        BuyEntity::class, DetailEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun roleDao(): RoleDao
    abstract fun statusDao(): StatusDao
    abstract fun regionDao(): RegionDao
    abstract fun comunaDao(): ComunaDao
    abstract fun addressDao(): AddressDao
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun buyDao(): BuyDao
    abstract fun detailDao(): DetailDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private const val DB_NAME = "looprex.db"

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = getInstance(context)
                                if (database.userDao().count() == 0) {
                                    seedDatabase(database)
                                }
                            }
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedDatabase(db: AppDatabase) {
            // ========== ROLES ==========
            val adminRoleId = db.roleDao().insert(RoleEntity(name = "Admin"))
            val clientRoleId = db.roleDao().insert(RoleEntity(name = "Cliente"))

            // ========== STATUSES ==========
            val activeStatusId = db.statusDao().insert(StatusEntity(name = "Activo"))
            val inactiveStatusId = db.statusDao().insert(StatusEntity(name = "Inactivo"))
            val pendingStatusId = db.statusDao().insert(StatusEntity(name = "Pendiente"))
            val completedStatusId = db.statusDao().insert(StatusEntity(name = "Completado"))
            val cancelledStatusId = db.statusDao().insert(StatusEntity(name = "Cancelado"))

            // ========== REGIONS ==========
            val rmRegionId = db.regionDao().insert(RegionEntity(name = "Región Metropolitana"))
            val valpoRegionId = db.regionDao().insert(RegionEntity(name = "Región de Valparaíso"))

            // ========== COMUNAS ==========
            val santiagoId = db.comunaDao().insert(ComunaEntity(name = "Santiago", regionId = rmRegionId))
            val providenciaId = db.comunaDao().insert(ComunaEntity(name = "Providencia", regionId = rmRegionId))
            val lasCondesId = db.comunaDao().insert(ComunaEntity(name = "Las Condes", regionId = rmRegionId))
            val maipu = db.comunaDao().insert(ComunaEntity(name = "Maipú", regionId = rmRegionId))
            db.comunaDao().insert(ComunaEntity(name = "Valparaíso", regionId = valpoRegionId))
            db.comunaDao().insert(ComunaEntity(name = "Viña del Mar", regionId = valpoRegionId))

            // ========== USERS ==========
            val adminUserId = db.userDao().insert(
                UserEntity(
                    rut = "11111111-1", name = "Admin", lastName = "Looprex",
                    email = "admin@looprex.cl", phone = "911111111", password = "Admin123!",
                    roleId = adminRoleId.toInt(), statusId = activeStatusId
                )
            )
            val clientUserId = db.userDao().insert(
                UserEntity(
                    rut = "22222222-2", name = "Juan", lastName = "Pérez",
                    email = "user@looprex.cl", phone = "922222222", password = "User123!",
                    roleId = clientRoleId.toInt(), statusId = activeStatusId
                )
            )

            // ========== ADDRESSES ==========
            val address1Id = db.addressDao().insert(
                AddressEntity(
                    street = "Av. Providencia", number = "1234",
                    userId = clientUserId, comunaId = providenciaId
                )
            )
            db.addressDao().insert(
                AddressEntity(
                    street = "Av. Apoquindo", number = "5678",
                    userId = clientUserId, comunaId = lasCondesId
                )
            )

            // ========== CATEGORIES ==========
            val hardwareCatId = db.categoryDao().insert(CategoryEntity(name = "Hardware"))
            val peripheralsCatId = db.categoryDao().insert(CategoryEntity(name = "Periféricos"))
            val componentsCatId = db.categoryDao().insert(CategoryEntity(name = "Componentes"))

            // ========== PRODUCTS ==========
            val product1Id = db.productDao().insert(
                ProductEntity(
                    stock = 15, productPhoto = null, name = "ASUS ROG Strix RTX 4090",
                    description = "Tarjeta gráfica de alto rendimiento con 24GB GDDR6X",
                    price = 1899990.0, statusId = activeStatusId, categoryId = hardwareCatId
                )
            )
            val product2Id = db.productDao().insert(
                ProductEntity(
                    stock = 30, productPhoto = null, name = "Logitech G Pro X Superlight",
                    description = "Mouse gaming inalámbrico ultraligero de 63g",
                    price = 129990.0, statusId = activeStatusId, categoryId = peripheralsCatId
                )
            )
            val product3Id = db.productDao().insert(
                ProductEntity(
                    stock = 20, productPhoto = null, name = "AMD Ryzen 9 7950X",
                    description = "Procesador de 16 núcleos y 32 hilos a 5.7GHz",
                    price = 599990.0, statusId = activeStatusId, categoryId = componentsCatId
                )
            )
            val product4Id = db.productDao().insert(
                ProductEntity(
                    stock = 25, productPhoto = null, name = "Corsair K70 RGB",
                    description = "Teclado mecánico Cherry MX Red con iluminación RGB",
                    price = 159990.0, statusId = activeStatusId, categoryId = peripheralsCatId
                )
            )

            // ========== BUYS (órdenes de compra) ==========
            val buy1Id = db.buyDao().insert(
                BuyEntity(
                    orderNumber = "ORD-2025-001", buyDate = System.currentTimeMillis() - (86400000 * 5),
                    subtotal = 1899990.0, iva = 361098.10, shipping = 5990.0, total = 2267078.10,
                    paymentMethod = "Tarjeta de Crédito", statusId = completedStatusId,
                    addressId = address1Id, userId = clientUserId
                )
            )
            val buy2Id = db.buyDao().insert(
                BuyEntity(
                    orderNumber = "ORD-2025-002", buyDate = System.currentTimeMillis() - (86400000 * 2),
                    subtotal = 289980.0, iva = 55096.20, shipping = 3990.0, total = 349066.20,
                    paymentMethod = "Transferencia", statusId = pendingStatusId,
                    addressId = address1Id, userId = clientUserId
                )
            )

            // ========== DETAILS (detalles de compra) ==========
            db.detailDao().insert(
                DetailEntity(
                    buyId = buy1Id, productId = product1Id, quantity = 1,
                    unitPrice = 1899990.0, subtotal = 1899990.0,
                )
            )
            db.detailDao().insert(
                DetailEntity(
                    buyId = buy2Id, productId = product2Id, quantity = 1,
                    unitPrice = 129990.0, subtotal = 129990.0
                )
            )
            db.detailDao().insert(
                DetailEntity(
                    buyId = buy2Id, productId = product4Id, quantity = 1,
                    unitPrice = 159990.0, subtotal = 159990.0
                )
            )
        }
    }
}