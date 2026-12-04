package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CloneDao {
    @Query("SELECT * FROM clones ORDER BY createdAt DESC, id DESC")
    fun observeAllClones(): Flow<List<CloneEntity>>

    @Query("SELECT * FROM clones WHERE id = :id LIMIT 1")
    suspend fun getCloneById(id: Long): CloneEntity?

    @Query("SELECT * FROM clones WHERE cloneUuid = :uuid LIMIT 1")
    suspend fun getCloneByUuid(uuid: String): CloneEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClones(clones: List<CloneEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClone(clone: CloneEntity): Long

    @Update
    suspend fun updateClone(clone: CloneEntity)

    @Query("UPDATE clones SET launchCount = launchCount + 1, lastLaunchedAt = :timestamp WHERE id = :id")
    suspend fun recordLaunch(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM clones WHERE id = :id")
    suspend fun deleteCloneById(id: Long)

    @Query("DELETE FROM clones WHERE targetPackage = :packageName AND cloneType = :cloneType")
    suspend fun deleteClonesForTarget(packageName: String, cloneType: String)
}
