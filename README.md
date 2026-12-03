# Cinema Kit

Cinema Kit is an educational Android app for choosing a movie, showtime and seats, then saving a demo ticket. It also includes an online Studio Ghibli catalog.

## Team members

- Bigali Assanali — movie catalog, title search, Studio Ghibli API integration and the booking CSV writer
- Шыңғыс — movie details, showtimes and the demo ticket PDF generator
- Рамазан — seat selection, Room bookings, export repository and export ViewModel
- Берік — booking confirmation, navigation and preferences integration, system file picker, PDF actions on Ticket and My Bookings, and CSV export from My Bookings

## Features

- Five sample movies with title search and an empty result state
- Film details and three showtimes per film
- Twelve seats, occupied seat protection and live price calculation
- Booking summary with a confirmation dialog and a demo ticket that can be copied or shared
- PDF ticket export from the confirmation screen and My Bookings. The Android file picker lets you save the file to Downloads or another location.
- CSV export of all saved bookings from My Bookings. Choose **Export All Bookings** to save `cinemakit_bookings.csv`.
- `movieId` and `showtimeId` route arguments with working back navigation and a recovery screen for missing booking data
- Discover screen with live Studio Ghibli films from a public REST API through Retrofit, title search, loading, success, empty, error and Retry states; Coil loads online posters
- Room database for saved bookings, with a My Bookings screen to read, edit seats and delete records
- Dark theme preference saved with DataStore and applied to the whole app
- Second DataStore preference: Settings lets you choose the My Bookings order (newest first, oldest first, highest price first); the choice survives closing the app
- Seat input for editing a booking is checked by `SeatInputValidator` (unique seats A1-C4) before Room is updated

The sample booking path is **Dune: Part Two → 18:00 → Hall 2 → C4 → 2 500 ₸ → Confirm Booking → Book seats → Download Ticket**. Bookings are saved locally in Room. Cinema Kit uses demo tickets and has no payments or accounts. Discover is a separate online catalog and has no booking option.

## Technologies

Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM, ViewModel, StateFlow, Coroutines, Retrofit, Coil, Room, Preferences DataStore, Android `PdfDocument` and Storage Access Framework.

## Screenshots

| Booking | Library and file export |
| --- | --- |
| <img src="docs/screenshots/week14-movies.png" alt="Now Showing" width="220"> | <img src="docs/screenshots/week14-discover.png" alt="Discover" width="220"> |
| <img src="docs/screenshots/week14-details.png" alt="Movie Details" width="220"> | <img src="docs/screenshots/week14-bookings-csv.png" alt="My Bookings with Export All Bookings" width="220"> |
| <img src="docs/screenshots/week14-seats.png" alt="Seat Selection" width="220"> | <img src="docs/screenshots/week14-settings.png" alt="Settings" width="220"> |
| <img src="docs/screenshots/week14-ticket.png" alt="Ticket" width="220"> | <img src="docs/screenshots/week14-saved-pdf.png" alt="Saved PDF" width="220"> |

## Run and test

Open the repository in Android Studio, let Gradle sync and run the `app` configuration on an Android device or emulator. The command line equivalent is:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:connectedDebugAndroidTest
```

On macOS or Linux, if `gradlew` has no executable bit, use `bash gradlew` instead. Set `ANDROID_HOME` to your Android SDK location if Gradle cannot find the SDK.
The `connectedDebugAndroidTest` task needs a running emulator or connected Android device.

## Architecture

The [booking and navigation flow](docs/booking-flow.md) maps the original routes to the data they need.

- `data/model` contains `Movie`, `Showtime` and `Booking`.
- `data/repository` supplies movies and showtimes, connects to the Ghibli API and Room, stores settings in DataStore, and writes exported documents through `ContentResolver`.
- `data/export` builds demo PDFs with `PdfDocument` and writes booking history as UTF-8 CSV.
- `ui/viewmodel` owns booking validation, online loading state, saved bookings, settings and export state. The export repository writes to the selected URI on `Dispatchers.IO`.
- `ui/screens` contains the booking flow, Discover, My Bookings, Settings and an unavailable-booking recovery screen.
- `ui/booking` formats KZT prices and the demo ticket share text.
- `ui/components` contains reusable movie, showtime, seat and detail row views. `TicketExportHost` opens the Android document picker and displays progress and results for PDF and CSV exports.
- `navigation/AppNavigation.kt` owns the `NavHost` and connects screen callbacks to navigation and the ViewModel; `CinemaRoutes.kt` builds routes with validated IDs.

## Final demonstration

1. Open Discover with internet access. The film list and poster URLs come from the API; a local image appears if a poster cannot load. Turn off the emulator network, reopen Discover and show the error and Retry; restore the network and retry. The empty response is covered by a fake repository unit test.
2. Book Dune at 18:00 in C4. On Ticket, tap **Download Ticket**, choose Downloads and save. Open the PDF in Files and compare the booking ID, movie, showtime, hall, seats and total with the app.
3. Go back to Movies and open My Bookings. Use **Export All Bookings**, choose Downloads, and check the rows in the saved CSV. Edit the seats, then use **Download PDF** on that booking to show the updated record. Delete the booking and show that the seat becomes free.
4. In Settings, enable Dark theme and change the My Bookings sort order. Close and reopen the app and check both choices.
5. Show the build, test results and each team member's GitHub commits.

Each member should understand and explain their own files. The online catalog and local booking schedule are deliberately separate: the external API does not provide showtimes or available seats.

See the [Week 14 integration checks](docs/tests/week14-integration.md) and the [Week 13 integration checks](docs/tests/week13-integration.md).
