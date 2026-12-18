# Name Verification System

A starter web application for comparing names detected from English screenshots against a master member list.

## Requirements
- Java JDK 21
- Maven 3.9+ (or open the folder in IntelliJ IDEA and let it import the Maven project)
- Internet connection for the first OCR run (Tesseract.js and English OCR data load from CDN)

## Run on Windows
1. Extract this ZIP.
2. Open the `NameVerificationSystem` folder in IntelliJ IDEA.
3. Wait for Maven dependencies to finish downloading.
4. Open `src/main/java/com/nameverify/NameVerificationApplication.java`.
5. Click the green Run icon next to `main`.

Or install Maven and run in the project folder:
```bat
mvn spring-boot:run
```

Then open: http://localhost:8080

## Quick start
1. Open **Members** and add your reference names (one by one).
2. Open **Scan Image** and choose a screenshot.
3. Click **Start OCR & Compare**.
4. Review/edit the extracted text in the right-hand box.
5. Click **Compare against master list**.
6. Open **Scan History** to view previous runs.

You can paste names manually, one per line, into the Detected text box and compare without OCR.

## Data storage
The app uses an embedded H2 file database at `./data/nameverify`. Your member list and scan history persist across restarts. Do not delete the `data` folder if you want to keep your records.

H2 console (development only): http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:file:./data/nameverify`
- User: `sa`
- Password: (blank)

## Matching behavior
- Exact match: FOUND
- Similar spelling at or above 82% similarity: REVIEW (not automatically counted as confirmed)
- No likely match: MISSING

Review OCR text before comparing. This is a starter matching algorithm, not a guarantee of identity. Similarity matching can be ambiguous, especially with common names or OCR errors.

## Important limitations of this starter
- OCR requires internet access the first time because Tesseract.js and its English model are loaded from a CDN.
- The app currently has no login or multi-user permissions. Run it only on a trusted local machine/network.
- It uses H2 to make the starter easy to run. It can later be migrated to MySQL.
- Uploaded image bytes are not stored; the filename and extracted comparison results are saved.
- For production, add authentication, authorization, backups, file validation, audit logging and stronger human review.
