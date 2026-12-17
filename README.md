# AppDummy — Reto final (R-APPDUMMY)
Samuel Marhuenda [Tus Apellidos] · [Tu NIA]

## Reto elegido
**Reto B · Copia de seguridad en JSON**, partiendo del **DPG3** de AppDummy (con persistencia local en Room, integración con Open Library y soporte offline-first).

## Qué se ha añadido
Se ha implementado un sistema completo de exportación e importación de la biblioteca en formato JSON. Desde el menú de la barra superior (`TopAppBar`), el usuario puede exportar todos sus libros (incluidas sus marcas `es_favorito` y `leido`) a un fichero en la caché de la app y compartirlo mediante `FileProvider` y `ACTION_SEND`. Además, puede seleccionar un fichero JSON externo con el selector del sistema (`OpenDocument`), fusionarlo de forma atómica con Room sin sobrescribir sus marcas locales ni cerrar la app ante ficheros inválidos, y visualizar un `AlertDialog` con el resumen de registros insertados, actualizados y descartados.

## Arquitectura
- `res/xml/file_paths.xml` *(Configuración / Recursos)*: Define la ruta de `cacheDir` accesible para compartir copias de seguridad de forma segura.
- `AndroidManifest.xml` *(Configuración)*: Registra `androidx.core.content.FileProvider` con `${applicationId}.fileprovider` y `grantUriPermissions="true"`.
- `data/datasource/backup/BackupLibroDto.kt` *(Data - DataSource)*: DTO `@Serializable` con `@SerialName("es_favorito")` y mappers de conversión para desacoplar el formato JSON de la entidad Room.
- `data/datasource/backup/BackupDataSource.kt` *(Data - DataSource)*: Encapsula la serialización/deserialización con `kotlinx.serialization`, la escritura en `cacheDir`, la generación de `Uri` con `FileProvider` y la lectura vía `ContentResolver` en `Dispatchers.IO`.
- `data/datasource/local/LibrosDao.kt` *(Data - Local)*: Añade la transacción `@Transaction fusionarBackup(...)` que inserta nuevos libros, actualiza existentes preservando `es_favorito` y `leido`, y descarta registros sin `id` o `titulo`.
- `data/datasource/local/LocalDataSource.kt` *(Data - Local)*: Expone la operación de fusión al repositorio.
- `data/repository/ResultadoImportacion.kt` *(Data - Repository)*: Data class con los contadores `insertados`, `actualizados` y `descartados` para el resumen final.
- `data/repository/LibrosRepository.kt` *(Data - Repository)*: Añade `exportarBiblioteca()` y `importarBiblioteca(uri)` envolviendo fallos de E/S y parseo en `Result` mediante `runCatching`.
- `data/di/AppContainer.kt` *(Data - DI)*: Instancia e inyecta `BackupDataSource(context)` en `LibrosRepository`.
- `screens/componentes/LibrosEvento.kt` *(UI - ViewModel)*: Añade el evento puntual `CompartirBackup(val uri: Uri)`.
- `screens/componentes/BaseLibrosViewModel.kt` *(UI - ViewModel)*: Centraliza `exportarBackup()`, `importarBackup(uri)`, `resumenImportacion` y `cerrarResumenImportacion()`, heredados automáticamente por `LibrosViewModel` y `FavoritosViewModel`.
- `screens/common/ItemLibro.kt` *(UI - Componentes)*: Amplía `MuestraLibros` con un `DropdownMenu` en la `TopAppBar` para lanzar Exportar e Importar.
- `screens/common/GestionBackupUi.kt` *(UI - Componentes)*: Composable auxiliar (`rememberBackupLauncherYDialogo`) que registra `ActivityResultContracts.OpenDocument()` y renderiza el `AlertDialog` de resumen.
- `screens/listado/PantallaListado.kt` y `screens/favoritos/PantallaFavoritos.kt` *(UI - Pantallas)*: Conectan el `Intent.createChooser` (`ACTION_SEND` + `FLAG_GRANT_READ_URI_PERMISSION`) y los callbacks de copia de seguridad.

## Dependencias y permisos añadidos
| Elemento | Para qué |
| :--- | :--- |
| `FileProvider` (`androidx.core.content.FileProvider`) | Exponer de forma segura el fichero `appdummy_backup.json` guardado en `cacheDir` a otras apps mediante una `content://` Uri temporal con `FLAG_GRANT_READ_URI_PERMISSION`. |
| `ActivityResultContracts.OpenDocument()` | Abrir el selector de archivos del sistema filtrando por `"application/json"` sin necesidad de solicitar ni declarar permisos de almacenamiento. |
| `kotlinx.serialization` (ya presente en el proyecto) | Serializar y deserializar la lista de libros en formato JSON usando `@Serializable` y `ignoreUnknownKeys = true`. |
| **Permisos en `AndroidManifest.xml`** | **Ninguno.** No se ha añadido `READ_EXTERNAL_STORAGE` ni `WRITE_EXTERNAL_STORAGE`. |

## Decisiones propias
1. **Carpeta dedicada `data/datasource/backup/` y DTO específico (`BackupLibroDto`):** Separar la lógica de backup de `local/` y `remote/` mantiene la simetría de la arquitectura y evita anotar directamente la entidad `Libro` de Room con `@Serializable`. Usar `@SerialName("es_favorito")` e `ignoreUnknownKeys = true` garantiza compatibilidad con los nombres exigidos y tolerancia ante futuras evoluciones del esquema.
2. **Reutilización de la transacción de Room sin migraciones:** En `LibrosDao.fusionarBackup` se reutilizan `insertarIgnorado` y `actualizarDesdeRed` (la variante de 6 parámetros que no toca `es_favorito`, `leido` ni `actualizado_en`) dentro de `@Transaction`. Esto asegura atomicidad (si algo falla, la BD queda intacta) y evita subir la versión de Room.
3. **Centralización en `BaseLibrosViewModel` y Composable reutilizable:** Al colocar la lógica de exportación/importación en la clase base de los ViewModels y extraer `rememberBackupLauncherYDialogo`, ambas pantallas (*Biblioteca* y *Favoritos*) comparten exactamente la misma funcionalidad sin duplicar código ni pasar `Context` a la capa de ViewModel.

## Alternativa descartada
Se consideró usar **`ActivityResultContracts.CreateDocument("application/json")`** en lugar de `FileProvider` + `ACTION_SEND` para que el usuario eligiera una carpeta local donde guardar el JSON directamente. Se descartó porque el requisito **B2** pide explícitamente generar el fichero en el directorio de caché de la app y compartirlo mediante un intent implícito `ACTION_SEND` (con `createChooser`) concediendo `FLAG_GRANT_READ_URI_PERMISSION` a través de un `FileProvider`.

## Limitaciones conocidas
- **Serialización de valores por defecto:** Por defecto, `kotlinx.serialization` omite `es_favorito: false` y `leido: false` en el JSON generado. No afecta al reimportar (el DTO tiene esos valores por defecto), aunque con más tiempo se activaría `encodeDefaults = true` para que siempre queden explícitos en el fichero.
- **Formato de URL de portadas en Open Library:** Algunos registros antiguos guardados antes de la corrección contenían `.jpg.default=false` en lugar de `.jpg?default=false`, impidiendo cargar la carátula hasta refrescar los datos o importar un backup corregido.
- **Pruebas automatizadas de backup:** Se han verificado manualmente los casos límite (JSON vacío, corrupto y registro sin `id`), pero con más tiempo se añadirían tests unitarios específicos para `BackupDataSource` y `fusionarBackup`.