# Handoff prompt — MentorApp: Chapter Wise Report flow (+ notification `type`, network tracing)

Paste everything below into the new Claude Cowork chat (it will have the same project folder).

---

You are continuing work on an existing native **Android** app, **MentorApp** (Kotlin, package
`com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers`). The project folder is already connected.

## Locked architecture / conventions (follow these exactly — the whole app is built this way)

- Kotlin, **Android Views + XML** (NOT Compose), Material 3, **ViewBinding**.
- **MVVM** with `LiveData<UiState<T>>`. `UiState` = `Idle | Loading | Success(data) | Error(type, code, message)`
  (`core/base/UiState.kt`).
- **Hilt** DI. Retrofit/OkHttp/**Gson**. DataStore via `PreferencesManager` (holds `auth_token`, `user_id`,
  `is_logged_in`, class info).
- Every network call goes through **`ApiCaller.commonApiCall { api.xxx() }`** (`core/network/ApiCaller.kt`),
  returning `NetworkResult<T>` (`Success | NoInternet | Timeout | ServerUnreachable | ServerError |
  Unauthorized | Error | UnknownError`). Service methods return `Response<T>`; a 401 on non-auth endpoints
  triggers app-wide force-logout via `SessionManager`.
- ViewModels extend `BaseViewModel(resolver, ioDispatcher)` and use `launchRequest(stateLiveData, key) { repo… }`
  for the Loading→IO→map→UiState pipeline + keyed retry. Map with `result.toUiState(messageResolver)`.
  Bespoke flows that can't use `launchRequest` must still call `storePending(key)` / `clearPending(key)` so
  they take part in the SAME single retry mechanism.
- Screens extend `BaseActivity<VB>` / `BaseFragment<VB>`; override `viewModelsForRetry()` so the
  connectivity false→true edge replays pending calls. Errors are rendered via `ErrorStateHelper.display(error)`.
- **Package-by-feature**: `feature/<name>/{data/{dto,mapper}, domain/model, di, ui}`. No feature's data layer
  depends on another feature's data layer (DTOs are duplicated instead — see "decisions" below).
- **Dummy mode**: `core/mock/MockConfig.ENABLED` (currently **`false`** — hitting the real staging API).
  When true, every repository returns dummy JSON from `core/mock/MockJson.kt`, parsed through the SAME
  DTOs/mappers. **Keep BOTH paths working in any change.**
- Base URL (debug): `https://staging.admin.fefdygo.com/teacher/v1/`.
- The Cowork sandbox has **no Android SDK**, so you cannot run a Gradle build. Verify by reading code and
  cross-checking references; the user syncs/builds in Android Studio.

## What was completed in the previous session

### 1. Send Notification — mandatory `type` param (feature/sendnotification)

`notification/send` (multipart POST) now always sends `type`: **0 = All Students, 1 = Specific Students**.

- `domain/model/RecipientMode.kt` — enum now carries the wire value: `ALL(0)`, `CUSTOM(1)`, via `apiType`.
- `SendNotificationRepository.sendNotification(standardId, mode, studentIds, title, message, imageUri)` —
  adds `"type" to mode.apiType.toString().toTextPart()` to the multipart field map. `standard_id` is always
  sent (a teacher notifies one class at a time) and `student_ids` is always sent, as `"[]"` when type is 0.
- `SendNotificationViewModel.send()` computes an **effective** mode via `effectiveMode(standard)`: UI mode
  `CUSTOM` **collapses to `ALL`** when the selected id set covers every student in the class (compared by id
  set, not count, so a stale selection can't fake a full class). The UI's own `recipientMode` LiveData is
  untouched, so the radio rows and counts still reflect what the teacher picked.

| Selection | `type` | `student_ids` |
|---|---|---|
| "All Students" radio | 0 | `"[]"` |
| Customize → subset | 1 | `"[12,14]"` |
| Customize → everyone ticked | 0 | `"[]"` |

### 2. Debug-only network tracing (core/network)

`core/network/CallTraceEventListener.kt` — an OkHttp `EventListener` installed in `NetworkModule` behind
`if (BuildConfig.DEBUG) eventListener(callTrace)`. It logs every phase with elapsed ms
(`callStart → dnsStart/End → connectStart/End → secureConnectStart/End → requestHeadersEnd →
responseHeadersStart/End → callEnd | callFailed`). Reason it exists: `HttpLoggingInterceptor` prints only
two lines, so a **stalled** call prints nothing at all and can't be diagnosed. The last line printed pins the
stall to a phase. Logs go through `Logger` (Timber, debug-only, redacts tokens).

### 3. Chapter Wise Report — 3-screen flow (feature/studentreport/chapter) ← the main work

Entry point: **Student Reports hub → "Chapter Wise Report" tile** (`StudentReportActivity`, previously a
"coming soon" snackbar).

**Screen 1 — Chapter Wise Report (filter form)** → `ChapterReportActivity` / `ChapterReportViewModel`
- On entry: `GET report/dropdown?accesstoken&userid` → standards → subjects → book types (all nested in one
  response, so Class → Subject → Book Type cascade needs no further calls).
- Choosing a Book Type completes the triple, which fires `POST getChapterlist`
  (`accesstoken, standard_id, userid, subject_id, book_type_id`) for the Chapter field.
- Picking a class clears subject/book type/chapter; picking a subject clears book type/chapter.
- Four `ListPopupWindow` dropdowns; spinner shown inside the Class and Chapter boxes while their calls run.
- `canSearch` (MediatorLiveData) is true only when all four are chosen — **Search is disabled until then**,
  so there is no submit-time validation.
- Search → `ChapterOverviewActivity` with extras `standard_id, subject_id, book_type_id, chapter_id`.

**Screen 2 — Chapter Wise Overview (summary)** → `ChapterOverviewActivity` / `ChapterOverviewViewModel`
- `GET report/overviewed?accesstoken&userid&standard_id&subject_id&chapter_id&book_type_id`, fetched once on
  entry (ids read from extras via `SavedStateHandle`).
- Header card: Class = `standard_name`, Chapter = `subject_name` (API already formats it as
  "Subject - Chapter"). Then "Overall Summary" as three rows of paired cards:
  Total Students / Total Subchapters (padded to 2 digits, "08"), Test Attempted (+bar) / Class Average
  (**no bar**, plain "80%"), Flipbook Viewed (+bar) / Video watched (+bar).
- **Bars are driven only by the `*_percentage` fields**, never recomputed from the "24/32 Students" text;
  percentages are clamped 0..100 in the mapper. The count strings are displayed verbatim.
- The bottom button appears only on success and forwards `standard_id, subject_id, chapter_id`.

**Screen 3 — Student Report** → `ChapterStudentReportActivity` / `ChapterStudentReportViewModel` /
`SubChapterReportAdapter`
- On entry: `POST report/studentlist` body `{accesstoken, standard_id, subject_id, chapter_id, userid}`
  → `class_name`, `subject_name`, `student_list`.
- On success it **auto-selects `students.first()`** and immediately fires
  `GET report/subChapter?accesstoken&userid&student_id`.
- **Every student change in the dropdown re-hits `report/subChapter`** (`selectStudent()` → `fetchReport()`);
  re-picking the already-selected student is a deliberate no-op.
- The student list owns the whole-screen state (spinner/error/content); the subchapter card has its own
  smaller state, so switching student swaps only the rows and never tears down the header or picker.
- Rows: number badge + subchapter name + 3 status tiles (flipbook / story video / take test).
  `ActivityStatus.from(code)` treats **only an explicit `1` as COMPLETE** — null/unknown reads as incomplete.
  **Same icon for both states, only the colour changes**: green icon on light green tile (complete),
  red on light red (incomplete). Each tile also sets a contentDescription like "Flipbook: Complete", since
  colour alone is invisible to screen readers.
- Rows are **read-only**; the dropdown is the only control.

`ChapterStudentReportViewModel.loadStudents()` deliberately does NOT use `launchRequest` (the success →
select-first → fetch-report chain must happen in one coroutine) but does use `storePending`/`clearPending`,
so retry behaviour is identical. The per-student report uses `launchRequest` keyed
`"subchapter_report:<studentId>"` so switching students never clobbers another's pending retry.

## API contracts implemented (all live, verified against staging where noted)

```
GET  report/dropdown      ?accesstoken&userid
     -> { standard_list: [ { standard_name, standard_id, section,
                             subjects: [ { subject_id, pre_subject_id, subject_name,
                                           book_types: [ { book_type_id, book_type_name } ] } ] } ] }

POST getChapterlist       { accesstoken, standard_id, userid, subject_id, book_type_id }
     -> { chaptersList: [ { chapter_name, chapter_id } ] }

GET  report/overviewed    ?accesstoken&userid&standard_id&subject_id&chapter_id&book_type_id
     -> { standard_name, subject_name, total_students, total_subchapters,
          test_attempted, test_attempted_percentage, class_average,
          flipbook_attempted, flipbook_attempted_percentage,
          video_attempted, video_attempted_percentage }

POST report/studentlist   { accesstoken, standard_id, subject_id, chapter_id, userid }
     -> { class_name, subject_name, student_list: [ { student_name, student_id } ] }

GET  report/subChapter    ?accesstoken&userid&student_id
     -> { reports: [ { subchapter_number, subchapter_name,
                       storyVideos_status, flipBook_status, takeTest_status } ] }   // 0=incomplete, 1=complete
```

## Files added/changed in the previous session

**New feature package** `feature/studentreport/chapter/`:
```
data/ChapterReportApi.kt              all 5 endpoints above
data/ChapterReportRepository.kt       mock branch + token/userid guard + commonApiCall for each
data/dto/ChapterReportDto.kt          ReportDropdownResponseDto, ReportStandardDto, ReportSubjectDto,
                                      ReportBookTypeDto, ReportChapterList{Request,Response}Dto, ReportChapterDto
data/dto/ChapterOverviewDto.kt        ChapterOverviewResponseDto
data/dto/StudentReportDto.kt          StudentListRequestDto, StudentListResponseDto, ReportStudentDto,
                                      SubChapterReportResponseDto, SubChapterReportDto
data/mapper/ChapterReportMapper.kt    toReportStandards / toReportChapters / toChapterOverview /
                                      toStudentListData / toSubChapterReports
domain/model/ChapterReportModels.kt   ReportStandard, ReportSubject, ReportBookType, ReportChapter
domain/model/ChapterOverview.kt       ChapterOverview, ProgressMetric
domain/model/StudentReportModels.kt   ReportStudent, StudentListData, ActivityStatus, SubChapterReport
di/ChapterReportModule.kt             provides ChapterReportApi from @Named("AppServices") Retrofit
ui/ChapterReportActivity.kt + ChapterReportViewModel.kt
ui/ChapterOverviewActivity.kt + ChapterOverviewViewModel.kt
ui/ChapterStudentReportActivity.kt + ChapterStudentReportViewModel.kt + SubChapterReportAdapter.kt
```

**Resources**: `layout/activity_chapter_report.xml`, `layout/activity_chapter_overview.xml`,
`layout/activity_chapter_student_report.xml`, `layout/item_subchapter_report.xml`;
`drawable/bg_cr_{toolbar,field,search}.xml`, `color/cr_search_text.xml`,
`drawable/bg_co_{header,swatch_class,swatch_chapter,card_*}.xml`, `drawable/progress_co_{test,flipbook,video}.xml`,
`drawable/bg_sr_{card,number,status_tile}.xml`, `drawable/ic_sr_{flipbook,video,test}.xml`;
`values/colors.xml` (`cr_*`, `co_*`, `sr_*` blocks), `values/strings.xml` (`cr_*`, `co_*`, `sr_*` blocks),
`values/styles.xml` (`CrField*`, `CoHeader*`, `CoCard*`, `SrStatusIcon`).

**Edited**: `AndroidManifest.xml` (3 new activities), `StudentReportActivity` (tile now launches
`ChapterReportActivity`), `core/mock/MockJson.kt` (`REPORT_DROPDOWN`, `REPORT_OVERVIEW`,
`REPORT_STUDENT_LIST`, `REPORT_SUBCHAPTER`), `di/NetworkModule.kt` (event listener),
`feature/sendnotification/*` (type param).

## Decisions taken (don't silently reverse these)

1. **The chapter report feature owns its own copy of the `getChapterlist` DTOs** rather than importing
   `feature/homework`'s. Rationale: no feature's data layer depends on another's anywhere in this app.
2. **Search disabled until complete** instead of validate-on-submit (each field only opens when its parent
   is chosen, so there is nothing to validate).
3. **Bars from `*_percentage` only**; count strings displayed verbatim, not parsed.
4. **`type` collapses to 0** when every student is hand-picked (user's explicit choice).
5. **Same status glyph, colour-only change** on the Student Report rows (user's explicit choice).

## Known issues / things to verify against staging

- **`report/overviewed` + `userid`**: the user's original spec for this endpoint listed only accesstoken and
  the four ids. `userid` was added afterwards for consistency with every other endpoint. **If the backend
  validates params strictly and 400s on unknown ones, remove `@Query("userid")` from
  `ChapterReportApi.getOverview` and the `userId` read in `ChapterReportRepository.getOverview`.**
- **Plural vs singular JSON key**: `report/dropdown` sends `"book_types"`, while `feature/homework`'s
  `homework/dropdown-data` DTO maps `"book_type"` (singular). The chapter DTO accepts BOTH via
  `@SerializedName(value = "book_types", alternate = ["book_type"])`. **`feature/homework` was NOT changed —
  if that endpoint also returns `book_types`, the Homework form has the identical silent bug** (Gson leaves
  the list null, every subject looks like it has no book types). Worth checking against a real response.
- `subchapter_number` arrives padded with a leading space (`" 2.1"`); the mapper trims it.
- `report/subChapter` takes no chapter id — the backend resolves the chapter from the student. If a student
  can appear in several chapters, this is worth a server-side sanity check.
- The user reported requests appearing to hang with no response line in logcat; `CallTraceEventListener` was
  added to diagnose it and the root cause was **not** confirmed before the session ended. The staging host
  itself answers fine from the public internet, so suspicion is on the device/emulator network path (or a
  device clock far enough off to break TLS — the emulator clock reads 2026).

## What's next

The user was going to continue building further flows. Nothing in the chapter report flow is left stubbed:
all three screens are wired end to end. Ask the user which flow to build next, and get the endpoint,
request/response JSON and the design before starting.

Please confirm you've read the relevant files before making changes, and ask if anything is unclear.
