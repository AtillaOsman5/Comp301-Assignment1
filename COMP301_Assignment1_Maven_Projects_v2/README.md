# AI-generated practice reference — not for assignment submission
Java 21 and Maven required. Original Spring Boot 4.2.0 version retained; dependency availability and compilation have not been verified (Maven unavailable in generation environment).

Run in separate terminals:
1. `cd parts-inventory-service && mvn spring-boot:run`
2. `cd vehicle-service-management-template && mvn spring-boot:run`

Inventory port 8081; vehicle port 8080. Inventory source unchanged. Appointment status defaults to PENDING. Stock is checked, not decremented, as in the supplied API.

Example curl requests (fresh database, bash):
```sh
curl -i -X POST localhost:8080/api/customers -H 'Content-Type: application/json' -d '{"fullName":"Demo User","email":"demo@example.com","phone":"123"}'
curl -i -X POST localhost:8080/api/customers/1/vehicles -H 'Content-Type: application/json' -d '{"plateNumber":"34 ABC 123","brand":"Ford","model":"Focus","productionYear":2020}'
curl -i localhost:8080/api/customers/1/vehicles
curl -i -X POST localhost:8080/api/appointments -H 'Content-Type: application/json' -d '{"customerId":1,"vehicleId":1,"appointmentDate":"2026-12-15","items":[{"description":"Oil filter","partId":101,"quantity":2}]}'
curl -i localhost:8080/api/appointments/1
curl -i localhost:8080/api/customers/1/appointments
curl -i localhost:8080/api/vehicles/1/appointments
curl -i localhost:8080/api/customers/1/appointments/total
curl -i 'localhost:8080/api/appointments/search?status=PENDING&after=2026-01-01'
```
Use actual returned IDs if different. Repeat appointment POST with quantity 99999 (expect 409), partId 99999 (404), or with inventory stopped (503). Quantity zero should return 400. These are proposed manual tests, not executed results.
