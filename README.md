# Hotel Booking System - Java GUI

COMP603/ENSE600 Project 2 - Group 79 - individual project

GitHub repository: https://github.com/Kevin747881/hotel-booking-system-assignment2

This project continues the Hotel Booking System from Project 1. It keeps the
domain model and booking rules, replaces file persistence with Apache Derby
Embedded, and adds a Swing desktop interface, database integration tests and
meaningful business-logic tests.

## Requirements

- JDK 17 or newer
- Maven 3.8 or newer, or the included Maven Wrapper

The Derby database and test dependencies are declared in `pom.xml`. The
database is created automatically on first launch; no Derby service, SQL script
or manual data setup is required.

## Build and test

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd package
```

To start the desktop application:

```powershell
.\mvnw.cmd exec:java
```

On first launch the application creates `data/hotel-booking-db` and seeds six
rooms plus the default staff account.

## Default account

- Username: `admin`
- Password: `admin123`

## Architecture

```text
ui/          Swing views, dialogs and application controller
service/     Booking, room, guest, authentication and report rules
dao/         DAO contracts and Derby/JDBC implementations
model/       Domain classes and room-type hierarchy
database/    Derby connection manager and schema bootstrap
observer/    Application event listener and publisher
```

The GUI never executes SQL. Services depend on DAO interfaces rather than JDBC
implementation classes. `DatabaseManager` is the single embedded-database
connection owner, and `RoomFactory` creates the room subclasses. A small
observer event bus refreshes the relevant screens after data changes.
