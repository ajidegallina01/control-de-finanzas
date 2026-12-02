package com.example.finanzaspersonales.data

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.LocalDate

enum class Kind(val label: String) { INCOME("Ingreso"), EXPENSE("Gasto") }

enum class Category(val label: String, val kind: Kind) {
    SALARY("Salario", Kind.INCOME), FREELANCE("Trabajo independiente", Kind.INCOME),
    FOOD("Comida", Kind.EXPENSE), TRANSPORT("Transporte", Kind.EXPENSE),
    LEISURE("Ocio", Kind.EXPENSE), HOME("Hogar", Kind.EXPENSE), HEALTH("Salud", Kind.EXPENSE)
}

@Entity(tableName = "movements")
data class Movement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cents: Long,
    val category: Category,
    val epochDay: Long,
    val note: String
) {
    val kind get() = category.kind
}

@Dao
interface MovementDao {
    @Query("SELECT * FROM movements ORDER BY epochDay DESC, id DESC")
    fun observe(): kotlinx.coroutines.flow.Flow<List<Movement>>

    @Insert
    suspend fun insert(movement: Movement)

    @Update
    suspend fun update(movement: Movement): Int

    @Delete
    suspend fun delete(movement: Movement): Int
}

@Database(entities = [Movement::class], version = 1, exportSchema = false)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun movements(): MovementDao

    companion object {
        fun create(context: Context): FinanceDatabase =
            Room.databaseBuilder(context, FinanceDatabase::class.java, "finanzas.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        val today = LocalDate.now()
                        val first = today.withDayOfMonth(1)
                        val rows = listOf(
                            Triple(450000L, Category.SALARY, "Nómina"),
                            Triple(42000L, Category.FREELANCE, "Proyecto de diseño"),
                            Triple(125000L, Category.HOME, "Alquiler"),
                            Triple(18950L, Category.FOOD, "Compra semanal"),
                            Triple(6800L, Category.TRANSPORT, "Recarga de transporte"),
                            Triple(5400L, Category.LEISURE, "Cine"),
                            Triple(11200L, Category.HEALTH, "Farmacia")
                        )
                        rows.forEachIndexed { index, (cents, category, note) ->
                            val day = maxOf(first, today.minusDays((rows.lastIndex - index).toLong()))
                            db.execSQL(
                                "INSERT INTO movements (cents, category, epochDay, note) VALUES (?, ?, ?, ?)",
                                arrayOf(cents, category.name, day.toEpochDay(), note)
                            )
                        }
                    }
                }).build()
    }
}
