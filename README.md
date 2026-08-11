# Rick & Morty App 🚀

Una aplicación Android moderna que permite explorar el universo de Rick & Morty, con soporte offline, una interfaz atractiva y una arquitectura robusta.

[Read in English](#english-version)

## ✨ Características

- **Exploración de Personajes**: Lista completa de personajes paginada automáticamente.
- **Búsqueda Dinámica**: Busca personajes por nombre directamente desde la barra superior.
- **Filtros Avanzados**: Filtra por estado (Vivo, Muerto, Desconocido) y género.
- **Detalle de Personaje**: Información ampliada y lista de episodios donde aparece cada personaje.
- **Favoritos**: Guarda tus personajes preferidos localmente.
- **Modo Offline-First**: Accede a los datos previamente cargados incluso sin conexión a internet.
- **Animaciones**: Transiciones de elementos compartidos (Shared Elements) entre la lista y el detalle.
- **Tema Dinámico**: Soporte completo para Tema Claro y Tema Oscuro con una paleta de colores inspirada en la serie.

## 🏗️ Arquitectura y Tecnologías

La aplicación sigue los principios de **Clean Architecture** y **MVVM (Model-View-ViewModel)**:

- **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) para una interfaz declarativa y moderna.
- **Inyección de Dependencias**: [Hilt](https://dagger.dev/hilt/) para una gestión de dependencias escalable.
- **Red**: [Retrofit](https://square.github.io/retrofit/) + [OkHttp](https://square.github.io/okhttp/) para el consumo de la API de Rick & Morty.
- **Base de Datos**: [Room](https://developer.android.com/training/data-storage/room) para la persistencia local y soporte offline.
- **Imágenes**: [Coil](https://coil-kt.github.io/coil/) para la carga eficiente de imágenes.
- **Navegación**: [Compose Navigation](https://developer.android.com/jetpack/compose/navigation) con soporte para rutas serializables.
- **Asincronía**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) y [Flow](https://kotlinlang.org/docs/flow.html).

## 🧪 Testing

La app cuenta con una suite de pruebas robusta que asegura la calidad del código:

### Unit Tests (Lógica de Negocio)
Probamos la app de forma aislada. Por ejemplo, verificamos que al aplicar un filtro de estado (**Vivo/Muerto**), la lista de personajes se actualice correctamente de forma instantánea usando **MockK** para simular los datos y **Turbine** para observar los flujos.

### Instrumental Tests (UI & Integración)
Validamos la experiencia real del usuario en un dispositivo. Usamos **Hilt** para inyectar dependencias y comprobamos interacciones como que al pulsar el botón de búsqueda aparezca el campo de texto correcto mediante identificadores únicos (`testTag`).

## 🛠️ Instalación

1. Clona este repositorio.
2. Abre el proyecto en **Android Studio (Ladybug o superior)**.
3. Sincroniza el proyecto con los archivos Gradle.
4. Pulsa **Run** para instalar en tu dispositivo o emulador.

---

# <a name="english-version"></a> Rick & Morty App 🚀 (English Version)

A modern Android application for exploring the Rick & Morty universe, featuring offline support, a stunning interface, and a robust architecture.

## ✨ Features

- **Character Exploration**: Complete character list with automatic pagination.
- **Dynamic Search**: Search for characters by name directly from the top bar.
- **Advanced Filters**: Filter by status (Alive, Dead, Unknown) and gender.
- **Character Detail**: Expanded information and a list of episodes for each character.
- **Favorites**: Save your favorite characters locally.
- **Offline-First Mode**: Access previously loaded data even without an internet connection.
- **Animations**: Shared Element Transitions between the list and detail screens.
- **Dynamic Theme**: Full support for Light and Dark modes with a theme-inspired color palette.

## 🏗️ Architecture and Technologies

The application follows **Clean Architecture** and **MVVM (Model-View-ViewModel)** principles:

- **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) for a modern, declarative interface.
- **Dependency Injection**: [Hilt](https://dagger.dev/hilt/) for scalable dependency management.
- **Networking**: [Retrofit](https://square.github.io/retrofit/) + [OkHttp](https://square.github.io/okhttp/) for Rick & Morty API consumption.
- **Database**: [Room](https://developer.android.com/training/data-storage/room) for local persistence and offline support.
- **Images**: [Coil](https://coil-kt.github.io/coil/) for efficient image loading.
- **Navigation**: [Compose Navigation](https://developer.android.com/jetpack/compose/navigation) with type-safe route support.
- **Asynchrony**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) and [Flow](https://kotlinlang.org/docs/flow.html).

## 🧪 Testing

The app features a robust testing suite that ensures code quality:

### Unit Tests (Business Logic)
We test the app in isolation. For example, we verify that applying a status filter (**Alive/Dead**) correctly updates the character list instantly using **MockK** for data simulation and **Turbine** for flow observation.

### Instrumental Tests (UI & Integration)
We validate the real user experience on a device. We use **Hilt** to inject dependencies and verify interactions, such as ensuring the correct text field appears when clicking the search button using unique identifiers (`testTag`).

## 🛠️ Installation

1. Clone this repository.
2. Open the project in **Android Studio (Ladybug or higher)**.
3. Sync the project with Gradle files.
4. Press **Run** to install on your device or emulator.
