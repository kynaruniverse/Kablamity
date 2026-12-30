package io.github.kynaruniverse.kablamity.debugtools

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

@Entity(tableName = "smoke")
data class SmokeRow(@PrimaryKey val id: Int, val note: String)

@Dao
interface SmokeDao {
    @Insert suspend fun insert(row: SmokeRow)
    @Query("SELECT note FROM smoke WHERE id = :id") suspend fun note(id: Int): String?
}

@Database(entities = [SmokeRow::class], version = 1, exportSchema = false)
abstract class SmokeDb : RoomDatabase() {
    abstract fun smokeDao(): SmokeDao
}