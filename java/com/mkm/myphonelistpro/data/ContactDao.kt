package com.mkm.myphonelistpro.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY name ASC")
    fun getAllContacts(): Flow<List<Contact>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: Contact)
    // 🔽 Add this:

    @Query("SELECT * FROM contacts WHERE number = :phone LIMIT 1")
    suspend fun getContactByNumber(phone: String): Contact?
    @Update
    suspend fun updateContact(contact: Contact)

    @Delete
    suspend fun deleteContact(contact: Contact)

    @Query("SELECT * FROM contacts ORDER BY name ASC")
    suspend fun getAllContactsOnce(): List<Contact>

}
