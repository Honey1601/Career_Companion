🌟 Smart Companion - Career Development Assistant
A Java-based career development assistant that empowers users to manage their career journey through resume management, goal tracking, task organization, and job description matching.
This project aims to bridge the gap between career goals and real-world opportunities using technology.

✨ Features (Current Implementation)
- Resume Management – Store and manage multiple resume versions
- Goal Tracking – Set, track, and achieve career goals with associated tasks
- Task Management – Create and organize tasks with status tracking
- Job Description Matching – Analyze job descriptions and match them with resumes
- Roadmap Visualization – View career roadmaps for different growth paths

🛠️ Prerequisites
- Java JDK 11 or higher
- MySQL Server 8.0 or higher
- Maven (for building from source)

⚡ Installation
1. **Clone the repository**
```bash
git clone https://github.com/Honey1601/Smart_Companion
cd SmartCompanion
```

2. ***Set up the database***
- Create a MySQL database named smart_companion
- Import schema from: src/SQLSchema.sql

3. **Configure database connection**
- Update connection details in: src/databaseConnection/DBConnection.java

🎮 Usage

📌 Main Menu
- Navigate through sections using the command-line interface.

📄 Resume Section

➕ Add new resumes

👀 View existing resumes

🔍 Compare resumes with job descriptions

🎯 Goals & Tasks

📝 Set career goals

✅ Create & manage tasks

📊 Track progress

🧾 Job Matching

📂 Analyze job descriptions

📈 Get matching scores with your resume

🔑 Identify skill gaps


📂 Project Structure
```bash
src/
├── app/                # Main application class
├── cli/                # Command-line interface components
├── databaseConnection/ # Database connection handling
├── model/              # Data models
└── service/            # Business logic services
data/                   # Data files and exports
```

🚀 Future Enhancements
- Web Application (Spring Boot + React) / Mobile App Development
- AI-Powered Resume Builder
- Job Market Analytics
- LinkedIn & Job Board Integration
- Learning Platform Integration (Coursera, Udemy, etc.)
- Calendar Sync (Google Calendar)
- Personalized Learning Paths
- Custom Notifications
- Data Encryption & MFA
- API Development
- Custom Reports & Exports
- Interactive Dashboards

