# TravelAIde

TravelAIde is an advanced travel planning assistant application powered by intelligent agents. It provides personalized travel recommendations, itinerary planning, and negotiation assistance through a sophisticated multi-agent system.

## Project Overview

TravelAIde is a full-stack application composed of three main services:

- **Auth Server**: A Spring Boot service handling user authentication, registration, and authorization using JWT.
- **Backend Server**: A Spring Boot service that manages travel planning logic, agent coordination, and LLM integrations using LangChain4j and LangGraph4j.
- **Frontend**: A modern React application providing an intuitive and interactive user interface for trip planning.

## Architecture

### System Architecture

TravelAIde follows a microservices-inspired architecture:

1. **Auth Server**: Manages security, users, and session tokens.
2. **Backend Server**: The core engine utilizing a graph-based agentic workflow to process user requests, manage preferences, and handle negotiations.
3. **Frontend**: A responsive React/Vite application that communicates with both Auth and Backend servers.
4. **Database**: Multiple PostgreSQL instances (managed via Docker) for authentication data and backend persistence.
5. **MailHog**: Used for development-time email testing (e.g., registration confirmations).

### Backend Intelligence

The Backend leverages:
- **LangChain4j**: For LLM orchestration and tool integration.
- **LangGraph4j**: For managing complex, stateful multi-agent workflows (Assistant, Preference, and Negotiation nodes).

## Technical Setup

### Prerequisites

- Java 21
- Node.js (v18+) & npm
- Maven
- Docker & Docker Compose

### Infrastructure Setup

Start the required databases and services using Docker Compose:

```bash
docker-compose up -d
```

This will launch:
- `auth-db`: PostgreSQL for Auth service (Port 5432)
- `backend-db`: PostgreSQL for Backend service (Port 5433)
- `mailhog`: Email testing service (UI at http://localhost:8025)

### Building and Running

#### Auth Server
```bash
cd Auth
./mvnw spring-boot:run
```

#### Backend Server
```bash
cd Backend
./mvnw spring-boot:run
```

#### Frontend
```bash
cd frontend
npm install
npm run dev
```

## Code Quality

The project uses **Spotless** for consistent code formatting.

### Running Spotless Check
```bash
./mvnw spotless:check
```

### Applying Spotless Formatting
```bash
./mvnw spotless:apply
```

## Project Structure

```
TravelAIde/
├── Auth/           # Spring Boot Authentication Service
├── Backend/        # Spring Boot AI Backend (LangChain/LangGraph)
├── frontend/       # React/Vite Frontend
├── docker-compose.yml
└── pom.xml         # Parent Maven configuration
```

## Contributing

- Wiktoria Wróbel
- Tomasz Zbroszczyk
