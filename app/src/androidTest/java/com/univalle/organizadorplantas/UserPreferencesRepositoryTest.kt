package com.univalle.organizadorplantas

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.univalle.organizadorplantas.data.local.datastore.UserPreferencesRepository
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserPreferencesRepositoryTest {
    private fun comprobar(accion: suspend (UserPreferencesRepository) -> Unit) = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File(context.cacheDir, "test_${System.nanoTime()}.preferences_pb")
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val repo = UserPreferencesRepository(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))
        try { accion(repo) } finally { scope.coroutineContext[Job]!!.cancelAndJoin(); file.delete() }
        Unit
    }
    @Test fun temaValoresPorDefecto() = comprobar { assertFalse(it.isDarkTheme.first()) }
    @Test fun temaActivar() = comprobar { it.setDarkTheme(true); assertTrue(it.isDarkTheme.first()) }
    @Test fun temaDesactivar() = comprobar { it.setDarkTheme(true); it.setDarkTheme(false); assertFalse(it.isDarkTheme.first()) }
    @Test fun recordatoriosDefecto() = comprobar { assertTrue(it.areWateringRemindersEnabled.first()) }
    @Test fun recordatoriosDesactivar() = comprobar { it.setWateringRemindersEnabled(false); assertFalse(it.areWateringRemindersEnabled.first()) }
    @Test fun recordatoriosActivar() = comprobar { it.setWateringRemindersEnabled(false); it.setWateringRemindersEnabled(true); assertTrue(it.areWateringRemindersEnabled.first()) }
    @Test fun consejosDefecto() = comprobar { assertFalse(it.areSeasonalTipsEnabled.first()) }
    @Test fun consejosActivar() = comprobar { it.setSeasonalTipsEnabled(true); assertTrue(it.areSeasonalTipsEnabled.first()) }
    @Test fun preferenciasPersistenAlReabrir() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File(context.cacheDir, "persist_${System.nanoTime()}.preferences_pb")
        suspend fun conRepo(accion: suspend (UserPreferencesRepository) -> Unit) {
            val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
            try { accion(UserPreferencesRepository(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))) }
            finally { scope.coroutineContext[Job]!!.cancelAndJoin() }
        }
        try {
            conRepo { it.setDarkTheme(true); it.setWateringRemindersEnabled(false); it.setSeasonalTipsEnabled(true) }
            conRepo { assertTrue(it.isDarkTheme.first()); assertFalse(it.areWateringRemindersEnabled.first()); assertTrue(it.areSeasonalTipsEnabled.first()) }
        } finally { file.delete() }
        Unit
    }
}
