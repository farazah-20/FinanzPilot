package com.finanzpilot.app.di

import android.content.Context
import androidx.room.Room
import com.finanzpilot.app.data.local.AppDatabase
import com.finanzpilot.app.data.local.dao.AccountDao
import com.finanzpilot.app.data.local.dao.BudgetDao
import com.finanzpilot.app.data.local.dao.CategoryDao
import com.finanzpilot.app.data.local.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "finanzpilot_database"
        )
            .addCallback(AppDatabase.getCallback())
            .build()
    }

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao =
        database.transactionDao()

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao =
        database.categoryDao()

    @Provides
    fun provideAccountDao(database: AppDatabase): AccountDao =
        database.accountDao()

    @Provides
    fun provideBudgetDao(database: AppDatabase): BudgetDao =
        database.budgetDao()
}
