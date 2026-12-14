# Remote Health Monitoring App (Java + Firebase)

Android Studio starter project for an academic demonstration.

## Features included
- Firebase email/password registration and login
- Patient/doctor role field in user profiles
- Firestore profile storage
- Live Firestore listener for the latest patient reading
- Demo vital readings: heart rate, SpO2, temperature and blood pressure
- Basic threshold alerts displayed on the dashboard
- Starter Firestore security rules

## Firebase setup
1. Create a Firebase project at https://console.firebase.google.com/
2. Add an Android app with package name `com.example.remotehealthmonitor`.
3. Download `google-services.json` and place it in the `app/` directory.
4. Enable **Authentication > Email/Password**.
5. Create a **Cloud Firestore** database.
6. Publish the rules from `firestore.rules` in the Firestore Rules console.
7. Open this folder in Android Studio and sync Gradle.

## Run
Use Android Studio with JDK 17 and a recent Android SDK (API 35). Run on an emulator or Android device.

## Firestore structure
- `users/{uid}`: name, email, role, createdAt
- `users/{uid}/readings/{readingId}`: heartRate, spo2, temperature,
  systolic, diastolic, source, timestamp

## Important security and scope notes
- The current rules let each user read only their own profile and readings.
- The doctor role is stored, but doctor-to-patient authorization is NOT yet implemented.
  Do not loosen the rules to let every doctor read every patient. Add a verified
  assignment/consent model and corresponding rules (or trusted backend) before enabling it.
- Demo readings are randomly generated and labelled `SIMULATED_DEMO`. They are not sensor data.
- The threshold values are illustrative only and must not be used for diagnosis or emergency decisions.
- For production, add server-side validation, audit logging, consent, stronger account recovery,
  notification delivery via a trusted backend, and a security review.
