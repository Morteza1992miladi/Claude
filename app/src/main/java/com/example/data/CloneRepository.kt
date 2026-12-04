package com.example.data

import kotlinx.coroutines.flow.Flow

class CloneRepository(private val cloneDao: CloneDao) {
    val allClones: Flow<List<CloneEntity>> = cloneDao.observeAllClones()

    suspend fun getById(id: Long): CloneEntity? = cloneDao.getCloneById(id)

    suspend fun getByUuid(uuid: String): CloneEntity? = cloneDao.getCloneByUuid(uuid)

    suspend fun insertBatch(clones: List<CloneEntity>): List<Long> = cloneDao.insertClones(clones)

    suspend fun insertSingle(clone: CloneEntity): Long = cloneDao.insertClone(clone)

    suspend fun update(clone: CloneEntity) = cloneDao.updateClone(clone)

    suspend fun recordLaunch(id: Long) = cloneDao.recordLaunch(id)

    suspend fun deleteById(id: Long) = cloneDao.deleteCloneById(id)

    suspend fun deleteGroup(packageName: String, cloneType: CloneType) {
        cloneDao.deleteClonesForTarget(packageName, cloneType.storageValue)
    }
}
