# Coffee Vending Web System

A university web systems project for managing coffee vending machines, customers, managers and maintenance staff. The application separates the main management service from machine monitoring.

## Components

- `PrincipaleCoffeeApp`: Spring Boot application with Spring Security, JPA and MySQL. Includes authentication, role-specific functionality and vending machine management.
- `MonitoraggioCoffeeApp`: Jakarta Servlet application for heartbeat, location and fault monitoring, packaged as a WAR.

## Local setup

The main application requires Java 17 and Maven; the monitoring application requires a compatible Jakarta Servlet container (Servlet 6.1). Configure the MySQL databases `database_principale` and `database_monitoraggio` and set `DB_USER` and `DB_PASSWORD` in the environment. The main service defaults to port 8080; adjust its monitoring URL to match your deployment.

Build the main service with `mvn clean package` and run with `mvn spring-boot:run` from its directory. Build the monitoring WAR with `mvn clean package` from its directory and deploy it to the servlet container.

Database initialization scripts were not supplied. The setup has not been tested end to end. Original source comments are in Italian.
