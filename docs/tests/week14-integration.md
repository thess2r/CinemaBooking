# Week 14 integration checks

Checked on 3 December 2026 on the `feature/week14-integration` branch. Codex ran the manual checks on a Pixel 6 emulator with Android 15 (API 35).

| ID | Check | Actual result | Status |
| --- | --- | --- | --- |
| UI-01 / PDF-01 | Book Dune: Part Two at 18:00 in Hall 2, seat C4. Use Download Ticket and save to Downloads. | The ticket screen showed booking #1. Android opened `cinemakit_ticket_1.pdf` from Downloads. It contained booking #1, the movie, session, hall, seat, 2 500 ₸ and the demo notice. [Ticket](../screenshots/week14-ticket.png), [saved PDF](../screenshots/week14-saved-pdf.png) | Passed |
| UI-01 / UI-03 | Open My Bookings with two saved records. Use Download PDF on Interstellar while offline. | The file picker proposed `cinemakit_ticket_2.pdf`. The PDF contained booking #2, Interstellar, 15:00, Hall 1, C3 and C4, and 5 000 ₸. Airplane mode was on and Wi-Fi was disabled. [My Bookings](../screenshots/week14-bookings.png) | Passed |
| UI-02 | Cancel the first picker, double-tap Download Ticket and rotate during a later history export. | Cancellation returned to Ticket without a file or success message. The rapid taps produced one PDF. Rotating the picker to landscape kept the second booking ID. Both completed saves showed “Ticket PDF saved.” | Passed |
| CSV-UI | Cancel once, then save all bookings to Downloads and download one PDF from the same history. | Cancel created no file. The app showed “Bookings CSV saved.” and wrote `cinemakit_bookings.csv` with all seven header columns and three saved rows. The Interstellar row contained both seats in one field. The PDF for the selected Dune booking then saved with the expected ID and details. [My Bookings with CSV export](../screenshots/week14-bookings-csv.png) | Passed |
| PDF-03 / EXP-01 | Simulate a failed destination write. | The Android PDF test observed the injected `IOException`. JVM tests checked that the repository and ViewModel report failure and that a second export is blocked while writing. | Passed in automated tests |
| DS-01 | Change the theme and booking order, force-stop and reopen. | Dark theme and Oldest first persisted. The two bookings appeared in the expected order for Newest first, Oldest first and Highest price first. [Settings](../screenshots/week14-settings.png) | Passed |
| REG-01 | Check the movie flow and saved bookings. | Search, Details, session selection, seats, confirmation and Back to Movies worked. Both bookings were still present after a force stop. | Passed |
| API-01 / API-02 | Open Discover, reopen it offline, then reconnect and select Retry. | A live response returned Studio Ghibli films. Offline, the new request showed the error and Retry. Reconnecting restored the list. The emulator showed the local fallback for the poster URLs. [Discover](../screenshots/week14-discover.png) | Passed |

The simulated bookings above are demo data. The PDF path is Ticket or My Bookings → Android document picker → `ExportViewModel` → `ExportRepository` → selected URI through `ContentResolver`. The pending ticket ID survives rotation and the repository reads the booking from Room before writing.

## Automated export checks

- `MyBookingsExportTest` checks that the two download actions in a sorted history identify and export their own booking IDs. It also checks that CSV export is disabled while the history is empty.
- `TicketExportHostTest` inspects the Android `CreateDocument` intents with a test activity-result registry. It checks the MIME types, filenames, cancellation, mutual exclusion between PDF and CSV, state restoration, progress, write errors and retry.

After CSV integration, the debug build and all 68 JVM tests passed, including the nine CSV writer tests. All 48 Android tests passed on Pixel 6 (API 35). Before CSV integration, the 45-test Android suite also passed on Medium Phone (API 37). The Android suite covers the booking journey, Room create/read/update/delete, DataStore persistence and the PDF generator.
