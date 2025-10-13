# README Java Spring Boot Application to AWS

## Prerequisites

- AWS Account with Free Tier access
- GitHub repository with Java Spring Boot project
- Local development environment with Docker support
- SSH key pair for EC2 access

## Architecture Overview

```
GitHub -> GitHub Actions -> ECR -> EC2 -> RDS PostgreSQL
   |           |            |      |         |
Source    Build/Deploy   Store   Run    Database
```

## 1. Create AWS Resources

### 1.1 ECR Repository (Container Registry)

**Purpose:** Store Docker images for the application

**AWS Console Steps:**
1. Navigate to Amazon ECR service
2. Click "Create repository"
3. Repository name: `java-sailpoint-poc`
4. Visibility: Private
5. Tag immutability: Immutable (recommended for production)
6. Image scanning: Enable
7. Click "Create repository"

**Save the ECR URI:** `459329362855.dkr.ecr.eu-north-1.amazonaws.com/java-sailpoint-poc`

### 1.2 RDS PostgreSQL Database

**Purpose:** Managed PostgreSQL database for application data

**AWS Console Steps:**
1. Navigate to Amazon RDS service
2. Click "Create database"
3. Engine type: PostgreSQL
4. Engine version: 15.4 (default)
5. Templates: Free tier
6. DB instance identifier: `santander-sailpoint-poc`
7. Master username: `identity_user`
8. Master password: Set a secure password (save it)
9. DB instance class: db.t3.micro (Free Tier)
10. Storage: 20 GB (default)
11. Database name: Leave empty (will create manually)
12. Public access: Yes
13. Click "Create database"

**Save the RDS endpoint:** `santander-sailpoint-poc.cry26u66smnx.eu-north-1.rds.amazonaws.com`

### 1.3 Security Groups Configuration

**Purpose:** Configure network access between EC2 and RDS

**RDS Security Group:**
1. Navigate to EC2 -> Security Groups
2. Find RDS security group (auto-created)
3. Edit inbound rules
4. Add rule: PostgreSQL (5432) from source 0.0.0.0/0 (or specific EC2 security group)

**EC2 Security Group:**
1. Create new security group: `java-sailpoint-poc-ec2-sg`
2. Inbound rules:
    - SSH (22) from your IP
    - HTTP (80) from 0.0.0.0/0
    - HTTPS (443) from 0.0.0.0/0

### 1.4 EC2 Instance

**Purpose:** Server to run the containerized application

**AWS Console Steps:**
1. Navigate to EC2 service
2. Click "Launch Instance"
3. Name: `java-sailpoint-poc-server`
4. AMI: Amazon Linux 2023 (Free tier eligible)
5. Instance type: t2.micro (Free tier eligible)
6. Key pair: Create new or use existing
7. Security group: Use the one created above
8. Storage: 8 GB (Free tier)
9. Click "Launch instance"

## 2. Configure EC2 Server

### 2.1 Connect to EC2

**Purpose:** Access the server for initial setup

```bash
# Connect via SSH using your key pair
ssh -i your-key.pem ubuntu@your-ec2-public-ip
```

### 2.2 Install Dependencies

**Purpose:** Install required software on the server

```bash
# Update system packages
sudo yum update -y

# Install Docker
sudo yum install -y docker

# Start and enable Docker service
sudo systemctl start docker
sudo systemctl enable docker

# Add ubuntu user to docker group
sudo usermod -a -G docker ec2-user

# Install AWS CLI v2
curl "https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip" -o "awscliv2.zip"
unzip awscliv2.zip
sudo ./aws/install

# Install Git
sudo yum install -y git

# Install PostgreSQL client
sudo apt update
sudo apt install -y postgresql-client
```

### 2.3 Configure AWS Credentials

**Purpose:** Allow EC2 to access AWS services (ECR, etc.)

```bash
# Configure AWS CLI with your access keys
aws configure
```

Enter your AWS credentials:
- AWS Access Key ID
- AWS Secret Access Key
- Default region: eu-north-1
- Default output format: json

## 3. Database Setup

### 3.1 Create Application Database

**Purpose:** Create the specific database for the application

```bash
# Connect to PostgreSQL RDS instance
psql -h santander-sailpoint-poc.cry26u66smnx.eu-north-1.rds.amazonaws.com -U identity_user -p 5432 postgres
```

```sql
-- Create application database
CREATE DATABASE identity_poc;

-- Verify database creation
SELECT datname FROM pg_database WHERE datname = 'identity_poc';

-- Exit PostgreSQL
\q
```

## 4. Manual Deployment (Initial)

### 4.1 Clone Repository

**Purpose:** Get the application source code on the server

```bash
# Clone the GitHub repository
git clone https://github.com/yourusername/java-sailpoint-poc.git
cd java-sailpoint-poc
```

### 4.2 Login to ECR

**Purpose:** Authenticate Docker with AWS container registry

```bash
# Authenticate Docker with ECR
aws ecr get-login-password --region eu-north-1 | docker login --username AWS --password-stdin 459329362855.dkr.ecr.eu-north-1.amazonaws.com
```

### 4.3 Build and Push Docker Image

**Purpose:** Create container image and store it in ECR

```bash
# Build Docker image locally
docker build -t java-sailpoint-poc .

# Tag image for ECR
docker tag java-sailpoint-poc:latest 459329362855.dkr.ecr.eu-north-1.amazonaws.com/java-sailpoint-poc:latest

# Push image to ECR
docker push 459329362855.dkr.ecr.eu-north-1.amazonaws.com/java-sailpoint-poc:latest
```

### 4.4 Run Application Container

**Purpose:** Start the application with proper database configuration

```bash
# Stop any existing container
sudo docker stop identity-app
sudo docker rm identity-app

# Run new container with environment variables
sudo docker run -d --name identity-app -p 80:8080 \
  -e SPRING_PROFILES_ACTIVE=docker \
  -e DATABASE_URL=jdbc:postgresql://santander-sailpoint-poc.cry26u66smnx.eu-north-1.rds.amazonaws.com:5432/identity_poc \
  -e DATABASE_USERNAME=identity_user \
  -e DATABASE_PASSWORD=your-password-here \
  -e DATABASE_DRIVER=org.postgresql.Driver \
  459329362855.dkr.ecr.eu-north-1.amazonaws.com/java-sailpoint-poc:latest
```

### 4.5 Verify Deployment

**Purpose:** Confirm the application is running correctly

```bash
# Check container status
sudo docker ps

# View application logs
sudo docker logs identity-app

# Test health endpoint
curl http://localhost/api/v1/health

# Test health endpoint
curl http://localhost/api/v1/health

# Test authentication (see section 6 for full auth details)
curl -X POST http://localhost/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

## 5. Automated CI/CD with GitHub Actions

### 5.1 Create Workflow File

**Purpose:** Automate deployment on every push to main branch

Create `.github/workflows/deploy.yml`:

```yaml
name: Deploy to AWS

on:
  push:
    branches: [ main ]

env:
  AWS_REGION: eu-north-1
  ECR_REPOSITORY: java-sailpoint-poc
  ECR_REGISTRY: 459329362855.dkr.ecr.eu-north-1.amazonaws.com

jobs:
  deploy:
    runs-on: ubuntu-latest
    
    steps:
    - name: Checkout code
      uses: actions/checkout@v4

    - name: Configure AWS credentials
      uses: aws-actions/configure-aws-credentials@v4
      with:
        aws-access-key-id: ${{ secrets.AWS_ACCESS_KEY_ID }}
        aws-secret-access-key: ${{ secrets.AWS_SECRET_ACCESS_KEY }}
        aws-region: ${{ env.AWS_REGION }}

    - name: Login to Amazon ECR
      id: login-ecr
      uses: aws-actions/amazon-ecr-login@v2

    - name: Build and push Docker image
      run: |
        docker build -t $ECR_REPOSITORY .
        docker tag $ECR_REPOSITORY:latest $ECR_REGISTRY/$ECR_REPOSITORY:latest
        docker tag $ECR_REPOSITORY:latest $ECR_REGISTRY/$ECR_REPOSITORY:$GITHUB_SHA
        docker push $ECR_REGISTRY/$ECR_REPOSITORY:latest
        docker push $ECR_REGISTRY/$ECR_REPOSITORY:$GITHUB_SHA

    - name: Deploy to EC2
      run: |
        echo "${{ secrets.EC2_PRIVATE_KEY }}" > private_key.pem
        chmod 600 private_key.pem
        
        ssh -o StrictHostKeyChecking=no -i private_key.pem ubuntu@${{ secrets.EC2_HOST }} '
          aws ecr get-login-password --region eu-north-1 | docker login --username AWS --password-stdin 459329362855.dkr.ecr.eu-north-1.amazonaws.com
          docker pull 459329362855.dkr.ecr.eu-north-1.amazonaws.com/java-sailpoint-poc:latest
          docker stop identity-app || true
          docker rm identity-app || true
          docker run -d --name identity-app -p 80:8080 \
            -e SPRING_PROFILES_ACTIVE=docker \
            -e DATABASE_URL=jdbc:postgresql://santander-sailpoint-poc.cry26u66smnx.eu-north-1.rds.amazonaws.com:5432/identity_poc \
            -e DATABASE_USERNAME=identity_user \
            -e DATABASE_PASSWORD=your-password \
            -e DATABASE_DRIVER=org.postgresql.Driver \
            459329362855.dkr.ecr.eu-north-1.amazonaws.com/java-sailpoint-poc:latest
        '
        rm private_key.pem
```

### 5.2 Configure GitHub Secrets

**Purpose:** Store sensitive information securely for GitHub Actions

Navigate to: GitHub repository -> Settings -> Secrets and variables -> Actions

Create the following repository secrets:

1. **AWS_ACCESS_KEY_ID**
    - Your AWS access key ID

2. **AWS_SECRET_ACCESS_KEY**
    - Your AWS secret access key

3. **EC2_PRIVATE_KEY**
    - Complete content of your EC2 key pair file (.pem)

4. **EC2_HOST**
    - Public IP address of your EC2 instance

### 5.3 Test Automated Deployment

**Purpose:** Verify that automated deployment works

```bash
# Commit and push the workflow file
git add .github/workflows/deploy.yml
git commit -m "Add GitHub Actions CI/CD workflow"
git push origin main
```

Monitor the deployment:
1. Go to GitHub repository -> Actions tab
2. Watch the workflow execution
3. Verify successful deployment by testing the application endpoints

## 6. Authentication & Authorization (JWT OAuth2)

### 6.1 Authentication System Overview

**Purpose:** Secure API access using JWT tokens with role-based authorization

**Features:**
- JWT-based authentication
- Role-based access control (ADMIN/USER)
- Secure password hashing with BCrypt
- Token validation for protected endpoints

### 6.2 User Management

**Default Users Created:**
- **Admin User:** `admin` / `admin123` (ADMIN role)
- **Regular User:** `user` / `user123` (USER role)

**Create test users:**
```bash
# Create default test users
curl -X POST http://localhost/api/v1/admin/create-test-users
```

### 6.3 Authentication Endpoints

#### Login and Get JWT Token
```bash
curl -X POST http://localhost/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "userId": "768610ee-4380-42b6-a688-58d2af09e35c",
  "username": "admin",
  "email": "admin@sailpoint-demo.com",
  "firstName": "Admin",
  "lastName": "User",
  "role": "ADMIN"
}
```

#### Validate Token
```bash
curl -X POST -H "Authorization: Bearer YOUR-TOKEN-HERE" \
  http://localhost/api/v1/auth/validate
```

#### Get Current User Info
```bash
curl -H "Authorization: Bearer YOUR-TOKEN-HERE" \
  http://localhost/api/v1/auth/me
```

### 6.4 Protected Endpoints

**All identity management endpoints require authentication:**

#### Create Identity (Requires USER or ADMIN role)
```bash
curl -X POST http://localhost/api/v1/identities \
  -H "Authorization: Bearer YOUR-TOKEN-HERE" \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": "EMP001",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@company.com",
    "department": "IT"
  }'
```

#### Get Identity by ID (Requires USER or ADMIN role)
```bash
curl -H "Authorization: Bearer YOUR-TOKEN-HERE" \
  http://localhost/api/v1/identities/IDENTITY-ID-HERE
```

### 6.5 Helper Scripts

**Create Identity Script:**
```bash
# Make executable
chmod +x create_identity.sh

# Run interactively
./create_identity.sh
```

**Get Identity Script:**
```bash
# Make executable
chmod +x get_identity.sh

# Usage
./get_identity.sh IDENTITY-ID-HERE
```

### 6.6 Authorization Levels

| Endpoint | Public | USER | ADMIN |
|----------|--------|------|-------|
| `/api/v1/health` | ✅ | ✅ | ✅ |
| `/api/v1/auth/login` | ✅ | ✅ | ✅ |
| `/api/v1/auth/validate` | ✅ | ✅ | ✅ |
| `/api/v1/auth/me` | ❌ | ✅ | ✅ |
| `/api/v1/identities/*` | ❌ | ✅ | ✅ |
| `/api/v1/users/*` | ❌ | ❌ | ✅ |
| `/api/v1/admin/*` | ✅* | ❌ | ✅ |

*Temporarily public for testing purposes

### 6.7 Database User Management

**Connect to database:**
```bash
psql -h santander-sailpoint-poc.cry26u66smnx.eu-north-1.rds.amazonaws.com -U identity_user -d identity_poc
```

**View users:**
```sql
SELECT username, email, role, is_active FROM users;
```

**Delete specific users:**
```sql
DELETE FROM users WHERE username = 'username_here';
```

## 7. Application Configuration Files

### 6.1 Dockerfile

**Purpose:** Container configuration for the Java application

```dockerfile
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

RUN chmod +x ./mvnw
RUN ./mvnw dependency:go-offline -B

COPY src src
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
RUN apk add --no-cache curl dumb-init

WORKDIR /app

RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

COPY --from=builder /app/target/santander-*.jar app.jar
RUN chown appuser:appgroup app.jar

USER appuser

HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
  CMD curl -f http://localhost:8080/api/v1/health || exit 1

EXPOSE 8080

ENTRYPOINT ["dumb-init", "--"]
CMD ["java", "-Xmx512m", "-Xms256m", "-jar", "app.jar"]
```

### 6.2 Application Configuration

**Purpose:** Environment-specific configuration for the application

`src/main/resources/application-docker.yml`:

```yaml
spring:
  datasource:
    url: ${DATABASE_URL:jdbc:postgresql://localhost:5432/identity_poc}
    username: ${DATABASE_USERNAME:identity_user}
    password: ${DATABASE_PASSWORD:identity_pass}
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true

server:
  port: 8080

logging:
  level:
    com.shanick.santander: INFO
    org.springframework.security: WARN
```

## 7. Troubleshooting

### Common Issues and Solutions

**Database Connection Issues:**
- Verify RDS security group allows connections from EC2
- Check database name, username, and password
- Ensure database exists (create manually if needed)

**ECR Authentication Issues:**
- Verify AWS credentials are correctly configured
- Check IAM permissions for ECR access
- Ensure ECR repository exists and matches the name in commands

**Container Deployment Issues:**
- Check Docker daemon is running: `sudo systemctl status docker`
- Verify port 80 is available: `sudo netstat -tlnp | grep :80`
- Check application logs: `sudo docker logs identity-app`

**GitHub Actions Issues:**
- Verify all secrets are correctly set in GitHub
- Check EC2 security group allows SSH from GitHub Actions runners
- Ensure EC2 instance has AWS CLI configured

## 8. Cost Optimization

### Free Tier Resources Used

- **EC2 t2.micro:** 750 hours/month free for 12 months
- **RDS db.t3.micro:** 750 hours/month free for 12 months
- **ECR:** 500 MB storage free for 12 months
- **Data Transfer:** 15 GB/month free

### Monitor Usage

- Set up AWS billing alerts
- Monitor resource usage in AWS Cost Explorer
- Review monthly AWS bills for unexpected charges

## 10. Security Considerations

### Production Improvements

1. **Network Security:**
    - Use private subnets for RDS
    - Restrict security group rules to specific sources
    - Implement VPC endpoints for ECR access

2. **Application Security:**
    - Use AWS Secrets Manager for database credentials
    - Enable SSL/TLS for database connections
    - Implement proper authentication and authorization

3. **Container Security:**
    - Scan container images for vulnerabilities
    - Use specific image tags instead of 'latest'
    - Run containers with non-root users (already implemented)

4. **Access Management:**
    - Use IAM roles instead of access keys where possible
    - Implement least privilege principle
    - Regularly rotate access keys and passwords

This guide provides a complete deployment pipeline for a Java Spring Boot application on AWS using modern DevOps practices with automated CI/CD.