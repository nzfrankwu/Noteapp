# Handoff: where things stand

_Last updated: 3 Dec 2026 (branch `polish-1.3` from `main`: picture hold is finger-only, and letting a picked picture go returns to the previous tool). Keep this file current (see CLAUDE.md, "Session handoff notes")._

## Right now

- **Branch `polish-1.3` (3 Dec, working together):** the user asked: (1) only a finger hold picks a picture/text box (the pen's hold triggered it when they meant press-hard erase); (2) when a picked picture is let go (tap off with finger or pen, Delete, Cut…), go back to the tool in use before (and the T mode), not stay on the lasso. Done in `NotebookCanvas` (`EditorViewState.pickedFrom`, restore effect; a pen touch off a picked picture only lets it go, no lasso loop) + `domain/ink/PicturePick` (unit-tested); screen test `NotebookEditorTest.holdingAFingerOnAPicture_picksIt_andTappingOff_goesBackToThePen`. **On the tablet (release build of `f28836a`, 3 Dec; snapshots `backups/tablet-2026-12-03-before-pictures/` (with files) and `after-pictures`, compare PASS)**, waiting for the user to try it. Not merged, no release yet (would be 1.3, versionCode 4).

- **Repo tidied (19 Nov, the user asked):** planning notes moved to `docs/` (`HANDOFF.md`, `IDEA.md`, `ISSUES.md`), phase plans to `docs/phases/`, old local reports to `docs/reports/`, and `CLAUDE.md` to `.claude/CLAUDE.md`. The top folder holds only the README, `app/`, `site/` and the Gradle files. Code comments still name `PHASE-7.md` etc. by file name; that's fine.

- **Phase 7 (Polish) is planned: `PHASE-7.md`, branch `phase-7`** (from `main`). 7.0–7.10 are done (7.8–7.10 after the user's OK, 18 Nov; then "hands off, do what you have to"). **Mode: hands-off since 18 Nov** (the user said "start, hands off mode"): build, test, commit and push every step; leave what needs the user (7.8's new search screen layout, ML Kit at 7.10, pen widths 7.12, the tablet 7.13) in REPORT.md / ISSUES.md.
  - Decided 17 Nov: search over names, tasks, PDF text, text boxes **and handwriting** (ML Kit, English only; still ask before adding the library at 7.10); **custom tags dropped, Submitted merged into Done** (IDEA.md §2.3/§3.3 updated); new settings: reminder times, course colours, default paper, light/dark; plus the Phase 6 review leftovers and the editor speed leftovers. Version history stays "later".
  - **Database is v8 now (7.1, 18 Nov):** statuses `submitted` → `done`, `courses.color`. The tablet is still v7: installing a Phase 7 build upgrades it (snapshot first, with the user's OK). `screenshots/app-v7.apk` is the v7 build; `screenshots/upgrade_v8.sh` + `compare_dbs.py <before> <after> --v8` is the real upgrade check.
- **Phases 1–6 are merged into `main`** (Phase 6 on 17 Nov, `c4b9e7a`). History in `PHASE-1.md` … `PHASE-6.md` and `ISSUES.md`.
- **Phase 6 (backup) is finished and merged.** Plan, the user's decisions and per-step notes: `PHASE-6.md`.
  - **Done and checked on the emulator with a real Google account (17 Nov):** 6.1–6.13. Connect, automatic backup, Back up now, restore round trip from Drive (compare PASS), PDF copies, Word → PDF. Details per step in `PHASE-6.md`.
  - **Google Cloud project "Noteapp": sign-in published** (17 Nov). One Android client is enough: debug and release are both signed with the release key.
  - The emulator has the user's spare Google account signed in, but Noteapp's access to it was taken back (Disconnect on the tablet, 17 Nov): reconnecting there needs the user's OK on Google's screen. Only made-up test data is on the emulator.
  - `play-services-auth` 22.0.0 is in (the user approved it). No database change in Phase 6 (still v7).
  - Tests at the end of the phase: **574 unit tests and the full emulator suite (310) pass** (17 Nov, after the review fixes). Test gotcha: `am instrument` force-stops the app, which cancels its WorkManager jobs until the app is opened again; tests that change app settings must reset them (the suite reinstalls without wiping data).
- **Running emulator tests with the tablet plugged in:** set `ANDROID_SERIAL=emulator-5554`, or `connectedDebugAndroidTest` also runs (and reinstalls the app) on the tablet. `connectedDebugAndroidTest` **uninstalls the app afterwards** (emulator data gone; rerun `screenshots/p4setup.sh`).
- **The tablet runs the Phase 7 build** (`d6ea79a`, 18 Nov; snapshot `backups/tablet-2026-11-18-before-v8/` with files; compare PASS), database **version 8**, connected to the user's main Google account. Never install a build older than v8 on it (Room can't downgrade). On first open it reads every page for search in the background, and downloads the handwriting model on Wi-Fi.

## Phase 7 code map (search)

- `data/SearchIndex.kt` (names and tasks, snippets), `ui/search/SearchScreen.kt` (`SearchViewModel`, `SearchRoute(notebookId?)`)
- `data/search/NoteTextStore.kt` (`databases/search.db`, a cache, never backed up), `NoteTextIndexer.kt` (run by `NoteAppApplication.keepSearchInStep`), `Handwriting.kt` (ML Kit, `…vision.digitalink.recognition` package), `domain/ink/HandwritingLines.kt`
- **Handwriting didn't work on the tablet (18 Nov):** the model was there, but the first pages read were the debug test-writing pages. Fixed (newest pages first, line grouping, progress line) and installed on the tablet (`efac370`, compare PASS). Check tools: `search.db` counts via run-as, and `screenshots/stroke_kinds.py <notebooks.tar> <search.db>` (test vs real pages, timings only). Never print the user's note text.
- **The tablet runs a FRESH install of the 1.2 release (`92694f0`, 19 Nov): its notes were wiped on the user's request** ("clear everything so I'll be like a new user"; confirmed after being told it deletes 10 notebooks / 261 pages / 124 tasks). A full copy from just before is in `backups/tablet-2026-11-19-before-fresh-start/` (with `notebooks.tar`); the user's Google Drive backup wasn't touched. Canvas is signed out and Drive is disconnected there now. Gotcha: ColorOS refuses `adb shell pm clear` (CLEAR_APP_USER_DATA); `adb uninstall` + `install` works. After a reinstall the app may open on the last screen of the old task (Settings); Back shows Home.
- **No Google Play (the user, 19 Nov):** GitHub releases + the Pages site only. Don't plan Play-only work (photo picker swap, store listing) unless they bring it back.
- **1.2 (19 Nov, the user: "do the work you can do now … update everything github … call it a day"):** search marks the found handwriting line / text box (`domain/ink/FoundMarks`, `EditorViewState.found`, `NotebookPane.markLine`/`showMark`; the handwriting spot is now the bare line, not padded); turned ellipses stay editable (`Shape.Ellipse.angle`, `Shapes.turnedEllipse`); Home strip "banner-restored" after a restore (`BackupManager.restoreNote`). versionCode 3. **Released on GitHub as "Noteapp 1.2"** (tag `v1.2` = `92694f0` on `main`, asset `Noteapp-1.2.apk`, Latest; website updated). Not installed on the tablet (the tablet has `5f1ea7a`, 1.1 + icon). **Full emulator suite run afterwards (19 Nov): 345 tests, all pass** (incl. the new `HomeScreenTest.aFinishedRestore_isShownOnHome_untilDismissed`).
- **Website redesigned (19 Nov, the user asked; published to `gh-pages`):** hero, four feature sections with screenshots (`site/img/*.webp`, light + dark Home/timeline via `<picture>`), install steps; README shows four screenshots. Screenshots are emulator-only with fake data: `screenshots/hand.py` (stylus "handwriting" font), `page_demo.py` (fills a lined page), `make_lecture_pdf.py` (made-up handout). Gotchas: headless Edge can't render below ~500 px wide (check phone width in the browser pane with `.claude/launch.json` "site", git-ignored); a lasso only deletes strokes fully inside it, so clear a page with a loop around the whole page.
- **App icon (19 Nov, the user picked it):** note 8% bigger, centred by eye then 2.5 units right (`ic_launcher_foreground`/`monochrome` group transform; `site/logo.svg` + PNGs match). Not in a GitHub release and not merged into `main` yet (the README logo on GitHub updates with the merge).
- **GitHub release "Noteapp 1.1" published (19 Nov, the user said yes):** tag `v1.1` = `a92bfb7`; **merged into `main` (19 Nov, the user's OK; `412823c`)**, so GitHub's front page shows the tidy layout, asset `Noteapp-1.1.apk`, same signing cert as 1.0, marked Latest. Next release after 1.2: versionCode 4.
- **Phase 7 merged into `main` (19 Nov, the user's OK; `dce9a2c`)**, README on the front page. **GitHub release "Noteapp 1.0" published** (tag `v1.0` = `dce9a2c`, asset `Noteapp-1.0.apk`, signed with the release key): https://github.com/nzfrankwu/Noteapp/releases/tag/v1.0
- **Next release:** bump `versionCode` (and `versionName`) in `app/build.gradle.kts`, `gradlew.bat assembleRelease`, then `& 'C:\Program Files\GitHub CLI\gh.exe' release create vX.Y <apk> --target main --title ... --notes-file ...` (gh is signed in as the user; not on the shells' PATH, use the full path).
- **Hands-off fixes (19 Nov, the user: "hand off mode, just do any other fixes and optimisations"):** press-hard erase only near a stroke's start (`PressureErase.MAX_TRAVEL`), finger drags shape points, `saveNow` returns the save in flight, search keeps handwritten words 10 s, Home's Recently deleted row with no folders, release APK 38 MB (no 32-bit x86 native code), RecentlyDeletedTest clock fixed (it broke once the date passed 17 Nov). On the tablet and released as 1.1. Gotcha: after a long day the emulator got so slow that tests crashed; `adb emu kill` and a cold start fixed it.
- **Waiting on the user:** trying shapes and press-hard on the tablet; Play Store decisions (ISSUES.md Open questions: account, 12-tester closed test, photo permission, name, developer verification).
- **Launch prep (18 Nov):** the user says it's ready to launch. Review of everything since `c37fba6` done (7 of 8 fixed, see ISSUES.md Done); release APK and app bundle (`bundleRelease`) build. Waiting on the user: merge into `main`, privacy page, Play Console account, the photo permission decision, the name (ISSUES.md Open questions).
- **7.12 pen widths done (18 Nov, on the tablet; waiting for the user to try them):** new ink keys `pen-pressure-mid-v2` and `pen-pressure-full-v2` (stronger pressure response); Medium/Full write with them, old strokes keep v1. Never change their numbers now that they may be used: a new look needs a new key.
- **Find-in-notebook jump fix + handwriting progress line (`a24bc83`):** on the tablet; waiting for the user to try it (jump from a late page to an early handwritten match; the blue "read N of M pages" line).
- **Snapshots with release on the tablet:** release isn't debuggable, so `tablet_snapshot.sh` (run-as) fails. Workaround: install the **debug build of the new commit** but don't open it (installing runs no app code), snapshot, open it, snapshot again, compare, then install release. Or install the debug build of the same commit first (same key, so `install -r` keeps the data; never an older database version), snapshot, then install the new build, snapshot again, compare, and reinstall release. `screenshots/release_smoke.sh` walks the main screens of a release build on the emulator (make data with the debug build first).
- **Messy handwriting:** up to 5 readings per line (`hand_alt`), `domain/FuzzyWords` (handwriting only), line above as ML Kit context. Store is v3.
- **ML Kit's model lives in the app's data:** every `connectedDebugAndroidTest` run uninstalls the app, so the ~20 MB model downloads again on first use.
- Opening at a hit: `NotebookRoute.find` → `LocalOpenAtFind` → `NotebookPane.showFound`; editor ⋮ "Find in this notebook" via `LocalFindInNotebook`

## Phase 6 code map (`app/src/main/java/com/nzfrankwu/noteapp/`)

- `data/StorageLock.kt`: `pages` (page saves) and `backup` (export/restore/purge/clean-up; the Drive run only for its snapshot, PDF copies per notebook). Never take `pages` then `backup`. During a Drive upload, `data/backup/BackupPins` protects the notebooks it reads in place (7.2).
- **Android refuses hard links in app storage** (SELinux): don't try `Files.createLink` there.
- `data/backup/`:
  - `BackupPaths` (what's in a backup; Canvas never), `BackupManifest` (+ `Md5`), `DatabaseCheck`, `LocalSnapshot`, `ZipBackup` (+ `StagedSet.verify`), `RestoreSwap` (two-phase swap at start-up), `BackupManager` (export/import/Drive restore UI state), `MaintenanceWorker`
- `data/backup/drive/`:
  - `DriveClient` (+ `DriveApi`, `DriveTokens`, `DriveException`): Drive v3 over OkHttp
  - `DriveBackup` (+ `Retention`): `Noteapp/Backup/blobs/<md5>` + `snapshots/<time>.json` written last; restore download. **An app with no notebooks never backs up over an existing backup.**
  - `GoogleAuth` (Play Services AuthorizationClient, `drive.file`), `DriveSettings` (`backup_settings` DataStore, never backed up), `DriveStatus` (+ `DriveText`, `DriveBackupRunner`), `BackupWorker` (soon/daily/now), `DriveConnection` (Settings controller)
  - `PdfCopies` + `AppPdfSource` (`Noteapp/Notes (PDF)/…`), `OfficeConvert` (`Noteapp/Converting/`, deleted straight away)
- UI: `ui/settings/BackupSection.kt` + `DriveBackupBlock.kt`, `ui/deleted/RecentlyDeletedScreen.kt`, Home strips `banner-backup` and "Recently deleted (N)", folder ＋ → "Import PDF, Word or PowerPoint".
- `NoteAppApplication.onCreate`: `restoreSwap.finishPending()` first; then `driveConnection.keepBackingUp(databaseChanges())`.
- Tests: `test/.../data/backup/drive/` (`FakeDrive` is the in-memory Drive), `androidTest/.../ui/DriveBackupScreenTest.kt`, `data/AppPdfSourceTest.kt`.

## Next steps (in order)

1. **Hands-off run stopped (18 Nov) after 7.7; see `REPORT.md` (git-ignored) and ISSUES.md "Open questions".** Search is complete (7.8–7.10) and the end-of-phase code review is done (9 of 10 fixed, PHASE-7.md). Left: 7.11 (needs tablet measurements), 7.12 (pen widths: user tries the pens), 7.13 (tablet install: user's OK), then merge into `main` (user's OK). Still waiting on the user for: publishing the privacy page change, 7.11 (skipped: needs the tablet to measure), pen widths (7.12), tablet install (7.13). Next: whichever the user OKs first; 7.8 → 7.9 → 7.10 are in order. (hands-off order; 7.8–7.10, 7.12, 7.13 need the user).
3. **Still-unreported tablet checks** (ask when convenient):
   - a reminder arriving with the app swiped away (ColorOS)
   - "Last synced" moving on its own
   - whether **Open in Canvas** opens the Canvas Student app or the Chrome tab
   - whether writing in a text box with the OPPO Pencil turns into typed text
   - pen widths (F22): ask the user to try the pens before step 7.12

## Phase 4–5 code map

- **Phase 4 (links, bookmarks, PDF text):**
  - `data/db/TaskLinks.kt`, `LinkDao.kt`: the tables
  - `data/LinkRepository.kt`, `data/LinkChoices.kt`: the pickers' lists, and FB3's `filter`
  - `data/PdfText.kt`: PDF words
  - `domain/Bookmarks.kt`, `domain/PdfCoords.kt`, `domain/ink/TextSelection.kt`
  - `ui/task/LinkNotebookSheet.kt`, `BookmarksSection.kt`
  - `ui/components/Pickers.kt`, `TaskCard.kt` (`LocalTaskNotebooks`)
  - `ui/notebook/`: `NotebookLinks.kt`; `TaskLinkViews.kt` (the chip, task picker and `TaskSearch`); `BookmarkSheet.kt`; `IconMenu.kt` (`IconMenuButton`)
  - `PageStrip.focus`: opening at a bookmark
- **Phase 5 (text boxes, bookmark pen, split view):**
  - `domain/ink/InkText.kt` and `PageInkCodec.kt` (format 3), `data/TextBoxLayout.kt` (font = PdfBox's Liberation Sans asset), `ui/notebook/TextBoxEditing.kt`
  - `domain/ink/BookmarkPen.kt` (`MIGRATION_6_7`: `task_bookmarks.image`)
  - `ui/notebook/NotebookPane.kt` (`PaneState`, one notebook's pages); `NotebookScreen.kt`'s `NotebookEditor` (the shared top bar, toolbar, sheets)
  - `ui/notebook/NotebookWorkspace.kt` (split view, divider, drag-and-drop; in `entry<NotebookRoute>`), `RecentPanel.kt`, `EditorClipboard.kt`
  - `domain/SplitLayout.kt` (divider rules, `dropTarget`, `RecentNotebooks`)
  - `data/ViewSettings.kt` (`EditorViewStore`: the recent list, split mode and ratio)
  - `ui/components/OpenLink.kt` (`openInCanvas`)

## Tablet database safety copy

- **Backups** (git-ignored, local only, personal Canvas names but no secrets; never commit):
  - `backups/tablet-2026-11-17-before-v7/`: just before the v6 → v7 upgrade, with the page files
  - `…-before-fb2/`, `…-before-fb3/`, `…-before-fb4/`, `…-before-review2/`: later installs, with the page files
  - older ones (v2–v6) too
- **How:** `screenshots/tablet_snapshot.sh <dir> [with-files]`, then `python screenshots/compare_dbs.py <before> <after>`. Ask the user before touching the tablet.
- **Never install an older build than the tablet has** (now database v7): Room can't downgrade, so the app would crash at start. Data stays safe, and a current build fixes it.

## Waiting on the user

- **Step 6.6 needs the user** (Google Cloud project with their login, test account on the emulator). Steps 6.1–6.5 don't.
- **Their Canvas sign-in on the tablet works** (go/no-go passed 15 Nov). Their real courses and assignments are on the tablet.

## Decisions to remember

- **The app name** is spelled "Noteapp". The app ID `com.nzfrankwu.noteapp` never changes.
- **Tasks:**
  - **Statuses (Phase 7):** Submitted merged into Done; Canvas auto-status sets Done. No custom tags.
  - Tasks belong to courses; folders link to at most one course.
  - Overdue comes only from the real due date.
  - A due date without a time means 11:59 pm; a target date without a time means 9:00 am.
- **Canvas is read-only (GET only).** Canvas tasks can't be deleted unless removed from Canvas. Auto-status only moves forward, once per new submission.
- **Phase 1b:**
  - **Course colours:** "next free colour" (the user's choice).
    - Courses are sorted by `created_at` (ties by code), and the nth course gets colour n mod 7 (`CourseColorKey.slotsInOrder`).
    - `MainActivity` feeds the course list into `NoteAppTheme(courses = …)`. Codes not yet saved fall back to a fixed hash.
    - The palette order alternates hues, so reordering it recolours courses. Red, orange and amber are kept out.
  - **Days left:**
    - amber for "Due today" up to "2 days left"
    - a task due earlier today says "Was due today" (red)
    - the Overdue badge stays alongside "N days overdue"
  - **"Available from" (B.3):**
    - `Task.availableAt` is Canvas's `unlock_at` (not `lock_at`), Canvas-owned and refreshed on every sync.
    - It's null for your own tasks and for Canvas assignments without an unlock date. The timeline then uses `createdAt` (for Canvas tasks, when Noteapp first imported them).
  - The calendar weeks run Monday to Sunday.
  - **Archiving (B.8):**
    - `courses.archived_at`
    - Home uses `observeActiveWithCourse()`; a course folder uses `observeAllWithCourse()`
    - Course filters list current courses only, and a filter left on a since-archived course resets to all
    - The task form's course picker shows current courses plus the task's own course
    - Reminders skip archived courses' tasks (`ReminderScheduler.apply`, plus a re-check in `ReminderReceiver`)
    - Course colours still count archived courses, so colours never shift

- **Phase 2 (15 Nov):** the main choices are listed at the top of `PHASE-2.md`. In short:
  - Jetpack Ink for drawing; pages side by side (like Notein)
  - notebooks and subfolders above the tasks in a folder
  - subfolders inherit the course, any depth
  - strokes in one file per page; Room v4 for the structure
  - pen button toggles lasso, press hard to erase, double-tap to fit (default fit height)
  - lasso moved from Phase 5 into Phase 2 (IDEA.md updated with the user's OK)

## Code map (app/src/main/java/com/nzfrankwu/noteapp/)

| Folder | What's in it |
|---|---|
| `data/db/` | Room database **v8** (`TaskNotebookLink`, `TaskBookmark`, `LinkDao` in `TaskLinks.kt`/`LinkDao.kt`) (pages: `width`, `height`, `pdf_file`, `pdf_page`): `Course` (+`archivedAt`), `Folder` (+`parentId`), `Task` (+`availableAt`), `Notebook`, `Page`, DAOs, `FolderPlace`, `Migrations.kt` (`MIGRATION_1_2` … `MIGRATION_5_6`) |
| `data/` | Repositories (`FolderRepository`, `TaskRepository`, `NotebookRepository`), `NotebookFiles` (page files), `Thumbnails`, `InkSettings` / `CanvasSettings` / `ViewSettings` (DataStore), `QuickAdd` |
| `domain/ink/` | Plain-Kotlin handwriting logic: `InkStroke`, `PageInkCodec` (file format), `NotebookInk` (undo/redo), `InkGeometry` (eraser, lasso), `PageStrip` (fit/zoom), `EditorTools` (tools, palette, pen button, press-hard, straighten, smoothing) |
| `ui/notebook/` | The editor: `NotebookScreen`, `NotebookCanvas` (drawing, gestures, lasso), `InkToolbar`, `InkBrushes` (our strokes ↔ Jetpack Ink), `NotebookViewModel` (loading, saving) |
| `domain/` | Plain-Kotlin rules: `DaysLeft`, `CourseColorKey`, `TaskRules` (overdue, Due soon sections, default times), `Reminders`, `CourseCodes`, `Links`, `SharedLink`, `DateText` |
| `canvas/` | `CanvasClient` (GET only), `CanvasParser`, `CanvasMerge`, `CanvasSync`, `CanvasSyncRunner`, `CanvasSyncWorker`, `CanvasAccount` (sign-in and out), `FakeCanvas` (debug; most assignments have "available from" dates) |
| `reminders/` | Alarm scheduling and receivers |
| `ui/` | `NoteAppRoot` (Navigation 3), with screens in `home/`, `folder/`, `task/`, `settings/`, `canvas/`; reusable parts in `components/` (incl. `CourseTag`, `DaysLeftText`); all styling in `theme/` (`Color`, `Shape`, `Dimens`, `StatusColors`, `CourseColors`, `Type`) |

`AppContainer.kt` creates everything (manual dependency injection), and `NoteAppApplication` re-plans reminders and keeps the background sync scheduled.

## Gotchas (save yourself time)

- **Light/dark (7.6):** screens read `LocalDarkTheme.current` (from `NoteAppTheme`), never `isSystemInDarkTheme()`, or the Settings choice is ignored there.

- **Shells:**
  - In PowerShell, run Gradle as `.\gradlew.bat …`.
  - In Git Bash, put `export MSYS_NO_PATHCONV=1` before `adb shell` commands that use device paths like `/sdcard/...`.
  - **adb isn't on the Git Bash PATH:** use `/c/Users/hiimf/AppData/Local/Android/Sdk/platform-tools/adb.exe`.
- **Emulator tests:** `$env:ANDROID_SERIAL = "emulator-5554"` before `connectedDebugAndroidTest`, so tests never run on the tablet.
  - That run **uninstalls and reinstalls the app on the emulator**, which wipes its data. Recreate sample data before taking screenshots: Settings → "Use fake Canvas (debug)", then Home → "Link courses" → "Create folder" ×3.
  - One test class only: add `"-Pandroid.testInstrumentationRunnerArguments.class=<full class name>"`.
  - Results are in `app/build/outputs/androidTest-results/connected/debug/*.xml`. Gradle `-q` prints nothing on success.
- **Tablet snapshot script:** `tablet_snapshot.sh <dir> [with-files]` (force-stop, copy db/-wal/-shm via run-as, md5 of every notebook file, optional tar of `files/notebooks`); saved in `screenshots/tablet_snapshot.sh` (finds the tablet by model OPD2405). Compare with `python screenshots/compare_dbs.py <before> <after>` (counts only). Ask the user before running it.
- **Tablet:** if `adb devices` doesn't list it, run `adb kill-server` then `adb start-server`. Install with `adb -s <tablet serial> install -r app/build/outputs/apk/release/app-release.apk` (`gradlew.bat assembleRelease`; the tablet runs release since 18 Nov; debug and release share the key, so either installs over the other). Check the serial with `adb devices -l`; it's the OPD2405.
- **Emulator stylus handwriting is off** (`settings put secure stylus_handwriting_enabled 0`). Its "Try out your stylus" tutorial swallowed scripted typing.
- **To tap UI by text in scripts:**
  - `uiautomator dump`, pull the XML, find the node's bounds, then `input tap`.
  - Windows Python can't read `/tmp`, so pull the dump into a Windows path (use `cygpath -w`).
  - Matching is by substring, so "Edit" also hits "Tap Edit to add some". Use the exact content description (e.g. "Edit task").
  - Type text with `input text "Word%sword"` (`%s` = space).
- **Reading the emulator app's database:** `adb exec-out run-as com.nzfrankwu.noteapp cat databases/noteapp.db > file` (plus `-wal` and `-shm`), then open a copy with Python's `sqlite3`. This works because debug builds are debuggable. Emulator only, unless the user agrees.
- **Emulator sample data:** `bash <scratchpad>/setup.sh`-style script: install, Settings → fake Canvas, Link courses → Create folder ×3 (scratchpad scripts may be gone in a new session; rewrite with the tap-by-text pattern).
- **Home remembers the last tab** (DataStore survives emulator test reinstalls): tests that open the real app must tap `home-tab-overview` first (see `NavigationTest`).
- **Testing an app upgrade for real:**
  - keep the old build's APK
  - install it on the emulator and add data
  - snapshot the database
  - `install -r` the new build
  - compare the databases
- **Pinned versions:**
  - `kotlinx.serialization` is at 1.9.0 (the newest for Kotlin 2.2, which comes with AGP 9.5.1). It must stay at or above Room's needs, or `MigrationTest` crashes.
  - Libraries built for Kotlin 2.3+ won't fit until Kotlin is upgraded.
- **`screenshots/p4demo.sh`** rebuilds the Phase 4 demo data: `lecture7.pdf` imported and linked to Assignment 3.
- **Real upgrade test v5 → v6 (4.1):** `screenshots/upgrade_v6.sh <Windows path of screenshots/app-v5.apk>` (the v5 APK built from `main` is kept there).
- **Real upgrade test, scripted (3.1):** `screenshots/upgrade_v5.sh <old APK as a Windows path>` installs the old build, makes sample data and a 51-page notebook, snapshots, installs the new build, snapshots again; then `python compare_dbs.py upgrade-v5/before upgrade-v5/after` compares every row and the page files' md5s. Pass the APK as `C:\...`: the script sets `MSYS_NO_PATHCONV=1`, so adb can't read `/c/...` paths.
- **The pen layer is ours now (F30):** `ui/notebook/WetInkLayer.kt` replaces Ink's Compose `InProgressStrokes`; finished strokes are removed by `InkHandoff` after the page layer draws them (`drawStrokes` calls `handoff.drawn`). Its counting lives in `domain/ink/HandoffBook` (unit-tested). Debugging timing: log in `onStrokesFinished` and in `drawStrokes`.
- **`folders.course_id` is unique:** subfolders store NULL there (they inherit the course through `parent_id`). Test data with a subfolder must use NULL.
- **Sharing into Noteapp on the emulator:** open a PDF from Files (Downloads) → "Open with" → Noteapp. For pictures: `adb shell pm grant com.nzfrankwu.noteapp android.permission.READ_MEDIA_IMAGES`, then `am start -a android.intent.action.SEND -t image/png --eu android.intent.extra.STREAM content://media/external/images/media/<id> -n com.nzfrankwu.noteapp/.MainActivity` (ids from `content query --uri content://media/external/images/media --projection _id:_display_name`). `am` can't send a URI list, so SEND_MULTIPLE is untested by script.
- **Multi-window on the emulator:** `adb shell am start --windowingMode 6 -n com.nzfrankwu.noteapp/.MainActivity` puts Noteapp's task in multi-window mode (not a neat split, but `isInMultiWindowMode` is true), which is enough to test the MediaProjection path. Android 16's prompt shows "Share entire screen" because we pass `createConfigForDefaultDisplay()`.
- **Compose `GraphicsLayer.toImageBitmap()` gives a HARDWARE bitmap:** `getPixel` crashes on it; copy it (`ScreenCapture.readable`).
- **Test pictures:** `screenshots/make_test_png.py out.png W H [--alpha]`; push to `/sdcard/Pictures/` and send `MEDIA_SCANNER_SCAN_FILE` so the Recent grid sees them. The emulator's photo permission dialog offers "Allow limited access / Allow all / Don't allow".
- **Test PDFs:** `screenshots/make_test_pdf.py out.pdf 100` writes a slide PDF with no libraries; push it to `/sdcard/Download/` and it shows in the system picker's Recent. Emulator tests make PDFs on the device with `android.graphics.pdf.PdfDocument` (`PdfImportTest`).
- **Heredocs:** a Python heredoc in the Bash tool failed with "unexpected EOF" twice for no clear reason; writing the script to a file with the Write tool always works.
- **Both the tablet and the emulator are often plugged in:** always set `ANDROID_SERIAL=emulator-5554` / `adb -s emulator-5554`.
- **Real upgrade test, old APK:** build `main` in a worktree (`git worktree add ../Noteapp-v3 main`, copy `local.properties`, `gradlew assembleDebug` there). Removing that worktree fails with "Filename too long"; delete it with `cmd /c rmdir /s /q` and `git worktree prune`.
- **After a deliberately broken migration test, rebuild** (`assembleDebug`) before installing: the broken-migration test leaves a broken APK in `app/build/outputs`.
- **`screenshots/p4setup.sh`** reinstalls, makes fake-Canvas sample data and opens a new notebook in Engineering Electromagnetics (every emulator test run wipes the app's data).
- **PdfBox's `PDFTextStripper.writeString`** gets a whole run of text (often a line), not one word: `PdfText` splits it into words itself.
- **Scripted finger hold-and-drag on the emulator:** `adb shell "input touchscreen motionevent DOWN x y; sleep 0.9; input touchscreen motionevent MOVE …; input touchscreen motionevent UP x y"` (one shell call). `screenshots/lecture7.pdf` (5 text slides) is in the emulator's Downloads.
- **`screenshots/results.py`** (run from the project folder) prints the last emulator test run's totals and failures.
- **Snackbar in a `LaunchedEffect(event)`:** clear the event only AFTER `showSnackbar` returns; clearing it first re-keys the effect and cancels the snackbar.
- **Helper scripts are saved in `screenshots/`** (git-ignored, this PC only): `ui.py` (tap by text or description), `setup.sh` (fake Canvas + 3 course folders), `perf_setup.sh` (install, set up, make a notebook, add 50 test pages), `framestats.py` (per-stage frame times). Run them from that folder with Git Bash and `PYTHONIOENCODING=utf-8`.
- **Measuring editor speed on the emulator:**
  - Per-stage frame times: `adb shell dumpsys gfxinfo com.nzfrankwu.noteapp framestats` (columns `DrawStart`, `SyncQueued`, `IssueDrawCommandsStart`, `SwapBuffers`, `FrameCompleted`); a small Python script summarised medians (rewrite if the scratchpad is gone).
  - Finger scroll: `adb shell input touchscreen swipe x1 y1 x2 y2 ms`. Double-tap: two `input touchscreen tap` about 0.12 s apart.
  - Give long emulator scripts a `timeout` per adb call and run them in the background: one was killed mid-way and its leftover Back presses left the app.
- **How the ink is drawn (2.12):** `NotebookCanvas` = desk and paper canvas → one `PageInkLayer` per page on screen → overlay canvas (lasso loop/box, eraser ring) → Jetpack Ink's wet layer. `PageInkLayer` splits a page's strokes into 32-stroke `InkChunk`s (`InkChunks.reconcile` reuses untouched chunks by object identity), each a `graphicsLayer` drawn once. Camera, lasso and `inkScale` live in `EditorViewState` and are read only in draw or layer blocks, so scrolling doesn't recompose.
- **Jetpack Ink gotchas:**
  - `CanvasStrokeRenderer.draw(canvas, stroke, matrix)` does NOT move the canvas: the matrix only tunes quality. `canvas.concat(matrix)` first.
  - The Compose `InProgressStrokes` takes a Compose `Matrix` (screen → desk), and draws every pointer nobody consumed. Our gesture layer consumes fingers in `PointerEventPass.Initial` (palm rejection) and stylus events for eraser/lasso.
  - Keep `InProgressStrokes`' inputs the same objects (`InkLayerInputs`), or it restarts and cancels the stroke being written.
  - Ink's own `encode`/`decode` use native code, which JVM unit tests can't load; we save with our own `PageInkCodec`.
  - Emulator stylus input: `adb shell input stylus swipe x1 y1 x2 y2 ms`, or `input stylus motionevent DOWN/MOVE/UP x y` (pressure is always 1.0 there).
  - Screen tests draw with "Draw with finger" on (`InkToolSettings(drawWithFinger = true)`), since test touches are fingers.
- **Pen button keys:** the OPPO Pencil 2's side button is a Bluetooth key (`KEY_F21`, Android 334), seen with `adb shell getevent -lt` (no device argument: it takes only one). Test it on the emulator with `adb shell input keyevent 334`.
- **Scripted pen holds on the emulator:** `input stylus motionevent MOVE` at the same spot isn't delivered again, so a held pen sends nothing; use `sleep 0.8` between MOVEs (the 40 ms hold watcher in `NotebookCanvas` handles it). Scripted `input touchscreen swipe` sends too few moves to fling: test flings with Compose tests (`NotebookEditorTest`).
- **Ink kinds (`InkTool`)**: PEN (stock pressure pen = pressure Full), PEN_STEADY / PEN_PRESSURE_LOW / PEN_PRESSURE_MID (F22, our round-tip brushes in `InkBrushes.roundPen`), HIGHLIGHTER (flat), HIGHLIGHTER_ROUND (F18). Highlighter opacity is the colour's alpha (opaque = default 40%, `HighlightOpacity`). Use `tool.isHighlighter`, never `== HIGHLIGHTER`. Keys are frozen by `PageInkCodecTest.toolKeys_neverChange`.
- **Emulator: touches near the bottom edge (y > ~1500 of 1600) hit the system home gesture** and leave the app; keep UI out of `WindowInsets.mandatorySystemGestures`. Also `ui.py dump` takes ~2 s, longer than the scroller's 1.5 s fade: grab it straight after a swipe, in the same `adb shell` call.
- **Page readiness is Compose state** (`StrokeDrawables.isReady` reads a `mutableStateMapOf`). Anything a composable checks before drawing must be state, or its layer never redraws when it changes (this was F16's blur bug).
- **Lasso rotation (F14)** exists only during the rotate drag (`LassoState.Selected.angle`); on pen-up the strokes are saved turned and a fresh, axis-aligned selection is made, so move and resize never deal with a turned box.
- **Python heredocs in Git Bash mangle non-ASCII (– ✓ etc.):** write the script with the Write tool and run it, or set `PYTHONUTF8=1`.
- **The editor's gesture handler** (`NotebookCanvas.handleGestures`) now also does: fling + axis lock (`domain/ink/PanPhysics.kt`), animated fit (`EditorViewState.animateTo`), press-hold erase (`PressHold`), live straight line (`Straighten`, `StraightLine`), lasso handles (`LassoBox`, `BoxHandle`), finger long-press → Paste bubble.
- **Rotating the emulator from a script:** `settings put system accelerometer_rotation 0` first (it can switch itself back on), then `settings put system user_rotation 1` (portrait) or `0` (landscape); wait about 5 s.
- **`InkPerformanceProbe`** (androidTest) only logs timings (`adb logcat -s InkPerf`); like every connected test run it uninstalls the app from the emulator afterwards.
- **Every `connectedDebugAndroidTest` run wipes the emulator app's data.** Take screenshots before running the suite, or recreate data with the scratchpad `setup2.sh` (fake Canvas, 3 course folders, and in "Electronics Design 2": 2 subfolders and 2 notebooks).
- **Emulator UI scripting:** a `ui.py` helper (tap by exact text / content description via `uiautomator dump`) lived in the scratchpad; rewrite it if gone. Set `PYTHONIOENCODING=utf-8` (screen text has "＋" etc.).
- **Database changes:** follow the steps at the top of `Migrations.kt`.
  - a version bump
  - a migration declared **above** `ALL_MIGRATIONS`
  - a new column as the **last** entity field
  - a new line in `SchemaHistoryTest`
  - new checks in `MigrationTest`

  Never destructive. The guard tests (`SchemaHistoryTest`, `MigrationListTest`, `DataSafetyRulesTest`, `MigrationTest`) fail otherwise.
- **Secrets:** never create, read or print files in `C:\Users\hiimf\keys\` (signing key and passwords). Never read the in-app browser's cookie store.
- **`REPORT.md`, `REPORT-*.md` and `screenshots/` are git-ignored**: local only. `REPORT.md` is the Phase 2 report so far; `REPORT-phase-1.md` and `REPORT-phase-1b.md` are the older ones.
