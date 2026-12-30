package com.hifzhuna.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import com.hifzhuna.app.data.local.db.entity.TajwidMaterialEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TajwidDao {

    @Query("SELECT * FROM tajwid_materials ORDER BY sort_order ASC")
    fun observeAllMaterials(): Flow<List<TajwidMaterialEntity>>

    @Query("SELECT * FROM tajwid_materials WHERE id = :materialId LIMIT 1")
    suspend fun getMaterialById(materialId: Int): TajwidMaterialEntity?

    @Query("SELECT * FROM tajwid_materials WHERE category = :category ORDER BY sort_order ASC")
    fun observeMaterialsByCategory(category: String): Flow<List<TajwidMaterialEntity>>
}