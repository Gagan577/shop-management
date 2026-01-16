# Shop Management System

A comprehensive enterprise-grade Shop Management System built with **Java 21** and **Spring Boot 3.4+**. This application provides RESTful APIs, GraphQL queries, and SOAP endpoints for managing all aspects of a retail shop operation.

## 📋 Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Local Development](#local-development)
  - [Production Deployment](#production-deployment)
- [API Documentation](#api-documentation)
- [Use Cases](#use-cases)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Terraform Infrastructure](#terraform-infrastructure)
- [Management Script](#management-script)
- [Logging](#logging)
- [Testing](#testing)
- [Contributing](#contributing)

## ✨ Features

### 10 Core Use Cases

1. **Product Inventory Management** - Full CRUD operations for products with SKU tracking
2. **Supplier Onboarding** - Supplier registration and approval workflow
3. **Customer Profile & Loyalty** - Customer management with loyalty points system
4. **Sales Transaction Processing** - Complete POS transaction handling
5. **Stock Alert System** - Automated low stock and reorder alerts
6. **Coupon & Discount Management** - Flexible discount codes (percentage, fixed, BOGO)
7. **Employee Shift Tracking** - Shift scheduling with clock-in/clock-out
8. **Revenue Reporting** - Daily, weekly, monthly analytics
9. **Purchase Order Management** - Full PO lifecycle with supplier integration
10. **Customer Feedback & Reviews** - Product reviews and service feedback

### Additional Features

- **GraphQL API** - Flexible querying for products with filtering
- **SOAP Endpoint** - Legacy "Supplier Price Check" integration
- **Swagger/OpenAPI** - Interactive API documentation
- **Spring Actuator** - Health checks and monitoring
- **Terraform IaC** - AWS infrastructure as code

## 🛠 Technology Stack

| Category | Technology |
|----------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3.4.1 |
| Database | PostgreSQL (prod), H2 (dev) |
| ORM | Spring Data JPA / Hibernate |
| API | REST, GraphQL, SOAP |
| Documentation | Springdoc OpenAPI 2.3.0 |
| Build Tool | Maven |
| Infrastructure | Terraform / AWS |
| Logging | Logback with daily rotation |

## 🏗 Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Client Layer                              │
├──────────────┬──────────────┬──────────────┬───────────────────┤
│   REST API   │   GraphQL    │    SOAP      │    Swagger UI     │
│   /api/v1/*  │  /api/graphql│   /api/ws/*  │ /api/swagger-ui   │
├──────────────┴──────────────┴──────────────┴───────────────────┤
│                      Controller Layer                            │
│   ProductController, CustomerController, TransactionController   │
├─────────────────────────────────────────────────────────────────┤
│                       Service Layer                              │
│   ProductService, CustomerService, SalesTransactionService       │
├─────────────────────────────────────────────────────────────────┤
│                      Repository Layer                            │
│              Spring Data JPA Repositories                        │
├─────────────────────────────────────────────────────────────────┤
│                       Entity Layer                               │
│   Product, Customer, SalesTransaction, Employee, Supplier        │
├─────────────────────────────────────────────────────────────────┤
│                        Database                                  │
│            PostgreSQL (prod) / H2 (dev)                         │
└─────────────────────────────────────────────────────────────────┘
```

## 🚀 Getting Started

### Prerequisites

- **Java 21** or higher
- **Maven 3.8+**
- **Git**
- **PostgreSQL** (for production)

### Local Development

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-org/shop-management.git
   cd shop-management
   ```

2. **Build the application**
   ```bash
   ./manage.sh build
   # or
   mvn clean package -DskipTests
   ```

3. **Run locally** (uses H2 in-memory database)
   ```bash
   ./manage.sh start
   # or
   java -jar target/shop-management-0.0.1-SNAPSHOT.jar
   ```

4. **Access the application**
   - API Base URL: http://localhost:8080/api
   - Swagger UI: http://localhost:8080/api/swagger-ui.html
   - GraphQL: http://localhost:8080/api/graphql
   - H2 Console: http://localhost:8080/api/h2-console

### Production Deployment

#### Workflow: Local Testing → Git Commit → Server Cloning → Execution

1. **Local Testing**
   ```bash
   # Run tests
   mvn clean verify
   
   # Start locally and verify functionality
   ./manage.sh start
   # Test your changes...
   ./manage.sh stop
   ```

2. **Git Commit**
   ```bash
   git add .
   git commit -m "feat: add new feature"
   git push origin main
   ```

3. **Server Cloning** (on AWS EC2)
   ```bash
   # SSH into your EC2 instance
   ssh -i your-key.pem ec2-user@your-ec2-public-ip
   
   # Clone or pull latest code
   cd /opt/shop-management
   git pull origin main
   # or
   git clone https://github.com/your-org/shop-management.git
   ```

4. **Execution**
   ```bash
   # Set production environment
   export SPRING_PROFILE=prod
   export DB_HOST=your-rds-endpoint
   export DB_NAME=shopdb
   export DB_USERNAME=shopdb_admin
   export DB_PASSWORD=your-secure-password
   
   # Build and start
   ./manage.sh build
   ./manage.sh start
   
   # Check status
   ./manage.sh status
   ```

## 📖 API Documentation

### REST Endpoints

| Resource | Endpoint | Description |
|----------|----------|-------------|
| Products | `GET /api/v1/products` | List all products |
| Products | `POST /api/v1/products` | Create product |
| Products | `GET /api/v1/products/{id}` | Get product by ID |
| Suppliers | `GET /api/v1/suppliers` | List all suppliers |
| Suppliers | `PATCH /api/v1/suppliers/{id}/approve` | Approve supplier |
| Customers | `GET /api/v1/customers` | List all customers |
| Customers | `PATCH /api/v1/customers/{id}/loyalty/add` | Add loyalty points |
| Transactions | `POST /api/v1/transactions` | Create transaction |
| Stock Alerts | `GET /api/v1/stock-alerts/active` | Get active alerts |
| Coupons | `GET /api/v1/coupons/validate/{code}` | Validate coupon |
| Shifts | `PATCH /api/v1/shifts/{id}/clock-in` | Clock in |
| Reports | `GET /api/v1/reports/revenue/daily` | Daily revenue |
| Purchase Orders | `POST /api/v1/purchase-orders` | Create PO |
| Feedback | `POST /api/v1/feedback` | Submit feedback |

### GraphQL Queries

```graphql
# Get products with filtering
query {
  products(filter: { category: "Electronics", inStock: true }) {
    id
    name
    price
    quantity
  }
}

# Search products
query {
  searchProducts(term: "laptop") {
    id
    sku
    name
    price
  }
}

# Get daily revenue
query {
  dailyRevenue(date: "2024-06-15") {
    totalRevenue
    totalTransactions
    topSellingProducts {
      productName
      quantitySold
    }
  }
}
```

### SOAP Endpoint

**WSDL URL**: `http://localhost:8080/api/ws/supplierPrice.wsdl`

```xml
<!-- Sample Request -->
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" 
                  xmlns:sup="http://shopmanagement.com/soap/supplier">
   <soapenv:Body>
      <sup:GetSupplierPriceRequest>
         <sup:supplierCode>SUP-001</sup:supplierCode>
         <sup:productSku>PROD-001</sup:productSku>
         <sup:quantity>10</sup:quantity>
      </sup:GetSupplierPriceRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

## 📁 Project Structure

```
shop-management/
├── src/
│   ├── main/
│   │   ├── java/com/shopmanagement/
│   │   │   ├── ShopManagementApplication.java
│   │   │   ├── controller/        # REST controllers
│   │   │   ├── dto/               # Data Transfer Objects
│   │   │   ├── entity/            # JPA entities
│   │   │   ├── exception/         # Exception handling
│   │   │   ├── graphql/           # GraphQL resolvers
│   │   │   ├── repository/        # Spring Data repositories
│   │   │   ├── service/           # Business logic
│   │   │   └── soap/              # SOAP endpoint
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-prod.properties
│   │       ├── graphql/schema.graphqls
│   │       ├── logback-spring.xml
│   │       └── xsd/supplier-price.xsd
│   └── test/                      # Unit and integration tests
├── terraform/                     # AWS infrastructure
│   ├── main.tf
│   └── terraform.tfvars.example
├── postman/                       # API collection
├── manage.sh                      # Management script
├── pom.xml                        # Maven configuration
└── README.md
```

## ⚙️ Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILE` | Active Spring profile | `default` |
| `SERVER_PORT` | Application port | `8080` |
| `DB_HOST` | Database host | `localhost` |
| `DB_PORT` | Database port | `5432` |
| `DB_NAME` | Database name | `shopdb` |
| `DB_USERNAME` | Database username | - |
| `DB_PASSWORD` | Database password | - |

### application.properties (Development)

```properties
spring.datasource.url=jdbc:h2:mem:shopdb
spring.h2.console.enabled=true
spring.jpa.show-sql=true
```

### application-prod.properties (Production)

```properties
spring.datasource.url=jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

## ☁️ Terraform Infrastructure

Deploy to AWS with Terraform:

```bash
cd terraform

# Copy and edit variables
cp terraform.tfvars.example terraform.tfvars
# Edit terraform.tfvars with your values

# Initialize Terraform
terraform init

# Preview changes
terraform plan

# Deploy infrastructure
terraform apply
```

### Resources Created

- **VPC** with public/private subnets
- **EC2 t3.medium** with Java 21, Maven, Git pre-installed
- **RDS db.t3.micro** PostgreSQL with 50GB storage
- **Security Groups** for ports 22, 8080, 5432

## 🔧 Management Script

```bash
# Build the application
./manage.sh build

# Build with tests
./manage.sh build-test

# Start the application
./manage.sh start

# Stop the application
./manage.sh stop

# Restart
./manage.sh restart

# Check status
./manage.sh status

# View logs
./manage.sh logs 200      # Last 200 lines
./manage.sh logs-follow   # Follow in real-time

# Clean build artifacts
./manage.sh clean

# Start with production profile
SPRING_PROFILE=prod ./manage.sh start
```

## 📊 Logging

Logs are configured with daily rotation:

| Log File | Description |
|----------|-------------|
| `/var/log/shop-app/app.log` | Main application log |
| `/var/log/shop-app/error.log` | Error-only log |
| `/var/log/shop-app/access.log` | HTTP access log |

Log retention:
- 30 days for application logs
- 14 days for access logs
- Automatic compression (gzip)
- Total size cap: 1GB

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run with coverage
mvn test jacoco:report

# Integration tests
mvn verify
```

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

**Happy Coding!** 🚀

For questions or support, please open an issue on GitHub.
