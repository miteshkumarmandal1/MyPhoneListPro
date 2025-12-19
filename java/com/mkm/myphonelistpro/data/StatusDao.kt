package com.mkm.myphonelistpro.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StatusDao {
    @Query("SELECT * FROM status_table ORDER BY id DESC")
    fun getAllStatuses(): Flow<List<Status>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatus(status: Status)

    @Update
    suspend fun updateStatus(status: Status)

    @Delete
    suspend fun deleteStatus(status: Status)
}
