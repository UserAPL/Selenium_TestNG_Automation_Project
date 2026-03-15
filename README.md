# Selenium TestNG Automation Framework

## Overview

This project is a **UI Test Automation Framework** built using **Selenium WebDriver, Java, Maven, and TestNG**.
It follows a structured automation framework design with utilities for screenshots, reporting, and validations.

The framework automates UI test cases and supports report generation and screenshot capture.

---

# Tech Stack

* Java
* Selenium WebDriver
* TestNG
* Maven
* Page Object Model (POM)

---

# Project Structure

```
Selenium_TestNG_Automation_Project
│
├── src
│   ├── main
│   │   ├── java
│   │   │
│   │   └── resources
│   │       └── application.properties
│   │
│   └── test
│       ├── java
│       │   └── com.test
│       │       ├── Page
│       │       │   Page Object classes
│       │       │
│       │       ├── testcases
│       │       │   TestNG test classes
│       │       │
│       │       ├── utilities
│       │       │   Screenshot utilities and helper methods
│       │       │
│       │       ├── validators
│       │       │   Validation logic
│       │       │
│       │       └── report
│       │           Extent report listener
│       │
│       └── resources
│           ├── application.properties
│           └── statement.pdf
│
├── reports
│   ├── screenshots
│   └── spark
│       └── screenshots
│
├── Screenshots
│
├── test-output
│
├── target
│
├── .gitignore
├── pom.xml
├── testng.xml
└── README.md
```

---

# Git Ignored Files and Folders

The following files are **ignored using `.gitignore`** because they are generated during execution:

```
target/
Screenshots/
reports/screenshots/
reports/spark/screenshots/
test-output/
output.txt
statement.pdf
```

These folders are created automatically during test execution.

---

# Setup Instructions

### 1 Clone the repository

```
git clone https://github.com/UserAPL/Selenium_TestNG_Automation_Project
```

### 2 Import into Eclipse

```
File → Import → Existing Maven Project
```

### 3 Install dependencies

```
mvn clean install
```

---

# Running the Tests

Run using TestNG:

```
Right Click → testng.xml → Run As → TestNG Suite
```

---

# Test Reports

After execution, reports will be generated inside:

```
reports/
```

Screenshots captured during failures are stored inside:

```
Screenshots/
```

---

# Author

Arna Pal
