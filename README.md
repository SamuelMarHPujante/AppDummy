# AppDummy v3 — G-APPDUMMY-V3
Legolas Marhuenda Pujante · 10509854

## Qué hace
Esta versión de la aplicación guarda sus libros de manera local y remota a través de Room y de la 
Api de Open Library, empleando la arquitectura offline-first en el proceso y la serialización json
para la maniobra de datos.

## Arquitectura
Diagrama en texto de las capas y una línea por clase principal.
com.ejemplo.appdummy/
├── AppDummyApplication.kt
├── MainActivity.kt
│
├── data/
│   ├── datasource/
│   │   ├── local/
│   │   │   ├── AppDatabase.kt
│   │   │   ├── Converters.kt
│   │   │   ├── LibrosDao.kt
│   │   │   └── LocalDataSource.kt
│   │   └── remote/
│   │       ├── dto/
│   │       │   ├── BusquedaResponseDto.kt
│   │       │   ├── LibroDto.kt
│   │       │   └── LibroMapper.kt
│   │       ├── OpenLibrary.kt
│   │       ├── OpenLibraryApiService.kt
│   │       ├── RemoteDataSource.kt
│   │       └── RetrofitClient.kt
│   ├── di/
│   │   └── AppContainer.kt
│   ├── model/
│   │   └── Libro.kt
│   └── repository/
│       ├── LibrosRepository.kt
│       └── ResultadoSincronizacion.kt
│
├── navegacion/
│   ├── AppDummyBottomBar.kt
│   ├── AppNavigation.kt
│   ├── ItemsNavegacion.kt
│   └── Rutas.kt
│
├── screens/
│   ├── PantallaBienvenida.kt
│   ├── PantallaGestionPermisos.kt
│   │
│   ├── componentes/
│   │   ├── BaseLibrosViewModel.kt
│   │   ├── CaratulaLibro.kt
│   │   ├── ItemLibro.kt
│   │   ├── LibrosEvento.kt
│   │   └── LibrosUiState.kt
│   ├── detalle/
│   │   ├── DetalleUiState.kt
│   │   ├── DetalleViewModel.kt
│   │   └── PantallaDetalle.kt
│   ├── favoritos/
│   │   ├── FavoritosViewModel.kt
│   │   └── PantallaFavoritos.kt
│   ├── listado/
│   │   ├── LibrosViewModel.kt
│   │   └── PantallaListado.kt
│   └── nuevo/
│       ├── NuevoLibroUiState.kt
│       ├── NuevoLibroViewModel.kt
│       └── PantallaNuevoLibro.kt
│
└── utils/
    ├── Isbn.kt
    └── ObservadorConectividad.kt

## Dependencias añadidas
- Room: Para gestión y testing de base de datos en local
- Retrofit: Para conexión remota por cliente HTTP con soporte nativo a corrutinas
- Okhttp: Para cliente HTTP subyacente e interceptor de logs para el desarrollo
- Gson: Para deserialización de JSON a objetos Kotlin/Java (Añadido anteriormente, pero importante)
- Coil: Para carga asíncrona de imágenes en Compose (Añadido anteriormente, pero importante)

## Permisos declarados
- android.permission.INTERNET: Necesario para conexión a base remota de Open Library
- android.permission.ACCESS_NETWORK_STATE: Necesario para la lectura del estado de red

## Base de datos
- Version actual: 2
- Tablas activas: Libro
- Datos adaptados al cambiar la versión

## Decisiones propias
Tres decisiones que has tomado tú y por qué.
Decidí añadir las tablas de generos y libros_generos por si llegan a ser necesarias en el futuro,
tenerlas preparadas (por el momento no tienen sus propios scripts, tablas y Dao comparten aquella
de libros).

## Limitaciones conocidas
Tablas generos y libros_generos, no están implementadas con el principio de offline-first al no ser
operables desde la aplicación actualmente.