package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.Session
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "stealth_sessions_prefs")

class SessionRepository(private val context: Context) {

    private object Keys {
        val SESSIONS_JSON = stringPreferencesKey("sessions_json")
    }

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val listType = Types.newParameterizedType(List::class.java, Session::class.java)
    private val adapter = moshi.adapter<List<Session>>(listType)

    val defaultSessions = listOf(
        Session(sessionId = 1, name = "Session 1"),
        Session(sessionId = 2, name = "Session 2"),
        Session(sessionId = 3, name = "Session 3")
    )

    val sessionsFlow: Flow<List<Session>> = context.sessionDataStore.data.map { prefs ->
        val json = prefs[Keys.SESSIONS_JSON]
        if (!json.isNullOrBlank()) {
            runCatching { adapter.fromJson(json) }.getOrNull() ?: defaultSessions
        } else {
            defaultSessions
        }
    }

    suspend fun saveSessions(sessions: List<Session>) {
        context.sessionDataStore.edit { prefs ->
            val json = adapter.toJson(sessions)
            prefs[Keys.SESSIONS_JSON] = json
        }
    }

    suspend fun clearSessions() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(Keys.SESSIONS_JSON)
        }
    }
}
