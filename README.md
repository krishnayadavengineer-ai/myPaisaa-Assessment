# myPaisaa Bus Ticket Booking System

A full-stack web application designed and implemented as per the myPaisaa Bus Ticket Booking assessment. This project ensures an optimal, automated boarding sequence logic to reduce passenger bottleneck delays.

## Technology Stack
- **Backend**: Java 17, Spring Boot 3, Spring Data JPA, Hibernate.
- **Frontend**: React (Vite ecosystem), Axios, custom CSS custom properties (Premium Vanilla CSS).
- **Database**: MySQL.

## Key Features Implemented

### 1. Booking Constraints & Business Logic
![Booking Terminal Interface](booking.png)
- **Maximum seat constraints**: Safely caps ticket purchases to a strict maximum of 6 seats per mobile number per day. Enforced securely on the backend via aggregate checks.
- **Dynamic 2x2 Layout**: 15 rows cleanly mapped out. Visually reflects Selected, Booked, and Available tickets in real time. 
- **System-Generated Ticking**: Creates unique randomized string combinations for every successful checkout block. 

### 2. The Boarding Algorithm Strategy
![Boarding Matrix UI](boarding.png)
**Problem statement:** Every passenger takes exactly 60 seconds to settle into their seat, temporarily blocking off all access to rows behind them. Total cumulative time must be minimized. 

**Algorithmic Solution ("Back-to-Front Parallel Sequencing")**:
1. Groups are analyzed by their individual seats. 
2. The logic pinpoints the lowest-numbered row (closest to the front) for *every* specific booking. This determines the highest possible bottleneck they could cause.
3. Groups are completely sorted in **descending order** against that closest row metric.
4. *Result*: Those who booked seats heading furthest toward the absolute back of the bus board first. They skip entirely past the front sections, completely unblocking the front aisles so the next sequential passenger can walk in simultaneously. Unblocked parallel settling prevents compounding 60-second bottlenecks, achieving the lowest minimum time physically possible.

---

## Setup & Execution Instructions

### Prerequisites
1. Ensure Java (JDK 17+) and Maven are installed.
2. Ensure Node.js (v18+) and npm are installed.
3. Ensure MySQL server is running locally.

### Step 1: Database Setup
Launch your MySQL environment (CLI or Workbench) and run the following statement to initialize the database:
```sql
CREATE DATABASE IF NOT EXISTS bus_booking;
```
*(Note: Application properties assume the MySQL `username` is `root` and the `password` is `root`. If your environment parameters differ, update the configuration file in `backend/src/main/resources/application.properties`)*.

### Step 2: Running the Spring Boot Backend
1. Open your terminal and navigate strictly to the `backend` directory:
   ```bash
   cd backend
   ```
2. Leverage the Maven Wrapper to build and run the Spring environment locally:
   ```bash
   # On Windows
   .\mvnw.cmd clean spring-boot:run
   
   # On Mac/Linux
   ./mvnw clean spring-boot:run
   ```
   *The server expects to start on `http://localhost:8080`. Hibernate will hook onto the `bus_booking` DB and execute DDL auto-updates immediately establishing the correct schemas.*

### Step 3: Running the React Frontend
1. Open a **new** terminal window alongside the backend, navigating to the `frontend` directory:
   ```bash
   cd frontend
   ```
2. Install npm dependent packages:
   ```bash
   npm install
   ```
3. Boot the Vite development server:
   ```bash
   npm run dev
   ```
   *The client will be running safely on `http://localhost:5173`*. 

---

## Navigating the Project
- Select the **Booking Terminal** tab to book limits or try invalid configurations to test errors.
- Ensure to drop 1 ticket at `A1` and 1 ticket at `C15` to see the algorithmic matrix intelligently shift `C15` to priority sequence 1 inside the **Boarding Tracking** interface!
