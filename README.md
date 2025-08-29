# BFHL Java Qualifier – Starter

A minimal Spring Boot app that:
1. Calls the **generateWebhook** API on startup.
2. Picks the **final SQL query** (odd/even regNo) from `application.yml`.
3. Submits it to the returned webhook (or fallback URL) using the **JWT token in Authorization header**.
4. Stores the attempt in in-memory **H2 DB**.

## Quick Start

### 1) Requirements
- JDK 17+
- Maven 3.9+

### 2) Configure
Edit `src/main/resources/application.yml`:
```yaml
bfh:
  name: "Your Name"
  regNo: "23BCE1234"
  email: "you@example.com"
  solutionOdd: "<PASTE SQL FOR Q1>"
  solutionEven: "<PASTE SQL FOR Q2>"
```

> The last two digits of `regNo` decide which query is used (odd → Q1, even → Q2).

### 3) Run
```bash
mvn spring-boot:run
```
Or build a JAR:
```bash
mvn -DskipTests package
java -jar target/bfhl-java-qualifier-0.0.1-SNAPSHOT.jar
```

### 4) Inspect
While the app runs, open the H2 console at `/h2-console` and connect with:
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`, password: *(empty)*

### 5) GitHub & Submission
- Push the repo to GitHub: `https://github.com/<your-username>/bfhl-java-qualifier.git`
- Upload the built JAR in **Releases** (gives a stable, downloadable link).
- Provide the RAW JAR link and repository URL in your form submission.

## Notes
- Authorization header uses the token **as-is** (no `Bearer` prefix), per the test spec.
- If the returned `webhook` URL is blank, the app falls back to the public submission endpoint.
