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
- `db_cloud_cred/Railway_cred.txt` Railway database credentials reference

## New Machine Setup (Windows)
Follow these steps in order.

### 1) Install required tools
- Install JDK 17 or newer
- Install Maven 3.9 or newer
- Install VS Code (recommended)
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
Open this folder in VS Code:

`Medical Certificate Management`

### 4) Create environment file for DB credentials
Create this file:

`gui/.env`

Put values in this format:

```env
DB_URL=jdbc:mysql://<host>:<port>/<database_name>
DB_USER=<username>
DB_PASSWORD=<password>
```

Important:
- Refer to `db_cloud_cred/Railway_cred.txt` for Railway host, port, username, and password.
- Ensure `<database_name>` matches the schema you use on Railway (for this repo it is typically `railway`).

### 5) Compile once
From repo root run:

```powershell
mvn -f "gui/pom.xml" -DskipTests compile
```

### 6) Run the app

```powershell
mvn -f "gui/pom.xml" javafx:run
```

### 7) First run behavior
On startup, the app initializes required tables and seeds defaults (if missing). This helps avoid manual DB setup errors.

## Default Test Credentials
All role passwords are hardcoded as:

`123`

### Doctor login
- Use Doctor ID from the Doctors table
- Password: `123`

### Patient login
- Use Patient ID from the Patients table
- Password: `123`

### Admin login
- Password: `123`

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

---

## Step-by-Step Prompt for GitHub Copilot (New Machine Setup)
Copy this prompt into Copilot Chat on the new machine:

```text
Act as my Java setup assistant for this repository.
I am in the project root for "Medical Certificate Management".
Set up this machine so I can run the JavaFX app successfully in one go.

Requirements:
1) Verify Java and Maven versions are compatible (Java 17+, Maven 3.9+).
2) Ensure dependencies compile with Maven using gui/pom.xml.
3) Configure gui/.env for Railway DB credentials.
4) IMPORTANT: Refer to db_cloud_cred/Railway_cred.txt for Railway host, port, username, and password while preparing gui/.env.
5) Use DB_URL format: jdbc:mysql://<host>:<port>/<database_name> (use the correct database name used by this project).
6) Run compile and then run the app.
7) If any error occurs, fix it and rerun until the app launches.
8) Summarize exactly what was changed and what command should be run next time to start quickly.

Commands to use:
- mvn -f "gui/pom.xml" -DskipTests compile
- mvn -f "gui/pom.xml" javafx:run
```
