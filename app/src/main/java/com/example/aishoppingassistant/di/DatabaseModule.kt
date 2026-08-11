package com.example.aishoppingassistant.di

import android.content.Context
import androidx.room.Room
import com.example.aishoppingassistant.data.local.AppDatabase
import com.example.aishoppingassistant.data.local.dao.CartDao
import com.example.aishoppingassistant.data.local.dao.OrderDao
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
            "ai_shopping_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides fun provideCartDao(db: AppDatabase): CartDao = db.cartDao()
    @Provides fun provideOrderDao(db: AppDatabase): OrderDao = db.orderDao()
}
