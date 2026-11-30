package com.example.elementtrail.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.elementtrail.model.Element
import com.example.elementtrail.model.Mode
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import kotlin.math.roundToInt

@Entity(tableName = "elements")
data class ElementRow(@PrimaryKey val number: Int, val symbol: String, val name: String) {
    fun toModel() = Element(number, symbol, name)
}

// Each row holds the exact question shown. A restart can redisplay it in the same order.
@Entity(tableName = "turns")
data class Turn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetNumber: Int,
    val answer: String,
    val mode: Mode,
    val cue: String,
    val prompt: String,
    val choices: List<String>,
    val explanation: String,
    val picked: String? = null
)

@Entity(tableName = "preferences")
data class PreferenceRow(@PrimaryKey val id: Int = 1, val mode: Mode = Mode.SYMBOL)

data class Totals(val answered: Int, val correct: Int) {
    val accuracy: String
        get() = if (answered == 0) "—" else "${(100.0 * correct / answered).roundToInt()}%"
}

data class ReviewItem(val answer: String, val targetNumber: Int, val misses: Int)

class ChoiceConverters {
    @TypeConverter fun encode(choices: List<String>): String = JSONArray(choices).toString()

    @TypeConverter fun decode(json: String): List<String> {
        val array = JSONArray(json)
        return List(array.length()) { array.getString(it) }
    }
}

@Dao
interface TrailDao {
    @Query("SELECT * FROM elements ORDER BY number")
    suspend fun deck(): List<ElementRow>

    @Query("SELECT COUNT(*) FROM elements")
    fun deckSize(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun storeElements(elements: List<ElementRow>)

    @Query("SELECT * FROM turns ORDER BY id DESC LIMIT 1")
    fun observeTurn(): Flow<Turn?>

    @Query("SELECT * FROM turns ORDER BY id DESC LIMIT 1")
    suspend fun latestTurn(): Turn?

    @Insert
    suspend fun insertTurn(turn: Turn)

    @Query("UPDATE turns SET picked = :choice WHERE id = :id AND picked IS NULL")
    suspend fun answer(id: Long, choice: String): Int

    @Query("""
        SELECT COUNT(*) AS answered,
               COALESCE(SUM(CASE WHEN picked = answer THEN 1 ELSE 0 END), 0) AS correct
        FROM turns WHERE picked IS NOT NULL
    """)
    fun totals(): Flow<Totals>

    @Query("""
        SELECT answer, targetNumber, COUNT(*) AS misses FROM turns
        WHERE picked IS NOT NULL AND picked != answer
        GROUP BY answer, targetNumber ORDER BY misses DESC, answer ASC LIMIT 3
    """)
    fun reviewItems(): Flow<List<ReviewItem>>

    @Query("SELECT * FROM preferences WHERE id = 1")
    fun preference(): Flow<PreferenceRow?>

    @Query("SELECT * FROM preferences WHERE id = 1")
    suspend fun currentPreference(): PreferenceRow?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setPreference(row: PreferenceRow)

    @Query("DELETE FROM turns")
    suspend fun clearHistory()
}

@Database(entities = [ElementRow::class, Turn::class, PreferenceRow::class], version = 1, exportSchema = false)
@TypeConverters(ChoiceConverters::class)
abstract class TrailDatabase : RoomDatabase() {
    abstract fun dao(): TrailDao
}
