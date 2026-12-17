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

## Detailed Use Case Descriptions

### Authentication Use Cases

#### UC1: Login to System
- **Actor**: Registered User
- **Description**: User logs into the system using email and password
- **Preconditions**: User has a registered account
- **Main Flow**:
  1. User enters email and password
  2. System validates input
  3. System authenticates with Firebase
  4. System creates user session
  5. System redirects to homepage
- **Postconditions**: User is logged in and can access system features

#### UC2: Register New Account
- **Actor**: Guest User
- **Description**: New user creates an account in the system
- **Preconditions**: User does not have an account
- **Main Flow**:
  1. User enters username, email, password, and confirm password
  2. System validates all input fields
  3. System creates account in Firebase
  4. System saves user data to Firestore
  5. System saves username locally
  6. System redirects to login page
- **Postconditions**: New account is created and user can login

#### UC3: Reset Password
- **Actor**: Guest User
- **Description**: User requests password reset via email
- **Preconditions**: User has a registered account
- **Main Flow**:
  1. User enters email address
  2. System validates email format
  3. System sends reset email via Firebase
  4. System shows confirmation message
- **Postconditions**: Reset email is sent to user

#### UC4: Manage User Profile
- **Actor**: Registered User
- **Description**: User views and updates profile information
- **Preconditions**: User is logged in
- **Main Flow**:
  1. User accesses profile page
  2. System displays current profile data
  3. User updates profile information
  4. System saves changes to Firestore
- **Postconditions**: Profile information is updated

#### UC5: Logout from System
- **Actor**: Registered User
- **Description**: User logs out from the system
- **Preconditions**: User is logged in
- **Main Flow**:
  1. User clicks logout button
  2. System clears session data
  3. System redirects to login page
- **Postconditions**: User is logged out and session is cleared

### Flight Management Use Cases

#### UC6: Search Flights
- **Actor**: Registered User
- **Description**: User searches for available flights
- **Preconditions**: User is logged in
- **Main Flow**:
  1. User enters search criteria (from, to, date, passengers, class)
  2. System validates input
  3. System generates available flights
  4. System displays search results
- **Postconditions**: Flight search results are displayed

#### UC7: View Available Flights
- **Actor**: Registered User
- **Description**: User views list of available flights
- **Preconditions**: Flight search has been performed
- **Main Flow**:
  1. System displays flight list
  2. User can view flight details
  3. User can sort and filter results
- **Postconditions**: User can see available flights

#### UC8: Book Flight
- **Actor**: Registered User
- **Description**: User books a selected flight
- **Preconditions**: User is logged in and flight is selected
- **Main Flow**:
  1. User selects flight
  2. System creates FlightBooking object
  3. System saves booking to SQLite and Firestore
  4. System shows booking confirmation
- **Postconditions**: Flight is booked and confirmation is shown

#### UC9: View Flight Booking Details
- **Actor**: Registered User
- **Description**: User views details of flight booking
- **Preconditions**: User has flight bookings
- **Main Flow**:
  1. User accesses booking history
  2. System retrieves flight booking data
  3. System displays booking details
- **Postconditions**: Flight booking details are displayed

#### UC10: Cancel Flight Booking
- **Actor**: Registered User
- **Description**: User cancels a flight booking
- **Preconditions**: User has active flight booking
- **Main Flow**:
  1. User selects booking to cancel
  2. System shows confirmation dialog
  3. User confirms cancellation
  4. System updates booking status
  5. System removes booking from database
- **Postconditions**: Flight booking is cancelled

### Hotel Management Use Cases

#### UC11: Search Hotels
- **Actor**: Registered User
- **Description**: User searches for available hotels
- **Preconditions**: User is logged in
- **Main Flow**:
  1. User enters search criteria (location, dates, room type, guests)
  2. System validates input
  3. System generates available hotels
  4. System displays search results
- **Postconditions**: Hotel search results are displayed

#### UC12: View Available Hotels
- **Actor**: Registered User
- **Description**: User views list of available hotels
- **Preconditions**: Hotel search has been performed
- **Main Flow**:
  1. System displays hotel list
  2. User can view hotel details
  3. User can sort and filter results
- **Postconditions**: User can see available hotels

#### UC13: Book Hotel
- **Actor**: Registered User
- **Description**: User books a selected hotel
- **Preconditions**: User is logged in and hotel is selected
- **Main Flow**:
  1. User selects hotel
  2. System creates HotelBooking object
  3. System saves booking to SQLite and Firestore
  4. System shows booking confirmation
- **Postconditions**: Hotel is booked and confirmation is shown

#### UC14: View Hotel Booking Details
- **Actor**: Registered User
- **Description**: User views details of hotel booking
- **Preconditions**: User has hotel bookings
- **Main Flow**:
  1. User accesses booking history
  2. System retrieves hotel booking data
  3. System displays booking details
- **Postconditions**: Hotel booking details are displayed

#### UC15: Cancel Hotel Booking
- **Actor**: Registered User
- **Description**: User cancels a hotel booking
- **Preconditions**: User has active hotel booking
- **Main Flow**:
  1. User selects booking to cancel
  2. System shows confirmation dialog
  3. User confirms cancellation
  4. System updates booking status
  5. System removes booking from database
- **Postconditions**: Hotel booking is cancelled

### Tour Management Use Cases

#### UC16: Browse Tour Packages
- **Actor**: Registered User
- **Description**: User browses available tour packages
- **Preconditions**: User is logged in
- **Main Flow**:
  1. User accesses tour section
  2. System displays tour packages
  3. User can view tour information
- **Postconditions**: Tour packages are displayed

#### UC17: View Tour Details
- **Actor**: Registered User
- **Description**: User views detailed information about a tour
- **Preconditions**: Tour package is selected
- **Main Flow**:
  1. User selects tour package
  2. System displays tour details
  3. User can view pricing and itinerary
- **Postconditions**: Tour details are displayed

#### UC18: Book Tour Package
- **Actor**: Registered User
- **Description**: User books a selected tour package
- **Preconditions**: User is logged in and tour is selected
- **Main Flow**:
  1. User selects tour package
  2. System creates tour booking
  3. System saves booking to Firestore
  4. System shows booking confirmation
- **Postconditions**: Tour is booked and confirmation is shown

#### UC19: View Tour Booking Details
- **Actor**: Registered User
- **Description**: User views details of tour booking
- **Preconditions**: User has tour bookings
- **Main Flow**:
  1. User accesses booking history
  2. System retrieves tour booking data
  3. System displays booking details
- **Postconditions**: Tour booking details are displayed

### Booking Management Use Cases

#### UC20: View Booking History
- **Actor**: Registered User
- **Description**: User views all booking history
- **Preconditions**: User is logged in
- **Main Flow**:
  1. User accesses booking history page
  2. System retrieves all bookings from SQLite and Firestore
  3. System combines and displays booking data
- **Postconditions**: Complete booking history is displayed

#### UC21: Manage Bookings
- **Actor**: Registered User
- **Description**: User manages existing bookings
- **Preconditions**: User has bookings
- **Main Flow**:
  1. User views booking list
  2. User can select booking to manage
  3. User can perform actions (view, cancel, update)
- **Postconditions**: Bookings are managed as requested

#### UC22: Update Booking Status
- **Actor**: Registered User, System Administrator
- **Description**: Booking status is updated
- **Preconditions**: Booking exists
- **Main Flow**:
  1. System or user updates booking status
  2. System saves status change to database
  3. System notifies user of status change
- **Postconditions**: Booking status is updated

#### UC23: Export Booking Details
- **Actor**: Registered User
- **Description**: User exports booking details
- **Preconditions**: User has bookings
- **Main Flow**:
  1. User requests booking export
  2. System generates export data
  3. System provides export file
- **Postconditions**: Booking details are exported

### System Use Cases

#### UC24: Access Help System
- **Actor**: Registered User, Guest User
- **Description**: User accesses help and support system
- **Preconditions**: None
- **Main Flow**:
  1. User accesses help page
  2. System displays help information
  3. User can search for specific help topics
- **Postconditions**: Help information is displayed

#### UC25: View About Information
- **Actor**: Registered User, Guest User
- **Description**: User views about information
- **Preconditions**: None
- **Main Flow**:
  1. User accesses about page
  2. System displays about information
- **Postconditions**: About information is displayed

#### UC26: Manage App Settings
- **Actor**: Registered User
- **Description**: User manages application settings
- **Preconditions**: User is logged in
- **Main Flow**:
  1. User accesses settings page
  2. User modifies settings
  3. System saves settings to SharedPreferences
- **Postconditions**: App settings are updated

#### UC27: Handle Offline Mode
- **Actor**: Registered User
- **Description**: System handles offline operations
- **Preconditions**: User is offline
- **Main Flow**:
  1. System detects offline status
  2. System enables offline mode
  3. System uses local data
  4. System syncs when online
- **Postconditions**: System operates in offline mode

#### UC28: Sync Data
- **Actor**: Registered User, System Administrator, Firebase Services
- **Description**: System synchronizes data between local and cloud storage
- **Preconditions**: System is online
- **Main Flow**:
  1. System detects online status
  2. System syncs local changes to cloud
  3. System downloads cloud changes to local
  4. System resolves conflicts if any
- **Postconditions**: Data is synchronized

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

## Use Case Relationships

### Include Relationships
- UC8 (Book Flight) includes UC6 (Search Flights)
- UC13 (Book Hotel) includes UC11 (Search Hotels)
- UC18 (Book Tour Package) includes UC16 (Browse Tour Packages)
- UC20 (View Booking History) includes UC9, UC14, UC19 (View Booking Details)

### Extend Relationships
- UC27 (Handle Offline Mode) extends UC6, UC11, UC16 (Search operations)
- UC28 (Sync Data) extends UC8, UC13, UC18 (Booking operations)

### Generalization Relationships
- UC6, UC11, UC16 (Search operations) are specialized forms of search
- UC8, UC13, UC18 (Booking operations) are specialized forms of booking
- UC9, UC14, UC19 (View booking details) are specialized forms of viewing bookings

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