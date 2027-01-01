<p align="center">
  <a href="https://rlujancreations.es/">
    <img src="./githubimages/logo.png" width="300" alt="RLujanCreations">
  </a>
</p>

[![Licencia MIT](https://img.shields.io/badge/licencia-MIT-green.svg)](LICENSE)

> English version: [README.en.md](README.en.md).

# KMMTemplateMM

Plantilla Kotlin Multiplatform para aplicaciones Android e iOS. Incluye una app
de ejemplo con Compose Multiplatform, módulos `core`, plugins de convenciones de
Gradle y una prueba de arquitectura con Konsist. Es un punto de partida: varios
módulos contienen configuración y ejemplos mínimos, no funcionalidades completas
de producción.

## Requisitos

- JDK 21 (el wrapper usa Gradle 9.8.2).
- Android Studio y Android SDK Platform 37 para compilar Android.
- macOS y Xcode para trabajar con la app iOS y los targets Kotlin/Native.

El proyecto configura Android con `minSdk 26`, `compileSdk 37` y `targetSdk 37`.

## Puesta en marcha

Clona el repositorio y compila la aplicación Android:

```bash
git clone https://github.com/kmorfo/KMMTemplateMM.git
cd KMMTemplateMM
./gradlew :androidApp:assembleDebug
```

Para iOS, abre `iosApp/iosApp.xcodeproj` en Xcode después de sincronizar el
proyecto Gradle. La integración usa un framework Kotlin compartido. No se
incluyen aquí pasos para publicar ni configuración de firma de distribución.

## Módulos

| Módulo | Responsabilidad actual |
|---|---|
| `androidApp` | Entry point Android y dependencias de plataforma. |
| `composeApp` | Aplicación compartida; conecta módulos `core` y contiene el ejemplo Compose. |
| `core:domain` | Tipos y errores de dominio compartidos. No contiene casos de uso todavía. |
| `core:data` | Utilidades/configuración de cliente HTTP y BuildKonfig; no contiene repositorios todavía. |
| `core:database` | Ejemplo de Room, DAO, entidad y factorías de base de datos; también configura DataStore. |
| `core:designsystem` | Tema y recursos compartidos de Compose. |
| `core:presentation` | Utilidades compartidas de presentación y conversión de errores a texto. |
| `core:navigation` | Tipos, estado y componentes comunes de navegación basados en Navigation 3. |
| `commonTest` | Punto de organización para pruebas multiplataforma; actualmente no incluye casos de prueba propios. |
| `architecture-tests` | Pruebas JVM de arquitectura con Konsist sobre fuentes de `core:domain`. |
| `build-logic/convention` | Plugins de convenciones Gradle del repositorio. |

### Dependencias entre módulos

El diagrama muestra las dependencias de proyecto declaradas en los archivos
Gradle. Las flechas apuntan desde el consumidor hacia el módulo requerido.

```mermaid
graph TD
    androidApp --> composeApp
    composeApp --> core_data["core:data"]
    composeApp --> core_database["core:database"]
    composeApp --> core_domain["core:domain"]
    composeApp --> core_designsystem["core:designsystem"]
    composeApp --> core_presentation["core:presentation"]
    composeApp --> core_navigation["core:navigation"]
    core_data --> core_domain
    core_database --> core_domain
    core_presentation --> core_domain
    core_presentation --> core_designsystem
```

Las dependencias entre módulos se declaran con Gradle `implementation`; no hay
declaraciones `api` actualmente. `implementation` evita exponer las dependencias
de implementación a los consumidores como parte de su API de compilación. Esto
no constituye por sí solo una arquitectura API/Impl ni garantiza todas las
fronteras: la prueba de Konsist actual solo impide imports de `core:data` y
`core:presentation` desde `core:domain`.

La separación práctica mantiene los tipos de dominio independientes de datos y
presentación, y deja a `composeApp` como punto de composición de módulos. Esto
facilita localizar responsabilidades y cambiar implementaciones sin afirmar
que ya existan repositorios o casos de uso completos.

## Gradle y dependencias

Las versiones y aliases de librerías/plugins se centralizan en
`gradle/libs.versions.toml`. `build-logic/convention` implementa convenciones
reutilizables para módulos Android, KMP/Compose, Koin, Ktor, Room, BuildKonfig y
tests. Los módulos aplican las convenciones que necesitan, reduciendo
configuración repetida; el catálogo centraliza versiones, no las reglas de
dependencia entre módulos.

### Tecnologías integradas

- Kotlin Multiplatform y Compose Multiplatform.
- Koin para inyección de dependencias.
- Ktor Client para infraestructura HTTP.
- Room y DataStore para persistencia de ejemplo/configurada.
- Navigation 3 y Material 3 Adaptive para navegación y componentes adaptativos.
- Coil para carga de imágenes en el módulo de design system.
- Napier para logging.
- `kotlin.test`, JUnit 5 y Konsist para pruebas JVM/arquitectónicas.

Moko Permissions aparece en el catálogo de versiones, pero no está aplicado ni
usado por los módulos actuales. Las dependencias disponibles en el catálogo no
implican que la plantilla ya incluya una funcionalidad que las use.

## Pruebas y calidad

Ejecuta la prueba de arquitectura:

```bash
./gradlew :architecture-tests:test
```

Comprueba el estilo Kotlin y Kotlin DSL con ktlint:

```bash
./gradlew ktlintCheck
```

En macOS ARM, Gradle deshabilita el target de pruebas `iosX64` por incompatibilidad
de arquitectura; el target iOS Simulator ARM64 sí está configurado. No hay
configuración de detekt ni workflows de CI en el repositorio. `commonTest` está
preparado como módulo de pruebas compartidas, pero aún no contiene pruebas de
producto. En el estado actual, `ktlintCheck` todavía señala una infracción
preexistente en `composeApp/src/commonMain/kotlin/es/rlujancreations/mmkmptemplate/navigation/MainNavigationRoot.kt:27`;
no se ha modificado porque queda fuera del alcance aprobado.

## Licencia

Este proyecto se distribuye bajo la licencia [MIT](LICENSE).
