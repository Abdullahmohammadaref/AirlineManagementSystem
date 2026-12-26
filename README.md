#  Airline Management System

## Overview

```mermaid
flowchart TB
    subgraph L1 ["LANE 01: MAIN / SWING UI THREAD"]
        direction LR
        A1["<b>Startup main()</b><br/>9 ordered load*() calls"]
        A2["<b>Memory Store</b><br/>ArrayList + HashMap idx"]
        A3["<b>CardLayout + Stack</b><br/>15 panels + back history"]
        A4["<b>CRUD Action</b><br/>sync(lock) -> populate()"]
        A1 --> A2 --> A3 --> A4
    end

    LOCK["<b>SHARED MUTEX: Object lock</b>"]

    subgraph L2 ["LANE 02: AUTOSAVE BACKGROUND THREAD"]
        direction LR
        B1["<b>Thread.sleep(30000)</b><br/>30-second interval loop"]
        B2["<b>Acquire lock</b><br/>synchronized (lock)"]
        B3["<b>saveData()</b><br/>full-file FileWriter"]
        B4["<b>16 Root .txt Files</b><br/>;-delimited child IDs"]
        B1 --> B2 --> B3 --> B4
    end

    A4 -.-> LOCK
    B2 -.-> LOCK

```

This is a Java based UI desktop application is primarily focused on helping
airline companies book flights and manage different aspects of their 
business like `aircrafts` (commercial and cargo), `employees`, 
`passengers`, `flights` (commercial and cargo), `bookings`, 
and Served `airports`. 
## Features
- Adding, removing, updating, and viewing data.
- Automatic saving of data into .txt files every 20 seconds, and loading the data when the application starts again.
- Search bar for querying data records using unique attributes.
## Requirements
- Java version: JDK 25.
- Swing Library: On Intellij IDEA Download the "[Swing UI Designer"](https://plugins.jetbrains.com/plugin/25304-swing-ui-designer)" plugin to edit GUI components(.form files).
## Structure

```mermaid
classDiagram
    direction TB

    %% Note: UI/Controller layer omitted from domain diagram (16 classes):
    %% AirlineManagementSystem, MainMenu, Aircrafts, Airports, CargoAircrafts,
    %% CargoFlights, CommercialAircrafts, CommercialFlights, Countries,
    %% Employees, FlightAttendants, Flights, Languages, Manufacturers,
    %% Passengers, Pilots

    %% ---- Geography & Fleet Catalog ----
    class Language {
        id
        name
    }
    class Country {
        id
        name
        nationality
        language
        cities
    }
    class City {
        id
        name
        country
    }
    class Airport {
        id
        code
        name
        city
    }
    class Manufacturer {
        id
        name
        models
    }
    class Model {
        id
        name
        manufacturer
    }

    Country --> Language : speaks
    Country *-- City
    Airport --> City
    Manufacturer *-- Model

    %% ---- Aircraft Hierarchy ----
    class Aircraft {
        <<abstract>>
        id
        model
        currentAirport
        aircraftType
    }
    class CommercialAircraft {
        passengersCapacity
        crewCapacity
        maxOverheadBaggageWeightKg
        maxCheckedBaggageweightKg
        cabins
    }
    class CargoAircraft {
        maxCargoWeightKg
    }
    class Cabin {
        id
        name
        hasInFlightEntertainment
        hasWiFi
        hasPowerOutlets
        seats
    }
    class Seat {
        id
        row
        column
    }

    Aircraft <|-- CommercialAircraft
    Aircraft <|-- CargoAircraft
    Aircraft --> Model
    Aircraft --> Airport : currentAirport
    CommercialAircraft *-- Cabin
    Cabin *-- Seat

    %% ---- Flight & Scheduling Hierarchy ----
    class Flight {
        <<abstract>>
        number
        departureAirport
        arrivalAirport
        flightType
        flightInstances
    }
    class CommercialFlight {
        +getFlightInstances() List~CommercialFlightInstance~
    }
    class CargoFlight {
        +getFlightInstances() List~CargoFlightInstance~
    }
    class FlightInstance {
        <<abstract>>
        id
        aircraft
        distanceKm
        departureDateTime
        arrivalDateTime
        flightInstanceType
    }
    class CommercialFlightInstance {
        commercialFlight
        fares
    }
    class CargoFlightInstance {
        cargoFlight
    }
    class Fare {
        id
        name
        baggageAllowanceInKg
        carryOnAllowanceInKg
        accessToLounge
        isRefundable
        accessToPriorityBoarding
        freeMealIncluded
        cabin
    }

    Flight <|-- CommercialFlight
    Flight <|-- CargoFlight
    Flight --> Airport : dep / arr
    FlightInstance <|-- CommercialFlightInstance
    FlightInstance <|-- CargoFlightInstance
    FlightInstance --> Aircraft
    CommercialFlight *-- CommercialFlightInstance
    CargoFlight *-- CargoFlightInstance
    CommercialFlightInstance *-- Fare
    Fare --> Cabin

    %% ---- People & Bookings ----
    class Person {
        <<abstract>>
        id
        firstName
        lastName
        birthDate
        phoneNumber
        email
        passportNumber
        passportCountry
    }
    class Passenger {
        bookings
    }
    class Booking {
        id
        bookingReference
        passenger
        commercialFlightInstance
        fare
        currentSeat
        pricePaid
    }
    class Employee {
        <<abstract>>
        salary
    }
    class Pilot {
        licenceNumber
        flightHours
    }
    class FlightAttendant {
        yearsOfExperience
        isCertifiedInFirstAid
    }

    Person <|-- Passenger
    Person <|-- Employee
    Employee <|-- Pilot
    Employee <|-- FlightAttendant
    Person --> Country : passportCountry
    Passenger *-- Booking
    Booking --> CommercialFlightInstance
    Booking --> Fare
    Booking --> Seat

    %% ---- Enums ----
    class AircraftType {
        <<enumeration>>
        COMMERCIAL
        CARGO
    }
    class FlightType {
        <<enumeration>>
    }
    class FlightInstanceType {
        <<enumeration>>
    }
    class SubmitAction {
        <<enumeration>>
        ADD
        UPDATE
        NONE
    }

```

- Main class: The `AirlineManagementSystem` class contains the entry point for the application.
- Classes:
    - `Aircraft` (Abstract)
        - `CommercialAircraft` (Concrete)
        - `CargoAircraft` (Concrete)
    - `Flight` (Abstract)
        - `CommercialFlight` (Concrete)
        - `CargoFlight` (Concrete)
    - `FlightInstance` (Abstract)
        - `CommercialFlightInstance` (Concrete)
        - `CargoFlightInstance` (Concrete)
    - `Person` (Abstract)
        - `Passenger` (Concrete)
        - `Employee` (Abstract)
            - `Pilot` (Concrete)
            - `FlightAttendant` (Concrete) 
    - `Airport` (Concrete)
    - `Country` (Concrete)
    - `City` (Concrete)
    - `Language` (Concrete)
    - `Cabin` (Concrete)
    - `Seat` (Concrete)
    - `Fare` (Concrete)
    - `Booking` (Concrete)
    - `Manufacturer` (Concrete)
    - `Model` (Concrete)
    - `AircraftType` (Enum)
    - `FlightInstanceType` (Enum)
    - `FlightType` (Enum)
    - `SubmitAction` (Enum)
  
- Compositions :
    - `Country` > `City`
    - `Manufacturer` > `Model`
    - `CommercialAircraft` > `Cabin` > `Seat`
    - `CommercialFlight` > `CommercialFlightInstance` > `Fare`
    - `CargoFlight` > `CargoFlightInstance`
    - `Passenger` > `booking`

- UI Classes: Each of these classes contain a panel and have a dedicated .form file:
    - `AirlineManagementSystem` (Entry point)
    - `Aircrafts`
    - `Airports`
    - `CargoAircrafts`
    - `CargoFlights`
    - `CommercialAircrafts`
    - `CommercialFlights`
    - `Countries`
    - `Employees`
    - `FlightAttendants`
    - `Flights`
    - `Languages`
    - `MainMenu`
    - `Manufacturers`
    - `Passengers`
    - `Pilots`
- Data files: Each concrete class have a .txt files. Each Abstract parent classes have a text file (except for the `Employee` class). These files are located in the project's main directory.
## How to run
1. Clone the project to your machine.
2. Open the project using an IDE.
3. Navigate to the AirlineManagementSystem.java file.
4. Find the main method and run the file from there.




