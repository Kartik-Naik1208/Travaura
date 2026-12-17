# Use Case Diagram - Travel Booking Application

## Overview
This Use Case Diagram illustrates all the actors and use cases in the Travel Booking Application, showing the interactions between users and system functionalities.

## Main Use Case Diagram

```mermaid
graph TB
    subgraph "Travel Booking System"
        subgraph "Authentication Use Cases"
            UC1[Login to System]
            UC2[Register New Account]
            UC3[Reset Password]
            UC4[Manage User Profile]
            UC5[Logout from System]
        end
        
        subgraph "Flight Management Use Cases"
            UC6[Search Flights]
            UC7[View Available Flights]
            UC8[Book Flight]
            UC9[View Flight Booking Details]
            UC10[Cancel Flight Booking]
        end
        
        subgraph "Hotel Management Use Cases"
            UC11[Search Hotels]
            UC12[View Available Hotels]
            UC13[Book Hotel]
            UC14[View Hotel Booking Details]
            UC15[Cancel Hotel Booking]
        end
        
        subgraph "Tour Management Use Cases"
            UC16[Browse Tour Packages]
            UC17[View Tour Details]
            UC18[Book Tour Package]
            UC19[View Tour Booking Details]
        end
        
        subgraph "Booking Management Use Cases"
            UC20[View Booking History]
            UC21[Manage Bookings]
            UC22[Update Booking Status]
            UC23[Export Booking Details]
        end
        
        subgraph "System Use Cases"
            UC24[Access Help System]
            UC25[View About Information]
            UC26[Manage App Settings]
            UC27[Handle Offline Mode]
            UC28[Sync Data]
        end
    end
    
    subgraph "Actors"
        A1[Registered User]
        A2[Guest User]
        A3[System Administrator]
        A4[Firebase Services]
    end
    
    %% Actor relationships with use cases
    A1 --> UC1
    A1 --> UC4
    A1 --> UC5
    A1 --> UC6
    A1 --> UC7
    A1 --> UC8
    A1 --> UC9
    A1 --> UC10
    A1 --> UC11
    A1 --> UC12
    A1 --> UC13
    A1 --> UC14
    A1 --> UC15
    A1 --> UC16
    A1 --> UC17
    A1 --> UC18
    A1 --> UC19
    A1 --> UC20
    A1 --> UC21
    A1 --> UC22
    A1 --> UC23
    A1 --> UC24
    A1 --> UC25
    A1 --> UC26
    A1 --> UC27
    A1 --> UC28
    
    A2 --> UC2
    A2 --> UC3
    A2 --> UC24
    A2 --> UC25
    
    A3 --> UC22
    A3 --> UC28
    
    A4 --> UC1
    A4 --> UC2
    A4 --> UC3
    A4 --> UC8
    A4 --> UC13
    A4 --> UC18
    A4 --> UC28
    
    classDef actor fill:#e1f5fe
    classDef useCase fill:#f3e5f5
    classDef system fill:#e8f5e8
    
    class A1,A2,A3,A4 actor
    class UC1,UC2,UC3,UC4,UC5,UC6,UC7,UC8,UC9,UC10,UC11,UC12,UC13,UC14,UC15,UC16,UC17,UC18,UC19,UC20,UC21,UC22,UC23,UC24,UC25,UC26,UC27,UC28 useCase
```

## Actor Descriptions

### Primary Actors

#### Registered User
- **Description**: User who has created an account and can access all features
- **Responsibilities**:
  - Perform all booking operations
  - Manage profile and settings
  - View booking history
  - Access help system

#### Guest User
- **Description**: User who has not registered but can access limited features
- **Responsibilities**:
  - Register new account
  - Reset password
  - Access help and about information

### Secondary Actors

#### System Administrator
- **Description**: System administrator who manages the application
- **Responsibilities**:
  - Update booking statuses
  - Monitor system synchronization
  - Manage system settings

#### Firebase Services
- **Description**: External services providing authentication and cloud storage
- **Responsibilities**:
  - Handle user authentication
  - Provide cloud database services
  - Manage data synchronization
  - Ensure data security

## Use Case Categories

### Authentication Use Cases
- Login to System
- Register New Account
- Reset Password
- Manage User Profile
- Logout from System

### Flight Management Use Cases
- Search Flights
- View Available Flights
- Book Flight
- View Flight Booking Details
- Cancel Flight Booking

### Hotel Management Use Cases
- Search Hotels
- View Available Hotels
- Book Hotel
- View Hotel Booking Details
- Cancel Hotel Booking

### Tour Management Use Cases
- Browse Tour Packages
- View Tour Details
- Book Tour Package
- View Tour Booking Details

### Booking Management Use Cases
- View Booking History
- Manage Bookings
- Update Booking Status
- Export Booking Details

### System Use Cases
- Access Help System
- View About Information
- Manage App Settings
- Handle Offline Mode
- Sync Data

## Use Case Relationships

### Include Relationships
- Book Flight includes Search Flights
- Book Hotel includes Search Hotels
- Book Tour Package includes Browse Tour Packages
- View Booking History includes View Booking Details

### Extend Relationships
- Handle Offline Mode extends Search operations
- Sync Data extends Booking operations

### Generalization Relationships
- Search operations are specialized forms of search
- Booking operations are specialized forms of booking
- View booking details are specialized forms of viewing bookings

## System Boundaries

### Internal System
- All use cases within the Travel Booking System boundary
- Local data management and processing
- User interface and interaction handling

### External Systems
- Firebase Services for authentication and cloud storage
- Internet services for external data access
- Device storage for local data persistence

## Non-Functional Requirements

### Performance
- Response time for search operations < 2 seconds
- Booking confirmation within 5 seconds
- Offline mode support for basic operations

### Security
- Secure authentication via Firebase
- Data encryption for sensitive information
- User data isolation and privacy protection

### Usability
- Intuitive user interface
- Clear error messages and feedback
- Responsive design for different screen sizes

### Reliability
- 99.9% system availability
- Data backup and recovery mechanisms
- Graceful error handling and recovery 