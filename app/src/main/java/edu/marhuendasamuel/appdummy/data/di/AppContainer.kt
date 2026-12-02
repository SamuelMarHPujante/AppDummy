package edu.marhuendasamuel.appdummy.data.di

import android.content.Context
import edu.marhuendasamuel.appdummy.data.datasource.local.AppDatabase
import edu.marhuendasamuel.appdummy.data.datasource.local.LocalDataSource
import edu.marhuendasamuel.appdummy.data.datasource.remote.RemoteDataSource
import edu.marhuendasamuel.appdummy.data.datasource.remote.RetrofitClient
import edu.marhuendasamuel.appdummy.data.repository.LibrosRepository
import okhttp3.OkHttpClient
import kotlin.getValue

interface AppContainer {
    val librosRepository: LibrosRepository
    val okHttpClient: OkHttpClient
}

class DefaultAppContainer(context: Context) : AppContainer {

    // ─── Capa local
    private val database by lazy { AppDatabase.getDatabase(context) }
    private val localDataSource: LocalDataSource by lazy { LocalDataSource(database.libroDao()) }
    override val librosRepository: LibrosRepository by lazy { LibrosRepository(localDataSource) }

    // ─── Capa remota
    override val okHttpClient: OkHttpClient by lazy { RetrofitClient.okHttpClient }
    private val remoteDataSource: RemoteDataSource by lazy {
        RemoteDataSource(RetrofitClient.openLibraryApiService)
    }
    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(localDataSource, remoteDataSource)
    }
}