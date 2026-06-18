<div align="center">

# AuctionHub

![AuctionHub Banner](docs/banner.png)

![Java](https://img.shields.io/badge/Java-11%2B-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-10.0-4E9BCD?style=flat&logo=eclipseide&logoColor=white)
![EJB](https://img.shields.io/badge/EJB-4.0-6C5CE7?style=flat&logo=java&logoColor=white)
![JMS](https://img.shields.io/badge/JMS-3.1-00B894?style=flat&logo=apacheactivemq&logoColor=white)
![WebSocket](https://img.shields.io/badge/WebSocket-2.1-0984E3?style=flat&logo=socketdotio&logoColor=white)
![Maven](https://img.shields.io/badge/Apache%20Maven-3.9%2B-C71A36?style=flat&logo=apachemaven&logoColor=white)
![GlassFish](https://img.shields.io/badge/GlassFish-7.x-F9CA24?style=flat&logo=eclipseide&logoColor=black)
![License](https://img.shields.io/badge/License-MIT-2ECC71?style=flat&logo=opensourceinitiative&logoColor=white)

A real-time distributed online auction platform built on **Jakarta EE 10**. The system demonstrates a full enterprise Java architecture — EJBs, JMS, Message-Driven Beans, WebSockets, CDI events, and Servlet-based MVC — packaged as a multi-module Maven EAR application.

</div>

---


## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Demo Data](#demo-data)
- [Application URLs](#application-urls)
- [Design Decisions](#design-decisions)
- [Test Results](#test-results)
- [Known Limitations](#known-limitations)
- [License](#license)

---

## Features

- **User Authentication** — session-based login and registration
- **Auction Lifecycle Management** — auctions automatically transition between `SCHEDULED`, `ACTIVE`, and `CLOSED` states via an EJB Timer
- **Real-Time Bidding** — bids are validated server-side and rejected if below the current highest bid
- **Live UI Updates** — bid amounts and auction status changes are pushed to all connected clients via WebSockets, with no page refresh required
- **Winner Notification** — users are shown a notification for any auctions they have won upon next login
- **Concurrency Safety** — container-managed locking (`@Lock`) on the shared data store prevents race conditions under concurrent load
- **Asynchronous Messaging** — a JMS Topic and Message-Driven Bean decouple the bidding engine from the notification pipeline

---

## Architecture

### System Layers

![AuctionHub System Architecture](docs/architecture.png)

The application follows a classic three-tier Jakarta EE architecture, packaged as an EAR:

| Module | Packaging | Responsibility |
|--------|-----------|---------------|
| `core` | JAR | Shared domain model (Auction, Item, Bid, User) |
| `ejb` | EJB JAR | Business logic, data store, JMS messaging, scheduling |
| `web` | WAR | Servlets, JSP views, WebSocket endpoint |
| `ear` | EAR | Bundles all modules for server deployment |

### Real-Time Event Flow

![Real-Time Bid Event Flow](docs/event-flow.png)

When a user places a bid, the following pipeline executes asynchronously:

1. `AuctionServlet` receives the HTTP POST and delegates to `AuctionService`
2. `AuctionService` validates the bid, updates the `AuctionDataStore` (with `@Lock(WRITE)`), and publishes a `MapMessage` to the JMS Topic
3. `AuctionUpdateMDB` consumes the JMS message and fires a CDI `AuctionUpdateEvent`
4. `WebSocketBridge` observes the CDI event and calls `AuctionSocketServer.sendAuctionUpdate()`
5. The WebSocket endpoint pushes a JSON payload to every browser subscribed to that auction — all without a page refresh

---

## Technology Stack

| Layer | Technology | Version |
|-------|-----------|---------|
| Platform | Jakarta EE | 10.0 |
| Application Server | GlassFish / Payara Server | 7.x / 6.x |
| Language | Java | 11 |
| Build | Apache Maven | 3.9+ |
| Business Logic | Enterprise JavaBeans (EJB) | 4.0 |
| Messaging | Jakarta JMS + OpenMQ (embedded broker) | 3.1 |
| Real-Time Push | Jakarta WebSocket | 2.1 |
| Dependency Injection | CDI (Contexts & Dependency Injection) | 4.0 |
| Web Layer | Jakarta Servlet + JSP + JSTL | 6.0 / 3.1 |
| Packaging | Maven EAR Plugin | 3.3.0 |
| Data Storage | In-memory (`ConcurrentHashMap`) | — |

---

## Project Structure

```
AuctionHub/
├── core/                           # [JAR] Shared domain model
│   └── src/main/java/lk/auctionhub/core/model/
│       ├── Auction.java
│       ├── AuctionStatus.java      # Enum: SCHEDULED | ACTIVE | CLOSED
│       ├── Bid.java
│       ├── Item.java
│       └── User.java
│
├── ejb/                            # [EJB JAR] Business logic
│   └── src/main/java/lk/auctionhub/ejb/
│       ├── datastore/
│       │   └── AuctionDataStore.java    # @Singleton @Startup — in-memory store
│       ├── events/
│       │   └── AuctionUpdateEvent.java  # CDI event payload
│       ├── mdb/
│       │   └── AuctionUpdateMDB.java    # @MessageDriven — JMS Topic listener
│       └── service/
│           ├── AuctionService.java      # @Stateless — bidding, scheduling, queries
│           ├── AuctionServiceLocal.java
│           ├── UserService.java         # @Stateless — registration & login
│           └── UserServiceLocal.java
│
├── web/                            # [WAR] Presentation layer
│   └── src/main/java/lk/auctionhub/web/
│   │   ├── servlet/
│   │   │   ├── AuctionServlet.java
│   │   │   └── UserServlet.java
│   │   └── websocket/
│   │       ├── AuctionSocketServer.java # @ServerEndpoint — per-auction WebSocket
│   │       └── WebSocketBridge.java     # @ApplicationScoped CDI bridge
│   └── src/main/webapp/
│       ├── index.jsp
│       ├── login.jsp
│       ├── register.jsp
│       ├── listAuctions.jsp
│       ├── auctionDetail.jsp
│       ├── wonAuctionsAlert.jsp
│       ├── header.jsp
│       └── footer.jsp
│
├── ear/                            # [EAR] Deployment package
├── docs/                           # Architecture diagrams
├── pom.xml                         # Root POM — multi-module configuration
└── README.md
```

---

## Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| Java (OpenJDK) | 11+ | Java 17/21 also compatible |
| Apache Maven | 3.9+ | |
| GlassFish Server | 7.x | [Download here](https://download.eclipse.org/ee4j/glassfish/glassfish-7.0.21.zip) |

### Install Prerequisites

**macOS (Homebrew)**

```bash
brew install openjdk@11 maven
echo 'export JAVA_HOME="/opt/homebrew/opt/openjdk@11"' >> ~/.zshrc
echo 'export PATH="$JAVA_HOME/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```

**Windows (winget / manual)**

```powershell
# Install via winget
winget install Microsoft.OpenJDK.11
winget install Apache.Maven

# Or manually — download OpenJDK 11 from https://adoptium.net
# Then set environment variables:
setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-11"
setx PATH "%JAVA_HOME%\bin;%PATH%"
```

**Linux (apt)**

```bash
sudo apt update
sudo apt install openjdk-11-jdk maven -y
```

---

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/manujayagunathilaka/AuctionHub.git
cd AuctionHub
```

### 2. Extract GlassFish

**macOS / Linux**

```bash
unzip glassfish-7.0.21.zip -d ~/glassfish7
```

**Windows**

```powershell
Expand-Archive -Path glassfish-7.0.21.zip -DestinationPath C:\glassfish7
```

### 3. Start the GlassFish Domain

**macOS / Linux**

```bash
export JAVA_HOME="/opt/homebrew/opt/openjdk@11"
~/glassfish7/glassfish7/bin/asadmin start-domain
```

**Windows**

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-11"
C:\glassfish7\glassfish7\bin\asadmin start-domain
```

### 4. Create the JMS Resources

> This only needs to be done once. The resources persist between server restarts.

**macOS / Linux**

```bash
ASADMIN=~/glassfish7/glassfish7/bin/asadmin

$ASADMIN create-jms-resource \
  --restype jakarta.jms.Topic \
  --property Name=AuctionHubTopic \
  jms/AuctionHubTopic

$ASADMIN create-jmsdest --desttype topic AuctionHubTopic
```

**Windows**

```powershell
$ASADMIN = "C:\glassfish7\glassfish7\bin\asadmin"

& $ASADMIN create-jms-resource `
  --restype jakarta.jms.Topic `
  --property Name=AuctionHubTopic `
  jms/AuctionHubTopic

& $ASADMIN create-jmsdest --desttype topic AuctionHubTopic
```

### 5. Build the Project

```bash
mvn clean package
```

This compiles and packages all four modules in the correct dependency order: `core` → `ejb` → `web` → `ear`.

The deployable artifact is produced at: `ear/target/AuctionHub-EAR.ear`

### 6. Deploy to GlassFish

**macOS / Linux**

```bash
~/glassfish7/glassfish7/bin/asadmin deploy ear/target/AuctionHub-EAR.ear
```

**Windows**

```powershell
& C:\glassfish7\glassfish7\bin\asadmin deploy ear\target\AuctionHub-EAR.ear
```

### 7. Open the Application

Navigate to: **http://localhost:8080/AuctionHub**

---

## Stopping & Redeploying

**Stop the server** (the application stays deployed):

```bash
# macOS / Linux
~/glassfish7/glassfish7/bin/asadmin stop-domain

# Windows
C:\glassfish7\glassfish7\bin\asadmin stop-domain
```

**Redeploy after code changes:**

```bash
mvn clean package

# macOS / Linux
~/glassfish7/glassfish7/bin/asadmin redeploy --name AuctionHub-EAR ear/target/AuctionHub-EAR.ear

# Windows
C:\glassfish7\glassfish7\bin\asadmin redeploy --name AuctionHub-EAR ear\target\AuctionHub-EAR.ear
```

---

## Demo Data

The `AuctionDataStore` bean seeds the following data on startup via `@PostConstruct`:

### Users

| Username | Password |
|----------|----------|
| `user_one` | `pass123` |
| `user_two` | `pass456` |
| `user_three` | `pass789` |

### Pre-loaded Auctions

| Item | Base Price | Initial Status |
|------|-----------|----------------|
| Vintage Rolex Watch | Rs. 500,000 | SCHEDULED |
| Signed Cricket Bat | Rs. 75,000 | ACTIVE |
| Antique Painting | Rs. 120,000 | CLOSED |

> **Note:** All data is held in memory and resets on each server restart.

---

## Application URLs

| Page | URL |
|------|-----|
| Home | http://localhost:8080/AuctionHub |
| Login | http://localhost:8080/AuctionHub/login |
| Register | http://localhost:8080/AuctionHub/register |
| Auction List | http://localhost:8080/AuctionHub/auctions |
| GlassFish Admin Console | http://localhost:4848 |

---

## Design Decisions

### Singleton Session Bean as In-Memory Data Store
`AuctionDataStore` uses `@Singleton @Startup` to act as the single, eagerly-initialized source of truth for all runtime data. Write methods are annotated `@Lock(LockType.WRITE)` and read methods with `@Lock(LockType.READ)`, giving the EJB container full control over concurrent access without manual synchronization.

### Dependency Injection over JNDI Lookup
All inter-component dependencies are resolved via `@Inject` and `@EJB` annotations. This avoids verbose `InitialContext` lookups, keeps components loosely coupled, and makes the codebase significantly easier to test and maintain.

### JMS Topic for Publish-Subscribe Notifications
Bid and status-change events are published to a JMS Topic rather than handled inline. This fully decouples the business logic from the notification mechanism — adding a new channel (e.g., email, SMS) requires only a new MDB with no changes to existing code.

### MDB → CDI Event → WebSocket Pipeline
`AuctionUpdateMDB` processes JMS messages and fires a CDI event. `WebSocketBridge` (`@ApplicationScoped`) observes this event and pushes a JSON payload to `AuctionSocketServer`, which broadcasts to all subscribed sessions. This layered design keeps the EJB and Web tiers cleanly separated.

### EJB Timer for Automated Auction Lifecycle
`AuctionService.updateAuctionStatuses()` is scheduled with `@Schedule(minute="*/1")`. The EJB container invokes it every minute to evaluate all auctions, transition their states, determine winners, and publish status-change notifications — all without any external scheduler.

---

## Screenshots

### Application UI

<table width="100%">
  <tr>
    <td width="50%" align="center">
      <img src="docs/screenshots/ui-auction-list.png" width="100%"><br>
      <em>Auction List — ACTIVE / SCHEDULED / CLOSED status filters</em>
    </td>
    <td width="50%" align="center">
      <img src="docs/screenshots/tc02-login-invalid-credentials.png" width="100%"><br>
      <em>TC02 — Login with invalid credentials, error message displayed</em>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="docs/screenshots/tc03-bid-placed-success.png" width="100%"><br>
      <em>TC03 — Bid placed successfully with live bid history</em>
    </td>
    <td width="50%" align="center">
      <img src="docs/screenshots/tc04-place-invalid-bid.png" width="100%"><br>
      <em>TC04 — Invalid bid rejected with server-side validation error</em>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="docs/screenshots/tc05-realtime-two-browsers.png" width="100%"><br>
      <em>TC05 — Real-time bid update across two browser sessions (WebSocket)</em>
    </td>
    <td width="50%" align="center">
      <img src="docs/screenshots/tc07-winner-notification.png" width="100%"><br>
      <em>TC07 — Winner notification displayed on login after auction closes</em>
    </td>
  </tr>
</table>

---

### Performance Testing (Apache JMeter)

<table width="100%">
  <tr>
    <td width="50%" align="center">
      <img src="docs/screenshots/pt001-devtools-page-load.png" width="100%"><br>
      <em>PT001 — Page load time measured via Chrome DevTools Network tab (130ms finish)</em>
    </td>
    <td width="50%" align="center">
      <img src="docs/screenshots/pt002-jmeter-1000-bids-graph.png" width="100%"><br>
      <em>PT002 — 1,000 concurrent bid requests — JMeter Graph Results (avg 3ms, 12,000/min throughput)</em>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="docs/screenshots/pt003-jmeter-bid-aggregate.png" width="100%"><br>
      <em>PT003 — Place Bid load test — Aggregate Report (10 threads, 0.00% error rate)</em>
    </td>
    <td width="50%" align="center">
      <img src="docs/screenshots/pt003-jmeter-concurrent-aggregate.png" width="100%"><br>
      <em>PT003 — Concurrent HTTP requests — Aggregate Report (6 samples, avg 11ms, 8.7/sec)</em>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="docs/screenshots/pt004-jmeter-concurrent-users-scalability.png" width="100%"><br>
      <em>PT004 — 300 concurrent users — Summary Report (avg 5ms, 1.0/sec, 0.00% errors)</em>
    </td>
    <td width="50%" align="center">
      <img src="docs/screenshots/pt005-jmeter-continuous-bidding-scalability.png" width="100%"><br>
      <em>PT005 — Continuous bidding load — JMeter Graph Results (300 samples, 60/min throughput)</em>
    </td>
  </tr>
</table>

---

### Scalability Testing (Apache JMeter)

<table width="100%">
  <tr>
    <td width="50%" align="center">
      <img src="docs/screenshots/sc001-jmeter-registration-scalability.png" width="100%"><br>
      <em>SC001 — 10 simultaneous users — Aggregate Report (avg 11ms, 5.5/sec, 0.00% errors)</em>
    </td>
    <td width="50%" align="center">
      <img src="docs/screenshots/sc003-jmeter-sequential-bids-scalability.png" width="100%"><br>
      <em>SC003 — Sequential bid concurrency — Aggregate Report (avg 60ms, 1.2/sec, 0.00% errors)</em>
    </td>
  </tr>
</table>

---

## Test Results

All functional test cases passed during manual and load testing.

| ID | Test Case | Result |
|----|-----------|--------|
| TC01 | Successful user login | Pass |
| TC02 | Invalid credentials — user-friendly error displayed | Pass |
| TC03 | Valid bid placement accepted | Pass |
| TC04 | Bid below current highest — rejected with error message | Pass |
| TC05 | Real-time bid update visible across two browser sessions | Pass |
| TC06 | Auction status updates in real time when timer closes it | Pass |
| TC07 | Winner notification displayed on re-login | Pass |

**Performance benchmarks:**

| Metric | Target | Result |
|--------|--------|--------|
| Auction list page load | < 1 second | Pass |
| Bid response time | < 200 ms | Pass |
| Concurrent users (JMeter) | 10 simultaneous | Pass |
| Concurrent bid load test | 1,000 simulated requests | Pass |

---

## Known Limitations

| Limitation | Recommended Improvement |
|------------|------------------------|
| In-memory data store — data lost on restart | Replace with JPA + a relational database (PostgreSQL / MySQL) |
| Passwords stored in plain text | Implement BCrypt or Argon2 hashing |
| No HTTPS | Configure a GlassFish SSL listener |
| No user roles or admin panel | Add Jakarta Security with role-based access control |
| Single-node deployment | Configure GlassFish clustering for high availability |
| No pagination on the auction list | Add server-side pagination for large data sets |

---

## License

This project is licensed under the [MIT License](LICENSE).
