# Data Flow Diagram (DFD) - Travel Booking Application

## Overview
This Data Flow Diagram illustrates how data flows through the Travel Booking Application, showing external entities, processes, data stores, and data flows between components.

## Level 0 - Context Diagram

```mermaid
graph TB
    subgraph "Travel Booking System"
        TS[Travel Booking System]
    end
    
    subgraph "External Entities"
        User[User]
        Firebase[Firebase Services]
        Internet[Internet Services]
    end
    
    User <--> TS
    TS <--> Firebase
    TS <--> Internet
    
    classDef system fill:#e1f5fe
    classDef external fill:#f3e5f5
    classDef dataStore fill:#e8f5e8
    
    class TS system
    class User,Firebase,Internet external
```

## Level 1 - System Overview

```mermaid
graph TB
    subgraph "External Entities"
        User[User]
        Firebase[Firebase Services]
        Internet[Internet Services]
    end
    
    subgraph "Processes"
        Auth[Authentication Process]
        Booking[Booking Process]
        Search[Search Process]
        Profile[Profile Management]
        History[Booking History]
    end
    
    subgraph "Data Stores"
        SQLite[(SQLite Databases)]
        Firestore[(Firebase Firestore)]
        SharedPrefs[(Shared Preferences)]
        LocalCache[(Local Cache)]
    end
    
    User --> Auth
    User --> Booking
    User --> Search
    User --> Profile
    User --> History
    
    Auth <--> Firebase
    Auth <--> Firestore
    Auth <--> SharedPrefs
    
    Booking <--> SQLite
    Booking <--> Firestore
    Booking <--> LocalCache
    
    Search <--> LocalCache
    Search <--> Internet
    
    Profile <--> Firestore
    Profile <--> SharedPrefs
    
    History <--> SQLite
    History <--> Firestore
    
    classDef process fill:#e3f2fd
    classDef external fill:#f3e5f5
    classDef dataStore fill:#e8f5e8
    
    class Auth,Booking,Search,Profile,History process
    class User,Firebase,Internet external
    class SQLite,Firestore,SharedPrefs,LocalCache dataStore
```

## Level 2 - Detailed Data Flow

```mermaid
graph TB
    subgraph "External Entities"
        User[User]
        Firebase[Firebase Services]
        Internet[Internet Services]
    end
    
    subgraph "Authentication Processes"
        Login[Login Process]
        Register[Registration Process]
        PasswordReset[Password Reset Process]
        SessionCheck[Session Management]
    end
    
    subgraph "Booking Processes"
        FlightSearch[Flight Search]
        FlightBooking[Flight Booking]
        HotelSearch[Hotel Search]
        HotelBooking[Hotel Booking]
        TourBooking[Tour Booking]
    end
    
    subgraph "Data Management"
        UserData[User Data Manager]
        BookingHistory[Booking History Manager]
        LocalStorage[Local Storage Manager]
    end
    
    subgraph "Data Stores"
        SQLite[(SQLite Databases)]
        Firestore[(Firebase Firestore)]
        SharedPrefs[(Shared Preferences)]
        LocalCache[(Local Cache)]
    end
    
    %% Authentication Flows
    User --> Login
    User --> Register
    User --> PasswordReset
    
    Login <--> Firebase
    Register <--> Firebase
    PasswordReset <--> Firebase
    
    Login <--> UserData
    Register <--> UserData
    SessionCheck <--> UserData
    
    UserData <--> Firestore
    UserData <--> SharedPrefs
    
    %% Booking Flows
    User --> FlightSearch
    User --> HotelSearch
    
    FlightSearch --> FlightBooking
    HotelSearch --> HotelBooking
    User --> TourBooking
    
    FlightBooking <--> BookingHistory
    HotelBooking <--> BookingHistory
    TourBooking <--> BookingHistory
    
    BookingHistory <--> SQLite
    BookingHistory <--> Firestore
    BookingHistory <--> LocalStorage
    
    LocalStorage <--> SharedPrefs
    LocalStorage <--> LocalCache
    
    %% Search Flows
    FlightSearch <--> LocalCache
    HotelSearch <--> LocalCache
    LocalCache <--> Internet
    
    classDef process fill:#e3f2fd
    classDef external fill:#f3e5f5
    classDef dataStore fill:#e8f5e8
    classDef manager fill:#fff3e0
    
    class Login,Register,PasswordReset,SessionCheck,FlightSearch,FlightBooking,HotelSearch,HotelBooking,TourBooking process
    class User,Firebase,Internet external
    class SQLite,Firestore,SharedPrefs,LocalCache dataStore
    class UserData,BookingHistory,LocalStorage manager
```

## Level 3 - Process Details

### Authentication Data Flow

```mermaid
graph LR
    subgraph "User Input"
        Email[Email Input]
        Password[Password Input]
        Username[Username Input]
    end
    
    subgraph "Validation"
        InputValidation[Input Validation]
        CredentialCheck[Credential Check]
    end
    
    subgraph "Authentication"
        FirebaseAuth[Firebase Authentication]
        UserCreation[User Creation]
        SessionManagement[Session Management]
    end
    
    subgraph "Data Storage"
        UserProfile[(User Profile)]
        SessionData[(Session Data)]
        LocalData[(Local Data)]
    end
    
    Email --> InputValidation
    Password --> InputValidation
    Username --> InputValidation
    
    InputValidation --> CredentialCheck
    CredentialCheck --> FirebaseAuth
    
    FirebaseAuth --> UserCreation
    FirebaseAuth --> SessionManagement
    
    UserCreation --> UserProfile
    SessionManagement --> SessionData
    SessionManagement --> LocalData
    
    classDef input fill:#fce4ec
    classDef validation fill:#e8f5e8
    classDef auth fill:#e3f2fd
    classDef storage fill:#fff3e0
    
    class Email,Password,Username input
    class InputValidation,CredentialCheck validation
    class FirebaseAuth,UserCreation,SessionManagement auth
    class UserProfile,SessionData,LocalData storage
```

### Booking Data Flow

```mermaid
graph TB
    subgraph "Search Input"
        SearchCriteria[Search Criteria]
        UserPreferences[User Preferences]
    end
    
    subgraph "Search Process"
        FlightSearch[Flight Search Engine]
        HotelSearch[Hotel Search Engine]
        DataGeneration[Data Generation]
    end
    
    subgraph "Booking Process"
        BookingValidation[Booking Validation]
        PaymentProcess[Payment Process]
        Confirmation[Booking Confirmation]
    end
    
    subgraph "Data Storage"
        FlightDB[(Flight Database)]
        HotelDB[(Hotel Database)]
        BookingHistory[(Booking History)]
        UserData[(User Data)]
    end
    
    SearchCriteria --> FlightSearch
    SearchCriteria --> HotelSearch
    UserPreferences --> FlightSearch
    UserPreferences --> HotelSearch
    
    FlightSearch --> DataGeneration
    HotelSearch --> DataGeneration
    
    DataGeneration --> BookingValidation
    BookingValidation --> PaymentProcess
    PaymentProcess --> Confirmation
    
    Confirmation --> FlightDB
    Confirmation --> HotelDB
    Confirmation --> BookingHistory
    Confirmation --> UserData
    
    classDef input fill:#fce4ec
    classDef search fill:#e8f5e8
    classDef booking fill:#e3f2fd
    classDef storage fill:#fff3e0
    
    class SearchCriteria,UserPreferences input
    class FlightSearch,HotelSearch,DataGeneration search
    class BookingValidation,PaymentProcess,Confirmation booking
    class FlightDB,HotelDB,BookingHistory,UserData storage
```

## Data Flow Descriptions

### 1. Authentication Data Flow

#### Login Process
1. **User Input**: Email and password entered by user
2. **Input Validation**: Client-side validation of input fields
3. **Firebase Authentication**: Credentials sent to Firebase for verification
4. **Session Creation**: Firebase creates user session
5. **Data Retrieval**: User profile data fetched from Firestore
6. **Local Storage**: Session data stored in SharedPreferences
7. **Navigation**: User redirected to Homepage

#### Registration Process
1. **User Input**: Username, email, password, and confirm password
2. **Input Validation**: Comprehensive validation of all fields
3. **Account Creation**: Firebase creates new user account
4. **Profile Creation**: UserDataManager creates profile in Firestore
5. **Local Storage**: Username saved to SharedPreferences
6. **Navigation**: User redirected to Login page

### 2. Booking Data Flow

#### Flight Booking
1. **Search Input**: Departure city, arrival city, date, passengers, class
2. **Data Generation**: System generates available flights
3. **User Selection**: User selects preferred flight
4. **Booking Creation**: FlightBooking object created
5. **Database Storage**: Booking saved to SQLite and Firestore
6. **Confirmation**: Booking confirmation sent to user

#### Hotel Booking
1. **Search Input**: Location, check-in/out dates, room type, guests
2. **Data Generation**: System generates available hotels
3. **User Selection**: User selects preferred hotel
4. **Booking Creation**: HotelBooking object created
5. **Database Storage**: Booking saved to SQLite and Firestore
6. **Confirmation**: Booking confirmation sent to user

### 3. Data Storage Flow

#### Local Storage (SQLite)
- **FlightBookings.db**: Stores flight booking records
- **HotelBookings.db**: Stores hotel booking records
- **Data Structure**: User-specific booking data with timestamps

#### Cloud Storage (Firebase)
- **Firestore**: User profiles, tour bookings, session data
- **Authentication**: User credentials and session management
- **Real-time Sync**: Data synchronization across devices

#### Local Preferences
- **SharedPreferences**: Username, user preferences, session tokens
- **Cache**: Temporary search results and frequently accessed data

## Data Elements

### User Data
- **Profile Information**: Email, username, creation date, last login
- **Session Data**: Authentication tokens, login status
- **Preferences**: User settings, saved searches

### Booking Data
- **Flight Bookings**: Airline, flight number, dates, prices, status
- **Hotel Bookings**: Hotel name, location, dates, room type, status
- **Tour Bookings**: Tour title, description, duration, price, status

### Search Data
- **Search Criteria**: User input for flights and hotels
- **Search Results**: Generated available options
- **Cached Data**: Frequently accessed search results

## Data Flow Patterns

### 1. User Authentication Pattern
```
User Input → Validation → Firebase Auth → Session Management → Local Storage
```

### 2. Booking Pattern
```
Search Input → Data Generation → User Selection → Booking Creation → Storage → Confirmation
```

### 3. Data Synchronization Pattern
```
Local Changes → Cloud Storage → Real-time Sync → Other Devices
```

### 4. Offline Pattern
```
Local Storage → Offline Operations → Sync When Online → Cloud Update
```

## Security Considerations

### Data Protection
- **Encryption**: All data transmitted over HTTPS
- **Authentication**: Firebase handles secure authentication
- **Authorization**: User-specific data access controls
- **Validation**: Input sanitization and validation

### Privacy
- **User Consent**: Clear data usage policies
- **Data Minimization**: Only necessary data collected
- **Access Control**: User can only access their own data
- **Data Retention**: Clear data retention policies

## Performance Considerations

### Caching Strategy
- **Local Cache**: Frequently accessed data cached locally
- **Search Results**: Generated data cached for quick access
- **User Preferences**: Stored locally for fast access

### Data Optimization
- **Minimal Network Calls**: Efficient API usage
- **Batch Operations**: Grouped data operations
- **Lazy Loading**: Load data only when needed

### Storage Efficiency
- **Data Compression**: Optimized storage usage
- **Cleanup Processes**: Regular data cleanup
- **Indexing**: Efficient data retrieval

## Error Handling

### Network Errors
- **Offline Mode**: Local operations when offline
- **Retry Logic**: Automatic retry for failed operations
- **Error Messages**: Clear error communication to users

### Data Validation
- **Input Validation**: Client-side validation
- **Server Validation**: Server-side validation
- **Data Integrity**: Consistency checks

### Recovery Mechanisms
- **Data Backup**: Local backup of critical data
- **Sync Recovery**: Automatic sync when connection restored
- **User Notifications**: Clear status updates 