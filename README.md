# Credit Card Upgrade Sample (Spring Boot + WireMock)

A minimal Spring Boot (2.7.x, Java 8+) project that exposes an API to request a credit card upgrade and calls an external *mainframe* API (z/OS Connect placeholder). Integration tests use **WireMock** to stub the external service.

## Build & Run

```bash
mvn clean package
java -jar target/creditcard-upgrade-sample-0.0.1-SNAPSHOT.jar
```

POST an upgrade request:

```bash
curl -X POST "http://localhost:8080/credit-cards/123/upgrade"   -H "Content-Type: application/json"   -d '{"customerId":"C001","targetTier":"PLATINUM"}'
```

## Why your earlier test failed

If you used `MockMvcRequestBuilders.post(UrlPattern)`, it will not compile because `MockMvc` expects a **String path** or **URI**, while WireMock's `UrlPattern` is for stubbing. In tests below, we use:
- `MockMvc` to call `"/credit-cards/{id}/upgrade"` (String)
- **WireMock** to stub the external `POST /zos/credit-cards/{id}/upgrade`

## Test

```bash
mvn -q -Dtest=*IntegrationTest test
```
