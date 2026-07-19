# Online College Management System

Spring Boot 2.7.18 (Hibernate 5.6.x) + H2 in-memory database + Swagger 2 REST API.

## Prerequisites
- JDK 8+
- Maven 3.6+
- (No separate database install needed — H2 runs in-memory inside the app itself.)

## Setup & Run
1. Build: `mvn clean install`
2. Run: `mvn spring-boot:run`  (or `java -jar target/college-management-system.jar`)
3. That's it — the app starts on port 8080 with H2 already wired up.

## H2 Web Console (browse your tables visually)
http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:college_management_db`
- User Name: `sa`
- Password: *(leave blank)*

**Note:** H2 here is in-memory — all data is wiped every time you restart the app. That's
expected and fine for development/demo. If you later need data to persist across restarts,
swap the datasource block in `application.properties` for a real database (e.g. MySQL) —
nothing in the entity/repository/service/controller layers needs to change, since they all
go through the same Hibernate/JPA abstraction.

## Swagger UI
http://localhost:8080/swagger-ui.html

## Sample cURL calls

Add a College (JSON):
```
curl -X POST http://localhost:8080/api/colleges \
  -H "Content-Type: application/json" \
  -d '{"name":"St. Xavier College","address":"123 MG Road","city":"Kolkata"}'
```

Add a College (XML):
```
curl -X POST http://localhost:8080/api/colleges \
  -H "Content-Type: application/xml" -H "Accept: application/xml" \
  -d '<College><name>IIT Kharagpur</name><address>Kharagpur</address><city>Kharagpur</city></College>'
```

Get all Colleges as XML:
```
curl http://localhost:8080/api/colleges -H "Accept: application/xml"
```

Add a Department to College 1:
```
curl -X POST http://localhost:8080/api/departments/college/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Computer Science"}'
```

Add a Faculty to College 1:
```
curl -X POST http://localhost:8080/api/faculties/college/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Dr. A. Sharma","designation":"Professor","email":"a.sharma@college.edu"}'
```

Assign Faculty 1 to Department 1:
```
curl -X PUT http://localhost:8080/api/faculties/1/department/1
```

Assign Faculty 1 as HOD of Department 1:
```
curl -X PUT http://localhost:8080/api/departments/1/hod/1
```

Get HOD name by department name:
```
curl http://localhost:8080/api/departments/name/Computer%20Science/hod
```

Full endpoint list is documented in the PDF and visible live in Swagger UI.
