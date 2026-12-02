# DBMS_Team_Project
# Gans Realty Database Project

COSC 457 group project: a MySQL database and Java app for a local real estate company.

## Team
- Iago: database (MySQL schema, sample data, triggers)
- Josue: Java application / JavaFX GUI
- Sebastian: reports and slides

## Requirements
- MySQL Server 8.4 and MySQL Workbench
- Java 21 or newer (`java -version` to check)
- VS Code with the **Extension Pack for Java** (or IntelliJ)

## Database setup (do this once per computer)
Run these files in MySQL Workbench, **in this order**, from `gans_realty_sql/`:

| Order | File | What it does |
|---|---|---|
| 1 | `00_setup.sql` | Creates the `gans_app` login. Run once per machine. |
| 2 | `01_schema.sql` | Creates the database and 6 tables. **Erases any existing `gans_realty` database.** |
| 3 | `02_seed.sql` | Loads sample data. |
| 4 | `03_triggers.sql` | Creates 4 triggers. Must come after the seed. |

`04_tests.sql` and `demoScripts` is for demos and screenshots only. It is not part of setup.

**Check it worked:** row counts should be Client 12, Agent 10, Property 12, Listing 12, Appointment 13, Sale 4, and `SHOW TRIGGERS;` should list four.

To reset your data to a clean state at any time, re-run `01`, `02`, `03`.

## Running the app
From the repository root, run:

```sh
cd app && mvn javafx:run
```

This launches the JavaFX `MainApp`. Do not use the Code Runner button; it compiles one file alone and can fail with "package does not exist."

## Database rules the app must respect
1. **Unit:** for a house with no unit, send an empty string `''`, never NULL. NULL breaks the duplicate-address rule.
2. **Listing.ActiveProperty** is calculated by MySQL. Never include it in an INSERT or UPDATE.
3. **ListingStatus** must be exactly `Active`, `On Hold` or `Sold`.
4. **Appointment has no AgentID.** An appointment's agent is the agent of its listing. Join Appointment, then Listing, then Agent to show it.
5. **Sale is add and view only.** Inserting a Sale fires a trigger that sets the listing to Sold and makes the buyer the property's new owner. Do not update Listing or Property yourself.
   - The listing must be `Active`.
   - `SellerID` must equal the property's current `OwnerID`. Read it, don't ask the user.
   - Buyer and seller must differ.
   - A listing can only be sold once.
6. **Agents can't double-book.** Overlapping appointments for the same agent are rejected, on insert and update.
7. **Deleting** a client who owns properties, or any row another table points to, is refused by MySQL (error 1451). Show a clear message.
8. **Errors:** every broken rule becomes a Java exception. Catch it and show `ex.getMessage()` in a dialog:

| Error | Meaning |
|---|---|
| 1062 | Duplicate (email, address+unit, second active listing, repeat sale) |
| 1452 | Points at a row that doesn't exist (e.g. nonexistent owner) |
| 1451 | Can't delete, other rows depend on it |
| Check constraint | Price must be above 0, end time after start, buyer is not seller |
| SQLState 45000 | Trigger message (double-booking, invalid sale) |

9. **Dates:** Workbench's result grid may display dates one day early. Compare with `CAST(date AS CHAR)` in Workbench. If the app shows a different date than that, tell Iago.

## Project layout
```
app/                     Java project (open this folder)
  src/main/java/com/gansrealty/
    db/Database.java     opens the MySQL connection
    model/               one class per table
    dao/                 one class per table; all SQL lives here
    app/                 entry points and screens
  src/main/resources/db.properties
gans_realty_sql/         database scripts (00 to 04)
```

## Java app
- Prerequisites: JDK 21, Maven, and MySQL 8.4.
- Initialize the database by running `gans_realty_sql/00_setup.sql`, `01_schema.sql`, `02_seed.sql`, then `03_triggers.sql`, in that order.
- Copy `app/src/main/resources/db.properties.example` to `app/src/main/resources/db.properties`, then set `db.url`, `db.user`, and `db.password` to your local MySQL settings. Best to not commit the real credentials file.
- Start the app from the repository root with `cd app && mvn javafx:run`.
- Java packages: `com.gansrealty.db` for connections, `com.gansrealty.model` for records, `com.gansrealty.dao` for SQL access, and `com.gansrealty.app` for the JavaFX entry point and screens.
- The Clients tab shows a searchable client table and same-screen form for adding, updating, and deleting clients.
- The Agents tab shows an agent table and same-screen form for adding, updating, and deleting agents.
- The Listings Report tab joins Listing, Property, and Agent. The Agent Stats tab groups listings by agent.
- The Appointments tab lets you select a Client and Listing and add/view appointments; MySQL reports overlapping-agent booking errors.
- The Sales tab records and displays sales. It only offers Active listings, uses the property's current OwnerID as SellerID, and takes AgentID from the selected Listing. After a successful sale, MySQL marks the Listing Sold and updates the Property owner.
- To check DAO reads, run `DaoCountDemo.java` using the Java extension in VS Code (not Code Runner). It should print Client 12, Agent 10, Property 12, Listing 12, Appointment 13, and Sale 4 with the supplied seed data.
