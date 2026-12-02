\# Smart Expense Manager



A desktop-based expense management application developed using \*\*Java, JavaFX, Maven, and SQLite\*\*. The application is designed to help users manage financial transactions and maintain organized expense records through a graphical user interface.



\## Overview



Smart Expense Manager is a Java-based desktop application that provides a structured way to record and manage financial transactions. It uses JavaFX for the graphical user interface and SQLite for local database storage.



The project follows a modular structure that separates database connectivity, transaction models, and repository operations.



\## Technologies Used



| Technology | Purpose |

|---|---|

| Java | Core application development |

| JavaFX | Graphical User Interface |

| SQLite | Local database management |

| JDBC | Database connectivity |

| Maven | Dependency and build management |



\## Project Structure



```text

SmartExpenseManager/

│

├── src/

│   ├── main/

│   │   └── java/

│   │       ├── com/example/

│   │       │   └── App.java

│   │       │

│   │       └── smartexpense/

│   │           ├── Main.java

│   │           ├── database/

│   │           │   └── DatabaseConnection.java

│   │           ├── model/

│   │           │   └── Transaction.java

│   │           └── repository/

│   │               └── TransactionRepository.java

│   │

│   └── test/

│       └── java/

│           └── com/example/

│               └── AppTest.java

│

├── pom.xml

└── .gitignore

```



\## Key Components



\- \*\*Main:\*\* Application entry point.

\- \*\*DatabaseConnection:\*\* Handles SQLite database connectivity.

\- \*\*Transaction:\*\* Represents transaction data.

\- \*\*TransactionRepository:\*\* Manages transaction-related database operations.

\- \*\*App:\*\* Contains the Maven project's application entry-point class.



\## Prerequisites



Make sure the following are installed:



\- Java JDK

\- Apache Maven

\- Visual Studio Code or another Java IDE



\## Installation and Setup



\*\*1. Clone the repository\*\*



```bash

git clone https://github.com/Harshithd-10/personal-expense-manager-.git

```



\*\*2. Navigate to the project directory\*\*



```bash

cd personal-expense-manager-

```



\*\*3. Open the project in your IDE\*\*



Open the folder containing `pom.xml` as a Maven project.



\*\*4. Resolve Maven dependencies\*\*



```bash

mvn clean install

```



\*\*5. Run the application\*\*



Run the configured JavaFX main class through your IDE or Maven JavaFX plugin. Ensure that the main class configured in `pom.xml` matches the actual package and class name.



\## Database



The application uses SQLite for local data storage. JDBC is used to establish database connectivity and perform database operations.



The database file is maintained locally and is excluded from version control.



\## Future Improvements



\- Expense categorization and filtering.

\- Monthly and yearly expense summaries.

\- Graphical expense analytics.

\- Budget planning and tracking.

\- Exporting financial reports.



\## Author



\*\*Harshith Dhulipalla\*\*



Computer Science and Engineering



GitHub: \[Harshithd-10](https://github.com/Harshithd-10)



\---



\*Developed as a Java-based desktop application project.\*

