# DepartmentConnect – Smart College Academic & Career Hub

A full-stack college portal project built with React, Java, Spring Boot, Spring Data JPA and an H2 database. It is designed as a manageable final-year project that demonstrates frontend/backend integration, relational data, file handling and role-oriented workflows.

## What makes this version stronger

- **Student, Faculty and Admin experiences:** Public registration is available to students and faculty. A seeded demo administrator reviews uploaded content.
- **Department directory:** Five sample departments with department details and contact information.
- **Moderated resource library:** Faculty can upload PDF, PPT, PPTX, DOC and DOCX resources (maximum 15 MB). New uploads start as `PENDING`; the administrator can approve or reject them. Students see approved resources only.
- **Resource search:** Search the library by resource title or subject.
- **Personal bookmarks:** Students can save useful resources and return to their saved list.
- **Download tracking:** Resource downloads increment a counter in the database.
- **Placement preparation area:** A starting point for department-specific career guidance.

## Technology

- Frontend: React, Vite, JavaScript, CSS, Lucide icons
- Backend: Java 17+, Spring Boot 3.4, REST APIs
- Database: H2 with Spring Data JPA
- Build tools: Maven (backend), npm (frontend)

No Docker or MySQL installation is required. Install Java JDK 17 or later and Node.js/npm. Maven must be installed and available in the VS Code terminal. The first run requires internet to download dependencies.

## Run in VS Code (Windows PowerShell)

1. Extract the ZIP and open the `DepartmentConnect-CollegePortal` folder in VS Code.
2. Terminal 1:
   ```powershell
   cd backend
   mvn spring-boot:run
   ```
3. Terminal 2:
   ```powershell
   cd frontend
   npm install
   npm run dev
   ```
4. Open `http://localhost:5173`.

Keep both terminals running.

## Demo administrator account

- Email: `admin@departmentconnect.demo`
- Password: `Admin@12345`

The administrator account is created automatically on the first backend startup. Change this demo password before sharing a deployed instance. Do not use this demo account or password for a real college system.

## First-use walkthrough

1. Sign in as the demo administrator and open **Admin review** to see the approval queue.
2. Create a Faculty account using the registration page.
3. Sign in as Faculty and upload a department resource.
4. Sign back in as Admin and approve the upload.
5. Sign in as a Student from the same department. The approved file appears in Study resources.
6. Save the resource and open **Saved resources**.

## Main API routes

- `POST /api/auth/register` – register a Student or Faculty
- `POST /api/auth/login` – sign in
- `GET /api/departments` – list departments
- `GET /api/departments/{code}` – department detail
- `GET /api/resources/{code}?role=STUDENT&q=...` – approved student resources; Faculty/Admin can see all department resources
- `POST /api/resources` – faculty resource upload (multipart form)
- `GET /api/resources/pending?actorEmail=...` – admin approval queue
- `POST /api/resources/{id}/review?actorEmail=...&decision=APPROVED` – approve/reject a resource
- `GET /api/resources/bookmarks/{userId}` – saved resources
- `POST /api/resources/{id}/bookmark?userId=...` – save a resource
- `DELETE /api/resources/{id}/bookmark?userId=...` – remove a saved resource
- `GET /api/resources/download/{fileName}` – download a resource

H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/departmentconnect`, username `sa`, blank password).

## Important limitations and next steps

This is an academic demonstration, not a production-ready college system. Passwords are BCrypt-hashed, uploads are checked for allowed extensions and size, and the API checks the stored role for faculty uploads and admin reviews. However, the current demo does not yet use JWT/session-based authentication or CSRF protection; some demo endpoints identify the acting user through request parameters. A real deployment must replace that with authenticated server-side identity, stronger authorization, malware scanning, audit logs, secure file storage and institutional account verification. Department and faculty details are fictional sample data; placement information is guidance rather than live company listings.

## Folder structure

```
DepartmentConnect-CollegePortal/
  backend/   Spring Boot application, REST APIs and H2 database
  frontend/  React application and styles
  README.md
```
