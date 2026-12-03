# Part 1 — CSV Export & API Verification

## General Information

| Field | Description |
|---|---|
| Project | Cinema Kit |
| Week | 14 |
| Assignments | 10 & 11 |
| Developer | Bigali Assanali |
| Branch | feature/week14-csv-export |
| Advanced Feature | File Storage |
| Testing Date | December 3, 2026 |
| Testing Framework | JUnit |

## Implementation

Implemented the `BookingCsvExporter` class using the existing `BookingsCsvWriter` interface.

Implemented functionality:

- CSV serialization of booking history.
- UTF-8 encoding.
- Multiple booking records.
- Escaping of commas, double quotes and line breaks.
- Basic CSV formula injection protection.
- Compatibility with the existing export contracts.
- Separation of serialization, database and UI responsibilities.

## Unit Testing Results

| ID | Test Case | Expected Result | Status |
|---|---|---|---|
| CSV-01 | Single booking | All fields exported correctly | Passed |
| CSV-02 | Multiple bookings | All records exported correctly | Passed |
| CSV-03 | Multiple seats | Seats remain in one CSV field | Passed |
| CSV-04 | Commas | Fields correctly escaped | Passed |
| CSV-05 | Double quotes | Quotes correctly escaped | Passed |
| CSV-06 | Unicode | Original characters preserved | Passed |
| CSV-07 | Formula injection | Tested formula prefixes neutralized | Passed |
| CSV-08 | Line breaks | Multiline values correctly escaped | Passed |
| CSV-09 | Empty list | Only CSV header generated | Passed |

### Test Summary

- Total tests: 9
- Passed: 9
- Failed: 0
- Skipped: 0
- Success rate: 100%

### Test Execution Command

`.\gradlew.bat testDebugUnitTest --tests "com.example.cinemabooking.data.export.BookingCsvExporterTest"`

Result: BUILD SUCCESSFUL.

## API Regression Verification

| ID | Test Case | Status |
|---|---|---|
| API-01 | Discover movie list | Visually verified |
| API-02 | Movie poster rendering | Visually verified |
| API-03 | Loading state | Not retested |
| API-04 | Success state | Passed |
| API-05 | Network error handling | Not retested |
| API-06 | Retry functionality | Not retested |
| API-07 | Empty API response | Not retested |
| API-08 | Movie search | Not independently retested |

The existing Week 13 Discover functionality was preserved. Movie list and poster rendering were visually verified on the running application.

## Integration Status

The CSV exporter is implemented and unit-tested independently.

The existing ExportRepository and ExportViewModel provide the required export methods.

Pending UI integration:

- Connect BookingCsvExporter to ExportRepository.
- Add the Export All Bookings action.
- Connect the CSV document picker.
- Verify file saving on an Android device.
- Verify exported records against saved bookings.

End-to-end CSV export testing remains pending.

## GitHub Contributions

| Commit | Description |
|---|---|
| e64f8d2 | Initial exporter file |
| 08680e9 | CSV serialization and escaping |
| f6c933a | CSV exporter unit tests |

## Conclusion

The CSV serialization component has been successfully implemented and verified through nine passing unit tests. The component is ready for final integration with the application's file storage and user interface.