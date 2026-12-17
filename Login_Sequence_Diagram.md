# Login Page Sequence Diagram

## Overview
This sequence diagram illustrates the login flow in the Travel Booking Application, showing the interaction between the user, MainActivity, Firebase Authentication, and UserDataManager.

## Sequence Diagram

```mermaid
sequenceDiagram
    participant User
    participant MainActivity
    participant FirebaseAuth
    participant UserDataManager
    participant Firestore
    participant Homepage

    Note over User, Homepage: Login Flow Sequence

    %% App Startup
    rect rgb(240, 248, 255)
        Note over MainActivity: App Startup Check
        MainActivity->>FirebaseAuth: getInstance()
        MainActivity->>FirebaseAuth: getCurrentUser()
        alt User Already Logged In
            FirebaseAuth-->>MainActivity: currentUser (not null)
            MainActivity->>Homepage: startActivity(Homepage.class)
            MainActivity->>MainActivity: finish()
        end
    end

    %% User Input
    rect rgb(255, 248, 220)
        Note over User, MainActivity: User Input Phase
        User->>MainActivity: Enter Email & Password
        User->>MainActivity: Click Login Button
    end

    %% Input Validation
    rect rgb(255, 240, 245)
        Note over MainActivity: Input Validation
        MainActivity->>MainActivity: Validate Email (TextUtils.isEmpty)
        alt Email Empty
            MainActivity-->>User: Show "Enter Email" Toast
        end
        MainActivity->>MainActivity: Validate Password (TextUtils.isEmpty)
        alt Password Empty
            MainActivity-->>User: Show "Enter Password" Toast
        end
    end

    %% Authentication Process
    rect rgb(240, 255, 240)
        Note over MainActivity, FirebaseAuth: Authentication Process
        MainActivity-->>User: Show "Logging in..." Toast
        MainActivity->>FirebaseAuth: signInWithEmailAndPassword(email, password)
        
        FirebaseAuth->>FirebaseAuth: Validate Credentials
        
        alt Authentication Successful
            FirebaseAuth-->>MainActivity: AuthResult (success)
            MainActivity->>FirebaseAuth: getCurrentUser()
            FirebaseAuth-->>MainActivity: FirebaseUser
            
            %% Update Last Login
            MainActivity->>UserDataManager: updateLastLogin(userId)
            UserDataManager->>Firestore: Update lastLogin timestamp
            Firestore-->>UserDataManager: Success
            UserDataManager-->>MainActivity: Success
            
            %% Navigate to Homepage
            MainActivity-->>User: Show "Login successful!" Toast
            MainActivity->>Homepage: startActivity(Homepage.class)
            MainActivity->>MainActivity: finish()
            
        else Authentication Failed
            FirebaseAuth-->>MainActivity: AuthResult (failure)
            MainActivity->>MainActivity: Get error message
            MainActivity-->>User: Show error message Toast
        end
    end

    %% Alternative Flows
    rect rgb(255, 228, 225)
        Note over User, MainActivity: Alternative Navigation
        User->>MainActivity: Click "Register" Text
        MainActivity->>Register: startActivity(Register.class)
        
        User->>MainActivity: Click "Forgot Password" Text
        MainActivity->>ForgotPasswordActivity: startActivity(ForgotPasswordActivity.class)
    end
```

## Detailed Flow Description

### 1. App Startup Check
- **Trigger**: `onStart()` method
- **Process**: 
  - Initialize FirebaseAuth instance
  - Check if user is already logged in
  - If logged in, redirect to Homepage immediately
- **Purpose**: Skip login if user session is active

### 2. User Input Phase
- **Components**: Email EditText, Password EditText, Login Button
- **User Actions**:
  - Enter email address
  - Enter password
  - Click login button

### 3. Input Validation
- **Email Validation**: Check if email field is empty
- **Password Validation**: Check if password field is empty
- **Error Handling**: Display appropriate error messages via Toast

### 4. Authentication Process
- **Loading State**: Show "Logging in..." message
- **Firebase Authentication**: 
  - Call `signInWithEmailAndPassword()`
  - Firebase validates credentials against stored user data
- **Success Path**:
  - Get current user object
  - Update last login timestamp via UserDataManager
  - Show success message
  - Navigate to Homepage
  - Finish MainActivity
- **Failure Path**:
  - Extract error message from exception
  - Display error message to user

### 5. Alternative Navigation
- **Register**: Navigate to registration page
- **Forgot Password**: Navigate to password reset page

## Key Components

### MainActivity
- **Responsibilities**:
  - Handle user input
  - Validate input fields
  - Manage authentication flow
  - Handle navigation
  - Display user feedback

### FirebaseAuth
- **Responsibilities**:
  - User authentication
  - Session management
  - Credential validation

### UserDataManager
- **Responsibilities**:
  - Update user profile data
  - Manage last login timestamps
  - Firestore operations

### Firestore
- **Responsibilities**:
  - Store user profile data
  - Track user activity
  - Maintain user sessions

## Error Handling

### Input Validation Errors
- Empty email field
- Empty password field
- Invalid email format (handled by Firebase)

### Authentication Errors
- Invalid credentials
- Network connectivity issues
- Firebase service errors
- Account not found
- Too many failed attempts

## Security Features

1. **Input Sanitization**: Trim whitespace from inputs
2. **Firebase Security**: Server-side authentication
3. **Session Management**: Automatic session validation
4. **Error Handling**: Secure error message display

## Performance Considerations

1. **Async Operations**: Authentication is non-blocking
2. **UI Responsiveness**: Loading states prevent multiple submissions
3. **Memory Management**: Proper activity lifecycle handling
4. **Network Efficiency**: Minimal API calls for authentication

## User Experience

1. **Immediate Feedback**: Toast messages for all actions
2. **Loading States**: Clear indication of processing
3. **Error Clarity**: Specific error messages
4. **Seamless Navigation**: Automatic redirection on success
5. **Session Persistence**: No re-login required for active sessions 