# organizador-de-plantas
App móvil para gestión y cuidado de plantas de interior

## Versión de mejoras académicas

### Abrir y ejecutar

1. Descomprimir el ZIP en una carpeta nueva y abrir `organizador-de-plantas` en Android Studio.
2. En Settings > Build, Execution, Deployment > Build Tools > Gradle, seleccionar JDK 17 (o un JDK compatible). Instalar Android SDK 35 si el IDE lo solicita. Se conserva AGP 8.7.1 y se fija Gradle 8.9; se elimina la exigencia previa de JDK 25. El SDK local se configura mediante Android Studio; no se distribuye `local.properties`.
3. Sincronizar Gradle y ejecutar `app` en un dispositivo o emulador. No desinstalar la aplicación anterior si se quiere conservar su base de datos; la migración Room 1→2 añade `ultimoRiego` nullable. Si las firmas APK difieren, conservar respaldo antes de desinstalar.

### Cambios realizados

- Validación compartida de nombre, frecuencia positiva y nivel de luz. Formulario de registro y edición conservan su estado; mensajes de campo y confirmaciones tras persistencia real. Las operaciones de escritura tienen protección contra acciones simultáneas y manejo de excepciones.
- Se guarda el último riego como fecha local ISO; el próximo riego se calcula a partir de esa fecha y de la frecuencia. Para registros anteriores no se inventan fechas: se indica que no tienen riego registrado. No es un historial completo de riegos.
- DataStore controla el modo oscuro, los recordatorios internos y los consejos de clima. Los dos últimos tienen un efecto visible en Alertas. **No incluye notificaciones del sistema en segundo plano ni integración meteorológica**; el texto de Ajustes explica ese alcance. Si el proyecto exige notificaciones push/locales, habrá que implementarlas y verificar permisos y programación.
- Accesibilidad: etiquetas y semántica, descripciones no redundantes, controles Material, tamaños mínimos en acciones y chips, mensajes accesibles, mejoras de contraste y ajuste de filas a espacio disponible. Deben comprobarse en TalkBack, Accessibility Scanner y diferentes escalas de fuente. No se certifica WCAG mediante revisión estática.
- Optimización: Singleton Room con segunda comprobación, inserción por lote, detalle sin consulta adicional, inicio directo al jardín (se retiran Splash/Auth no utilizados y su espera fija), filtrado memorizado. Las mediciones de CPU, memoria, inicio y recomposición siguen pendientes.
- Se conserva Kotlin, Compose, MVVM, Room y DataStore. Se añade desugaring para `java.time` en Android API 24 y 25, Mockito y pruebas de corrutinas. Se añade el archivo ProGuard ausente. No se incluyen archivos de compilación, configuración privada del IDE, APK anterior ni historial Git.

### Pruebas automatizadas

Se incorporan 63 métodos `@Test` (28 JVM, 35 Android), con al menos tres escenarios en las principales áreas seleccionadas (no equivale a tres pruebas para cada función del proyecto). Se usan JUnit, Mockito, Room en memoria, DataStore temporal y Compose UI Test. En las pruebas de migración se usa una base de datos temporal con la estructura anterior; las pruebas no deberían modificar los datos reales del usuario.

| Archivo | Métodos | Cobertura |
|---|---:|---|
| PlantaRulesTest.kt | 19 | Nombre, frecuencia, luz, búsqueda, cálculo de riego |
| PlantaRepositoryTest.kt | 9 | DAO simulado, inserción, actualización, eliminación, errores, riego, lote |
| PlantaDaoTest.kt | 7 | Room, migración, consultas, escrituras |
| UserPreferencesRepositoryTest.kt | 9 | Preferencias y persistencia al reabrir |
| PantallasTest.kt | 13 | Edición, diagnóstico, alertas, interruptor |
| NavegacionTest.kt | 6 | Navegación y registro válido/inválido con Room en memoria |

Ejecutar en la terminal de Android Studio (Windows, PowerShell):

```powershell
.\gradlew.bat clean assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
.\gradlew.bat lintDebug
```

La tercera orden necesita un dispositivo o emulador conectado. Reportes habituales:

- `app/build/reports/tests/testDebugUnitTest/index.html`
- `app/build/reports/androidTests/connected/debug/index.html`
- `app/build/reports/lint-results-debug.html`

**Estado real de verificación:** los informes proporcionados por el usuario del 1 de diciembre de 2026 confirman las 63 pruebas previas aprobadas (28 unitarias, 35 instrumentadas), sin fallos ni omisiones. Esta revisión de accesibilidad conserva esas pruebas y añade 3 instrumentadas de regresión. La nueva revisión aún no ha sido compilada ni ejecutada en un dispositivo; se esperan 28 unitarias y 38 instrumentadas (66 en total). El entorno de edición no dispone de Android SDK ni de las dependencias Gradle instaladas. Los informes previos no acreditan los nuevos cambios.

### Revisión de accesibilidad tras Accessibility Scanner

- Se conserva el nombre Floria, icono adaptativo y todos los recursos aportados por el usuario, además de la corrección de DashboardScreen.
- Tema nativo sin ActionBar redundante: las barras de Compose se conservan. El nombre Floria sigue siendo visible en el lanzador y Ajustes.
- Se ajustan colores de contornos y texto secundario, así como los pares de contraste del Snackbar. Las advertencias en espacios vacíos pueden deberse a la interpretación del escáner; deben repetirse en pantallas estables.
- Los errores de formularios tienen un nodo de texto independiente con liveRegion; no se reserva espacio de supportingText cuando no hay error. Se conserva isError y las reglas de validación. Las opciones rápidas de riego y luz tienen separación vertical adicional.
- En Alertas se acota la agrupación semántica al encabezado y se mantiene la fecha de último riego como texto independiente. En Diagnóstico solo el encabezado es pulsable, dejando los consejos como texto independiente. En Ajustes las descripciones se exponen separadas del control y los datos informativos se apilan para evitar solapamientos.
- La etiqueta inferior de Diagnóstico pasa a «Salud» para reducir el problema de partición de palabra; el encabezado «Diagnóstico Botánico» y la ruta se mantienen.
- Las tres nuevas pruebas de AccesibilidadTest comprueban la exposición independiente de la fecha de riego, descripción de ajustes y contenido del diagnóstico. No sustituyen TalkBack ni Scanner.
- Repetir los cuatro comandos de compilación/pruebas/lint y escanear ambos temas con fuentes normal y ampliada. No se garantiza que desaparezcan todas las sugerencias sin comprobar la APK actualizada en el dispositivo. No se cambian dependencias ni esquema de datos.

### Verificación manual y entrega

- Registrar una planta válida; rechazar nombre vacío y riego cero o no numérico; editarla y eliminarla.
- Registrar riego desde Alertas y Detalle, cerrar/reabrir la app y verificar la fecha. Cambiar frecuencia y verificar el nuevo cálculo. Para probar la migración, instalar sobre una APK anterior firmada con la misma clave.
- Cambiar preferencias, cerrar/reabrir y comprobar que se conservan y tienen efecto en Alertas.
- Activar TalkBack, comprobar lectura y navegación; ejecutar Accessibility Scanner en modo claro/oscuro y con fuentes ampliadas.
- Medir arranque, memoria y CPU con Profiler; usar Layout Inspector para verificar recomposiciones cuando corresponda. Registrar datos reales, no estimaciones.
- Después de validar el código y la APK: realizar las tres tareas con los participantes, cuestionario SUS, evaluación heurística e informe de resultados. Maze es opcional según el acceso a su modalidad de pruebas de aplicaciones.
