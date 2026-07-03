# MVVM en ambos clientes

Los dos clientes implementan el **mismo patrón MVVM** con una capa de datos idéntica en intención (Repository + API Retrofit). Lo único que cambia es **cómo la Vista observa el estado y se dibuja**. Esa es, precisamente, la esencia de la migración XML → Compose.

```
        VISTA                    VIEWMODEL                 REPOSITORIO         API
  ┌──────────────┐          ┌─────────────────┐        ┌────────────┐    ┌────────┐
  │ Activity/XML │  observa │  LiveData       │  llama │ Repository │    │Retrofit│
  │  o           │◄─────────│  o StateFlow    │───────►│            │───►│  REST  │
  │ @Composable  │  eventos │ (estado de UI)  │        └────────────┘    └────────┘
  └──────────────┘─────────►└─────────────────┘
```

Regla común: **la Vista no tiene lógica de negocio**; solo observa estado y reenvía eventos del usuario al ViewModel. El ViewModel nunca conoce Android UI (ni `View` ni `@Composable`).

---

## Comparativa lado a lado

| Aspecto | Legacy (Java + XML) | Moderno (Kotlin + Compose) |
|---------|---------------------|----------------------------|
| Contenedor de estado | `LiveData` / `MutableLiveData` | `StateFlow` / `MutableStateFlow` |
| Observación | `viewModel.getX().observe(this) { ... }` | `val x by viewModel.estado.collectAsStateWithLifecycle()` |
| Definición de UI | Archivos XML + `ViewBinding` | Funciones `@Composable` |
| Listas | `RecyclerView` + `Adapter` + `ViewHolder` + `DiffUtil` | `LazyColumn { items(...) }` |
| Actualizar la UI | Mutar vistas manualmente (`textView.setText(...)`) | Recomposición automática al cambiar el estado |
| Navegación | `Intent` entre `Activity` | `NavHost` + `composable` |
| Asincronía | `Retrofit Call.enqueue` + callbacks | `suspend` + coroutines (`viewModelScope`) |
| Imágenes | Glide | Coil |
| Inyección | `RetrofitClient` estático + `new Repository()` | `AppContainer` (Service Locator) |

---

## El mismo caso: pantalla de lista

### Legacy — la Vista mira el estado y se actualiza a mano
```java
// ListaActivity.java
viewModel.getPeliculas().observe(this, peliculas -> {
    adapter.submitList(peliculas);                 // hay que decirle al adapter qué cambió
    binding.textEstado.setVisibility(
        peliculas.isEmpty() ? View.VISIBLE : View.GONE);
});
viewModel.getCargando().observe(this, cargando ->
    binding.progress.setVisibility(cargando ? View.VISIBLE : View.GONE));
```
```java
// ListaViewModel.java
private final MutableLiveData<List<Pelicula>> peliculas = new MutableLiveData<>();
public void cargar(String buscar) {
    cargando.setValue(true);
    repositorio.listar(buscar, new ApiCallback<List<Pelicula>>() {
        public void onSuccess(List<Pelicula> data) { cargando.setValue(false); peliculas.setValue(data); }
        public void onError(String msg)            { cargando.setValue(false); error.setValue(msg); }
    });
}
```

### Moderno — la Vista es función del estado; se redibuja sola
```kotlin
// ListaScreen.kt
val estado by viewModel.estado.collectAsStateWithLifecycle()
when (val e = estado) {
    is UiState.Loading -> CargandoIndicador()
    is UiState.Error   -> VistaError(e.mensaje, onReintentar = viewModel::cargar)
    is UiState.Success -> LazyColumn { items(e.data) { PeliculaCard(it) } }
}
```
```kotlin
// ListaViewModel.kt
private val _estado = MutableStateFlow<UiState<List<Pelicula>>>(UiState.Loading)
val estado = _estado.asStateFlow()
fun cargar() = viewModelScope.launch {
    _estado.value = UiState.Loading
    repositorio.listar(buscar = filtro)
        .onSuccess { _estado.value = UiState.Success(it) }
        .onFailure { _estado.value = UiState.Error(it.message ?: "Error") }
}
```

---

## Qué se gana con la migración

- **Menos código y menos boilerplate**: desaparecen `Adapter`, `ViewHolder`, `findViewById`/binding manual y las mutaciones de vistas.
- **Un solo estado, imposible de "desincronizar"**: la UI siempre refleja el `StateFlow`. En XML es fácil olvidar actualizar una vista.
- **Estado modelado explícitamente** (`UiState.Loading/Success/Error`) y renderizado con un `when` exhaustivo.
- **Previews** y componentes reutilizables (`InsigniaRating`, `VistaError`) sin inflar layouts.

## Qué se conserva

- La **arquitectura**: MVVM + Repository + API. El ViewModel y la capa de datos son casi calcados.
- El **contrato con el backend** es idéntico (mismo Retrofit, mismos endpoints), lo que hace que migrar sea cambiar la capa de presentación, no reescribir la app entera.
