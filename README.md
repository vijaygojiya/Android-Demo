# RickMortyClean: a learn-by-reading Android project

A small but complete app (list → detail, pagination, error handling, tests) built with:

**Kotlin · Jetpack Compose · MVVM · Clean Architecture · Hilt · Retrofit · Coil · ViewModel · Coroutines/Flow · Type-safe Navigation**

Data comes from the free [Rick and Morty API](https://rickandmortyapi.com/api/character), which needs no key.
Every file is commented to explain *why*, not just *what*.

## Run it

```bash
# Open the folder in Android Studio and press Run, or:
./gradlew :app:installDebug          # install on a running emulator/device
./gradlew :app:testDebugUnitTest     # run the JVM unit tests
```

## The big picture

```
┌─────────────────────────── PRESENTATION (ui/) ───────────────────────────┐
│  Composable Screen  ──Action──▶  ViewModel  ──calls──▶  UseCase          │
│        ▲                             │                                    │
│        └──────── StateFlow<UiState> ─┘   (+ Channel for one-off events)   │
└───────────────────────────────────────────┬──────────────────────────────┘
                                            │ depends on
┌─────────────────────────── DOMAIN (domain/) ▼────────────────────────────┐
│  UseCases · Models (Character) · Repository INTERFACE · AppResult/Error  │
│  Pure Kotlin. No Android, no Retrofit, no Compose.                       │
└───────────────────────────────────────────▲──────────────────────────────┘
                                            │ implements
┌─────────────────────────── DATA (data/) ──┴──────────────────────────────┐
│  RepositoryImpl → safeApiCall → Retrofit API → DTOs → Mapper → Domain    │
└──────────────────────────────────────────────────────────────────────────┘
                 DI (di/): Hilt wires all of the above together
```

**The Dependency Rule:** arrows point *inward* to `domain`. Domain knows nothing about the other layers.

## Suggested reading order

Read the files in this order. Each one builds on the previous.

| # | File | What you learn |
|---|------|----------------|
| 1 | `domain/model/Character.kt` | Domain models, and why they're separate from JSON |
| 2 | `domain/util/AppResult.kt` | Typed errors with sealed interfaces, generics/variance |
| 3 | `domain/repository/CharacterRepository.kt` | **The Dependency Rule** (most important file) |
| 4 | `domain/usecase/GetCharactersUseCase.kt` | Use cases, `operator fun invoke`, `@Inject` |
| 5 | `data/remote/RickMortyApi.kt` | Retrofit interface, `suspend`, `@GET/@Query/@Path` |
| 6 | `data/remote/dto/CharacterDto.kt` | DTOs, kotlinx.serialization, `@SerialName` |
| 7 | `data/remote/SafeApiCall.kt` | Exceptions → domain errors, why you rethrow `CancellationException` |
| 8 | `data/mapper/CharacterMapper.kt` | DTO → Domain mapping with extension functions |
| 9 | `data/repository/CharacterRepositoryImpl.kt` | Repository pattern, injected dispatchers |
| 10 | `di/NetworkModule.kt` | Hilt `@Module`, `@Provides`, `@Singleton`; OkHttp + Retrofit setup |
| 11 | `di/RepositoryModule.kt` | Hilt `@Binds`: interface → implementation |
| 12 | `di/DispatchersModule.kt` | Hilt `@Qualifier` |
| 13 | `RickMortyApp.kt` + `MainActivity.kt` | `@HiltAndroidApp`, `@AndroidEntryPoint`, global Coil config |
| 14 | `ui/characterlist/CharacterListContract.kt` | UiState / Action / Event: unidirectional data flow |
| 15 | `ui/characterlist/CharacterListViewModel.kt` | **MVVM core**: StateFlow, Channel, `viewModelScope`, pagination |
| 16 | `ui/common/ObserveAsEvents.kt` | State vs one-off events, lifecycle-aware collection |
| 17 | `ui/characterlist/CharacterListScreen.kt` | **Compose core**: Route/Screen split, LazyColumn, `derivedStateOf`, `LaunchedEffect`, Scaffold |
| 18 | `ui/characterlist/components/CharacterCard.kt` | Coil `AsyncImage`, modifier order, `weight` |
| 19 | `ui/navigation/AppNavHost.kt` | Type-safe navigation with `@Serializable` routes |
| 20 | `ui/characterdetail/*` | Sealed-interface state, `SavedStateHandle.toRoute()`, Coil `ImageRequest` |
| 21 | `ui/theme/*` | Material 3 theming, semantic colors |
| 22 | `src/test/.../CharacterListViewModelTest.kt` | Testing ViewModels with fakes and coroutine test dispatchers |

## Trace one request end to end

What happens when the app opens:

1. `MainActivity` → `AppNavHost` → start destination `CharacterListDestination` → `CharacterListRoute`
2. `hiltViewModel()` asks Hilt for a `CharacterListViewModel`. Hilt builds
   `GetCharactersUseCase` ← `CharacterRepositoryImpl` ← `RickMortyApi` ← `Retrofit` ← `OkHttpClient`
3. ViewModel `init` → `loadNextPage()` → state becomes `isLoading = true` → the screen shows a spinner
4. Use case → repository → `safeApiCall { api.getCharacters(1) }` → HTTP GET → JSON → `CharacterListResponseDto`
5. Mapper → `CharacterPage` → wrapped in `AppResult.Success`
6. ViewModel updates the state with the characters → `collectAsStateWithLifecycle` triggers recomposition → the list appears
7. User scrolls near the bottom → `derivedStateOf` flips → `LaunchedEffect` → `LoadMore` action → step 3 again with page 2

## Exercises (do these to really learn)

1. **Search.** Add a search field. The API supports `character?name=rick`. Add a `@Query("name")` param,
   a `SearchChanged(query)` action, and debounce with `Flow.debounce(300)`.
2. **Offline cache.** Add Room. Cache characters in `CharacterRepositoryImpl` and serve from the DB when
   the network fails. Notice that no ViewModel or screen changes.
3. **Favorites.** Use DataStore or Room to store favorite IDs. Write a `ToggleFavoriteUseCase` and
   an `ObserveFavoritesUseCase` that returns a `Flow`.
4. **Episodes screen.** Add `GET episode/{ids}` and show a character's episodes on the detail screen.
5. **Pull to refresh.** Wrap the list in `PullToRefreshBox` and add a `Refresh` action.
6. **Detail ViewModel test.** Write `CharacterDetailViewModelTest`. Hint: build
   `SavedStateHandle` via `CharacterDetailDestination(1)` with navigation-testing, or refactor to pass the id.
7. **Multi-module.** Split into `:core:domain`, `:core:data`, `:feature:characters`. The package
   structure is already shaped for this.

## Library cheat sheet

| Library | Role | Where it's used |
|---|---|---|
| Jetpack Compose | Declarative UI | `ui/**` |
| ViewModel | State that survives rotation | `*ViewModel.kt` |
| StateFlow / Channel | Observable state / one-off events | ViewModels |
| Hilt | Dependency injection | `di/`, `@HiltViewModel`, `@Inject` |
| Retrofit | HTTP API as a Kotlin interface | `data/remote/RickMortyApi.kt` |
| OkHttp | HTTP client, logging, interceptors | `di/NetworkModule.kt` |
| kotlinx.serialization | JSON ↔ Kotlin, nav routes | DTOs, `AppNavHost.kt` |
| Coil 3 | Async image loading + caching | `CharacterCard.kt`, detail screen, `RickMortyApp.kt` |
| Navigation Compose | Screen navigation | `ui/navigation/AppNavHost.kt` |
