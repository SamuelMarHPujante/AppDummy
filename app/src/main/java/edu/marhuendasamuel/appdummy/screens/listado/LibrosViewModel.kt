package edu.marhuendasamuel.appdummy.screens.listado

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.marhuendasamuel.appdummy.AppDummyApplication
import edu.marhuendasamuel.appdummy.data.repository.LibrosRepository
import edu.marhuendasamuel.appdummy.screens.componentes.BaseLibrosViewModel
import edu.marhuendasamuel.appdummy.utils.ObservadorConectividad

class LibrosViewModel(
    repository: LibrosRepository,
    observadorConectividad: ObservadorConectividad
) : BaseLibrosViewModel(
        repository = repository,
        observadorConectividad = observadorConectividad,
        flujoPrincipal = repository.observarLibros()
) {
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ) as AppDummyApplication
                LibrosViewModel(
                    repository = app.container.librosRepository,
                    observadorConectividad = app.container.observadorConectividad
                )
            }
        }
    }
}
