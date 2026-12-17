# Entity Relationship (ER) Diagram for Travel Booking Application

## Database Schema Overview

The application uses a hybrid approach with:
- **SQLite Database**: For local storage of flight and hotel bookings
- **Firebase Firestore**: For user management and tour bookings
- **Firebase Authentication**: For user authentication

## Entities and Relationships

```mermaid
erDiagram
    %% User Management (Firebase)
    USERS {
        string user_id PK
        string email
        long created_at
        long last_login
    }

    %% Flight Booking (SQLite)
    FLIGHT_BOOKINGS {
        int id PK
        string user_id FK
        string airline_name
        string flight_number
        string departure_time
        string arrival_time
        string duration
        string from_city
        string to_city
        string class_type
        int price
        int passengers
        string departure_date
        string booking_date
        string booking_status
    }

    %% Hotel Booking (SQLite)
    HOTEL_BOOKINGS {
        int id PK
        string user_id FK
        string hotel_name
        string location
        string check_in_date
        string check_out_date
        string room_type
        string guests
        string rating
        string price
        string booking_date
        string booking_status
    }

    %% Tour Booking (Firestore)
    TOUR_BOOKINGS {
        string tour_title
        string tour_description
        string tour_price
        string tour_days
        string booking_date
        string booking_status
        string user_id FK
    }

    %% Flight Entity (Temporary/Display)
    FLIGHTS {
        string airline_name
        string flight_number
        string departure_time
        string arrival_time
        string duration
        string departure_city
        string arrival_city
        string class_type
        int price
    }

    %% Hotel Entity (Temporary/Display)
    HOTELS {
        string name
        string rating
        string price
        string room_type
        string guests
    }

    %% Chat Messages (Help System)
    CHAT_MESSAGES {
        string message
        boolean is_user
        long timestamp
    }

    %% Relationships
    USERS ||--o{ FLIGHT_BOOKINGS : "has"
    USERS ||--o{ HOTEL_BOOKINGS : "has"
    USERS ||--o{ TOUR_BOOKINGS : "has"
    
    %% Note: FLIGHTS and HOTELS are temporary entities for display purposes
    %% They don't have direct relationships as they are generated dynamically
```

## Entity Details

### 1. USERS (Firebase Firestore)
- **Primary Key**: `user_id` (Firebase UID)
- **Attributes**:
  - `email`: User's email address
  - `created_at`: Timestamp when account was created
  - `last_login`: Timestamp of last login

### 2. FLIGHT_BOOKINGS (SQLite Database)
- **Primary Key**: `id` (Auto-increment)
- **Foreign Key**: `user_id` → USERS.user_id
- **Attributes**:
  - `airline_name`: Name of the airline
  - `flight_number`: Flight identification number
  - `departure_time`: Scheduled departure time
  - `arrival_time`: Scheduled arrival time
  - `duration`: Flight duration
  - `from_city`: Departure city
  - `to_city`: Arrival city
  - `class_type`: Economy/Business/First Class
  - `price`: Ticket price in INR
  - `passengers`: Number of passengers
  - `departure_date`: Date of departure
  - `booking_date`: When booking was made
  - `booking_status`: Confirmed/Cancelled

### 3. HOTEL_BOOKINGS (SQLite Database)
- **Primary Key**: `id` (Auto-increment)
- **Foreign Key**: `user_id` → USERS.user_id
- **Attributes**:
  - `hotel_name`: Name of the hotel
  - `location`: Hotel location
  - `check_in_date`: Check-in date
  - `check_out_date`: Check-out date
  - `room_type`: Type of room booked
  - `guests`: Number of guests
  - `rating`: Hotel rating
  - `price`: Price per night
  - `booking_date`: When booking was made
  - `booking_status`: Confirmed/Cancelled

### 4. TOUR_BOOKINGS (Firebase Firestore)
- **Attributes**:
  - `tour_title`: Name of the tour package
  - `tour_description`: Tour description
  - `tour_price`: Tour price
  - `tour_days`: Duration of tour
  - `booking_date`: When booking was made
  - `booking_status`: Confirmed/Cancelled
  - `user_id`: Reference to user

### 5. FLIGHTS (Temporary Entity)
- **Purpose**: Display available flights
- **Attributes**:
  - `airline_name`: Airline name
  - `flight_number`: Flight number
  - `departure_time`: Departure time
  - `arrival_time`: Arrival time
  - `duration`: Flight duration
  - `departure_city`: From city
  - `arrival_city`: To city
  - `class_type`: Seat class
  - `price`: Ticket price

### 6. HOTELS (Temporary Entity)
- **Purpose**: Display available hotels
- **Attributes**:
  - `name`: Hotel name
  - `rating`: Hotel rating
  - `price`: Price per night
  - `room_type`: Room type
  - `guests`: Guest capacity

### 7. CHAT_MESSAGES (Help System)
- **Attributes**:
  - `message`: Chat message content
  - `is_user`: Boolean indicating if message is from user
  - `timestamp`: Message timestamp

## Database Architecture

### SQLite Databases
1. **FlightBookings.db**
   - Table: `flight_bookings`
   - Version: 2
   - Purpose: Store flight booking data locally

2. **HotelBookings.db**
   - Table: `hotel_bookings`
   - Version: 2
   - Purpose: Store hotel booking data locally

### Firebase Collections
1. **users**
   - Document ID: Firebase UID
   - Purpose: Store user profile information

2. **tour_bookings** (implied from code)
   - Purpose: Store tour package bookings

## Key Features

### Relationships
- **One-to-Many**: Users can have multiple flight bookings
- **One-to-Many**: Users can have multiple hotel bookings
- **One-to-Many**: Users can have multiple tour bookings

### Data Flow
1. **User Registration/Login**: Firebase Authentication
2. **Flight Search**: Generate random flights based on criteria
3. **Flight Booking**: Save to SQLite + Firestore
4. **Hotel Search**: Generate random hotels based on criteria
5. **Hotel Booking**: Save to SQLite + Firestore
6. **Tour Booking**: Save to Firestore only
7. **Booking History**: Combine data from SQLite and Firestore

### Security
- User authentication via Firebase Auth
- User-specific data isolation
- Booking data linked to authenticated users

## Notes
- The application uses a hybrid approach for data storage
- Flight and hotel data are generated randomly for demonstration
- Tour bookings are stored only in Firestore
- Local SQLite databases provide offline capability for bookings
- Firebase provides cloud synchronization and user management 