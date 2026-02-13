package com.finanzpilot.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.finanzpilot.app.data.local.dao.AccountDao
import com.finanzpilot.app.data.local.dao.BudgetDao
import com.finanzpilot.app.data.local.dao.CategoryDao
import com.finanzpilot.app.data.local.dao.TransactionDao
import com.finanzpilot.app.data.local.entity.Account
import com.finanzpilot.app.data.local.entity.Budget
import com.finanzpilot.app.data.local.entity.Category
import com.finanzpilot.app.data.local.entity.Transaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Transaction::class,
        Category::class,
        Account::class,
        Budget::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun accountDao(): AccountDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        fun getCallback(): Callback {
            return object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // Prepopulate with default categories
                    val categories = listOf(
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Gehalt', 'AttachMoney', ${0xFF4CAF50}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Freelance', 'Work', ${0xFF8BC34A}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Lebensmittel', 'ShoppingCart', ${0xFFF44336}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Restaurant', 'Restaurant', ${0xFFE91E63}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Transport', 'DirectionsCar', ${0xFF2196F3}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Miete', 'Home', ${0xFF9C27B0}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Strom & Gas', 'Bolt', ${0xFFFF9800}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Internet & Telefon', 'Wifi', ${0xFF00BCD4}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Gesundheit', 'LocalHospital', ${0xFFFF5722}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Shopping', 'ShoppingBag', ${0xFFE040FB}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Unterhaltung', 'SportsEsports', ${0xFF7C4DFF}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Bildung', 'School', ${0xFF009688}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Versicherung', 'Security', ${0xFF795548}, 1)",
                        "INSERT INTO categories (name, icon, color, isDefault) VALUES ('Sonstiges', 'MoreHoriz', ${0xFF607D8B}, 1)"
                    )
                    categories.forEach { db.execSQL(it) }

                    // Prepopulate with default accounts
                    val accounts = listOf(
                        "INSERT INTO accounts (name, type, balance, icon, color) VALUES ('Bargeld', 'cash', 0.0, 'AccountBalanceWallet', ${0xFF4CAF50})",
                        "INSERT INTO accounts (name, type, balance, icon, color) VALUES ('Bankkonto', 'bank', 0.0, 'AccountBalance', ${0xFF1565C0})",
                        "INSERT INTO accounts (name, type, balance, icon, color) VALUES ('Kreditkarte', 'credit_card', 0.0, 'CreditCard', ${0xFFE91E63})"
                    )
                    accounts.forEach { db.execSQL(it) }
                }
            }
        }
    }
}
