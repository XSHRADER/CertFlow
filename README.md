# CertFlow

[![build](https://github.com/XSHRADER/CertFlow/actions/workflows/build.yml/badge.svg)](https://github.com/XSHRADER/CertFlow/actions/workflows/build.yml)

A desktop app for issuing medical certificates, written in Java 17 with JavaFX,
JDBC and MySQL.

| role | can |
|---|---|
| Patient | see their certificates and save one as a PDF |
| Doctor | add patients and issue certificates |
| Admin | add doctors, and see all doctors and their patients |

## Running it

You need JDK 17, Maven 3.9 and a MySQL database. Put the connection details in
`gui/.env` as described in the
[setup guide](Medical%20Certificate%20Management/README.md), then:

```bash
cd "Medical Certificate Management"
mvn -f gui/pom.xml javafx:run
```

The tables and three sample doctors are created on the first start.

## Structure

Everything is in `Medical Certificate Management/`:

```
gui/src/main/java/com/medicalcert/app/
  controller/   one controller per screen
  dao/          SQL for admins, doctors, patients and certificates
  model/        data classes
  utils/        connection pool, table setup, password hashing, background tasks
db/
  schema.sql    hospital, doctor, patient, medical_certificate
```

Connections come from a HikariCP pool, because opening one to a remote database
is slow. Queries run on a background thread, so the window does not freeze.

## Security

Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes with 600,000
iterations. New doctors and patients get a random temporary password that is
shown once. The admin password hash is in `gui/.env`, which is not in the
repository.

Known problems:

- The app connects straight to MySQL, so anyone who has a configured copy also
  has the database credentials, and roles are only enforced in the interface.
  Fixing this needs a server between the app and the database.
- Passwords cannot be changed in the app yet.

## License

[MIT](LICENSE)
