# Medical Certificate Management System

[![build](https://github.com/XSHRADER/CertFlow/actions/workflows/build.yml/badge.svg)](https://github.com/XSHRADER/CertFlow/actions/workflows/build.yml)

A JavaFX desktop application for issuing and tracking medical certificates,
backed by a cloud-hosted MySQL database. Three roles — patient, doctor and
administrator — each get their own login and dashboard.

**Stack:** Java 17 · JavaFX · Maven · JDBC · HikariCP connection pooling · MySQL (Railway)

## What it does

| Role | Can |
|---|---|
| **Patient** | Log in, view their own certificates and treating-doctor records |
| **Doctor** | Log in, see their patients, issue and manage medical certificates |
| **Admin** | Log in, oversee hospitals, doctors, patients and every issued certificate |

## How it's built

```
gui/src/main/java/com/medicalcert/app/
  controller/   one JavaFX controller per screen (login + dashboard per role)
  dao/          data access — AdminDAO, DoctorDAO, PatientDAO, CertificateDAO
  model/        Hospital, Doctor, Patient, Medical_Certificate, records
  utils/        DatabaseConnection (HikariCP), DatabaseInitializer, AsyncExecutor
db/
  schema.sql        four tables: hospital, doctor, patient, medical_certificate
  sample_data.sql   seed rows for a working demo
```

Two details worth calling out:

**Connection pooling.** `DatabaseConnection` hands out pooled HikariCP
connections rather than opening a socket per query, which matters against a
remote Railway instance where each new connection costs a round trip.

**Off-thread queries.** `AsyncExecutor` keeps JDBC calls off the JavaFX
application thread, so a slow network query doesn't freeze the window.

## Security model

- **Passwords are hashed**, never stored: salted PBKDF2-HMAC-SHA256 with 600,000
  iterations, using only the JDK (`PasswordHasher`). Logins fetch the stored hash
  and compare it in Java with a constant-time check, not with `WHERE password = ?`.
  Any plain-text password left from older versions, or from the sample data, is
  hashed when the app starts.
- **No shared default password.** A doctor or patient created in the app gets a
  random temporary password, shown once. The admin password exists only as a hash
  in `gui/.env` (`ADMIN_PASSWORD_HASH`).
- **Known limitation: this is a two-tier app.** Every copy connects straight to
  MySQL with the credentials in `gui/.env`, so anyone holding a configured copy
  can reach the database directly. Role checks are enforced by the UI, not by a
  server. The fix is a third tier: a small API that alone holds the database
  credentials, authenticates each request and checks the role on the server,
  with the desktop app talking only to that API.
- There is no "change password" screen yet, so accounts keep their temporary or
  demo password.

## Running it

Full setup instructions — installing the JDK and Maven, configuring database
credentials, and loading the schema — are in
[`Medical Certificate Management/README.md`](Medical%20Certificate%20Management/README.md).

Short version, once Java 17+ and Maven 3.9+ are installed:

```bash
cd "Medical Certificate Management/gui"
mvn clean javafx:run
```

## Database credentials

Credentials are **not** in this repository. `db_cloud_cred/` and any `.env` are
gitignored. Point the app at your own MySQL instance by supplying the
connection details described in the setup guide, then load `db/schema.sql`
followed by `db/sample_data.sql`.

## License

MIT — see [LICENSE](LICENSE).
