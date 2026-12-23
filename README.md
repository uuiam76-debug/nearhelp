# NearHelp — Kadapa & Andhra Pradesh Local Services Marketplace

**NearHelp** is a native Android application built with Kotlin, Jetpack Compose, Material 3, Firebase Authentication (Google Sign-In), and Cloud Firestore. It connects customers across **Kadapa and Andhra Pradesh** with local service professionals using real-time bookings, verified ratings, transparent **INR (`₹`)** commission breakdowns, and instant **English / Malayalam** language switching.

## Key Features
- **Google Sign-In Authentication**: Secure sign-in via Jetpack Credential Manager (`GetSignInWithGoogleOption`).
- **Role-Based Experience**:
  - **Customer**: Browse & filter services across Kadapa and Andhra Pradesh, view verified professionals, book appointments with transparent `₹` pricing, cancel active bookings, and submit ratings & reviews after completion.
  - **Service Professional**: Publish/edit your public service listing, toggle availability, track net earnings & active jobs, and progress real bookings (`Accept` → `Start Job` → `Complete`).
  - **Administrator**: Real-time KPI console (bookings, gross volume, platform commission), live commission management (`/config/platform`), and professional verification controls.
- **Languages & Currency**: Instant English (`en`) and Malayalam (`ml`) switching, formatted in Indian Rupees (`₹`).
- **Zero-Trust Security**: Owner/party isolation, PII separation, action-based booking state transitions, terminal state locking, verified admin checks, and server timestamps in `firestore.rules`.

## Manual Firebase Console Notes
This environment automatically provisions **Cloud Firestore** and **Firebase Auth (Google Sign-In)**. If you later want cloud profile photo uploads or email/password authentication:
1. Open the Firebase Console for your project.
2. Enable **Firebase Storage** (and configure Storage rules) for cloud photo hosting.
3. Enable **Email/Password** under Firebase Authentication if desired.

## Local Rules Verification
```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```
