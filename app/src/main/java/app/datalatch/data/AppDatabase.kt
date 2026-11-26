package app.datalatch.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface RuleDao {
    @Query("SELECT * FROM rules")
    fun observeAll(): Flow<List<AppRule>>

    @Query("SELECT * FROM rules")
    suspend fun getAll(): List<AppRule>

    @Query("SELECT * FROM rules WHERE packageName = :pkg")
    suspend fun get(pkg: String): AppRule?

    @Upsert
    suspend fun upsert(rule: AppRule)

    @Transaction
    suspend fun setRule(pkg: String, rule: Rule) {
        upsert((get(pkg) ?: AppRule(pkg)).copy(rule = rule))
    }

    @Transaction
    suspend fun setOffline(pkg: String, offline: Boolean) {
        upsert((get(pkg) ?: AppRule(pkg)).copy(offline = offline))
    }
}

@Dao
abstract class StatDao {
    @Query("SELECT * FROM block_stats WHERE day = :day ORDER BY count DESC")
    abstract fun observeDay(day: Long): Flow<List<BlockStat>>

    @Query("UPDATE block_stats SET count = count + :n WHERE day = :day AND packageName = :pkg")
    protected abstract suspend fun increment(day: Long, pkg: String, n: Int): Int

    @Query("INSERT INTO block_stats(day, packageName, count) VALUES(:day, :pkg, :n)")
    protected abstract suspend fun insert(day: Long, pkg: String, n: Int)

    // Android 10 ships an SQLite too old for "ON CONFLICT DO UPDATE", hence two steps.
    @Transaction
    open suspend fun add(day: Long, pkg: String, n: Int) {
        if (increment(day, pkg, n) == 0) insert(day, pkg, n)
    }

    @Query("DELETE FROM block_stats WHERE day < :before")
    abstract suspend fun deleteBefore(before: Long)
}

@Database(entities = [AppRule::class, BlockStat::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rules(): RuleDao
    abstract fun stats(): StatDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "datalatch.db").build()
    }
}

fun today(): Long = LocalDate.now().toEpochDay()
