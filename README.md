## Overview

This project was developed as part of our Object-Oriented Programming course to understand how cybersecurity systems detect threats.

The system simulates different types of cyber attacks such as brute force, phishing, and unauthorized access. These activities are then analyzed using rule-based logic to identify suspicious behavior.

Instead of working with real network data, the system uses simulated and file-based logs to demonstrate how intrusion detection works in a simplified way.

---

## Features

- Simulation of multiple cyber attacks (Brute Force, Phishing, Unauthorized Access)  
- Detection of suspicious activities using rule-based logic  
- Generation of alerts with severity levels (Low, Medium, High)  
- Basic risk scoring mechanism for different threats  
- Dashboard interface to display logs and alerts  
- Support for reading log data from external file  
- Live simulation mode for simulated real-time monitoring  

---

## Offline Mode

This project supports an Offline Mode to ensure it runs even if the MySQL database is not configured.

If the database connection fails:
- The system automatically switches to offline mode
- Default login can be used:
  - Username: admin
  - Password: admin123
- Core features like simulation, detection, and dashboard continue to work

This ensures the application is portable and can run on any system without additional setup.

---

## How the System Works

When an activity is triggered (either manually or from a log file), it is first recorded as a log entry.

The detection engine then processes the activity using predefined rules:
- Multiple failed login attempts are identified as brute force attacks  
- Suspicious keywords are treated as phishing attempts  
- Unauthorized access attempts generate alerts  

If a threat is detected, the system generates an alert with severity and risk score, which is displayed on the dashboard.

## Technologies Used

- Java (Core + Object-Oriented Programming concepts)  
- Java Swing (for graphical user interface)  
- MySQL (for database management)  
- JDBC (for database connectivity)  

---

## Project Structure

- `gui/` → Contains dashboard and login interface  
- `model/` → Includes classes like Alert, User, and Attack  
- `service/` → Contains detection logic (DetectionEngine)  
- `database/` → Handles database connection and queries  
- `util/` → Helper and utility classes  

---

## How to Run the Project

1. Open the project in VS Code or IntelliJ  
2. Make sure MySQL is installed and running  
3. Add MySQL connector JAR file in the `lib` folder  
4. Run the `Main.java` file  

---

## Team

- Mugdha Saraswat (Team Lead)  
  Worked on system design, backend logic, detection engine, and integration.

- Ankit Thakur  
  Contributed to implementation of core features, testing, and debugging.

- Vaishnavi Srivastava  
  Worked on GUI improvements, documentation, and overall project presentation.

---

## What We Learned

- Practical implementation of OOP concepts  
- Designing GUI using Java Swing  
- Connecting Java applications with databases  
- Structuring a complete multi-module project  

---

## Note

This project is simulation-based and does not detect real cyber attacks. It is designed to demonstrate how detection systems work in a simplified environment.

---

## Future Scope

- Integration with real-time log monitoring systems  
- Advanced detection techniques  
- Web-based version of the application
