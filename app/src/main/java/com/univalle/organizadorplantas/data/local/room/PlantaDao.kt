package com.univalle.organizadorplantas.data.local.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantaDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarPlanta(planta: PlantaEntity)

    // Flow ya es reactivo por naturaleza en Room y corre asíncronamente
    @Query("SELECT * FROM plantas ORDER BY nombre ASC")
    fun obtenerTodasLasPlantas(): Flow<List<PlantaEntity>>

    @Query("SELECT * FROM plantas WHERE id = :id")
    fun obtenerPlantaPorId(id: Int): Flow<PlantaEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarPlantas(plantas: List<PlantaEntity>)

    @Query("UPDATE plantas SET nombre = :nombre, especie = :especie, diasRiego = :diasRiego, nivelLuz = :nivelLuz WHERE id = :id")
    suspend fun actualizarDatos(id: Int, nombre: String, especie: String, diasRiego: Int, nivelLuz: String): Int

    @Query("UPDATE plantas SET ultimoRiego = :fecha WHERE id = :id")
    suspend fun registrarRiego(id: Int, fecha: String): Int

    @Delete
    suspend fun eliminarPlanta(planta: PlantaEntity): Int
}
