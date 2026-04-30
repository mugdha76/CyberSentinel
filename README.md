## Overview

This project was developed as part of our Object-Oriented Programming course to understand how cybersecurity systems detect threats.

The system simulates different types of cyber attacks such as brute force, phishing, and unauthorized access. These activities are then analyzed using rule-based logic to identify suspicious behavior.

Instead of working with real network data, the system uses simulated and file-based logs to demonstrate how intrusion detection works in a simplified way.

---

## Features

- Simulation of multiple cyber attacks (Brute Force, Phishing, Unauthorized Access)  
- Detection of suspicious activities using rule-based logic  
- Generation of alerts with severity levels (Low, Medium, High)  
- Risk scoring system for different threats  
- Dashboard interface to display logs and alerts  
- Support for reading log data from external file  
- Live simulation mode for continuous monitoring  

---

## How the System Works

When an activity is triggered (either manually or from a log file), it is first recorded as a log entry.

The detection engine then processes the activity using predefined rules:
- Multiple failed login attempts are identified as brute force attacks  
- Suspicious keywords are treated as phishing attempts  
- Unauthorized access attempts generate alerts  

If a threat is detected, the system generates an alert with severity and risk score, which is displayed on the dashboard.
