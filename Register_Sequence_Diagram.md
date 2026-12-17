# Registration Page Sequence Diagram

## Overview
This sequence diagram illustrates the registration flow in the Travel Booking Application, showing the interaction between the user, Register Activity, Firebase Authentication, UserDataManager, and SharedPreferences.

## Sequence Diagram

```mermaid
sequenceDiagram
    participant User
    participant Register
    participant FirebaseAuth
    participant UserDataManager
    participant Firestore
    participant SharedPreferences
    participant MainActivity

    Note over User, MainActivity: Registration Flow Sequence

    %% App Startup Check
    rect rgb(240, 248, 255)
        Note over Register: App Startup Check
        Register->>FirebaseAuth: getInstance()
        Register->>FirebaseAuth: getCurrentUser()
        alt User Already Logged In
            FirebaseAuth-->>Register: currentUser (not null)
            Register->>Homepage: startActivity(Homepage.class)
            Register->>Register: finish()
        end
    end

    %% User Input
    rect rgb(255, 248, 220)
        Note over User, Register: User Input Phase
        User->>Register: Enter Username
        User->>Register: Enter Email
        User->>Register: Enter Password
        User->>Register: Enter Confirm Password
        User->>Register: Click Register Button
    end

    %% Input Validation
    rect rgb(255, 240, 245)
        Note over Register: Input Validation Phase
        Register->>Register: Validate Username (TextUtils.isEmpty)
        alt Username Empty
            Register-->>User: Show "Enter Username" Toast
        end
        
        Register->>Register: Validate Email (TextUtils.isEmpty)
        alt Email Empty
            Register-->>User: Show "Enter Email" Toast
        end
        
        Register->>Register: Validate Password (TextUtils.isEmpty)
        alt Password Empty
            Register-->>User: Show "Enter Password" Toast
        end
        
        Register->>Register: Validate Confirm Password (TextUtils.isEmpty)
        alt Confirm Password Empty
            Register-->>User: Show "Confirm Password" Toast
        end
        
        Register->>Register: Validate Password Match
        alt Passwords Don't Match
            Register-->>User: Show "Passwords do not match" Toast
        end
        
        Register->>Register: Validate Password Length (>= 6)
        alt Password Too Short
            Register-->>User: Show "Password must be at least 6 characters" Toast
        end
        
        Register->>Register: Validate Username Length (>= 3)
        alt Username Too Short
            Register-->>User: Show "Username must be at least 3 characters" Toast
        end
    end

    %% Registration Process
    rect rgb(240, 255, 240)
        Note over Register, FirebaseAuth: Registration Process
        Register-->>User: Show "Creating account..." Toast
        Register->>FirebaseAuth: createUserWithEmailAndPassword(email, password)
        
        FirebaseAuth->>FirebaseAuth: Validate Email Format
        FirebaseAuth->>FirebaseAuth: Check Email Availability
        FirebaseAuth->>FirebaseAuth: Create User Account
        
        alt Registration Successful
            FirebaseAuth-->>Register: AuthResult (success)
            Register->>FirebaseAuth: getCurrentUser()
            FirebaseAuth-->>Register: FirebaseUser
            
            %% Save User Data
            Register->>UserDataManager: saveUserData(email, userId)
            UserDataManager->>Firestore: Create user document
            Firestore-->>UserDataManager: Success
            UserDataManager-->>Register: Success
            
            %% Save Username Locally
            Register->>SharedPreferences: saveUsername(username)
            SharedPreferences-->>Register: Success
            
            %% Navigate to Login
            Register-->>User: Show "Account created successfully!" Toast
            Register->>MainActivity: startActivity(MainActivity.class)
            Register->>Register: finish()
            
        else Registration Failed
            FirebaseAuth-->>Register: AuthResult (failure)
            Register->>Register: Get error message
            Register-->>User: Show error message Toast
        end
    end

    %% Alternative Navigation
    rect rgb(255, 228, 225)
        Note over User, Register: Alternative Navigation
        User->>Register: Click "Login" Text
        Register->>MainActivity: startActivity(MainActivity.class)
        Register->>Register: finish()
    end
```

## Detailed Flow Description

### 1. App Startup Check
- **Trigger**: `onStart()` method
- **Process**: 
  - Initialize FirebaseAuth instance
  - Check if user is already logged in
  - If logged in, redirect to Homepage immediately
- **Purpose**: Skip registration if user session is active

### 2. User Input Phase
- **Components**: Username EditText, Email EditText, Password EditText, Confirm Password EditText, Register Button
- **User Actions**:
  - Enter username
  - Enter email address
  - Enter password
  - Enter confirm password
  - Click register button

### 3. Input Validation
- **Username Validation**: 
  - Check if username field is empty
  - Validate minimum length (3 characters)
- **Email Validation**: Check if email field is empty
- **Password Validation**: 
  - Check if password field is empty
  - Validate minimum length (6 characters)
- **Confirm Password Validation**: 
  - Check if confirm password field is empty
  - Verify password match
- **Error Handling**: Display appropriate error messages via Toast

### 4. Registration Process
- **Loading State**: Show "Creating account..." message
- **Firebase Authentication**: 
  - Call `createUserWithEmailAndPassword()`
  - Firebase validates email format and availability
  - Creates new user account
- **Success Path**:
  - Get current user object
  - Save user data to Firestore via UserDataManager
  - Save username to SharedPreferences
  - Show success message
  - Navigate to MainActivity (Login)
  - Finish Register activity
- **Failure Path**:
  - Extract error message from exception
  - Display error message to user

### 5. Alternative Navigation
- **Login**: Navigate back to login page

## Key Components

### Register Activity
- **Responsibilities**:
  - Handle user input for registration
  - Validate all input fields
  - Manage registration flow
  - Handle navigation
  - Display user feedback
  - Save user data locally

### FirebaseAuth
- **Responsibilities**:
  - User account creation
  - Email validation
  - Password security
  - Account availability checking

### UserDataManager
- **Responsibilities**:
  - Save user profile data to Firestore
  - Create user documents
  - Manage user metadata

### Firestore
- **Responsibilities**:
  - Store user profile data
  - Maintain user records
  - Enable data synchronization

### SharedPreferences
- **Responsibilities**:
  - Store username locally
  - Provide offline access to user data
  - Maintain user preferences

## Validation Rules

### Username Validation
- **Required**: Yes
- **Minimum Length**: 3 characters
- **Validation**: Check for empty field

### Email Validation
- **Required**: Yes
- **Format**: Validated by Firebase
- **Uniqueness**: Checked by Firebase

### Password Validation
- **Required**: Yes
- **Minimum Length**: 6 characters
- **Confirmation**: Must match confirm password field

### Confirm Password Validation
- **Required**: Yes
- **Match**: Must match password field

## Error Handling

### Input Validation Errors
- Empty username field
- Username too short (< 3 characters)
- Empty email field
- Empty password field
- Password too short (< 6 characters)
- Empty confirm password field
- Passwords don't match

### Registration Errors
- Invalid email format
- Email already in use
- Weak password
- Network connectivity issues
- Firebase service errors
- Account creation failures

## Security Features

1. **Input Sanitization**: Trim whitespace from all inputs
2. **Password Security**: Firebase handles password hashing
3. **Email Validation**: Server-side email format validation
4. **Account Uniqueness**: Firebase ensures unique email addresses
5. **Local Storage**: Secure username storage in SharedPreferences

## Data Flow

### User Data Storage
1. **Firebase Auth**: Creates user account with email/password
2. **Firestore**: Stores additional user profile data
3. **SharedPreferences**: Stores username for local access

### Registration Success Flow
1. User fills registration form
2. Input validation passes
3. Firebase creates user account
4. UserDataManager saves profile to Firestore
5. Username saved to SharedPreferences
6. User redirected to login page

### Error Handling Flow
1. Validation error → Show specific error message
2. Firebase error → Extract and display error message
3. Network error → Show connectivity error message

## Performance Considerations

1. **Async Operations**: Registration is non-blocking
2. **UI Responsiveness**: Loading states prevent multiple submissions
3. **Memory Management**: Proper activity lifecycle handling
4. **Network Efficiency**: Single API call for account creation

## User Experience

1. **Immediate Feedback**: Toast messages for all validations
2. **Loading States**: Clear indication of account creation process
3. **Error Clarity**: Specific error messages for each validation
4. **Seamless Navigation**: Automatic redirection on success
5. **Form Persistence**: Data retained during validation errors 