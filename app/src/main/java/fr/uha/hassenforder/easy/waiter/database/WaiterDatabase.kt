package fr.uha.hassenforder.easy.waiter.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import fr.uha.hassenforder.easy.android.database.DatabaseTypeConverters
import fr.uha.hassenforder.easy.waiter.database.dao.CategoryDao
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao
import fr.uha.hassenforder.easy.waiter.database.dao.ReservationDao
import fr.uha.hassenforder.easy.waiter.database.dao.TableDao
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.model.CategoryCategoryAssociation
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.model.LineOption
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.model.Table

@TypeConverters(DatabaseTypeConverters::class)
@Database(
    entities = [
        Category::class,
        CategoryCategoryAssociation::class,
        Table::class,
        Reservation::class,
        Order::class,
        Line::class,
        LineOption::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class WaiterDatabase : RoomDatabase() {

    abstract fun getCategoryDao() : CategoryDao
    abstract fun getTableDao() : TableDao
    abstract fun getReservationDao() : ReservationDao
    abstract fun getOrderDao() : OrderDao
    abstract fun getLineDao() : LineDao

    companion object {
        private lateinit var instance : WaiterDatabase

        @Synchronized
        fun create (context : Context) : WaiterDatabase {
            instance = Room.databaseBuilder(context, WaiterDatabase::class.java, "waiter.db").build()
            return instance
        }

        @Synchronized
        fun get () : WaiterDatabase {
            return instance
        }
    }

}
