# QuickAI: Multipurpose AI Tool Suite

QuickAI is a comprehensive, full-stack web application designed to provide a centralized hub for various AI-driven utilities. Built with a React frontend and a Spring Boot backend, the platform offers tools ranging from visual content manipulation to automated text generation.

## 🚀 Key Features
* **Image Generation**: Create high-quality visuals from text prompts using integrated AI models.
* **Visual Editing**: Tools for background removal and object removal from images.
* **Content Generation**: Automated assistants for writing full articles and generating engaging blog titles.
* **Professional Tools**: An AI-powered resume reviewer to help users optimize their career documents.
* **Community Gallery**: A dedicated space for users to explore and share AI-generated creations.

## 🛠️ Tech Stack

### Frontend
* **Framework**: React.js (Vite-based).
* **Styling**: Tailwind CSS for responsive and modern UI components.
* **Authentication**: Clerk for secure, seamless user management and JWT-based auth.
* **State Management**: React Router for navigation across the dashboard and tool pages.

### Backend
* **Language/Framework**: Java with Spring Boot.
* **Security**: Spring Security integrated with Clerk for verifying user sessions.
* **Cloud Integration**: Cloudinary API for efficient image hosting and manipulation.
* **Database**: Managed through Spring Data JPA for storing user creations and metadata.

## 📂 Project Structure

### Client (`/client`)
Contains the React application, organized by:
* `src/components`: Reusable UI elements like the Sidebar, Navbar, and Tool Cards.
* `src/pages`: Individual tool interfaces (e.g., `GenerateImages.jsx`, `ReviewResume.jsx`).
* `src/assets`: Static resources and global styles.

### Server (`/server`)
Contains the Spring Boot microservice, organized by:
* `controller`: REST endpoints for AI services and user data.
* `service`: Core business logic, including interactions with external AI and cloud APIs.
* `security`: Custom filters and providers for Clerk JWT authentication.
* `repository`: Data access layer for the application database.

## 🔧 Getting Started

### Prerequisites
* Node.js and npm
* Java 17+ and Maven
* Clerk API Keys
* Cloudinary Cloud Name and API Keys

### Installation
1.  **Frontend**:
    ```bash
    cd client
    npm install
    npm run dev
    ```
2.  **Backend**:
    * Configure your credentials in `server/src/main/resources/application.properties`.
    ```bash
    cd server
    mvn spring-boot:run
    ```

## 🔐 Security
The application implements a robust security model where the frontend obtains a JWT from Clerk, which is then validated by the Spring Boot backend using a custom `ClerkJwtAuthFilter` to ensure all AI tool requests are authorized.
