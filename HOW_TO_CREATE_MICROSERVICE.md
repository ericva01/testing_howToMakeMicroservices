# How to Create a New Spring Boot Microservice in Your Project

This document provides a step-by-step guide on how to add a new Spring Boot microservice to your existing multi-module Gradle project. We will use a "payment" service as an example, following the conventions already established by your "customer" and "order" services.

## Introduction

Your project is structured as a multi-module Gradle build, where each service (like `customer` and `order`) is an independent Spring Boot application. To add a new microservice, you'll replicate this structure, configure its build process, set up its basic application and test environments, and integrate it into the main project build.

## Prerequisites

Before you begin, ensure you have:

*   **Java Development Kit (JDK) 21** installed and configured.
*   **Gradle** installed (or use the `gradlew` wrapper provided in the project).
*   **PostgreSQL database server** installed and running locally, or access to a PostgreSQL instance. You will need a user and database for your new service.

---

## Step 1: Create the Microservice Directory and Build File

First, create a new directory for your microservice at the same level as `customer` and `order`, and set up its `build.gradle` file.

1.  **Create the new directory:**
    ```bash
    mkdir payment
    ```

2.  **Create the `payment/build.gradle` file:**
    Copy the contents from an existing service's `build.gradle` (e.g., `customer/build.gradle`) and update the `description` field to reflect the new service's name.

    **File: `payment/build.gradle`**
    ```gradle
    plugins {
        id 'java'
        id 'org.springframework.boot' version '4.0.0'
        id 'io.spring.dependency-management' version '1.1.7'
    }

    group = 'com.example'
    version = '0.0.1-SNAPSHOT'
    description = 'payment' // Updated description

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }

    configurations {
        compileOnly {
            extendsFrom annotationProcessor
        }
    }

    repositories {
        mavenCentral()
    }

    dependencies {
        implementation 'org.springframework.boot:spring-boot-starter-web'
        implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
        implementation 'org.springframework.boot:spring-boot-starter-validation'
        compileOnly 'org.projectlombok:lombok'
        developmentOnly 'org.springframework.boot:spring-boot-devtools'
        runtimeOnly 'org.postgresql:postgresql'
        annotationProcessor 'org.projectlombok:lombok'
        testImplementation 'org.springframework.boot:spring-boot-starter-test'
        testImplementation 'com.h2database:h2' // Added for in-memory testing
    }

    tasks.named('test') {
        useJUnitPlatform()
    }
    ```
    *Note: The `testImplementation 'com.h2database:h2'` line is crucial for resolving test failures later on. We'll configure it in Step 5.*

---

## Step 2: Create the Main Application Structure

Now, set up the standard Spring Boot application entry point.

1.  **Create the source directory structure:**
    ```bash
    mkdir -p payment/src/main/java/com/example/payment
    ```

2.  **Create the `PaymentApplication.java` file:**
    This will be the main class that starts your Spring Boot application.

    **File: `payment/src/main/java/com/example/payment/PaymentApplication.java`**
    ```java
    package com.example.payment;

    import org.springframework.boot.SpringApplication;
    import org.springframework.boot.autoconfigure.SpringBootApplication;

    @SpringBootApplication
    public class PaymentApplication {

        public static void main(String[] args) {
            SpringApplication.run(PaymentApplication.class, args);
        }

    }
    ```

---

## Step 3: Add a Simple Controller (Optional but Recommended)

It's good practice to add a basic controller to verify that your service starts and responds to requests.

1.  **Create the controller directory:**
    ```bash
    mkdir -p payment/src/main/java/com/example/payment/controller
    ```

2.  **Create the `PaymentController.java` file:**
    This example provides a simple GET endpoint.

    **File: `payment/src/main/java/com/example/payment/controller/PaymentController.java`**
    ```java
    package com.example.payment.controller;

    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RestController;

    @RestController
    @RequestMapping("/api/v1/payments")
    public class PaymentController {

        @GetMapping
        public String getPayments() {
            return "List of payments";
        }
    }
    ```

---

## Step 4: Configure Application Properties for Development

Configure the database connection and server port for your development environment.

1.  **Create the resources directory:**
    ```bash
    mkdir -p payment/src/main/resources
    ```

2.  **Create the `application.properties` file:**
    Add the database connection details for PostgreSQL and set a unique server port to avoid conflicts with other services.

    **File: `payment/src/main/resources/application.properties`**
    ```properties
    server.port=8082 # Choose a port not used by other services (e.g., 8080, 8081)
    spring.datasource.url=jdbc:postgresql://localhost:5432/payment
    spring.datasource.username=user
    spring.datasource.password=password
    spring.jpa.hibernate.ddl-auto=create-drop
    spring.datasource.driver-class-name=org.postgresql.Driver
    ```

### Troubleshooting: Database Connection Issues (FATAL: password authentication failed)

If your application fails to start with errors like `FATAL: password authentication failed for user "user"` or `Peer authentication failed`, it means the application cannot connect to your PostgreSQL database. This is a common issue and requires configuring your database server, which is external to the application code.

**Steps to fix:**

1.  **Ensure your PostgreSQL database server is running.**
2.  **Verify or create the PostgreSQL user:** Make sure a user with the specified `username` (`user`) and `password` (`password`) exists in your PostgreSQL instance. If not, create them.
3.  **Create the database:** Ensure a database named `payment` (as specified in `spring.datasource.url`) exists. You can create it using `psql`:
    ```bash
    psql -U your_postgres_admin_user -c "CREATE DATABASE payment;"
    ```
    (Replace `your_postgres_admin_user` with a PostgreSQL user that has database creation privileges).
4.  **Configure `pg_hba.conf`:** This file controls PostgreSQL client authentication. If you encounter "peer authentication failed," you likely need to modify this file to allow password-based authentication (`md5` or `scram-sha-256`) for your user and database. Search online for "PostgreSQL pg_hba.conf peer authentication failed" for detailed instructions on your operating system.

---

## Step 5: Configure Application Properties for Testing

To ensure your tests run independently without requiring a live PostgreSQL connection, we'll configure them to use an in-memory H2 database.

1.  **Create the test resources directory:**
    ```bash
    mkdir -p payment/src/test/resources
    ```

2.  **Create the `application.properties` file for tests:**
    This file will override the main `application.properties` during test execution, instructing Spring Boot to use H2.

    **File: `payment/src/test/resources/application.properties`**
    ```properties
    spring.datasource.url=jdbc:h2:mem:testdb
    spring.datasource.driverClassName=org.h2.Driver
    spring.datasource.username=sa
    spring.datasource.password=password
    spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
    ```

### Troubleshooting: Test Failures due to Database (`Unable to determine Dialect`)

If your tests fail with errors like `Unable to determine Dialect without JDBC metadata` even after adding the H2 dependency, it means Spring Boot isn't automatically picking up the H2 configuration for tests. The steps above (adding H2 dependency in `build.gradle` and creating `src/test/resources/application.properties`) are designed to explicitly resolve this. Re-verify these steps carefully.

---

## Step 6: Include the New Module in the Root `settings.gradle`

For Gradle to recognize your new microservice as part of the multi-module project, you must add it to the root `settings.gradle` file.

1.  **Open `settings.gradle`** at the root of your project (e.g., `/home/eric/Documents/ISTAD/DevOps/Restaurant/settings.gradle`).

2.  **Add the new module:**
    Ensure the `payment` module is included alongside your other services:

    **File: `settings.gradle`**
    ```gradle
    rootProject.name = 'Restaurant'
    include("order")
    include("customer")
    include("payment") // Add this line
    ```

---

## Step 7: Build and Run the New Microservice

Finally, build your entire project and run your new microservice.

1.  **Build the entire project (from the root directory):**
    This command will clean previous builds, compile code, and run tests for all modules, including `payment`.
    ```bash
    ./gradlew clean build
    ```

2.  **Run the `payment` microservice (from the root directory):**
    ```bash
    ./gradlew :payment:bootRun
    ```
    Once running, you should be able to access its endpoint in your browser or with a tool like `curl`: `http://localhost:8082/api/v1/payments`.

### Troubleshooting: Gradle Command Location (`Cannot locate tasks...project 'X' not found in root project 'X'`)

If you encounter errors like `Cannot locate tasks that match ':customer:classes' as project 'customer' not found in root project 'customer'`, it means you are likely running a Gradle command from within a sub-module directory (e.g., `customer/`) but using a command format that expects to be run from the root directory.

**Solution:** Always run Gradle commands that reference specific modules (e.g., `:payment:bootRun`) from the **root directory** of your multi-module project (`/home/eric/Documents/ISTAD/DevOps/Restaurant/`).

---

## Conclusion

You have successfully created a new Spring Boot microservice, integrated it into your Gradle project, and configured its development and test environments. Remember to ensure your PostgreSQL database is correctly set up for the application to run successfully.

Feel free to ask if you have any further questions or need assistance with specific features within your new microservice!
