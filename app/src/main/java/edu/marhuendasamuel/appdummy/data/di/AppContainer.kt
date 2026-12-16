package edu.marhuendasamuel.appdummy.data.di

import android.content.Context
import edu.marhuendasamuel.appdummy.data.datasource.backup.BackupDataSource
import edu.marhuendasamuel.appdummy.data.datasource.local.AppDatabase
import edu.marhuendasamuel.appdummy.data.datasource.local.LocalDataSource
import edu.marhuendasamuel.appdummy.data.datasource.remote.RemoteDataSource
import edu.marhuendasamuel.appdummy.data.datasource.remote.RetrofitClient
import edu.marhuendasamuel.appdummy.data.repository.LibrosRepository
import edu.marhuendasamuel.appdummy.utils.ObservadorConectividad
import okhttp3.OkHttpClient
import kotlin.getValue

interface AppContainer {
    val librosRepository: LibrosRepository
    val okHttpClient: OkHttpClient
    val observadorConectividad: ObservadorConectividad
}

class DefaultAppContainer(context: Context) : AppContainer {

    // ─── Capa local
    private val database by lazy { AppDatabase.getDatabase(context) }
    private val localDataSource: LocalDataSource by lazy { LocalDataSource(database.libroDao()) }

    // ─── Capa remota
    override val okHttpClient: OkHttpClient by lazy { RetrofitClient.okHttpClient }

    // ─── Copia de seguridad
    private val remoteDataSource: RemoteDataSource by lazy {
        RemoteDataSource(RetrofitClient.openLibraryApiService)
    }

    private val backupDataSource: BackupDataSource by lazy { BackupDataSource(context) }

    // ─── Repositorio
    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(localDataSource, remoteDataSource, backupDataSource)
    }

    // ─── Servicios del sistema
    override val observadorConectividad: ObservadorConectividad by lazy {
        ObservadorConectividad(context.applicationContext)
    }
}