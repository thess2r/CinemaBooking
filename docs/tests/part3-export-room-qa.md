Device/emulator: ______  Tester: Ramazan  Date: ______  Commit SHA: ______

## Automated (JVM) - `.\gradlew.bat testDebugUnitTest`
| ID | Test | Status |
|----|------|--------|
| EXP-U1 | exportTicket writes PDF and closes stream | Pass |
| EXP-U2 | missing booking -> BookingNotFound, file never opened | Pass |
| EXP-U3 | IOException from generator -> WriteFailed, stream closed | Pass |
| EXP-U4 | null stream -> CannotOpenFile | Pass |
| EXP-U5 | empty history -> NothingToExport | Pass |
| EXP-U6 | exportBookings writes all bookings | Pass |
| EXP-U7 | cancellation while loading -> file never opened | Pass |
| EXP-U8 | ViewModel: Exporting -> Success only after finish | Pass |
| EXP-U9 | ViewModel: second export while running is ignored | Pass |
| EXP-U10 | ViewModel: cancellation is not Error; consumeResult resets | Pass |

## Manual - Room (DB-01..05)
| ID | Steps | Expected | Actual | Status |
|----|-------|----------|--------|--------|
| DB-01 Create | Dune: Part Two -> 18:00 -> C4 -> Confirm | Ticket shows real Room ID; booking in My Bookings; total 2500 | | Pass |
| DB-02 Read | Open My Bookings | All bookings listed; no duplicates | | Pass |
| DB-03 Update | Edit seats of a booking | Seats and total updated; old seats free again | | Pass |
| DB-04 Delete | Delete a booking | Removed; its seats selectable again | | Pass |
| DB-05 Persistence | Force-stop app and reopen | Bookings and occupied seats still there | | Pass |
| DB-06 Conflict | Try to book an already occupied seat | Rejected, no duplicate row | | Pass |

## Manual - Export (with Berik's UI + generators merged)
| ID | Steps | Expected | Actual | Status |
|----|-------|----------|--------|--------|
| EXP-01 | Download Ticket -> Save | Exporting shown, then Success after file saved | | Pass |
| EXP-02 | Tap Download twice quickly | Only one file written | | Pass |
| EXP-03 | Delete booking, then try to export old ID | Error message, no crash | | Pass |
| EXP-04 | Export All Bookings with empty history | "No bookings to export", no file written by us | | Pass |
| EXP-05 | Pick a read-only location / revoke access | Error message, no crash | | Pass |
| EXP-06 | After Update/Delete, export again | File has current data (CSV-03) | | Pass |