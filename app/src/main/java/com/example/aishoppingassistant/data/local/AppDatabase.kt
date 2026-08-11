package com.example.aishoppingassistant.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.aishoppingassistant.data.local.dao.CartDao
import com.example.aishoppingassistant.data.local.dao.OrderDao
import com.example.aishoppingassistant.data.local.dao.SearchHistoryDao
import com.example.aishoppingassistant.data.local.entity.CartItemEntity
import com.example.aishoppingassistant.data.local.entity.OrderEntity
import com.example.aishoppingassistant.data.local.entity.SearchHistoryEntity

@Database(
    entities = [
        CartItemEntity::class,
        OrderEntity::class,
        SearchHistoryEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun searchHistoryDao(): SearchHistoryDao
}
