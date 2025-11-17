# HealthSyncAI

Frontend for an intelligent healthcare companion Android application that combines AI-powered medical assistance, document management, and doctor appointment booking in one seamless platform.

## 🎯 Overview

HealthSyncAI is a comprehensive health management app built with modern Android development practices. It leverages AI to provide personalized doctor recommendations, manages medical documents, and facilitates healthcare shopping through an integrated cart system.

## ✨ Key Features

### 🤖 AI Chatbot Assistant Frontend
- Interactive AI-powered chatbot for health-related queries
- Intelligent doctor recommendations based on symptoms and conditions


### 📄 Document Upload & Management
- Upload and store medical documents securely
- Support for various document formats
- Easy document retrieval and organization
- Persistent document storage

### 👨‍⚕️ Doctor Discovery & Booking
- Browse comprehensive doctor listings
- Filter doctors by specialty, rating, and availability
- Detailed doctor profiles with qualifications and experience
- View patient reviews and ratings
- Integrated appointment booking system

### 🛒 Healthcare Shopping Cart
- Add healthcare services and consultations to cart
- Persistent cart across app sessions
- Easy item management (add, remove, clear)
- Seamless checkout experience

## 🏗️ Architecture

Built with **MVVM (Model-View-ViewModel)** architecture pattern for clean separation of concerns and maintainable code.

### Architecture Components:
- **UI Layer**: Jetpack Compose with Material 3 Design
- **ViewModel Layer**: Manages UI state and business logic
- **Data Layer**: DataStore for persistence, API integration for AI services
- **Navigation**: Compose Navigation for seamless screen transitions

## 🛠️ Tech Stack

### Core Technologies
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Design System**: Material 3
- **Architecture**: MVVM

### Libraries & Tools
- **Data Persistence**: DataStore Preferences
- **Serialization**: Kotlinx Serialization
- **Async Operations**: Kotlin Coroutines & Flow
- **Networking**: Retrofit API calls

## 📱 Main Screens

### 1. Dashboard Screen
- Centralized navigation hub for all app features
- Quick access cards to AI Chatbot, Document Upload, and Cart
- At-a-glance health management summary

### 2. AI Chatbot Screen
- Interactive chat interface
- Sample AI responses

### 3. Document Upload Screen
- File picker integration
- Document preview
- Upload progress indicator
- Document list management

### 4. Doctor List Screen
- Searchable doctor directory
- Filter by specialty
- Sort by rating, experience, distance
- Quick access to doctor profiles

### 5. Doctor Detail Screen
- Complete doctor information
- Specializations and qualifications
- Patient reviews and ratings
- "Add to Cart" functionality
- Appointment scheduling

### 6. Shopping Cart Screen
- Cart item list
- Individual item removal
- Clear cart option
- Checkout flow


## 🎨 Design Principles

- **Material 3 Design**: Modern, accessible UI components
- **Responsive Layouts**: Adapts to different screen sizes
- **Intuitive Navigation**: Easy-to-use navigation patterns
- **Performance**: Optimized for smooth scrolling and quick responses
- **Accessibility**: WCAG compliant with proper content descriptions



Built with ❤️ using Kotlin and Jetpack Compose
