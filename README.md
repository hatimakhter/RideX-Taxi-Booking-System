
<div align="center">

# RideX — Taxi Booking System

### Your Ride. Your Way.

A modern full-stack taxi booking platform featuring interactive maps, automated fare calculation, secure payments, and role-based dashboards.

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)
![MariaDB](https://img.shields.io/badge/MariaDB-003545?style=for-the-badge&logo=mariadb&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Railway](https://img.shields.io/badge/Railway-131415?style=for-the-badge&logo=railway&logoColor=white)

[![Live Website](https://img.shields.io/badge/LIVE_WEBSITE-Visit_RideX-FFD43B?style=for-the-badge&logo=googlechrome&logoColor=black)](https://ridexbooking-production.up.railway.app/)

[Live Demo](https://ridexbooking-production.up.railway.app/) • [Features](#features) • [Screenshots](#application-screenshots) • [Architecture](#system-architecture) • [Installation](#installation-and-setup)

<br>

[![RideX Homepage](src/main/resources/static/images/home.webp)](https://ridexbooking-production.up.railway.app/)

</div>

---

## Project Overview

**RideX** is a full-stack taxi booking and management system developed using Java, Spring Boot, Spring Security, Thymeleaf, and MariaDB.

The platform connects customers and drivers through a secure and user-friendly interface while providing administrators with a centralized dashboard to monitor and manage platform operations.

RideX manages the complete ride lifecycle, including location selection, route calculation, fare estimation, ride acceptance, trip completion, payment processing, PDF invoice generation, and customer feedback.

The application follows a layered MVC architecture and is containerized using Docker and deployed on Railway.

---

## Live Demo

| Resource | Link |
|----------|------|
| Live Website | [Visit RideX](https://ridexbooking-production.up.railway.app/) |
| Login | [Sign In](https://ridexbooking-production.up.railway.app/login) |
| Registration | [Create Account](https://ridexbooking-production.up.railway.app/register) |
| Source Code | [GitHub Repository](https://github.com/hatimakhter/RideX-Taxi-Booking-System) |
| Deployment | Railway |
| Payment Gateway | Razorpay Test Mode |

> Users can create a customer or driver account to explore the application. Administrator credentials are not publicly shared for security reasons.

---

## Features

### Customer Module

- Secure registration and authentication
- Personalized customer dashboard
- Interactive map-based taxi booking
- Pickup and destination location search
- Current location detection
- Route visualization
- Distance and estimated duration calculation
- Automated vehicle-based fare estimation
- Mini, Sedan, and SUV vehicle selection
- Ride booking and cancellation
- Ride history and status tracking
- Razorpay online payment integration
- Cash payment support
- Transaction history
- Downloadable PDF invoices
- Driver ratings and reviews

### Driver Module

- Secure driver registration and authentication
- Dedicated driver dashboard
- Driver profile management
- Vehicle information management
- Online and offline availability
- Vehicle-based ride request filtering
- Accept available ride requests
- Start and complete rides
- Cash payment confirmation
- Ride history management
- Earnings monitoring
- Customer ratings and feedback

### Admin Module

- Centralized administration dashboard
- Customer management
- Driver management
- Account activation and deactivation
- Booking management
- Ride status monitoring
- Payment transaction monitoring
- Revenue and fare statistics
- Ratings and reviews monitoring
- Platform statistics

---

## Application Screenshots

### 1. Home Page

Modern landing page with intuitive navigation and ride booking access.

[![Home Page](src/main/resources/static/images/home.webp)](https://ridexbooking-production.up.railway.app/)

---

### 2. Login Page

Secure authentication interface for customers, drivers, and administrators.

![Login Page](src/main/resources/static/images/login.webp)

---

### 3. Registration Page

Role-based account registration for passengers and drivers.

![Registration Page](src/main/resources/static/images/register.webp)

---

### 4. Customer Dashboard

Personalized dashboard displaying ride statistics, booking options, and transaction history.

![Customer Dashboard](src/main/resources/static/images/customer-dashboard.webp)

---

### 5. Map-Based Ride Booking

Interactive maps with pickup and destination selection, route visualization, estimated travel duration, and vehicle-based fare comparison.

![Book a Ride](src/main/resources/static/images/book-ride.webp)

---

### 6. Driver Dashboard

Dedicated driver workspace for managing availability, ride requests, completed trips, and earnings.

![Driver Dashboard](src/main/resources/static/images/driver-dashboard.webp)

---

### 7. Available Ride Requests

Drivers can view and accept available ride requests matching their vehicle category.

![Available Rides](src/main/resources/static/images/available-rides.webp)

---

### 8. Admin Dashboard

Centralized platform monitoring with customer statistics, driver statistics, booking records, and completed ride fares.

![Admin Dashboard](src/main/resources/static/images/admin-dashboard.webp)

---

## Technology Stack

| Category | Technologies |
|----------|-------------|
| Programming Language | Java 17 |
| Backend | Spring Boot, Spring MVC |
| Frontend | HTML5, CSS3, JavaScript, Thymeleaf |
| Security | Spring Security, BCrypt, CSRF Protection |
| ORM | Spring Data JPA, Hibernate |
| Database | MariaDB |
| Payment Gateway | Razorpay |
| Mapping | Leaflet.js, OpenStreetMap |
| Geocoding | Nominatim API |
| Routing | OSRM API |
| PDF Generation | OpenPDF |
| Testing | JUnit, Mockito |
| Build Tool | Maven |
| Containerization | Docker, Docker Compose |
| Cloud Deployment | Railway |
| Version Control | Git, GitHub |

### Backend

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=flat-square&logo=hibernate&logoColor=white)

### Frontend

![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=flat-square&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=flat-square&logo=css3&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat-square&logo=javascript&logoColor=black)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?style=flat-square&logo=thymeleaf&logoColor=white)

### Database and DevOps

![MariaDB](https://img.shields.io/badge/MariaDB-003545?style=flat-square&logo=mariadb&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)
![Railway](https://img.shields.io/badge/Railway-131415?style=flat-square&logo=railway&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white)
![Git](https://img.shields.io/badge/Git-F05032?style=flat-square&logo=git&logoColor=white)
![GitHub](https://img.shields.io/badge/GitHub-181717?style=flat-square&logo=github&logoColor=white)

---

## System Architecture

RideX follows a layered MVC architecture to ensure separation of concerns, modularity, and maintainability.

```mermaid
flowchart TD
    A[Customer] --> D[Presentation Layer]
    B[Driver] --> D
    C[Administrator] --> D

    D --> E[Spring Security]
    E --> F[Controller Layer]
    F --> G[Service Layer]
    G --> H[Repository Layer]
    H --> I[(MariaDB Database)]

    G --> J[Razorpay API]
    G --> K[Mapping and Routing APIs]
    G --> L[PDF Invoice Generator]

    style D fill:#FFD43B,color:#111827
    style E fill:#6DB33F,color:#ffffff
    style I fill:#003545,color:#ffffff
```

### Architecture Layers

| Layer | Responsibility |
|-------|----------------|
| Presentation Layer | Thymeleaf templates and user interface |
| Security Layer | Authentication and authorization |
| Controller Layer | HTTP request and response handling |
| Service Layer | Business logic and validation |
| Repository Layer | Database operations |
| Database Layer | Persistent data storage |
| External Services | Payments, maps, geocoding, and routing |

---

## Ride Booking Workflow

```mermaid
flowchart TD
    A[Customer Login] --> B[Select Pickup and Destination]
    B --> C[Calculate Route]
    C --> D[Select Vehicle]
    D --> E[Calculate Fare]
    E --> F[Confirm Booking]
    F --> G[Pending Ride]

    G --> H[Driver Accepts Ride]
    G --> X[Cancelled]

    H --> I[Accepted]
    I --> J[In Progress]
    J --> K[Completed]

    K --> L{Payment Method}

    L --> M[Razorpay Payment]
    L --> N[Cash Payment]

    M --> O[Payment Verification]
    N --> P[Driver Confirmation]

    O --> Q[Payment Completed]
    P --> Q

    Q --> R[Generate PDF Invoice]
    R --> S[Rate and Review Driver]

    style G fill:#FFD43B,color:#111827
    style K fill:#22C55E,color:#ffffff
    style X fill:#EF4444,color:#ffffff
```

---

## Ride Status Lifecycle

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> ACCEPTED
    PENDING --> CANCELLED
    ACCEPTED --> IN_PROGRESS
    IN_PROGRESS --> COMPLETED
    COMPLETED --> [*]
    CANCELLED --> [*]
```

| Status | Description |
|--------|-------------|
| PENDING | Waiting for driver acceptance |
| ACCEPTED | Driver has accepted the ride |
| IN_PROGRESS | Ride has started |
| COMPLETED | Ride has been completed |
| CANCELLED | Ride has been cancelled |

---

## Database Design

RideX uses a relational MariaDB database for managing user accounts, driver profiles, bookings, payments, and reviews.

```mermaid
erDiagram
    USERS ||--o| DRIVER_PROFILES : has
    USERS ||--o{ BOOKINGS : books
    USERS o|--o{ BOOKINGS : drives
    BOOKINGS ||--o{ PAYMENTS : contains
    BOOKINGS ||--o| REVIEWS : receives
    USERS ||--o{ REVIEWS : writes
    USERS ||--o{ REVIEWS : receives
```

### Database Tables

| Table | Description |
|-------|-------------|
| users | User accounts, authentication, and roles |
| driver_profiles | Driver and vehicle information |
| bookings | Ride details, fare, and booking status |
| payments | Payment and transaction records |
| reviews | Customer ratings and driver feedback |

---

## Fare Calculation System

RideX calculates the estimated ride fare based on route distance and the selected vehicle category.

<div align="center">

| Mini | Sedan | SUV |
|------|-------|-----|
| <img src="src/main/resources/static/images/mini.png" width="180"> | <img src="src/main/resources/static/images/sedan.png" width="180"> | <img src="src/main/resources/static/images/suv.png" width="180"> |
| Base Fare: ₹40 | Base Fare: ₹60 | Base Fare: ₹80 |
| ₹12/km | ₹16/km | ₹22/km |

</div>

### Fare Formula

```text
Total Fare = Base Fare + (Distance × Rate Per Kilometer)
```

### Example

```text
Vehicle Type : Mini
Distance     : 5 KM
Base Fare    : INR 40
Rate Per KM  : INR 12

Total Fare = 40 + (5 × 12)
Total Fare = INR 100
```

Fare calculation is performed on the server to prevent client-side fare manipulation.

---

## Maps and Routing Integration

RideX integrates mapping and routing services to provide an interactive booking experience.

- Leaflet.js for interactive map visualization
- OpenStreetMap for map data
- Nominatim for location search
- OSRM for route and distance calculation
- Browser geolocation for current location detection
- Route visualization with pickup and destination markers
- Estimated travel duration
- Vehicle-based fare comparison

---

## Security Implementation

RideX implements multiple security mechanisms to protect user accounts, bookings, and payment transactions.

- Spring Security authentication
- Role-Based Access Control (RBAC)
- BCrypt password hashing
- Session-based authentication
- CSRF protection
- Server-side input validation
- Secure session cookies
- Account status verification
- Booking ownership validation
- Payment signature verification
- Webhook signature validation
- Duplicate payment prevention
- Database transaction management
- Concurrency control
- Environment-based secret management

### User Roles

| Role | Permissions |
|------|-------------|
| CUSTOMER | Book rides, make payments, download invoices, and submit reviews |
| DRIVER | Accept rides, manage trips, confirm cash payments, and monitor earnings |
| ADMIN | Manage users, bookings, payments, and platform statistics |

---

## Payment Gateway Integration

RideX integrates Razorpay for online payment processing and supports cash payments.

![Razorpay](https://img.shields.io/badge/Razorpay-Payment_Gateway-02042B?style=for-the-badge&logo=razorpay&logoColor=white)

### Payment Features

- Razorpay order creation
- Online payment checkout
- Payment signature verification
- Payment amount validation
- Duplicate payment prevention
- Cash payment requests
- Driver cash payment confirmation
- Transaction history
- PDF invoice generation
- Webhook handling

### Payment Workflow

```mermaid
flowchart TD
    A[Completed Ride] --> B[Select Payment Method]

    B --> C[Online Payment]
    B --> D[Cash Payment]

    C --> E[Create Razorpay Order]
    E --> F[Razorpay Checkout]
    F --> G[Verify Payment Signature]

    D --> H[Driver Confirms Payment]

    G --> I[Update Payment Status]
    H --> I

    I --> J[Generate PDF Invoice]

    style J fill:#22C55E,color:#ffffff
```

> Razorpay integration is intended for test-mode transactions. Live payment and webhook verification are pending.

---

## Installation and Setup

### Prerequisites

Make sure the following tools are installed:

- Java 17 or higher
- MariaDB
- Git
- Maven or Maven Wrapper
- Docker and Docker Compose (optional)
- Razorpay test account

### Step 1: Clone the Repository

```bash
git clone https://github.com/hatimakhter/RideX-Taxi-Booking-System.git
```

```bash
cd RideX-Taxi-Booking-System
```

### Step 2: Create the Database

```sql
CREATE DATABASE taxi_booking;
```

Import the database schema from:

```text
database/init.sql
```

### Step 3: Configure Environment Variables

Configure the following variables in your IDE or terminal environment.

```env
DB_URL=jdbc:mariadb://localhost:3306/taxi_booking
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password

RAZORPAY_KEY_ID=your_test_key_id
RAZORPAY_KEY_SECRET=your_test_key_secret
RAZORPAY_WEBHOOK_SECRET=your_webhook_secret

PORT=8085
```

> Never commit actual database passwords, API keys, or webhook secrets to GitHub. Spring Boot does not automatically load a `.env` file during normal Maven execution.

### Step 4: Run the Application

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux or macOS:

```bash
./mvnw spring-boot:run
```

### Step 5: Open the Application

```text
http://localhost:8085
```

---

## Docker Setup

RideX supports containerized deployment using Docker and Docker Compose.

![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?style=for-the-badge&logo=docker&logoColor=white)

### Configure Environment Variables

Create a `.env` file in the project root.

```env
DB_PASSWORD=your_database_password
DB_ROOT_PASSWORD=your_root_password

RAZORPAY_KEY_ID=your_test_key_id
RAZORPAY_KEY_SECRET=your_test_key_secret
RAZORPAY_WEBHOOK_SECRET=your_webhook_secret
```

### Build and Start Containers

```bash
docker compose up -d --build
```

### Check Running Containers

```bash
docker compose ps
```

### View Application Logs

```bash
docker compose logs -f app
```

### Access the Docker Application

```text
http://localhost:8086
```

### Stop Containers

```bash
docker compose down
```

The database uses a persistent Docker volume to retain application data.

---

## Cloud Deployment

RideX is deployed on Railway using a multi-stage Docker build.

![Railway](https://img.shields.io/badge/Deployed_on-Railway-131415?style=for-the-badge&logo=railway&logoColor=white)

### Deployment Architecture

```mermaid
flowchart TD
    A[Developer] --> B[GitHub Repository]
    B --> C[Railway Deployment]
    C --> D[Multi-stage Docker Build]
    D --> E[Spring Boot Container]

    F[Web Browser] -->|HTTPS| E

    E --> G[(MariaDB Service)]
    E --> H[Razorpay API]
    E --> I[Mapping APIs]

    style B fill:#181717,color:#ffffff
    style C fill:#131415,color:#ffffff
    style D fill:#2496ED,color:#ffffff
    style G fill:#003545,color:#ffffff
```

### Deployment Highlights

- Multi-stage Docker build
- Cloud-hosted Spring Boot application
- Cloud-hosted MariaDB database
- Private database networking
- Production environment configuration
- Environment-based secret management
- Persistent database storage
- HTTPS public access

**Live Application:**  
https://ridexbooking-production.up.railway.app/

---

## Testing

The project includes unit tests using JUnit and Mockito for core business logic.

| Component | Testing Area |
|-----------|--------------|
| FareService | Fare calculation and input validation |
| BookingService | Booking validation and ride status management |
| PaymentService | Payment validation and verification |

### Run Unit Tests

Windows:

```powershell
.\mvnw.cmd test
```

Linux or macOS:

```bash
./mvnw test
```

### Deployment Verification

- [x] Customer dashboard access
- [x] Driver dashboard access
- [x] Admin dashboard access
- [x] Map-based route calculation
- [x] Vehicle fare estimation
- [x] Completed ride records
- [ ] Live payment verification
- [ ] Live webhook verification

---

## Engineering Highlights

- Full-stack application development using Java and Spring Boot
- Layered MVC architecture
- Role-based authentication and authorization
- REST API integration
- Relational database design
- Server-side fare calculation
- Transactional booking and payment operations
- Concurrency control for ride acceptance
- Duplicate payment prevention
- Unit testing using JUnit and Mockito
- Docker containerization
- Cloud deployment using Railway

---

## Future Enhancements

- [ ] Real-time GPS driver tracking
- [ ] WebSocket-based live ride updates
- [ ] Automated nearest-driver matching
- [ ] Scheduled ride booking
- [ ] Dynamic fare pricing
- [ ] Email and SMS notifications
- [ ] Coupon and discount management
- [ ] Advanced analytics and reporting
- [ ] GitHub Actions CI/CD pipeline
- [ ] Mobile application

---

## Author

<div align="center">

### Hatim Akhter

**Java Full Stack Developer | Computer Science and Engineering**

Government Engineering College, Vaishali

Java • Spring Boot • Spring Security • SQL • Web Development

[![GitHub](https://img.shields.io/badge/GitHub-hatimakhter-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/hatimakhter)

</div>

---

## Acknowledgements

- Spring Boot
- Spring Security
- MariaDB
- Razorpay
- OpenStreetMap
- Leaflet.js
- OSRM
- Docker
- Railway

---

<div align="center">

<img src="src/main/resources/static/images/taxi.png" width="280" alt="RideX Taxi">

# RideX

### Your Ride. Your Way.

**Designed and Developed by Hatim Akhter**

If you find this project useful, consider giving the repository a star.

[![Visit Website](https://img.shields.io/badge/EXPLORE_RIDEX-Live_Website-FFD43B?style=for-the-badge&logo=googlechrome&logoColor=black)](https://ridexbooking-production.up.railway.app/)

</div>
