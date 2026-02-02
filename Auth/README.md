
# TravelAIde Auth Server

The Auth Server is responsible for user authentication, registration, and authorization in the TravelAIde application. It provides secure JWT-based authentication and manages user accounts.

## Technical Overview

The Auth Server is built with Spring Boot and follows a layered architecture:

- **Controller Layer**: REST API endpoints for authentication operations
- **Service Layer**: Business logic for user management and authentication
- **Repository Layer**: Data access layer for user and token persistence
- **Security Layer**: JWT-based authentication and authorization

## Key Components

- **AuthController**: Handles authentication endpoints (login, register, token refresh)
- **SecurityConfig**: Configures Spring Security with JWT authentication
- **JwtTokenProvider**: Manages JWT token generation and validation
- **UserService**: Manages user account operations
- **ActivationTokenService**: Handles account activation tokens

## Building and Running

### Prerequisites
- Java 21
- Maven
- PostgreSQL (for production)

### Building the Project
```bash
# Windows
mvnw.cmd clean install

# Unix/Linux
./mvnw clean install
```

### Running the Server
```bash
# Windows
mvnw.cmd spring-boot:run

# Unix/Linux
./mvnw spring-boot:run
```

## Project Structure

### Key Directories and Packages

```
Auth/
├── src/
│   ├── main/
│   │   ├── java/com/travelaide/
│   │   │   ├── auth/           # Authentication controllers and services
│   │   │   ├── config/         # Application configuration
│   │   │   │   ├── jwt/        # JWT token handling
│   │   │   │   └── permissions/# Permission handling
│   │   │   ├── exceptions/     # Exception handling
│   │   │   ├── token/          # Token management
│   │   │   ├── user/           # User management
│   │   │   └── utils/          # Utility classes
│   │   └── resources/          # Application properties
│   └── test/                   # Test classes
├── pom.xml                     # Maven configuration
└── README.md                   # Documentation
```

### Important Files

- **src/main/java/com/travelaide/AuthApplication.java**: Main application entry point
- **src/main/java/com/travelaide/config/SecurityConfig.java**: Security configuration
- **src/main/java/com/travelaide/auth/AuthController.java**: Authentication endpoints
- **src/main/java/com/travelaide/config/jwt/JwtTokenProvider.java**: JWT token handling
- **src/main/resources/application.properties**: Application configuration

## API Usage Guide

This guide will help you understand how to register and login to the TravelAIde application.

## Registration

To create a new account in TravelAIde, follow these steps:

1. Send a POST request to the following endpoint:
   ```
   POST /api/auth/register
   ```

2. Include the following information in the request body (JSON format):
   ```json
   {
     "email": "your.email@example.com",
     "password": "YourSecurePassword123!",
     "firstName": "YourName",
     "birthDate": "1990-01-01",
     "country": "YourCountry",
     "language": "en"
   }
   ```

   **Required Fields:**
    - `email`: Your valid email address
    - `password`: A strong password (should include uppercase, lowercase, numbers, and special characters)
    - `firstName`: Your first name
    - `birthDate`: Your birth date in YYYY-MM-DD format
    - `country`: Your country of residence
    - `language`: Your preferred language code (e.g., "en" for English)

3. If successful, you'll receive a response with status code 200 and a message: "User created successfully"

## Login

Once you have registered, you can login to the application:

1. Send a POST request to the following endpoint:
   ```
   POST /api/auth/login
   ```

2. Include your credentials in the request body (JSON format):
   ```json
   {
     "email": "your.email@example.com",
     "password": "YourSecurePassword123!"
   }
   ```

3. If successful, you'll receive a response with status code 200 and a JSON object containing:
   ```json
   {
     "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
   }
   ```

4. Store these tokens securely. The access token will be used for authenticating your requests.

## Using the Access Token

For all protected endpoints in the application, you need to include the access token in the Authorization header:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## Refreshing Your Token

Access tokens expire after a certain period. When this happens, you can use the refresh token to get a new access token:

1. Send a POST request to:
   ```
   POST /api/auth/refresh/token
   ```

2. Include the refresh token in the request body:
   ```json
   {
     "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
   }
   ```

3. If successful, you'll receive a new access token and the same refresh token.

## Important Notes

- Keep your tokens secure and never share them with others
- If you suspect your tokens have been compromised, you should change your password immediately
- The system will automatically log you out after a period of inactivity
- All endpoints other than `/api/auth/login` and `/api/auth/register` require a valid JWT token

For any issues with login or registration, please contact the support team.

## Roles Documentation

This section provides information about the different roles available in the TravelAIde application.

| Role Name      | Description                                 | Notes                                    |
|----------------|---------------------------------------------|------------------------------------------|
| USER           | Default role for registered users           | Automatically assigned upon registration |
| SWAGGER        | Role that gives access to swagger endpoints | -                                        |
|                |                                             |                                          |

*Note: Add additional roles and their descriptions as needed.*
