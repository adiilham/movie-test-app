# Movie Catalog Android App

A modern, responsive, and robust Android application for browsing, searching, and viewing movie details, trailers, and reviews using **The Movie Database (TMDB) API**. Built strictly adhering to Modern Android Development (MAD) practices and Clean Architecture.

---

## 🎥 Project Demo

https://github.com/user-attachments/assets/demo.mp4

<video src="demo.mp4" controls="controls" width="100%" style="max-height:600px;"></video>


---

## 🛠 Tech Stack

### **Architecture & Design Patterns**
* **Clean Architecture**: Clear separation of concerns into `data`, `domain`, and `presentation` packages.
* **MVVM Architecture**: State-driven UI with Kotlin `StateFlow` and `ViewModel`.
* **Repository Pattern**: Centralized data management coordinating Remote API (TMDB) and Local Database (Room).
* **Use Cases**: Single-responsibility domain logic handlers (`GetMovieDetailsUseCase`, `GetMoviesByCategoryUseCase`, `SearchMoviesUseCase`, `DiscoverMoviesUseCase`, `GetGenresUseCase`).

### **UI & Presentation**
* **Jetpack Compose**: Declarative UI built with Compose BOM `2026.02.01` and Material 3 (`androidx.compose.material3`).
* **Coil**: Image loading library for Jetpack Compose (`io.coil-kt:coil-compose:2.7.0`).
* **Android YouTube Player**: Embedded native YouTube video player using `com.pierfrancescosoffritti.androidyoutubeplayer:core:13.1.0`.

### **Dependency Injection**
* **Dagger Hilt**: Standardized dependency injection framework (`com.google.dagger:hilt-android:2.59.2` & `androidx.hilt:hilt-navigation-compose`).

### **Networking & Remote Data**
* **Retrofit 2**: Type-safe HTTP client for TMDB REST API endpoints (`com.squareup.retrofit2:retrofit:2.11.0`).
* **Gson**: JSON parsing and DTO mapping (`converter-gson`).
* **OkHttp 4**: Network interceptor and logging (`okhttp3:logging-interceptor:4.12.0`).

### **Local Storage & Offline Caching**
* **Room Database**: Local SQLite abstraction layer (`androidx.room:room-runtime:2.6.1`).
* **SQLCipher**: Database encryption library (`net.zetetic:android-database-sqlcipher:4.5.4`).

### **Pagination & Reactive Streams**
* **Jetpack Paging 3**: Native pagination support for infinite scrolling lists (`androidx.paging:paging-compose:3.3.6`).
* **Kotlin Coroutines & Flow**: Asynchronous programming, reactive state propagation (`StateFlow`, `debounce`, `flatMapLatest`, `cachedIn`).

### **Security & Utilities**
* **AndroidX Security Crypto**: Secure key management (`androidx.security:security-crypto:1.1.0-alpha06`).
* **Reusable Format Utilities**: Centralized date formatting helper (`formatDate`) in `com.example.movietest.utils`.

### **Build System**
* **Gradle Kotlin DSL**: Modern build configuration with Gradle Version Catalog (`gradle/libs.versions.toml`).
* **KSP (Kotlin Symbol Processing)**: Fast code generation for Hilt and Room (`2.3.14`).

---

## 📁 Project Structure

```
com.example.movietest/
├── data/
│   ├── local/          # Room DB, Entity, MovieDao & Mappers
│   ├── remote/         # Retrofit TmdbApi interface & DTO response objects
│   └── repository/     # MovieRepositoryImpl implementation & PagingSources
├── domain/
│   ├── model/          # Domain Entities (Movie, Genre, Review, Video)
│   ├── repository/     # MovieRepository interface
│   └── usecase/        # Business Use Cases
├── presentation/
│   ├── details/        # MovieDetailScreen, MovieDetailViewModel, embedded YouTube player
│   ├── home/           # HomeScreen & HomeViewModel
│   └── movies/         # MovieListScreen & MovieListViewModel with search & category filters
└── utils/              # Common utilities (DateUtils for 'dd MMMM yyyy' formatting)
```

---

## ✨ Features

1. **Home Screen**:
   * Search bar with direct navigation to search results.
   * Filter chips for Movie Genres.
   * Horizontal lists for **Now Playing**, **Popular**, and **Upcoming** movies.
2. **Movie List & Search Screen**:
   * Paginated infinite scrolling movie list.
   * Real-time search query filtering with debounce (500ms).
   * Empty state handling when no movies match the query.
3. **Movie Details Screen**:
   * High-resolution movie poster, title, formatted release date (`dd MMMM yyyy`), and vote average rating (`7.8`).
   * Overview & description.
   * **Trailers & Videos**: In-app native YouTube player powered by Android YouTube Player library.
   * **Reviews**: Paginated user reviews list.

---