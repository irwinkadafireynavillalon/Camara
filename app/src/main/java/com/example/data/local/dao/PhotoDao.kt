package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.PhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {

    @Query("SELECT * FROM kdf_photos ORDER BY timestamp DESC")
    fun getAllPhotos(): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM kdf_photos WHERE id = :id LIMIT 1")
    fun getPhotoById(id: Long): Flow<PhotoEntity?>

    @Query("SELECT * FROM kdf_photos WHERE sceneTag LIKE '%' || :scene || '%' ORDER BY timestamp DESC")
    fun getPhotosByScene(scene: String): Flow<List<PhotoEntity>>

    @Query("SELECT DISTINCT city FROM kdf_photos WHERE city IS NOT NULL AND city != '' ORDER BY city ASC")
    fun getDistinctCities(): Flow<List<String>>

    @Query("SELECT * FROM kdf_photos WHERE city = :cityName ORDER BY timestamp DESC")
    fun getPhotosByCity(cityName: String): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM kdf_photos WHERE locationName LIKE '%' || :loc || '%' ORDER BY timestamp DESC")
    fun getPhotosByLocation(loc: String): Flow<List<PhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: PhotoEntity): Long

    @Update
    suspend fun updatePhoto(photo: PhotoEntity)

    @Delete
    suspend fun deletePhoto(photo: PhotoEntity)

    @Query("DELETE FROM kdf_photos WHERE id = :id")
    suspend fun deletePhotoById(id: Long)

    @Query("UPDATE kdf_photos SET aiAnalysis = :analysis WHERE id = :id")
    suspend fun updateAiAnalysis(id: Long, analysis: String)

    @Query("UPDATE kdf_photos SET enhancementHistory = :history WHERE id = :id")
    suspend fun updateEnhancementHistory(id: Long, history: String)
}
