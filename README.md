# Feedline by Ashkan

> A privacy-aware, real-time social platform built with Java 21 and Spring Boot.

Feedline is a full-stack social networking application designed and developed by Ashkan. It demonstrates practical domain modelling, layered backend architecture, real-time communication, privacy controls and containerized deployment.

The project is actively evolving from a portfolio application toward a production-oriented social platform.

## Features

### Content and engagement

- Create, edit and delete posts
- Comment on posts
- React using multiple reaction types
- Repost content
- Bookmark posts
- Browse a personalized feed
- Discover trending content
- Share temporary stories

### Social graph and privacy

- Public and private accounts
- Follow and unfollow users
- Send, accept and reject follow requests
- Block users
- Mute users
- Update profile and account preferences
- Delete an account
- Change account password

### Messaging and notifications

- Direct messaging
- Real-time communication using WebSocket
- Unread message counters
- In-app notifications

### Safety and moderation

- Report inappropriate content
- Block and mute workflows
- Rate limiting
- Security response headers
- Request validation
- BCrypt password hashing
- Domain-level authorization checks

### Web experience

- Responsive user interface
- Progressive Web App support
- Web application manifest
- Service Worker with offline fallback
- Mobile-friendly layout

## Technology Stack

### Backend

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Hibernate
- Jakarta Bean Validation
- WebSocket
- BCrypt
- Spring Boot Actuator

### Data

- PostgreSQL
- H2 for local development

### Frontend

- HTML5
- CSS3
- Vanilla JavaScript
- Progressive Web App APIs
- WebSocket integration

### Infrastructure

- Maven
- Docker
- Docker Compose

## Architecture

Feedline follows a layered modular-monolith architecture:
```text
Client
  |
  v
Controllers
  |
  v
Services
  |
  v
Repositories
  |
  v
H2 / PostgreSQL
