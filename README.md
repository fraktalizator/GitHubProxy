# GitHub Repositories Proxy API

A simple REST API acting as a proxy to fetch GitHub (backing api v3) repositories for a specific user. It filters out forked repositories and retrieves branch details (name and last commit SHA) for each valid repository.

This project was built adhering strictly to the provided requirements, avoiding over-engineering, and keeping the architecture as straightforward as possible.

## 🛠️ Technologies & Stack

* **Java 25**
* **Spring Boot 4**
* **Gradle (Kotlin DSL)**
* **WireMock** (for integration testing)

## 🏗️ Architecture & Design Decisions

* **Structure:** Simple 3-tier architecture (`Controller` -> `Service` -> `Client`). All classes are kept within a single package with strict adherence to access modifiers. No DDD or Hexagonal architecture overhead.
* **Models:** Only two types of models are used: internal business models and DTOs.
* **Testing:** Only integration tests are provided. No mocking frameworks (like Mockito) are used. External GitHub API calls are emulated using WireMock to ensure real-world HTTP request/response validation.
* **Exclusions:** Pagination and Security configurations are intentionally omitted as per the project requirements. Webflux was not used.

## 🚀 How to Run

### Prerequisites
* Java 25 installed.
* Gradle installed (or use the included wrapper).

### Build & Run
To build the project and run the tests:
```bash
./gradlew build