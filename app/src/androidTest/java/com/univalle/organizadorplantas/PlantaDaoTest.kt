package com.univalle.organizadorplantas

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.univalle.organizadorplantas.data.local.room.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlantaDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: PlantaDao
    private val planta = PlantaEntity(1, "Monstera", "", 7, "Media")
    @Before fun preparar() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).build()
        dao = db.plantaDao()
    }
    @After fun cerrar() = db.close()
    @Test fun insertarYConsultar() = runBlocking {
        dao.insertarPlanta(planta)
        assertEquals(planta, dao.obtenerPlantaPorId(1).first())
    }
    @Test fun actualizarConservaRiego() = runBlocking {
        dao.insertarPlanta(planta.copy(ultimoRiego = "2026-12-01"))
        assertEquals(1, dao.actualizarDatos(1, "Nueva", "", 3, "Alta"))
        val resultado = dao.obtenerPlantaPorId(1).first()!!
        assertEquals("Nueva", resultado.nombre)
        assertEquals(3, resultado.diasRiego)
        assertEquals("2026-12-01", resultado.ultimoRiego)
    }
    @Test fun eliminarDeBaseDatos() = runBlocking {
        dao.insertarPlanta(planta)
        assertEquals(1, dao.eliminarPlanta(planta))
        assertNull(dao.obtenerPlantaPorId(1).first())
    }
    @Test fun riegoPersiste() = runBlocking {
        dao.insertarPlanta(planta)
        assertEquals(1, dao.registrarRiego(1, "2026-12-01"))
        assertEquals("2026-12-01", dao.obtenerPlantaPorId(1).first()!!.ultimoRiego)
    }
    @Test fun consultaVacia() = runBlocking { assertTrue(dao.obtenerTodasLasPlantas().first().isEmpty()) }
    @Test fun loteOrdenadoPorNombre() = runBlocking {
        dao.insertarPlantas(listOf(planta, planta.copy(id = 2, nombre = "Aloe")))
        assertEquals(listOf("Aloe", "Monstera"), dao.obtenerTodasLasPlantas().first().map { it.nombre })
    }
    @Test fun migracionConservaDatos() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val nombre = "prueba_migracion_${System.nanoTime()}.db"
        context.openOrCreateDatabase(nombre, Context.MODE_PRIVATE, null).use { antigua ->
            antigua.execSQL("CREATE TABLE plantas (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, especie TEXT NOT NULL, diasRiego INTEGER NOT NULL, nivelLuz TEXT NOT NULL, imagenUri TEXT)")
            antigua.execSQL("INSERT INTO plantas (id,nombre,especie,diasRiego,nivelLuz) VALUES (1,'Monstera','',7,'Media')")
            antigua.version = 1
        }
        val nueva = Room.databaseBuilder(context, AppDatabase::class.java, nombre).addMigrations(AppDatabase.MIGRATION_1_2).build()
        try {
            assertEquals(planta, nueva.plantaDao().obtenerPlantaPorId(1).first())
        } finally {
            nueva.close()
            context.deleteDatabase(nombre)
        }
    }
}
