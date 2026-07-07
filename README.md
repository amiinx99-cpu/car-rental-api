# Car Rental System — Java (Spring Boot) API

Converted from the original C# ASP.NET Web API project. Same functionality, same database schema, clean layered architecture:

```
src/main/java/com/carrental/system/
├── model/          # JPA entities mapped to your existing SQL Server tables
│   ├── Customer.java
│   ├── Vehicle.java
│   ├── User.java
│   ├── Rental.java
│   └── Payment.java
├── dto/            # Request/response objects exposed by the API
│   ├── ApiResponse.java   (generic wrapper, replaces Response.cs)
│   ├── CustomerDTO.java
│   ├── VehicleDTO.java
│   ├── UserDTO.java
│   ├── RentalDTO.java
│   └── PaymentDTO.java
├── repository/     # Spring Data JPA interfaces (replace the raw ADO.NET SQL in *Helper.cs)
│   ├── CustomerRepository.java
│   ├── VehicleRepository.java
│   ├── UserRepository.java
│   ├── RentalRepository.java
│   └── PaymentRepository.java
├── service/        # Business logic (replaces *Helper.cs classes)
│   ├── CustomerService.java
│   ├── VehicleService.java
│   ├── UserService.java
│   ├── RentalService.java
│   └── PaymentService.java
└── controller/     # REST endpoints (replaces *Controller.cs classes)
    ├── CustomerController.java
    ├── VehicleController.java
    ├── UserController.java
    ├── RentalController.java
    └── PaymentController.java
```

## Endpoints

| Resource  | Method | Path                                          | Notes |
|-----------|--------|------------------------------------------------|-------|
| Customers | GET    | `/api/customers`                                | all |
|           | GET    | `/api/customers/{id}`                           | one |
|           | POST   | `/api/customers`                                | add |
|           | PUT    | `/api/customers/{id}`                           | update |
|           | DELETE | `/api/customers/{id}`                           | delete |
| Vehicles  | (same pattern)                                    | `/api/vehicles` |
| Users     | (same pattern)                                    | `/api/users` |
| Rentals   | GET/POST/PUT/DELETE                               | `/api/rentals`, plus `PUT /api/rentals/return/{rentalId}/{vehicleId}` |
| Payments  | GET/POST/PUT/DELETE                               | `/api/payments`, plus `GET /api/payments/revenue` and `PUT /api/payments/status/{paymentId}/{status}` |

## Business logic preserved from the original code

- **AddRental**: computes `TotalDays`/`TotalAmount` and sets the vehicle to `"Rented"`.
- **ReturnVehicle**: computes actual rented days (minimum 1) and amount, marks rental `"Returned"`, sets vehicle back to `"Available"`.
- **AddPayment**: if the payment `status` is `"Completed"`, automatically marks the related rental as returned and frees the vehicle (same behavior as `Paymenthelper.cs`).
- **DeleteRental**: deletes related payments first, then the rental (avoids FK constraint errors).
- **GetTotalRevenue**: sums `Amount` for payments with `status = 'Completed'`.

## Key improvements over the original C# code

1. **No more raw SQL / string concatenation.** The original helpers built SQL by string-concatenating user input directly into queries (e.g. `AddCustomer`, `AddVehicle`), which is a **SQL injection vulnerability**. Spring Data JPA/Hibernate uses parameterized queries automatically.
2. **Layered separation.** Entities (model) never leave the service layer; controllers only see DTOs.
3. Joined data (e.g. `CustomerName`/`VehicleName` on rentals and payments) is now derived from real JPA relationships (`@ManyToOne`) instead of manual SQL joins.

## Setup

1. Update `src/main/resources/application.properties` with your SQL Server credentials.
   - The original project used Windows Integrated Security. The plain JDBC driver here needs SQL Server auth (username/password). See the comment in `application.properties` for the integrated-auth alternative (Windows only, requires the `mssql-jdbc_auth` native DLL).
2. Build and run:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
3. API will be available at `http://localhost:8080/api/...`

## Requirements

- Java 17+
- Maven 3.6+
- SQL Server with the existing `CarRentalDB` database/tables from the original project
