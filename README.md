# Online Healthcare Management System (CarePoint)

A student desktop application built with **Core Java, Swing, JDBC and MySQL**, with Admin,
Doctor and Patient roles. It is a conversion of the CarePoint web interface prototype
(HTML/CSS/JavaScript, with a starter JDBC helper and MySQL schema).

> Academic project with fictional data. Not for real patient data or clinical use.

**Test status:** features were tested against a SQLite stand-in, **not yet on MySQL**.
Read [docs/TESTING.md](docs/TESTING.md) and run the tests on your own MySQL.

## Features

- **Admin:** statistics; add, edit and delete doctors and patients; view, book, confirm, complete
  and cancel appointments; view medical records; add admins, activate or deactivate accounts,
  reset passwords
- **Doctor:** dashboard; own appointments and status changes; assigned patients and their history;
  add, edit and delete own medical records; manage availability
- **Patient:** registration; book, view and cancel appointments; doctor directory; medical history;
  profile and password

## Requirements

- JDK 17 or newer
- MySQL Server 8.0.16 or newer, and MySQL Workbench
- MySQL Connector/J (declared in `pom.xml`; needs internet the first time)

Maven is used only to build and fetch the driver. The application itself uses no framework.

## 1. Database setup

1. Start MySQL and open MySQL Workbench.
2. **If you ran the old `healthcare.sql` before:** its tables are different. Back up anything you
   need, then run `DROP DATABASE healthcare_db;`. This permanently deletes that database.
3. Open `database/healthcare_db.sql` and run the whole script once.

## 2. Connection setup

1. In the project folder, copy `db.properties.example` to `db.properties`.
2. Set `db.user` and `db.password`. Change the host or port in `db.url` if yours differ.

`db.properties` is listed in `.gitignore`, so your password is not committed.

## 3. Run in IntelliJ IDEA

1. **File > Open**, select the folder containing `pom.xml`, and open it as a project.
2. Set the project SDK to JDK 17+. Let Maven load (use **Reload All Maven Projects** if needed).
3. Run `src/main/java/com/healthcare/util/ConnectionTest.java`.
4. Run `src/main/java/com/healthcare/Main.java`.

The working directory must be the project folder (the default), because `db.properties` is read from it.

## 3b. Run in Eclipse

1. **File > Import > Maven > Existing Maven Projects**, then select the project folder.
2. Check that the JRE is 17+. If dependencies are missing: right-click project > **Maven > Update Project**.
3. Run `ConnectionTest`, then `Main`, with **Run As > Java Application**.

**Without Maven:** download the Connector/J JAR from the MySQL website, add it to the project's
libraries / build path, and mark `src/main/java` (and `src/test/java`) as source folders.

## Demo accounts

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `Admin@123` |
| Doctor | `dr.mehta`, `dr.verma`, `dr.rao` | `Doctor@123` |
| Patient | `riya`, `arjun`, `neha`, `vikram`, `sana` | `Patient@123` |

These are public demo passwords. Sample appointments and 14 days of doctor availability are dated
from the day you run the SQL script. After that period, doctors add new availability in the app.

## Project structure

```text
OnlineHealthcareManagementSystem/
├── pom.xml
├── db.properties.example
├── database/healthcare_db.sql
├── docs/                      TESTING.md, screenshots/
└── src/
    ├── main/java/com/healthcare/
    │   ├── Main.java
    │   ├── model/             data classes (Doctor and Patient extend User)
    │   ├── dao/               all SQL, using PreparedStatement
    │   ├── service/           validation, rules and role checks
    │   ├── ui/                Swing windows, pages and forms
    │   └── util/              DBConnection, passwords, validation
    └── test/java/com/healthcare/FeatureTest.java
```

Flow: `ui -> service -> dao -> MySQL`.

**OOP in the code:** inheritance (`Doctor`/`Patient` from `User`; DAOs from `BaseDAO`; screens from
`Page` and `TablePage`), abstraction (`TablePage.load()` and `toRow()`), encapsulation (private fields),
and polymorphism (each dashboard refreshes any `Page` the same way).

## Rules the application enforces

- Appointments are 30-minute slots inside a doctor's open availability.
- A database unique key blocks double booking of a doctor; cancelled slots can be reused.
- Status flow: Pending -> Confirmed or Cancelled; Confirmed -> Completed or Cancelled.
- An appointment cannot be completed before its time. Patients can cancel only future ones.
- A patient is assigned to a doctor through any appointment that is not cancelled.
- Doctors change only their own records; admins read records but do not edit them.
- Doctors and patients with history cannot be deleted; deactivate them under **System users**.
- Passwords are stored as salted PBKDF2 hashes.

## Screens

| Screen | Description | Screenshot |
|---|---|---|
| Login | Brand panel, username, password, register | [view](docs/screenshots/01-login.png) |
| Registration | Patient account and profile fields | [view](docs/screenshots/02-register.png) |
| Patient overview | Cards, recent appointments, today's schedule | [view](docs/screenshots/04-patient-overview.png) |
| Booking | Department, doctor, date, free slot, reason | [view](docs/screenshots/05-booking.png) |
| Patient appointments | Search, book, cancel | [view](docs/screenshots/06-patient-appointments.png) |
| Medical history | Patient's own records | [view](docs/screenshots/07-patient-history.png) |
| Profile | Edit details, change password | [view](docs/screenshots/08-patient-profile.png) |
| Doctor overview | Own statistics and schedule | [view](docs/screenshots/09-doctor-overview.png) |
| Doctor appointments | Confirm, complete, cancel | [view](docs/screenshots/10-doctor-appointments.png) |
| Patient information | Details and history | [view](docs/screenshots/11-doctor-patient-details.png) |
| Doctor records | Add, view, edit, delete | [view](docs/screenshots/12-doctor-records.png) |
| Record form | Diagnosis, prescription, notes | [view](docs/screenshots/13-record-form.png) |
| Availability | Add, open/close, delete blocks | [view](docs/screenshots/14-doctor-availability.png) |
| Admin overview | System statistics | [view](docs/screenshots/15-admin-overview.png) |
| Admin appointments | All appointments | [view](docs/screenshots/16-admin-appointments.png) |
| Doctors | Manage doctors | [view](docs/screenshots/17-admin-doctors.png) |
| Patients | Manage patients | [view](docs/screenshots/18-admin-patients.png) |
| Admin records | Read-only records | [view](docs/screenshots/19-admin-records.png) |
| System users | Manage accounts | [view](docs/screenshots/20-admin-users.png) |

Screenshots were taken on Linux using the test stand-in database.

## How the prototype maps to this application

| Original | Now |
|---|---|
| Sidebar, overview cards, recent appointments, today's schedule | Swing dashboard with live queries |
| Demo appointment form (not saved) | Booking dialog saved through JDBC |
| Doctors / Patients / Records placeholders | Working pages |
| Quick access buttons | Not repeated; the sidebar gives the same navigation |
| Narrow-screen (mobile) layout | Not applicable; the desktop window is resizable (minimum 1100 x 680) |
| `doctor_details` table | `doctors` table; new `patients` table |
| Login by email (schema only) | Login by username; email is still stored |
| `DBConnection` with password in code | Reads `db.properties` |
| `feedback` table | Kept in the schema; no feedback screen (also not in the prototype) |

## Known limitations

- Not yet verified on MySQL (see testing report).
- Database calls run on the Swing event thread, so a slow database can briefly freeze the window.
- Appointments cannot be rescheduled; cancel and book again.
- Dates are typed as `YYYY-MM-DD` and times as `HH:MM`; times use the computer's local time.
- No login attempt limit or audit log. The app connects straight to MySQL, and role checks run
  inside the desktop app, so anyone with the database password can bypass them.
  Do not use it for real medical data.

## Contributors

Add team members and their contributions here.
