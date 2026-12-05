# Placement Student Application

A web application where students sign in with Google, see only the placement offers they are eligible for, and apply with a CV. Admins create offers and review applications.

**Eligibility** is computed from the student's domain, specialisation and their credit-weighted grade (CGPA) over all graded courses up to the current date. Grade and profile details are stored automatically with each application.

## Features
- **Google OAuth2 login with role-based access (RBAC)**: `ADMIN` and `USER` (student), using separate Google accounts
- **Student**: profile and live grade, eligible offers only, apply with PDF CV and optional note, track status and comments
- **Admin**: add organisations, create offers with domain/specialisation filters and minimum grade, view CVs, accept or reject with comments
- **Validation and error handling**: expected errors return clean 4xx JSON responses, not 500

## Tech stack
| Layer | Technology |
|---|---|
| Frontend | React 18, Vite, React Router |
| Backend | Spring Boot 3.2, Spring Security (OAuth2/OIDC), Spring Data JPA |
| Database | MySQL 8 |
| Language | Java 17 |

## Project structure
```
.
├── pom.xml
├── src/main/java/com/esd/placement/
│   ├── config/      SecurityConfig (OAuth2 + RBAC)
│   ├── model/       JPA entities
│   ├── repo/        Spring Data repositories
│   ├── service/     PlacementService (grade + eligibility + apply)
│   └── web/         REST controllers, ApiException, ErrorHandler
├── src/main/resources/application.properties
├── frontend/        React app (Vite)
├── db/              create_academic.sql, alter_academic.sql, insert_academic.sql
└── docs/            Project report (class diagram, OR mapping, SQL, endpoints)
```

## Prerequisites
JDK 17+, Maven 3.8+, Node.js 18+, MySQL 8, and a Google account to create OAuth credentials.

## Setup

### 1. Database
Run the scripts in this order:
```bash
mysql -u root -p < db/create_academic.sql
mysql -u root -p < db/alter_academic.sql
mysql -u root -p < db/insert_academic.sql
```
Before running `insert_academic.sql`, replace the sample student emails with your test Google accounts. A Google account only gets the student role if its email exists in the `Students` table.

### 2. Google OAuth credentials
1. In Google Cloud Console, create a project and configure the OAuth consent screen (External). Add your test accounts as test users.
2. Create an OAuth client ID of type **Web application**.
3. Add this authorised redirect URI: `http://localhost:8080/login/oauth2/code/google`

### 3. Environment variables
Secrets are read from environment variables and are never stored in the repository.

| Variable | Description |
|---|---|
| `GOOGLE_CLIENT_ID` | OAuth client ID |
| `GOOGLE_CLIENT_SECRET` | OAuth client secret |
| `ADMIN_EMAILS` | Comma-separated Google emails that get the ADMIN role |
| `DB_USER` | MySQL user (default `root`) |
| `DB_PASS` | MySQL password |
| `UPLOAD_DIR` | Optional: folder for uploaded CVs (default `uploads`) |

PowerShell:
```powershell
$env:GOOGLE_CLIENT_ID="..."
$env:GOOGLE_CLIENT_SECRET="..."
$env:ADMIN_EMAILS="admin@gmail.com"
$env:DB_USER="root"
$env:DB_PASS="..."
```
macOS/Linux: use `export NAME="value"`.

### 4. Run the backend (port 8080)
```bash
mvn spring-boot:run
```

### 5. Run the frontend (port 5173)
```bash
cd frontend
npm install
npm run dev
```
Open **http://localhost:5173**. The Vite dev server proxies `/api`, `/oauth2`, `/login` and `/logout` to the backend.

## Roles
| Role | How it is assigned |
|---|---|
| ADMIN | Email is listed in `ADMIN_EMAILS` |
| USER | Email exists in the `Students` table |
| none | Any other Google account: no access |

## Class diagram
```mermaid
classDiagram
 Student "*" --> "1" Domain
 Student "*" --> "1" Specialisation
 Student "1" --> "*" StudentCourse
 StudentCourse "*" --> "1" Course
 StudentCourse "*" --> "0..1" Grade
 Organisation "1" --> "*" Placement
 Placement "1" --> "*" PlacementFilter
 PlacementFilter "*" --> "0..1" Domain
 PlacementFilter "*" --> "0..1" Specialisation
 Placement "1" --> "*" PlacementStudent
 Student "1" --> "*" PlacementStudent
 class Student{rollNumber;firstName;lastName;email;photographPath;cgpa;totalCredits;graduationYear}
 class Placement{profile;description;intake;minimumGrade}
 class PlacementStudent{cvApplication;about;gradeAtApplication;acceptance;comments;date}
```
`Placement_Student` is the association class that resolves the many-to-many relationship between students and placements.

## Business rules
- Grade = SUM(grade_points x credits) / SUM(credits) over graded courses
- Eligible if grade >= offer minimum grade AND (offer has no filters OR a filter matches the student's domain and specialisation; empty filter column means any)
- CV must be a valid PDF of at most 2 MB; one application per student per offer

## API summary
| Method | Path | Role |
|---|---|---|
| GET | `/api/me` | public |
| GET | `/api/student/profile` | USER |
| GET | `/api/student/offers` | USER |
| POST | `/api/student/apply/{placementId}` | USER |
| GET | `/api/student/applications` | USER |
| GET | `/api/admin/lookups` | ADMIN |
| POST | `/api/admin/organisations` | ADMIN |
| POST | `/api/admin/placements` | ADMIN |
| GET | `/api/admin/applications` | ADMIN |
| PUT | `/api/admin/applications/{id}` | ADMIN |
| GET | `/api/admin/applications/{id}/cv` | ADMIN |

## Frontend routes
`/student/offers`, `/student/applications`, `/admin/applications`, `/admin/create-offer`

## Where to change things
- Eligibility / grade rule: `service/PlacementService.java` (`computeGrade`, `eligible`)
- New field: entity in `model/`, column in the `db/` scripts, map in the controller, field in `frontend/src`
- Roles / login: `config/SecurityConfig.java` and `ADMIN_EMAILS`
- Error handling: `web/ErrorHandler.java`, `web/ApiException.java`
- Endpoints: `web/StudentController.java`, `web/AdminController.java`
- UI pages and routes: `frontend/src/App.jsx`, `StudentView.jsx`, `AdminView.jsx`

## Database design
The OR mapping and full SQL scripts are in the project report under `docs/`.

## Troubleshooting
| Problem | Fix |
|---|---|
| `Access denied for user 'root'` | `DB_PASS` is wrong, or variables were not set in the terminal that runs the backend |
| `redirect_uri_mismatch` | The redirect URI in Google must match exactly, including `http` and the port |
| `access_denied` from Google | Add the account as a test user on the consent screen |
| Signed in but "not registered" | The email is not in `Students` and is not in `ADMIN_EMAILS` |
| `Schema-validation: missing table` | Run the SQL scripts in order |