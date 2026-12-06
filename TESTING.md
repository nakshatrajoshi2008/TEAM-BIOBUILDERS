# Testing report

Date of run: 28 November 2026. Java: OpenJDK 21, compiled with `--release 17`.

## Important: what has NOT been tested

**The project has not been run against a MySQL server or with MySQL Connector/J.** Neither was
available where it was built. The following are therefore unverified:

- running `database/healthcare_db.sql` in MySQL / MySQL Workbench
- all SQL and JDBC behaviour on MySQL (including date/time mapping and the generated column)
- the Maven download of Connector/J declared in `pom.xml`
- opening and running the project in IntelliJ IDEA or Eclipse
- appearance on Windows or macOS

## What was tested

The application's Java classes ran unchanged against a temporary **SQLite stand-in**: a small
test-only JDBC adapter (not part of this project). It loaded the schema file after automatic
translation of MySQL-only syntax (`CREATE DATABASE`, `USE`, `AUTO_INCREMENT`, `ENUM`, `CURDATE`,
`DATE_ADD`). This checks Java logic and general SQL, but it is **not** evidence of MySQL compatibility.

| Check | Result on stand-in |
|---|---|
| Compile of all sources | No errors (`-Xlint:all` shows only style warnings, mostly Swing serialization) |
| `FeatureTest.java` | 32 passed, 0 failed |
| Scripted GUI run on a Linux virtual display (real Swing buttons, forms and dialogs) | 27 passed, 0 failed |

The GUI script was a temporary tool and is not included. Screenshots from its run are in `screenshots/`.

## Feature coverage

| Feature | FeatureTest | GUI script |
|---|---|---|
| Login, wrong password, role-based dashboards | Yes | Yes |
| Patient registration and validation | Yes | Yes |
| Doctor add / update / delete | Yes | Yes |
| Patient add / update / delete | Yes | Edit and protected delete only |
| Booking, double-booking prevention | Yes | Patient booking |
| Viewing appointments per role | Yes | Yes |
| Confirm / complete / cancel | Yes | Confirm, cancel, early-completion warning |
| Availability | Yes | Add only |
| Medical records | Yes | Add, edit, patient view |
| Manage users | Yes | Deactivate, self-protection |
| Profile and password | Yes | Profile only |
| Statistics | Loads for each role (values not asserted) | Viewed in screenshots |

## Run the tests on your MySQL

1. Open a copy of `database/healthcare_db.sql`, replace `healthcare_db` with `healthcare_db_test`
   in the `CREATE DATABASE` and `USE` lines, and run it.
2. Copy `db.properties.example` to `db.test.properties`; set your password and change the database
   name in `db.url` to `healthcare_db_test`.
3. Run `com.healthcare.FeatureTest` with the VM option `-Ddb.config=db.test.properties`.

The tests refuse to run against any other database name. They add test rows each time.
A final line of `Passed: 32   Failed: 0` is the target.

## Manual checklist for MySQL

1. Run `ConnectionTest`; expect "MySQL connection successful."
2. Register a patient, log in, book and cancel an appointment.
3. Book again; log in as that doctor, confirm it and add a medical record.
4. Log in as the patient and check the record in Medical history.
5. Log in as admin; add, edit and delete a doctor who has no appointments.
6. Close and reopen the app; confirm the data is still there.
