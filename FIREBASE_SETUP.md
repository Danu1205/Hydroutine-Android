# Firebase Setup Instructions

## Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project" or select an existing project
3. Follow the setup wizard to create your project

## Step 2: Add Android App to Firebase

1. In your Firebase project, click "Add app" and select Android
2. Enter your package name: `com.danush.hydroutine`
3. Register the app
4. Download the `google-services.json` file

## Step 3: Place google-services.json

1. Copy the downloaded `google-services.json` file
2. Place it in: `app/google-services.json` (replace the template file)
3. Make sure the file is in the `app/` directory, not in `app/src/main/`

## Step 4: Verify Integration

After placing the `google-services.json` file:

1. Sync your Gradle files in Android Studio
2. Build the project to ensure there are no errors
3. Run the app - Firebase will initialize automatically

## Firebase Services Included

The following Firebase services have been integrated:

- **Firebase Analytics**: Automatic event tracking
- **Firebase Firestore**: Cloud database for storing water intake data
- **Firebase Authentication**: User authentication (ready to use)
- **Firebase Cloud Messaging**: Push notifications (ready to use)

## Content Provider

A `WaterIntakeContentProvider` has been created to allow other apps to access water intake data:
- Authority: `com.danush.hydroutine.provider`
- Base URI: `content://com.danush.hydroutine.provider/water_intake`

## Broadcast Receivers

All broadcast receivers are properly configured:
- `ReminderReceiver`: Handles scheduled reminders
- `HourlyReminderReceiver`: Handles hourly water reminders
- `BootReceiver`: Reschedules reminders after device reboot

## Next Steps

You can now:
1. Use Firebase Authentication in your login/register activities
2. Sync water intake data to Firestore
3. Send push notifications via Firebase Cloud Messaging
4. Track user analytics with Firebase Analytics







