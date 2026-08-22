# EduForge — Learn • Practice • Master

EduForge is a comprehensive, student-focused web educational and practice platform designed specifically for college computer science and engineering students (B.Tech, BCA, B.Sc CS/IT, MCA, M.Sc CS/IT).

---

## 🚀 Features Overview

### 🎓 Student Features
- **Multi-Program Hierarchy**: Dynamic navigation across Course → Semester → Subject → Topic → Learning Content → Practice → Test.
- **Rich Learning Modules**: Topic-wise explanations, beginner analogies ("Explain Simply"), key definitions, code examples, mathematical formulas, and revision summaries.
- **Interactive Practice System**:
  - **MCQs**: Multiple-choice questions with explanations and instant score evaluation.
  - **Output Prediction**: Predict code execution output.
  - **Debugging**: Analyze and fix code logic errors.
  - **Coding Practice**: View problem statements, sample inputs/outputs, and reference solutions.
- **Timed Test Engine**: Simulated topic and subject evaluation tests with real-time countdown timer, automatic submission, score breakdown, and answer explanations.
- **Gamification & Analytics**:
  - **XP & Levels**: Earn XP for learning and practice activities (Beginner, Learner, Practitioner, Problem Solver, Master).
  - **Learning Streak**: Daily active streak tracking.
  - **Badges**: Unlockable achievement badges based on activity milestones.
  - **Weak-Topic Detection**: Automated identification of topics with accuracy < 60% with targeted practice recommendations.
- **Student Profile & Global Search**: Update profile details, view earned badges, and search across courses, subjects, topics, and definitions.

### 🛡️ Admin Features
- **Dashboard Overview**: Metrics for registered students, active courses, subjects, topics, questions, and tests.
- **Complete Content Management (CRUD)**:
  - Manage Courses (B.Tech, BCA, MCA, etc.)
  - Manage Subjects & Semesters
  - Manage Topics
  - Manage Learning Content (Explanations, Definitions, Examples, Formulas, Important Points)
  - Manage Question Bank (MCQ, Output Prediction, Debugging, Programming)
  - Manage Evaluation Tests
  - Manage Student Accounts (Activate/Deactivate/Delete)

---

## 🛠️ Locked Technology Stack

- **Backend**: Java 21, Java Servlets 4.0, JSP, JDBC, Apache Tomcat 9.0 (Embedded)
- **Database**: MySQL 8.0 (MySQL JDBC Driver connector-j 8.3.0)
- **Frontend**: HTML5, Vanilla CSS3 (Custom Dark Mode Design System), JavaScript (ES6)
- **Build & Dependencies**: Standalone JAR libraries in `lib/` + Maven `pom.xml` build configuration

---

## 🔑 Demo Development Credentials

| Account Role | Email Address | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@eduforge.com` | `admin123` |
| **Student** | `student@eduforge.com` | `student123` |

---

## ⚙️ How to Setup and Run

### 1. Database Setup
1. Ensure MySQL Server is running locally on port `3306`.
2. Import the schema and seed data into MySQL using the command line or MySQL Workbench:
   ```bash
   mysql -u root -p < database/eduforge.sql
   ```
   *(Default configuration in `DBConnectionUtil.java`: URL `jdbc:mysql://localhost:3306/eduforge`, User `root`, Password `root123`)*

### 2. Compile Java Source Files
Compile all Java classes into `build/classes` and `src/main/webapp/WEB-INF/classes`:
```powershell
javac -cp "lib/*" -d build/classes (Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName)
javac -cp "lib/*" -d src/main/webapp/WEB-INF/classes (Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName)
```

### 3. Launch Embedded Tomcat Server
Run the built-in `ServerLauncher` main class:
```powershell
java -cp "build/classes;lib/*" com.eduforge.ServerLauncher
```

### 4. Access the Application
Open your web browser and navigate to:
```
http://localhost:8080/
```

---

## 📁 Project Directory Structure

```
EduForge/
├── database/
│   └── eduforge.sql              # Database schema & demo seed data
├── lib/                          # Embedded Tomcat & JDBC JAR libraries
├── src/
│   └── main/
│       ├── java/
│       │   └── com/eduforge/
│       │       ├── controller/   # Servlets (Student & Admin routes)
│       │       ├── dao/          # Data Access Objects (PreparedStatement SQL)
│       │       ├── filter/       # AuthenticationFilter (Role & Security)
│       │       ├── model/        # Domain Models (User, Subject, Test, etc.)
│       │       ├── service/      # Business Logic (Gamification, Recommendations, Practice)
│       │       ├── util/         # Database Connection, Session, Password Utilities
│       │       └── ServerLauncher.java # Embedded Tomcat launcher main class
│       └── webapp/
│           ├── css/
│           │   └── style.css     # Master CSS3 Design System (Dark mode)
│           ├── js/
│           │   └── main.js       # Client-side UI utilities (timer, tabs, radio card options)
│           ├── WEB-INF/
│           │   ├── jsp/          # Modular JSPs (auth, student, admin, common, error)
│           │   └── web.xml       # Servlet 4.0 Deployment Descriptor
│           └── index.jsp         # Platform Landing Homepage
├── pom.xml                       # Maven build descriptor
└── README.md                     # Project documentation
```
