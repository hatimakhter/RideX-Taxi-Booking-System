
<div align="center">

# RideX – Smart Taxi Booking System

### Book. Ride. Arrive.

A modern full-stack taxi booking platform with intelligent route mapping, secure payments, and role-based dashboards.

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![MariaDB](https://img.shields.io/badge/MariaDB-003545?style=for-the-badge&logo=mariadb&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Railway](https://img.shields.io/badge/Railway-131415?style=for-the-badge&logo=railway&logoColor=white)

[![Live Website](https://img.shields.io/badge/Live_Website-Visit_RideX-22C55E?style=for-the-badge&logo=googlechrome&logoColor=white)](YOUR_LIVE_WEBSITE_URL)

[![GitHub](https://img.shields.io/badge/Source_Code-GitHub-black?style=for-the-badge&logo=github)](https://github.com/hatimakhter/RideX-Taxi-Booking-System)

</div>

---

## Overview

RideX is a full-stack taxi booking and management system designed to connect customers and drivers through a secure and user-friendly platform.

The system manages the complete ride lifecycle, from location selection and fare estimation to ride completion, payment processing, invoice generation, and customer feedback.

It follows a layered architecture and uses Spring Security for authentication and authorization, MariaDB for persistent data storage, and Docker for containerized cloud deployment.

---

## Live Demo

**Website:** [Launch RideX](YOUR_LIVE_WEBSITE_URL)

**Deployment Platform:** Railway

**Payment Mode:** Razorpay Test Mode

---

## Application Screenshots

### Home Page

![Home Page](screenshots/home.png)

### Customer Dashboard

![Customer Dashboard](screenshots/customer-dashboard.png)

### Map-Based Ride Booking

![Ride Booking](screenshots/book-ride.png)

### Driver Dashboard

![Driver Dashboard](screenshots/driver-dashboard.png)

### Admin Dashboard

![Admin Dashboard](screenshots/admin-dashboard.png)

### Payment Gateway

![Payment Gateway](screenshots/payment.png)

---

## Key Features

| Feature | Description |
|---------|-------------|
| Role-Based Access | Separate Customer, Driver and Admin dashboards |
| Smart Booking | Interactive pickup and drop location selection |
| Route Mapping | Route, distance and estimated duration calculation |
| Fare Estimation | Automated vehicle-based fare calculation |
| Ride Management | Complete ride lifecycle management |
| Secure Payments | Razorpay integration and cash payment support |
| Digital Invoices | Downloadable PDF payment receipts |
| Ratings & Reviews | Customer feedback and driver ratings |
| Admin Analytics | Booking, payment and revenue monitoring |
| Cloud Deployment | Docker-based deployment on Railway |

---

## User Modules

### Customer

- Register and securely log in
- Select pickup and drop locations
- View route, distance and estimated fare
- Choose Mini, Sedan or SUV
- Book and cancel eligible rides
- View ride history
- Pay using Razorpay or cash
- Download PDF invoices
- Submit driver ratings and reviews

### Driver

- Manage driver and vehicle profiles
- Set online or offline availability
- View and accept ride requests
- Start and complete rides
- Confirm cash payments
- Monitor earnings and ride history
- View customer feedback

### Administrator

- Monitor platform statistics
- Manage customers and drivers
- Activate or deactivate accounts
- Monitor ride bookings
- View payment transactions
- Track revenue
- Monitor ratings and reviews

---

## Technology Stack

### Backend

![Java](https://img.shields.io/badge/Java-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?logo=springsecurity&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-59666C?logo=hibernate&logoColor=white)

### Frontend

![HTML5](https://img.shields.io/badge/HTML5-E34F26?logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?logo=css3&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?logo=javascript&logoColor=black)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?logo=thymeleaf&logoColor=white)

### Database and DevOps

![MariaDB](https://img.shields.io/badge/MariaDB-003545?logo=mariadb&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
![Railway](https://img.shields.io/badge/Railway-131415?logo=railway&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white)
![Git](https://img.shields.io/badge/Git-F05032?logo=git&logoColor=white)

### External Services

- Razorpay – Payment Gateway
- Leaflet.js – Interactive Maps
- OpenStreetMap – Map Data
- Nominatim – Location Search
- OSRM – Route Calculation
- OpenPDF – Invoice Generation

### Testing

- JUnit
- Mockito

---

## System Architecture

```mermaid
flowchart TD
    A[Customer] --> D[Web Application]
    B[Driver] --> D
    C[Admin] --> D

    D --> E[Spring Security]
    E --> F[Controller Layer]
    F --> G[Service Layer]
    G --> H[Repository Layer]
    H --> I[(MariaDB)]

    G --> J[Razorpay API]
    G --> K[Map and Routing API]
    G --> L[PDF Invoice Generator]
```

The application follows a layered MVC architecture to ensure modularity, maintainability, and separation of concerns.

---

## Ride Lifecycle

```mermaid
flowchart LR
    A[Pending] --> B[Accepted]
    B --> C[In Progress]
    C --> D[Completed]
    A --> E[Cancelled]
    D --> F[Payment]
    F --> G[Invoice]
    G --> H[Review]
```

---

## Database Architecture

```mermaid
erDiagram
    USERS ||--o| DRIVER_PROFILES : has
    USERS ||--o{ BOOKINGS : books
    USERS o|--o{ BOOKINGS : drives
    BOOKINGS ||--o{ PAYMENTS : contains
    BOOKINGS ||--o| REVIEWS : receives
    USERS ||--o{ REVIEWS : writes
```

| Table | Purpose |
|-------|---------|
| users | User accounts and roles |
| driver_profiles | Driver and vehicle information |
| bookings | Ride details and status |
| payments | Payment transaction records |
| reviews | Ratings and customer feedback |

---

## Security Implementation

- Spring Security authentication
- Role-based access control
- BCrypt password encryption through hashing
- CSRF protection
- Server-side input validation
- Session-based authentication
- Booking ownership validation
- Payment signature verification
- Webhook signature validation
- Duplicate payment prevention
- Database transaction management
- Environment-based credential management

---

## Fare Calculation

| Vehicle | Base Fare | Rate per KM |
|---------|-----------|-------------|
| Mini | ₹40 | ₹12 |
| Sedan | ₹60 | ₹16 |
| SUV | ₹80 | ₹22 |

```text
Total Fare = Base Fare + (Distance × Rate per KM)
```

Fare calculation is performed on the server to prevent client-side manipulation.

---

## Getting Started

### Prerequisites

- Java 17+
- MariaDB
- Git
- Docker (optional)
- Razorpay Test Account

### Clone Repository

```bash
git clone https://github.com/hatimakhter/RideX-Taxi-Booking-System.git
cd RideX-Taxi-Booking-System
```

### Database Setup

```sql
CREATE DATABASE taxi_booking;
```

Import the schema from `database/init.sql`.

### Environment Configuration

Configure the following environment variables:

```env
DB_URL=jdbc:mariadb://localhost:3306/taxi_booking
DB_USERNAME=your_username
DB_PASSWORD=your_password

RAZORPAY_KEY_ID=your_test_key_id
RAZORPAY_KEY_SECRET=your_test_key_secret
RAZORPAY_WEBHOOK_SECRET=your_webhook_secret

PORT=8085
```

Set these variables in your terminal or IDE.

Never commit actual credentials to GitHub.

### Run Locally

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Open:

http://localhost:8085

---

## Docker Deployment

RideX supports multi-stage Docker builds and Docker Compose.

Configure `DB_PASSWORD`, `DB_ROOT_PASSWORD`, and the Razorpay credentials in your `.env` file before starting the containers.

```bash
docker compose up -d --build
```

Check running containers:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f app
```

Access the Docker application:

http://localhost:8086

Stop the application:

```bash
docker compose down
```

---

## Cloud Deployment Architecture

```mermaid
flowchart LR
    A[GitHub Repository] --> B[Railway]
    B --> C[Docker Container]
    C --> D[Spring Boot Application]
    D --> E[(MariaDB Service)]
    F[Web Browser] -->|HTTPS| D
    D --> G[Razorpay API]
```

The project uses Docker-based deployment on Railway with a cloud-hosted MariaDB database.

---

## Testing

Unit tests are implemented using JUnit and Mockito for core business logic.

- Fare calculation
- Booking validation
- Ride status management
- Payment verification
- Business rule validation

Run tests:

```powershell
.\mvnw.cmd test
```

Live payment and webhook verification are pending.

---

## Future Enhancements

- [ ] Real-time GPS driver tracking
- [ ] WebSocket-based ride updates
- [ ] Email and SMS notifications
- [ ] Scheduled ride booking
- [ ] Automated driver matching
- [ ] Dynamic pricing
- [ ] Coupon and discount system
- [ ] GitHub Actions CI/CD
- [ ] Mobile application

---

## Author

### Hatim Akhter

Java Full Stack Developer | Computer Science and Engineering

Government Engineering College, Vaishali

[![GitHub](https://img.shields.io/badge/GitHub-hatimakhter-181717?style=for-the-badge&logo=github)](https://github.com/hatimakhter)

---

<div align="center">

**Built with Java, Spring Boot and a passion for software development.**

If you like this project, consider giving it a star.

</div>
