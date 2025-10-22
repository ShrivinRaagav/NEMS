# Neighborhood Event Management System (NEMS)

A comprehensive full-stack web application for managing neighborhood community events, built with Spring Boot and React.

## Features

- **User Authentication & Authorization**: JWT-based authentication with role-based access control
- **Event Management**: Create, update, delete, and manage community events
- **Event Registration**: Residents can register for events with capacity management
- **Zone Management**: Organize events by neighborhood zones
- **Venue Management**: Manage community venues and facilities
- **Responsive Design**: Mobile-friendly interface that works on all devices
- **Role-Based Access**: Different permissions for Residents, Event Organizers, Zone Coordinators, Community Managers, and Admins

## Technology Stack

### Backend
- **Spring Boot 3.2.0** - Main framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Database operations
- **MySQL** - Database
- **JWT** - Token-based authentication
- **Maven** - Dependency management

### Frontend
- **React 18** - Frontend framework
- **React Router** - Client-side routing
- **Axios** - HTTP client
- **CSS3** - Styling with responsive design

## Getting Started

### Prerequisites
- Java 17 or higher
- Node.js 16 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

### Database Setup
1. Install MySQL and create a database named `neighborhood_events`
2. Update the database credentials in `backend/src/main/resources/application.properties`

### Backend Setup
1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. Install dependencies and run the application:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

3. The backend will start on `http://localhost:8080`

### Frontend Setup
1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   npm start
   ```

4. The frontend will start on `http://localhost:3000`

## Default User Accounts

The application comes with pre-configured user accounts for testing:

| Username  | Password     | Role               |
|-----------|--------------|-------------------|
| admin     | admin123     | Administrator     |
| manager   | manager123   | Community Manager |
| organizer | organizer123 | Event Organizer   |
| resident  | resident123  | Resident          |

## API Endpoints

### Authentication
- `POST /api/auth/signin` - User login
- `POST /api/auth/signup` - User registration

### Events
- `GET /api/events` - Get all events (paginated)
- `GET /api/events/upcoming` - Get upcoming events
- `GET /api/events/{id}` - Get event by ID
- `POST /api/events` - Create new event (requires EVENT_ORGANIZER+ role)
- `PUT /api/events/{id}` - Update event (requires EVENT_ORGANIZER+ role)
- `DELETE /api/events/{id}` - Delete event (requires COMMUNITY_MANAGER+ role)
- `POST /api/events/{id}/register` - Register for event
- `POST /api/events/{id}/approve` - Approve event (requires COMMUNITY_MANAGER+ role)

### Users
- `GET /api/users/me` - Get current user profile
- `PUT /api/users/me` - Update current user profile
- `GET /api/users` - Get all users (requires COMMUNITY_MANAGER+ role)

## Project Structure

```
NEMS_systemproj/
├── backend/
│   ├── src/main/java/com/neighborhood/events/
│   │   ├── controller/     # REST controllers
│   │   ├── service/        # Business logic
│   │   ├── repository/     # Data access layer
│   │   ├── model/          # Entity classes
│   │   ├── dto/            # Data transfer objects
│   │   ├── security/       # Security configuration
│   │   └── config/         # Application configuration
│   └── src/main/resources/
│       └── application.properties
├── frontend/
│   ├── src/
│   │   ├── components/     # Reusable components
│   │   ├── pages/          # Page components
│   │   ├── services/       # API services
│   │   ├── context/        # React context
│   │   └── utils/          # Utility functions
│   └── public/
└── README.md
```

## User Roles & Permissions

- **Resident**: View events, register for events, manage own profile
- **Event Organizer**: All resident permissions + create and manage own events
- **Zone Coordinator**: Manage events within assigned zone
- **Community Manager**: Approve events, manage all events and users
- **Administrator**: Full system access and configuration

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is licensed under the MIT License.