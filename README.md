# Setup & Execution Guide: Daily Routine & Habit Consistency Tracker

## Software Requirements
Before running the project, ensure the following software tools are installed on your system:

1. **Java Development Kit (JDK) 17 or higher (JDK 21 LTS recommended)**
   * **Download:** [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [Eclipse Temurin (OpenJDK)](https://adoptium.net/)
   * Verify installation in your terminal/command prompt:
     ```cmd
     java -version
     javac -version
     ```

2. **JavaFX SDK (Version 17 or 21, matching your JDK version)**
   * Since Java 11, JavaFX is decoupled from the standard JDK and must be downloaded separately.
   * **Download:** [Gluon JavaFX Downloads](https://gluonhq.com/products/javafx/)
   * **Installation:** Extract the downloaded `.zip` archive to a permanent directory (e.g., `C:\javafx-sdk-21.0.13.1` on Windows or `/usr/local/javafx-sdk-21` on Linux/macOS).

3. **Code Editor or IDE (Choose one)**
   * **Visual Studio Code** (with the *Extension Pack for Java* installed)
   * **IntelliJ IDEA Community Edition**
   * **Eclipse IDE for Java Developers**

## Project Directory Setup
Organize your project folder (`D:\2-1\java project` or `HabitTracker/`) with the two Java source files as shown below:

```text
HabitTracker/
├── HabitEntry.java
└── HabitTrackerApp.java