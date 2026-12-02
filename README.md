# My Note App

A simple Android app for writing notes and setting alarm reminders, built with Kotlin and Jetpack Compose.

<!-- Screenshots: add 2–3 images here (home list, note editor, alarm editor) -->
<!-- <img src="docs/home.png" width="250"> <img src="docs/editor-note.png" width="250"> <img src="docs/editor-alarm.png" width="250"> -->

## Features

- **Notes**: write a note with a title and body text
- **Alarms**: create a reminder with a memo and a date/time (calendar + clock picker)
  - Fires at the exact time, even in Doze mode, and shows a high-priority notification with the memo
  - Turns itself off after it rings, so it moves to the *Ended* section of the alarm list
- **One editor for both**: switch between *Note* and *Alarm* while creating. The type is locked when editing.
- **Validation**: errors appear after the first save attempt, then update live as you type
  - Notes need body text
  - Alarms need a selected date and a time in the future
- **Home screen**
  - The next 3 upcoming alarms in a swipeable pager, with a **See all** link to the full alarm list
  - All notes in a scrolling list
  - Tap a card to edit it, long-press it to delete it (with a confirmation dialog)
- **Alarm list screen**: every alarm, split into *Upcoming* (soonest first) and *Ended* (dimmed, most recent first)
- **Permissions**: asks for the notification permission on first launch, then opens the system settings page for exact alarms if they are not allowed

## Tech stack

| Area | Library / tool |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose (type-safe routes) |
| State | ViewModel, `StateFlow`, Kotlin Coroutines |
| Local database | Room (with KSP) |
| Alarms & notifications | `AlarmManager`, `BroadcastReceiver`, `NotificationCompat` |
| Dates & times | `java.time` |

## Architecture

The app follows **unidirectional data flow**: the UI sends events to a ViewModel, the ViewModel updates a single UI state, and the UI renders that state.

```
UI (Compose screens)
  │  events ↓            ↑ state (StateFlow)
ViewModel
  │  calls ↓             ↑ results / Flow
Repository ──────────→ AlarmScheduler (AlarmManager)
  │
Room (DAO + database)
```

- **Home screen**: `HomeViewModel` combines the note and alarm `Flow`s from Room with `combine` + `stateIn`, so the screen stays in sync with the database. User actions are sent as `HomeEvent`s (for example `HomeEvent.Delete`).
- **Alarm list screen**: `AlarmListViewModel` watches all alarms and splits them into upcoming and ended. It has its own ViewModel because both screens read the same Room tables, so they stay consistent without sharing state.
- **Editor screen**: `EditorViewModel` holds an `EditorUiState` (`Loading` / `Ready`). The `Ready` state contains the mode (create / edit), the selected type, and separate `NoteForm` and `AlarmForm` drafts. Validation errors are calculated from the forms rather than stored.
- **Repositories** catch database exceptions and return a `SaveResult` (`Success` / `NotFound` / `Failure`), so the UI layer never deals with exceptions directly. `AlarmRepository` always updates the database and the `AlarmManager` schedule together (insert → schedule, update → reschedule, delete → cancel).
- **Dependencies** are created once in `NoteApplication` (database, repositories, scheduler) and shared by the screens and the alarm receiver.

### How an alarm rings

```
Save alarm → AlarmRepository.insertAlarm()
           → Room insert + AlarmScheduler.schedule()  (setExactAndAllowWhileIdle)
                    ↓  at the trigger time
AlarmReceiver.onReceive() → load the alarm from Room
                          → showAlarmNotification()
                          → turn the alarm off (enable = false)
```

### Project structure

```
com.yu.my_note_app
├── alarm/           AlarmScheduler (AlarmManager), AlarmReceiver
├── notification/    Notification channels, alarm notification
├── data/
│   ├── note/        Note entity, NoteDao, NoteRepository
│   ├── alarm/       Alarm entity, AlarmDao, AlarmRepository
│   ├── SaveResult.kt
│   └── AppDatabase.kt
├── ui/
│   ├── components/  Shared composables (text field, pager, header, delete dialog, permission requester)
│   ├── home/        Home screen, HomeViewModel, cards
│   ├── alarm_list/  Alarm list screen and AlarmListViewModel
│   ├── editor/      Editor screen, EditorViewModel, forms, timer input
│   └── theme/       Colors, typography, theme
├── util/            Date/time helpers
├── AppNavHost.kt    Navigation routes (Home, Editor, AlarmList)
├── NoteApplication.kt
└── MainActivity.kt
```

## Design notes

- **Times are stored as epoch milliseconds (`Long`).** Each timestamp is a single moment in time, so it shows correctly in whatever time zone the device is in, and it can be passed straight to `AlarmManager`.
- **IDs are UUID strings.** IDs can be created on the device before saving, and they won't collide if the app later syncs with a remote database.
- **The alarm ID goes in the intent's data URI (`alarm://<id>`), not in extras.** Android compares `PendingIntent`s by their data but not by their extras, so each alarm gets its own schedule and can be updated or cancelled by ID.
- **`PendingIntent`s use `FLAG_IMMUTABLE`.** Apps targeting Android 12+ must choose mutable or immutable. Nothing needs to modify these intents, so immutable is the safe choice.
- **The receiver uses `goAsync()`.** Loading the alarm from Room is a suspend call, so the receiver keeps itself alive until the coroutine finishes.
- **The Material 3 `DatePicker` works in UTC.** Its selected date is UTC midnight, so the app converts with `ZoneOffset.UTC` when talking to the picker, and with the device time zone everywhere else.
- **The date/time pickers appear one frame late.** They are expensive to build, so the alarm form shows the memo and date fields first, then fades the pickers in on the next frame. This makes the *Note → Alarm* switch feel instant.

## Getting started

### Requirements

- Android Studio (latest stable)
- Android device or emulator running Android 15 (API 35) or later

### Run

1. Clone the repository
   ```bash
   git clone https://github.com/Yusei123095/Note-App.git
   ```
2. Open the project in Android Studio and let Gradle sync
3. Select a device and press **Run**
4. On first launch, allow notifications and turn on **Alarms & reminders** for the app, otherwise alarms will not ring

## Roadmap

- [x] Schedule alarms with `AlarmManager` and show notifications
- [x] Handle exact-alarm and notification permissions
- [x] Delete notes and alarms (long press + confirmation dialog)
- [x] Alarm list screen with upcoming and ended alarms
- [ ] Re-schedule alarms after device reboot and app update
- [ ] Open the app when the notification is tapped
- [ ] Repeating alarms (`repeatDays`)
- [ ] Markdown formatting (headings, bold) in notes
- [ ] Multi-language support with string resources
- [ ] Cloud sync with a remote database

## License

<!-- Choose a license, e.g. MIT -->
