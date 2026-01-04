# Placards Application Architecture

## Overview

Placards is a Kotlin Multiplatform (KMP) application that displays pre-owned household items for sale. The app follows the **MVI (Model-View-Intent)** architectural pattern, ensuring unidirectional data flow and predictable state management.

## Project Structure

```
placards/
├── shared/                     # Kotlin Multiplatform shared module
│   └── src/
│       ├── commonMain/         # Platform-agnostic code
│       │   └── kotlin/com/placards/
│       │       ├── domain/     # Domain models
│       │       └── mvi/        # MVI contracts and reducers
│       ├── androidMain/        # Android-specific implementations
│       └── iosMain/            # iOS-specific implementations
│
├── androidApp/                 # Android application module
│   └── src/main/
│       ├── kotlin/com/placards/android/
│       │   ├── ui/             # Composable UI components
│       │   │   ├── placard/    # Placard component
│       │   │   └── theme/      # Material theme
│       │   └── viewmodel/      # Android ViewModels
│       └── res/
│           └── drawable/       # Vector drawable images
│
├── gradle/                     # Gradle configuration
│   └── libs.versions.toml      # Version catalog
└── build.gradle.kts            # Root build configuration
```

## Architectural Layers

### Layer Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                        ANDROID APP                               │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                     PRESENTATION                           │  │
│  │  ┌─────────────┐    ┌─────────────┐    ┌──────────────┐   │  │
│  │  │ MainActivity│    │   Placard   │    │    Theme     │   │  │
│  │  │  (Screen)   │    │ (Composable)│    │  (Styling)   │   │  │
│  │  └──────┬──────┘    └──────┬──────┘    └──────────────┘   │  │
│  │         │                  │                               │  │
│  │         ▼                  ▼                               │  │
│  │  ┌─────────────────────────────────────────────────────┐  │  │
│  │  │                  PlacardViewModel                    │  │  │
│  │  │         (State Management + Side Effects)            │  │  │
│  │  └──────────────────────┬──────────────────────────────┘  │  │
│  └─────────────────────────┼─────────────────────────────────┘  │
│                            │                                     │
└────────────────────────────┼─────────────────────────────────────┘
                             │
┌────────────────────────────┼─────────────────────────────────────┐
│                      SHARED MODULE                               │
│                            │                                     │
│  ┌─────────────────────────┼─────────────────────────────────┐  │
│  │                         ▼           MVI LAYER              │  │
│  │  ┌─────────────────────────────────────────────────────┐  │  │
│  │  │                 PlacardContract                      │  │  │
│  │  │    ┌─────────┐   ┌─────────┐   ┌─────────┐          │  │  │
│  │  │    │  State  │   │ Intent  │   │ Effect  │          │  │  │
│  │  │    └─────────┘   └─────────┘   └─────────┘          │  │  │
│  │  └─────────────────────────────────────────────────────┘  │  │
│  │                         │                                  │  │
│  │                         ▼                                  │  │
│  │  ┌─────────────────────────────────────────────────────┐  │  │
│  │  │                 PlacardReducer                       │  │  │
│  │  │        (Pure State Transition Functions)             │  │  │
│  │  └─────────────────────────────────────────────────────┘  │  │
│  └────────────────────────────────────────────────────────────┘  │
│                                                                  │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │                      DOMAIN LAYER                          │  │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐ │  │
│  │  │HouseholdItem │  │    Seller    │  │ ItemCondition/   │ │  │
│  │  │              │  │              │  │ ItemCategory     │ │  │
│  │  └──────────────┘  └──────────────┘  └──────────────────┘ │  │
│  │                                                            │  │
│  │  ┌──────────────────────────────────────────────────────┐ │  │
│  │  │                   SampleData                          │ │  │
│  │  │              (Mock Data Repository)                   │ │  │
│  │  └──────────────────────────────────────────────────────┘ │  │
│  └────────────────────────────────────────────────────────────┘  │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

## MVI Architecture

### Core Concepts

MVI (Model-View-Intent) is a unidirectional data flow architecture:

| Component | Description |
|-----------|-------------|
| **Model** | Immutable state representing the UI |
| **View** | Renders state and captures user interactions |
| **Intent** | User actions that trigger state changes |

### Data Flow

```
    ┌──────────────────────────────────────────────────────────┐
    │                                                          │
    │    ┌─────────┐         Intent          ┌─────────────┐  │
    │    │         │ ──────────────────────► │             │  │
    │    │  VIEW   │                         │  VIEWMODEL  │  │
    │    │         │ ◄────────────────────── │             │  │
    │    └─────────┘         State           └──────┬──────┘  │
    │         │                                     │         │
    │         │                                     │         │
    │         │  Effect                             │         │
    │         │ (one-shot)                          ▼         │
    │         │                              ┌─────────────┐  │
    │         ◄───────────────────────────── │   REDUCER   │  │
    │                                        │   (pure)    │  │
    │                                        └─────────────┘  │
    │                                                          │
    └──────────────────────────────────────────────────────────┘
```

1. **User interacts** with the View (tap favorite, click button)
2. **View emits Intent** to ViewModel via `onIntent` callback
3. **ViewModel processes Intent**, delegating to Reducer for state changes
4. **Reducer returns new State** (and optional Effects)
5. **View observes State** and re-renders
6. **Effects trigger side-effects** (toasts, navigation)

### State

Defined in `PlacardContract.kt`:

```kotlin
sealed class State {
    data object Loading : State()
    data class Content(
        val item: HouseholdItem,
        val isFavorite: Boolean = false
    ) : State()
    data class Error(val message: String) : State()
}
```

States are:
- **Immutable** - Never modified, only replaced
- **Exhaustive** - Sealed class ensures all cases handled
- **Self-contained** - Everything needed to render the UI

### Intent

User actions that can modify state:

```kotlin
sealed class Intent {
    data class LoadItem(val itemId: String) : Intent()
    data object ToggleFavorite : Intent()
    data object ContactSeller : Intent()
    data object ShareItem : Intent()
    data object Retry : Intent()
}
```

### Effect

One-shot side effects (not part of state):

```kotlin
sealed class Effect {
    data class NavigateToContact(val sellerId: String) : Effect()
    data class ShareItem(val item: HouseholdItem) : Effect()
    data class ShowError(val message: String) : Effect()
    data object FavoriteAdded : Effect()
    data object FavoriteRemoved : Effect()
}
```

Effects are delivered via a `Channel` to ensure they're processed exactly once.

### Reducer

Pure function that computes new state:

```kotlin
class PlacardReducer {
    data class ReduceResult(
        val state: State,
        val effects: List<Effect> = emptyList()
    )

    fun reduce(currentState: State, intent: Intent): ReduceResult
}
```

**Key properties:**
- **Pure** - Same input always produces same output
- **Synchronous** - No side effects or async operations
- **Testable** - Easy to unit test state transitions

### ViewModel

Bridges the View and Reducer:

```kotlin
class PlacardViewModel(
    private val initialItemId: String
) : ViewModel() {

    private val _state = MutableStateFlow<State>(State.Loading)
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effects = Channel<Effect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun processIntent(intent: Intent) {
        // Handle async operations (LoadItem, Retry)
        // Delegate to reducer for sync operations
    }
}
```

**Responsibilities:**
- Expose observable `State` flow
- Expose `Effects` channel
- Handle async operations (network, database)
- Delegate state transitions to Reducer

## Component Details

### Placard Composable

The main UI component (`Placard.kt`):

```kotlin
@Composable
fun Placard(
    state: State,           // Immutable state to render
    onIntent: (Intent) -> Unit,  // Callback for user actions
    modifier: Modifier = Modifier
)
```

**Characteristics:**
- **Stateless** - Receives all data via parameters
- **Declarative** - Describes UI based on state
- **Reactive** - Re-composes when state changes

### PlacardItem

Wrapper that connects ViewModel to Placard:

```kotlin
@Composable
fun PlacardItem(
    itemId: String,
    onShowToast: (String) -> Unit
) {
    val viewModel: PlacardViewModel = viewModel(
        key = itemId,  // Unique key per item
        factory = PlacardViewModel.Factory(itemId)
    )
    val state by viewModel.state.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            // Handle effects (toasts, navigation)
        }
    }

    Placard(
        state = state,
        onIntent = viewModel::processIntent
    )
}
```

**Key pattern:** Each placard gets its own ViewModel instance, keyed by `itemId`, ensuring independent state management.

## Domain Models

### HouseholdItem

Core entity representing an item for sale:

```kotlin
data class HouseholdItem(
    val id: String,
    val title: String,
    val description: String,
    val price: Double,
    val condition: ItemCondition,
    val category: ItemCategory,
    val imageUrl: String?,
    val imageResName: String?,
    val seller: Seller
)
```

### Seller

Item seller information:

```kotlin
data class Seller(
    val id: String,
    val name: String,
    val location: String,
    val rating: Float
)
```

### Enumerations

```kotlin
enum class ItemCondition { NEW, LIKE_NEW, GOOD, FAIR, POOR }
enum class ItemCategory { FURNITURE, ELECTRONICS, KITCHEN, DECOR, APPLIANCES, OUTDOOR, OTHER }
```

## Kotlin Multiplatform Structure

### Source Sets

| Source Set | Purpose | Example |
|------------|---------|---------|
| `commonMain` | Shared business logic | Domain models, MVI contracts |
| `androidMain` | Android implementations | Platform-specific code |
| `iosMain` | iOS implementations | Platform-specific code |

### Expect/Actual Pattern

For platform-specific functionality:

```kotlin
// commonMain
expect fun getPlatform(): Platform

// androidMain
actual fun getPlatform(): Platform = AndroidPlatform()

// iosMain
actual fun getPlatform(): Platform = IOSPlatform()
```

## Dependency Graph

```
androidApp
    │
    ├──► shared (commonMain)
    │        │
    │        ├──► domain models
    │        └──► mvi contracts
    │
    ├──► Jetpack Compose
    ├──► Lifecycle ViewModel
    └──► Coroutines
```

## Key Design Decisions

### 1. Immutable State
All state objects are immutable (`data class` with `val` properties). State changes create new instances rather than mutating existing ones.

**Benefits:**
- Thread-safe by default
- Easy to debug (state history)
- Predictable rendering

### 2. Single Source of Truth
The ViewModel holds the single source of truth for UI state. The View never holds its own state that affects rendering.

### 3. Unidirectional Data Flow
Data flows in one direction: Intent → ViewModel → State → View. This eliminates circular dependencies and makes the system easier to reason about.

### 4. Separation of Concerns
- **Reducer**: Pure state logic (testable)
- **ViewModel**: Async operations and state management
- **View**: Rendering only (no business logic)

### 5. Effects for Side Effects
Side effects (toasts, navigation) are modeled explicitly as `Effect` objects, ensuring they're handled exactly once and don't pollute the state.

## Testing Strategy

### Unit Testing

| Component | Test Focus |
|-----------|------------|
| Reducer | State transitions for each Intent |
| Domain Models | Validation, equality, serialization |

### Integration Testing

| Component | Test Focus |
|-----------|------------|
| ViewModel | State flow, effect emission, async handling |

### UI Testing

| Component | Test Focus |
|-----------|------------|
| Placard | Rendering for each state, click handling |

## Future Considerations

### Potential Enhancements

1. **Repository Pattern** - Abstract data source behind repository interface
2. **Use Cases** - Extract business logic into dedicated use case classes
3. **Dependency Injection** - Use Koin or Hilt for DI
4. **Persistence** - Add Room/SQLDelight for local storage
5. **Networking** - Add Ktor for API communication
6. **Image Loading** - Integrate Coil for remote images

### Scaling the Architecture

For larger applications:
- Split features into separate modules
- Add navigation component for multi-screen flows
- Implement shared state management for cross-feature data
