# simple-bookstore

A small Spring Boot application that implements [`ApiDesign.md`](../ApiDesign.md) and [`DatabaseDesign.md`](../DatabaseDesign.md): 11 endpoints, 5 tables, no login.

**The source code in `src/` is generated.** It is copied out of [`SampleCode.md`](../SampleCode.md) by [`extract-from-samplecode.ps1`](extract-from-samplecode.ps1). To change the code, edit `SampleCode.md` and run the script again. Do not edit `src/` by hand.

## Run

Java 17 or later and Maven 3.8 or later are needed.

```powershell
mvn -DskipTests package
java -jar target/bookstore-1.0.0.jar --server.port=8081
```

The app uses the H2 in-memory database. Console JDBC URL: `jdbc:h2:mem:bookstoredb`, user `sa`, empty password.

## Test

With the app running on port 8081, run from this folder:

```powershell
powershell -ExecutionPolicy Bypass -File traceability-tests.ps1
```

The script makes 81 checks that compare the running app with the two design documents. The last result is in [`TRACEABILITY_RESULTS.txt`](TRACEABILITY_RESULTS.txt), and the explanation is in [`../docs/DESIGN_TRACEABILITY.md`](../docs/DESIGN_TRACEABILITY.md).
