# Blood Bank Management System

A desktop application built with **Java Swing** and **MySQL** (JDBC) for managing blood donors, blood stock inventory, patient requests, and reports.

## Features

- **Authentication & Admin:** Login screen (`LoginFrame`), session handling, and admin panel
- **Donor Management:** Add, update, delete, and view all registered donors
- **Search:** Filter donors by blood group or location
- **Blood Stock Management:** Track stock details, record donations, and increase/decrease available units
- **Patient Requests:** Handle and view patient blood requests
- **Reports:** Summary reporting view for inventory and donor records

## Project Structure

```text
src/bloodbank/
├── Main.java                 # Application entry point
├── database/                 # MySQL connection, donor search, and stock helpers
├── model/                    # Donor data model
├── screens/                  # Swing UI frames and panels
└── util/                     # Validation, password hashing, session, and UI styling
database/bloodbank.sql        # Database schema
lib/mysql-connector-j-9.2.0.jar
```

## Tech Stack

- **Language:** Java
- **UI:** Java Swing
- **Database:** MySQL (via JDBC / `mysql-connector-j-9.2.0.jar`)
- **Build:** Apache Ant / NetBeans (`build.xml`, `nbproject/`)

## Setup

1. Ensure **JDK** and **MySQL 8+** are installed and running.
2. Import `database/bloodbank.sql` into MySQL (e.g., via MySQL Workbench).
3. Update your local database credentials in `src/bloodbank/database/ConnectionProvider.java`.
4. Open the project in NetBeans (or build with Ant using `build.xml`) with `lib/mysql-connector-j-9.2.0.jar` on the classpath.
5. Run `bloodbank.Main`.

## License

This project is licensed under the [MIT License](LICENSE).
