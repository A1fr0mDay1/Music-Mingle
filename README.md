# MusicMingle

MusicMingle is a mobile application for music enthusiasts to connect, share, and discover music together. This repository contains the source code for both the backend server and the Android frontend application.

## Project Structure

- **Backend/**: Spring Boot application serving as the REST API and WebSocket server.
- **Frontend/**: Android application built with Jetpack Compose and XML layouts.
- **Documents/**: Project documentation, design docs, and diagrams.
- **Experiments/**: Experimental code and prototypes used during development.

## Tech Stack

### Backend
- **Framework**: Spring Boot 3.4.2
- **Language**: Java 15
- **Database**: MySQL, H2 (Runtime)
- **Real-time**: WebSockets
- **Documentation**: Swagger UI (OpenAPI)
- **Key Libraries**: Lombok, Unirest, JLayer (Audio), Gson

### Frontend
- **Platform**: Android (Min SDK 24, Target SDK 35)
- **Languages**: Kotlin, Java
- **UI Frameworks**: Jetpack Compose, XML Layouts
- **Network**: Volley, OkHttp, Java-WebSocket
- **Image Loading**: Glide, Picasso
- **Audio**: JLayer

## Getting Started

### Backend Setup
1. Navigate to `Backend/musicmingle`.
2. Ensure you have Java 15 or higher installed.
3. Run the application using Maven wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
   (Or `mvnw.cmd spring-boot:run` on Windows)

### Frontend Setup
1. Open the `Frontend/MusicMingle` directory in Android Studio.
2. Sync Gradle project.
3. Build and run on an emulator or physical device.

## Authors
- **2_swarna_8 Team** (Iowa State University COMS 309)
