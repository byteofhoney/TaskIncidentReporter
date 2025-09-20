# Incident Reporter App

> **Note**: This is an internship task project.

A simple incident reporting system built with Kotlin and Jetpack Compose, allowing users to report and manage incidents based on their roles.

## Features

- **Role-based authentication** - Separate login flows for Admin and Intern users
- **Real-time data sync** - Live updates using Firebase Firestore
- **Clean UI** - Material Design 3 with custom grey color theme
- **Responsive design** - Optimized for mobile devices

## Tech Stack

- **Frontend**: Jetpack Compose, Material Design 3
- **Backend**: Firebase Authentication, Cloud Firestore  
- **Architecture**: MVVM with Repository pattern
- **Navigation**: Navigation Compose
- **State Management**: StateFlow and Compose State

## User Roles

### Intern
- Create new incident reports
- View own submitted reports
- Check admin responses and status updates

### Admin  
- View all incident reports from all users
- Respond to reports with comments
- Update report status (Open/Closed)

## How It Works

### For Interns:
1. **Welcome Screen** → Click "Intern Login" 
2. **Login** → Enter name, email, password
3. **Dashboard** → Click "New Report" button
4. **Create Report** → Add title and description → Send
5. **View Reports** → See your submitted reports with status "Open"
6. **Check Responses** → Click any report to view admin responses

### For Admins:
1. **Welcome Screen** → Click "Admin Login"
2. **Login** → Enter name, email, password  
3. **Dashboard** → View all reports from all users in a list
4. **Respond to Reports** → Click "Respond" button on any report
5. **Add Response** → Write admin response and update status
6. **Update Status** → Choose "Open" or "Closed" → Send response

### Key Features:
- Reports start as "Open" status when created by interns
- Admins can view all reports from everyone
- Real-time updates when admin responds
- Status changes reflect immediately across the app

## Firebase Setup

1. Add your `google-services.json` file to the `app/` directory
2. Enable Authentication (Email/Password) in Firebase Console
3. Create Firestore database with appropriate rules




This project is for educational purposes only.
