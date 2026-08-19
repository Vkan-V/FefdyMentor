# Handoff prompt — MentorApp: update TaskAdapter row from `reportTask` response

Paste everything below into the new Claude Cowork chat (it will have the same project folder).

---

You are continuing work on an existing native **Android** app, **MentorApp** (Kotlin, package
`com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers`). The project folder is already connected.

## Locked architecture / conventions (follow these exactly — the whole app is built this way)
- Kotlin, **Android Views + XML** (NOT Compose), Material 3, **ViewBinding**.
- **MVVM** with `LiveData<UiState<T>>`. `UiState` = `Idle | Loading | Success(data) | Error(type, code, message)`
  (`core/base/UiState.kt`).
- **Hilt** DI. Retrofit/OkHttp/**Gson**. DataStore via `PreferencesManager`.
- Every network call goes through **`ApiCaller.commonApiCall { api.xxx() }`** (`core/network/ApiCaller.kt`),
  which returns a `NetworkResult<T>` (`Success | NoInternet | Timeout | ServerUnreachable | ServerError |
  Unauthorized | Error | UnknownError`). Service methods return `Response<T>` (non-2xx handled inside
  commonApiCall; a 401 on non-auth endpoints triggers app-wide force-logout via `SessionManager`).
- ViewModels extend `BaseViewModel(resolver, ioDispatcher)` and use `launchRequest(stateLiveData, key) { repo… }`
  for the standard Loading→IO→map→UiState pipeline + keyed retry. Map a `NetworkResult<T>` to `UiState<T>` with
  `result.toUiState(messageResolver)`.
- **Package-by-feature**: `feature/<name>/{data/{dto,mapper}, domain/model, di, ui}`.
- **Dummy mode**: `core/mock/MockConfig.ENABLED` (currently `true`) makes every repository return dummy JSON from
  `core/mock/MockJson.kt` (parsed through the SAME DTOs/mappers). Set it to `false` to hit the real API. Keep BOTH
  paths working in any change.
- The Cowork sandbox has **no Android SDK**, so you cannot run a Gradle build here. Verify changes by reading the
  code and checking cross-file references; the user syncs/builds in Android Studio.

## The task
On the **My Task** screen (`feature/tasks`), submitting a report (Complete / Incomplete + remarks) calls the
`reportTask` API, which returns the **updated task inside a `data` object**. We must update **that one task in the
list** (`TaskAdapter`) from the API response — no full refetch. The single-row-update mechanism ("proper way":
single source of truth in the ViewModel → replace the item by `task_id` → re-emit the list → `ListAdapter` +
`DiffUtil` updates just that row) is ALREADY implemented and should be preserved.

### API contract
`POST reportTask`

Request body:
```json
{ "accesstoken": "…", "remarks": "Test completed demo", "task_id": 14, "task_status": 1 }
```
`task_status`: 1 = Completed, 2 = Incompleted (0 = Pending is never reported).

Response (note the task is nested under `data`):
```json
{
  "message": "Task status updated successfully.",
  "data": {
    "description": "demo",
    "assigned_date": "09 Jun 2026",
    "final_date": "10 Jun 2026",
    "task_status": 1,
    "task_id": 14,
    "remarks": "Test completed demo"
  }
}
```

## The actual problem to fix (already diagnosed — please verify, then implement)
`feature/tasks/data/TaskApi.kt` currently declares:
```kotlin
@POST("reportTask")
suspend fun reportTask(@Body body: ReportTaskRequestDto): Response<TaskDto>
```
and `feature/tasks/data/TaskRepository.kt` does `NetworkResult.Success(result.data.toTaskItem())`.

That parses the **top-level** JSON as a `TaskDto`, but the task fields actually live under **`data`**. So against
the real API every field is null → `toTaskItem()` yields `id = null` (status defaults to Pending), and
`TaskViewModel.reportTask` (which replaces by `id`) matches nothing → the row never updates. It only "works" in
mock mode because the mock path echoes `task.copy(status, remarks)` instead of parsing JSON.

### Required change (data layer only)
1. Add a wrapper DTO (e.g. in `feature/tasks/data/dto/TaskResponseDto.kt` or a new file):
   ```kotlin
   data class ReportTaskResponseDto(
       @SerializedName("message") val message: String? = null,
       @SerializedName("data") val data: TaskDto? = null,
   )
   ```
   (`TaskDto` already exists with `description`, `assigned_date`, `final_date`, `task_status`, `task_id`,
   `remarks` — it matches the `data` object exactly. `TaskDto.toTaskItem()` already exists in
   `feature/tasks/data/mapper/TaskMapper.kt`.)
2. Change `TaskApi.reportTask` to return `Response<ReportTaskResponseDto>`.
3. In `TaskRepository.reportTask`, map the nested task:
   ```kotlin
   is NetworkResult.Success ->
       result.data.data?.toTaskItem()?.let { NetworkResult.Success(it) }
           ?: NetworkResult.UnknownError
   ```
   Keep the `MockConfig.ENABLED` branch returning `task.copy(status = newStatus, remarks = remarks)` as-is.

**Do NOT change** `TaskViewModel.reportTask` (it already replaces the item by id + re-emits the master list) or
`TaskAdapter` (already a `ListAdapter` with `DiffUtil` keyed on `id`) or `TaskActivity` (already dismisses the
bottom sheet + shows the success snackbar on `reportState` Success). Those implement the "proper way" correctly and
should just start working once the repository returns the real updated task.

## Relevant files
- `feature/tasks/data/TaskApi.kt` — change reportTask return type.
- `feature/tasks/data/dto/TaskResponseDto.kt` — has `TaskResponseDto` + `TaskDto`; add `ReportTaskResponseDto`.
- `feature/tasks/data/dto/ReportTaskRequestDto.kt` — request body (unchanged).
- `feature/tasks/data/TaskRepository.kt` — map `result.data.data`.
- `feature/tasks/data/mapper/TaskMapper.kt` — `toTaskItem()` / `toTaskItems()` (unchanged).
- `feature/tasks/ui/TaskViewModel.kt` — replace-by-id + re-emit (unchanged; read to confirm).
- `feature/tasks/ui/TaskAdapter.kt` — DiffUtil by id (unchanged).
- `feature/tasks/ui/TaskActivity.kt` — bottom sheet + reportState handling (unchanged).
- `core/mock/MockJson.kt` — `YOUR_TASKS` dummy list (leave; the mock report path doesn't parse JSON).

## Acceptance
- With `MockConfig.ENABLED = false`, reporting a task parses the response's nested `data`, and the exact task row
  in `TaskAdapter` updates (status chip + remarks) in place — no full-list refetch, no flicker — via the existing
  ViewModel replace-by-id + DiffUtil.
- Mock mode still works unchanged.
- If the reported task's new status no longer matches the active filter chip (All/Pending/Completed/Incompleted),
  it correctly drops out of the filtered view (this is expected — the master list is re-filtered on re-emit).

Please confirm the diagnosis by reading the files, then implement the data-layer change. Ask me if anything is
unclear before making broader changes.
