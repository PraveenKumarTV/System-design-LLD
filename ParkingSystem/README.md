# Parking Lot Management System – LLD

## 1. Overview

A Parking Lot Management System designed using Object-Oriented Design principles.

The system manages parking lots, floors, parking spots, vehicles, and parking tickets.

The primary objective is to:

- Find an appropriate parking spot for an incoming vehicle.
- Allocate the spot to the vehicle.
- Generate a parking ticket.
- Track parking duration.
- Calculate the parking fee during vehicle exit.
- Release the parking spot after the vehicle exits.

## 2. Core Entities

The system consists of five core entities:

- ParkingLot
- ParkingFloor
- ParkingSpot
- Vehicle
- Ticket

## 3. Database Schema

The database follows a relational model using primary keys and foreign keys to establish relationships.

### 3.1 ParkingLot

| Attribute | Data Type    | Description         |
| --------- | ------------ | ------------------- |
| id        | BIGINT       | Primary key         |
| name      | VARCHAR(100) | Parking lot name    |
| address   | VARCHAR(255) | Parking lot address |

### 3.2 ParkingFloor

| Attribute          | Data Type   | Description                  |
| ------------------ | ----------- | ---------------------------- |
| id                 | BIGINT      | Primary key                  |
| name               | VARCHAR(50) | Floor name                   |
| lot_id             | BIGINT      | FK → ParkingLot.id           |
| other_meta_details | JSON        | Additional floor information |

### 3.3 ParkingSpot

| Attribute          | Data Type   | Description                         |
| ------------------ | ----------- | ----------------------------------- |
| id                 | BIGINT      | Primary key                         |
| floor_id           | BIGINT      | FK → ParkingFloor.id                |
| spot_number        | VARCHAR(20) | Spot identification number          |
| status             | ENUM        | AVAILABLE, OCCUPIED, OUT_OF_SERVICE |
| other_meta_details | JSON        | Additional spot information         |

### 3.4 Vehicle

| Attribute           | Data Type    | Description                 |
| ------------------- | ------------ | --------------------------- |
| id                  | BIGINT       | Primary key                 |
| name                | VARCHAR(100) | Vehicle/owner name          |
| registration_number | VARCHAR(20)  | Vehicle registration number |
| contact             | VARCHAR(15)  | Contact information         |
| type                | VARCHAR(30)  | Vehicle type                |

### 3.5 Ticket

| Attribute  | Data Type     | Description                  |
| ---------- | ------------- | ---------------------------- |
| id         | BIGINT        | Primary key                  |
| vehicle_id | BIGINT        | FK → Vehicle.id              |
| spot_id    | BIGINT        | FK → ParkingSpot.id          |
| start_time | DATETIME      | Entry timestamp              |
| end_time   | DATETIME      | Exit timestamp               |
| price      | DECIMAL(10,2) | Parking fee                  |
| status     | ENUM          | ACTIVE, COMPLETED, CANCELLED |

### Database Relationships

- One ParkingLot has multiple ParkingFloors.
- One ParkingFloor has multiple ParkingSpots.
- One Vehicle can have multiple Tickets over time.
- One ParkingSpot can be associated with multiple Tickets over time.
- A ParkingSpot can have only one active Ticket at a time.

**Foreign key placement:**

- lot_id is stored in ParkingFloor.
- floor_id is stored in ParkingSpot.
- vehicle_id and spot_id are stored in Ticket.

The foreign key is stored on the many side of a one-to-many relationship.

## 4. Object-Oriented Design

In the object-oriented approach, relationships are established using object references instead of storing foreign key IDs.

### 4.1 ParkingLot

**Attributes:**

- id
- name
- List\<ParkingFloor> floors

**Methods:**

- findAvailableSpot(Vehicle vehicle)

**Responsibilities:**

- Represents the entire parking facility.
- Maintains a collection of parking floors.
- Searches across floors for an available parking spot.

### 4.2 ParkingFloor

**Attributes:**

- id
- name
- List\<ParkingSpot> spots

**Methods:**

- findAvailableSpot(Vehicle vehicle)

**Responsibilities:**

- Represents an individual parking floor.
- Maintains a collection of parking spots.
- Finds an available spot that can accommodate the given vehicle.

### 4.3 ParkingSpot

**Attributes:**

- id
- spotNumber
- status
- type

**Methods:**

- getStatus()
- canFit(Vehicle vehicle)
- occupy()
- release()

**Responsibilities:**

- Represents an individual parking space.
- Maintains its availability status.
- Checks whether a vehicle can fit.
- Handles occupancy and release operations.

### 4.4 Vehicle

**Attributes:**

- id
- name
- registrationNumber
- contact
- type

**Responsibilities:**

- Represents a vehicle entering the parking lot.
- Contains vehicle-related information.
- Does not directly allocate a parking spot.

### 4.5 Ticket

**Attributes:**

- id
- Vehicle vehicle
- ParkingSpot spot
- startTime
- endTime
- price
- status

**Methods:**

- setDetails()
- getDetails()
- calculateDuration()
- calculatePrice()

**Responsibilities:**

- Represents a parking session.
- Maintains vehicle and parking spot references.
- Tracks entry and exit timestamps.
- Calculates parking duration and applicable charges.

## 5. Class Diagram

mermaid

```
classDiagram
    class ParkingLot {
        -String id
        -String name
        -List~ParkingFloor~ floors
        +findAvailableSpot(Vehicle) ParkingSpot
    }

    class ParkingFloor {
        -String id
        -String name
        -List~ParkingSpot~ spots
        +findAvailableSpot(Vehicle) ParkingSpot
    }

    class ParkingSpot {
        -String id
        -String spotNumber
        -SpotStatus status
        -SpotType type
        +getStatus() SpotStatus
        +canFit(Vehicle) boolean
        +occupy()
        +release()
    }

    class Vehicle {
        -String id
        -String name
        -String registrationNumber
        -String contact
        -VehicleType type
    }

    class Ticket {
        -String id
        -Vehicle vehicle
        -ParkingSpot spot
        -LocalDateTime startTime
        -LocalDateTime endTime
        -double price
        -TicketStatus status
        +calculateDuration()
        +calculatePrice()
    }

    class ParkingService {
        +parkVehicle(Vehicle) Ticket
        +unparkVehicle(String) Ticket
    }

    ParkingLot "1" *-- "1..*" ParkingFloor
    ParkingFloor "1" *-- "1..*" ParkingSpot
    Vehicle "1" -- "0..*" Ticket
    ParkingSpot "1" -- "0..*" Ticket
    ParkingService ..> ParkingLot
    ParkingService ..> Ticket

```

### Relationship Explanation

| Relationship                | Type        | Explanation                                  |
| --------------------------- | ----------- | -------------------------------------------- |
| ParkingLot → ParkingFloor   | One-to-Many | A parking lot contains multiple floors       |
| ParkingFloor → ParkingSpot  | One-to-Many | A floor contains multiple spots              |
| Vehicle → Ticket            | One-to-Many | A vehicle can have multiple parking sessions |
| ParkingSpot → Ticket        | One-to-Many | A spot can have multiple tickets over time   |
| ParkingService → ParkingLot | Dependency  | Service uses the lot to find available spots |

The composition relationship indicates that floors belong to a parking lot and spots belong to a floor.

## 6. ParkingService

ParkingService is responsible for coordinating parking operations.

Instead of putting the entire parking workflow inside ParkingLot or Vehicle, a separate service handles the business operations.

**Methods:**

- parkVehicle(Vehicle vehicle)
- unparkVehicle(String ticketId)

**Responsibilities:**

- Receive vehicle parking requests.
- Find an appropriate parking spot.
- Allocate the spot.
- Generate a parking ticket.
- Handle vehicle exit.
- Calculate the parking fee.
- Release the parking spot.

## 7. Parking Workflow

### 7.1 Vehicle Entry

1. Vehicle arrives at the parking entrance.
2. ParkingService receives the vehicle details.
3. ParkingService asks ParkingLot to find an available spot.
4. ParkingLot searches through its floors.
5. ParkingFloor searches through its spots.
6. ParkingSpot checks whether it can accommodate the vehicle.
7. The selected spot is occupied.
8. ParkingService generates a Ticket.
9. The ticket is returned to the caller.

### 7.2 Vehicle Exit

1. Vehicle presents its parking ticket.
2. ParkingService retrieves the active ticket.
3. Exit timestamp is recorded.
4. Parking duration is calculated.
5. Parking fee is calculated.
6. Ticket is marked as COMPLETED after successful exit processing.
7. ParkingSpot is released and marked as AVAILABLE.

**Important:** Spot allocation must be atomic to prevent two vehicles from being assigned the same parking spot simultaneously.

## 8. Design Considerations

| Decision                                    | Reason                                 |
| ------------------------------------------- | -------------------------------------- |
| Object references instead of IDs in classes | Enables direct object communication    |
| Foreign keys in database                    | Maintains relational integrity         |
| ParkingService handles parking operations   | Separates business logic from entities |
| Vehicle does not directly request spots     | Maintains single responsibility        |
| Ticket references Vehicle and ParkingSpot   | Maintains parking session information  |
| Duration is calculated from timestamps      | Avoids redundant data                  |
| Spot manages its own status                 | Maintains encapsulation                |

## 9. Extensibility

The current design uses five core entities but can be extended as requirements grow.

### VehicleType

Different vehicle types can be introduced.

**Example:** BIKE, CAR, TRUCK.

### SpotType

Different parking spot types can be supported.

**Example:** BIKE, COMPACT, LARGE.

The canFit() method can validate vehicle and spot compatibility.

### Payment

A separate Payment entity can be introduced to track payments associated with tickets.

**Example attributes:** id, ticketId, amount, status.

### PaymentMethod

Payment methods can be extended using an interface.

**Example:** CashPayment, CardPayment, UPIPayment.

### Other Possible Extensions

- ParkingRate for dynamic pricing.
- EntryGate and ExitGate for gate management.
- DisplayBoard for showing available spots.
- Reservation for advance parking bookings.

## 10. Future Improvements

- Support multiple parking lots.
- Implement different pricing strategies.
- Add reservation and advance booking.
- Add payment integration.
- Handle concurrent parking requests.
- Add entry and exit gate management.
- Introduce parking availability display boards.

## 11. Conclusion

This design establishes a simple and extensible foundation for a Parking Lot Management System.

The five core entities handle the primary domain responsibilities, while ParkingService coordinates the parking workflow.

The design can be extended with additional entities, services, and design patterns as new requirements are introduced.

**Focus:** Object-oriented design, entity relationships, encapsulation, separation of responsibilities, and extensibility.