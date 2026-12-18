# Medical Certificate Management System

Desktop application built with JavaFX + Maven + JDBC + MySQL (Railway).

## Tech Stack
- Java 17+
- Maven 3.9+
- JavaFX
- MySQL (Railway)
- JDBC + HikariCP connection pooling

## Project Structure
- `gui/` JavaFX application (main runnable module)
- `db/` SQL schema and sample seed scripts
- `db_cloud_cred/` local-only credentials scratch space (gitignored, never committed)

## New Machine Setup (Windows)
Follow these steps in order.

### 1) Install required tools
- Install JDK 17 or newer
- Install Maven 3.9 or newer
- Install Git (if cloning from remote repo)

### 2) Verify installation
Open PowerShell and run:

```powershell
java -version
mvn -version
```

Expected:
- Java version should be 17+
- Maven should print a valid installed version

### 3) Open the repository
Open a terminal in the `Medical Certificate Management` folder. The commands below run from there.

### 4) Create environment file for DB credentials
Create this file:

`gui/.env`

Put values in this format:

```env
DB_URL=jdbc:mysql://<host>:<port>/<database_name>
DB_USER=<username>
DB_PASSWORD=<password>
ADMIN_PASSWORD_HASH=<hash, see "Admin login" below>
```

Important:
- Put your own host, port, username and password in `gui/.env`. Nothing containing credentials is tracked by git.
- Ensure `<database_name>` matches the schema you use on Railway (for this repo it is typically `railway`).

### 5) Compile once
```powershell
mvn -f "gui/pom.xml" -DskipTests compile
```

### 6) Run the app

```powershell
mvn -f "gui/pom.xml" javafx:run
```

### 7) First run behavior
On startup, the app initializes required tables and seeds defaults (if missing). It also hashes any
password still stored as plain text, such as the sample rows, so none stays readable in the database.

## Logging in

### Doctor and patient login
- Use the Doctor ID or Patient ID from its table.
- Sample accounts (from `db/sample_data.sql` or the startup seed) use the demo password `123`.
- A doctor or patient added in the app gets a random temporary password, shown once in the confirmation message.

### Admin login
The admin password is not stored in the code or the database. Only its hash goes in `gui/.env`:

```powershell
mvn -f "gui/pom.xml" compile
java -cp gui/target/classes com.medicalcert.app.utils.PasswordHasher "your-admin-password"
```

Put the printed line in `gui/.env` as `ADMIN_PASSWORD_HASH=...`. Without it, admin login is refused.

## Optional: Apply SQL scripts manually
If needed, run in Railway SQL editor:
1. `db/schema.sql`
2. `db/sample_data.sql`

## Troubleshooting

### App starts but login fails
- Check `gui/.env`
- Confirm DB URL schema name is correct
- Confirm tables exist in that schema

### Database/table errors
- Re-run app once (auto-initializer may repair missing tables/columns)
- Or run `db/schema.sql` manually

### Build errors on new machine
- Re-check Java and Maven versions
- Run compile again:

```powershell
mvn -f "gui/pom.xml" -DskipTests compile
```

### SLF4J yellow warning in terminal
- This is a logging binding warning and typically does not block app functionality.
