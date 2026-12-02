# Hotel Booking System demonstration video

Target length: 8-9 minutes

Use the seven slides in `HotelBookingSystem_Demo.pptx`. Speak in English.
Record the full screen at 1920 x 1080 or 1600 x 900. Keep the application text
large enough to read.

Before recording, complete Sections 1.2 and 2.2 in your own words and review
all report claims marked review pending.

## Recording preparation

1. Open PowerShell in the `HotelBookingSystem` project folder.
2. Run `.\mvnw.cmd clean test`.
3. Confirm that Maven reports `Tests run: 10, Failures: 0, Errors: 0`.
4. Run `.\mvnw.cmd exec:java` and confirm the login screen opens.
5. Keep a second PowerShell tab open for the Git and test evidence.
6. Close unrelated browser tabs and notifications.

## 0:00 - 0:35 Opening

Slide: `01_title.png`

On-screen action: Show the title slide.

Script:

> Hello. My name is Wang Linkai, student number 26365689. This is my
> Assignment 2 project, the Hotel Booking System. It continues the same hotel
> topic from Assignment 1 and adds a Java Swing graphical interface, Apache
> Derby Embedded persistence and JUnit 4 testing.

## 0:35 - 1:35 System extension

Slide: `02_extension.png`

On-screen action: Point to the dashboard screenshot and then briefly show the
running login screen.

Script:

> Project 1 established the staff login, guest, room and booking workflow,
> room-type pricing, check-in, check-out and invoice rules. Project 2 keeps
> those domain rules and adds the desktop workspace shown here.
>
> The dashboard reads live data from Derby. The GUI calls service classes,
> the services call DAO interfaces, and only the JDBC implementations execute
> SQL. This keeps business rules out of Swing event handlers.

## 1:35 - 2:45 Booking workflow

Slide: `03_booking_workflow.png`, then switch to the application.

On-screen action:

1. Sign in with `admin` / `admin123`.
2. Open `Bookings`, then `New booking`.
3. Search for and select a guest.
4. Choose a future check-in and check-out date.
5. Select a room type, press `Find available rooms`, select a room and create
   the reservation.

Script:

> The revised booking flow starts with the guest. This matches front-desk work
> because staff normally identify the customer before discussing a room.
>
> After selecting a guest, the second step checks the requested dates through
> BookingService. The available-room list excludes rooms under maintenance and
> rooms with an active overlapping booking. The reservation is then written to
> Derby in one transaction.

## 2:45 - 3:50 Reservations and persistence

On-screen action:

1. Show the new reservation in the `Bookings` table.
2. Select it and choose `Check in`. Show the room status change.
3. Choose `Check out`. Read the invoice total in the message.
4. Open `Reports` and show the issued invoice and revenue total.
5. Close the application, restart it, sign in again and show that the records
   remain.

Script:

> Check-in moves the booking to CHECKED_IN and marks the room occupied.
> Check-out creates an invoice using the nightly room rate, a five percent
> service charge and ten percent tax. It then releases the room.
>
> The records are stored in the embedded Derby database under
> `data/hotel-booking-db`. Restarting the application retrieves the same data.
> No Derby service, SQL script or manual library setup is needed.

## 3:50 - 4:45 Code structure and patterns

Slide: `04_architecture.png`

On-screen action: Show the architecture slide, then optionally show the package
tree in the project.

Script:

> The Swing presentation layer contains MainFrame, the data panels and the
> two-step BookingDialog. The service layer owns booking state, availability,
> billing and validation.
>
> DAO interfaces separate services from persistence. The Jdbc DAO classes use
> prepared statements. DatabaseManager is the Singleton entry point for Derby,
> RoomFactory creates room subclasses, and HotelEventBus uses Observer so the
> screens refresh after data changes.
>
> BookingService runs booking, room-status and invoice changes inside one
> transaction.

## 4:45 - 5:35 Automated tests

Slide: `05_tests.png`, then show the terminal.

On-screen action: Run:

```powershell
.\mvnw.cmd clean test
```

Script:

> The project contains ten JUnit 4 tests. They cover authentication, guest
> validation, booking overlap boundaries, check-out calculations, invalid
> dates, maintenance status and Derby persistence.
>
> Maven reports ten tests with zero failures. The database tests use Derby
> memory databases, so they do not depend on a manually started server.

## 5:35 - 7:00 AI-generated defect and fix

Slide: `06_defect_fix.png`, then switch to PowerShell.

On-screen action: Show the test commit and the fix:

```powershell
git show --stat f8d8033
git show f8d8033 -- src/test/java/com/cjlu/hotel/BookingServiceTest.java
git show --stat fc3a96f
git show fc3a96f -- src/main/java/com/cjlu/hotel/dao/JdbcBookingDao.java
```

Then run the regression test:

```powershell
.\mvnw.cmd -q -Dtest=BookingServiceTest#rejectsLatePortionOverlapWhenExistingStayEndsInsideNewRange test
```

Script:

> GenAI first produced an overlap query with inclusive comparisons and the
> wrong date parameters. It allowed a booking to overlap the final part of an
> existing stay.
>
> Commit f8d8033 added a regression test that exposed the missing conflict.
> The test failed before the query change. Commit fc3a96f corrected the rule to
> use a half-open interval:
>
> Existing check-in must be before the new check-out, and existing check-out
> must be after the new check-in.
>
> Dates that only touch at check-out and check-in therefore remain valid, while
> all real overlaps are rejected. The full suite now passes.

## 7:00 - 8:00 GenAI use and review

Slide: `07_genai_review.png`

Script:

> I used GenAI to analyse the existing CUI, draft the Swing screens, build the
> Derby DAO layer, propose design patterns, write JUnit tests and prepare the
> report structure.
>
> I treated the generated code as a draft. The two-step booking flow replaced
> a form-first design. The button styling was corrected after the Windows
> look-and-feel made text unreadable. The booking overlap logic was changed
> after a new regression test failed.
>
> The Git history records the initial implementation, the tests, the failing
> case and the fix. The report also records the prompts and the parts that were
> mainly human-designed.

## 8:00 - 8:30 Close

Slide: `07_genai_review.png`

Script:

> The final application runs from a standard Maven project, uses Derby
> Embedded and passes all ten JUnit tests. The default account is
> `admin / admin123`. Thank you for watching.

## Recording checklist

- The video is no longer than 10 minutes.
- Your face or voice is clearly identifiable according to course policy.
- The video explains how GenAI was used.
- The video demonstrates the GUI and persistent Derby data.
- The video shows the package and layer structure.
- The video shows the defect commit `f8d8033`, fix commit `fc3a96f` and the
  named regression test.
- The final test run shows `10` passing tests and no failures.
