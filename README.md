# HabitU - Android Habit Tracker

A comprehensive Android application built with Kotlin that helps users track daily habits and monitor their mood for better personal wellness.

## Features

### Core Features
- **Daily Habit Tracker**: Add, edit, and delete wellness habits (drink water, meditate, exercise, etc.)
- **Progress Tracking**: View completion progress per day with calendar integration
- **Mood Journal**: Log mood entries with emoji selector and optional notes
- **Calendar View**: Display past habits and moods in an organized calendar format

### Advanced Features
- **Smart Reminders**: Customizable notifications using AlarmManager and WorkManager
- **Home Screen Widget**: Shows habit completion percentage on your home screen
- **Data Sharing**: Share mood summaries via implicit intents
- **Responsive Design**: Optimized for both phones and tablets, portrait and landscape modes

## Technical Architecture

### Architecture Components
- **Activities & Fragments**: Clean separation of UI screens (Habits, Mood Journal, Calendar, Settings)
- **Data Persistence**: SharedPreferences for lightweight data storage (no database dependency)
- **Intent System**: Explicit intents for navigation, implicit intents for sharing functionality
- **State Management**: Persistent user settings and data across app sessions

### Key Technologies
- **Language**: Kotlin
- **UI Framework**: Android Views with ViewBinding
- **Architecture**: MVVM pattern with Fragment-based navigation
- **Notifications**: AlarmManager for precise scheduling, WorkManager as fallback
- **Widget**: AppWidget for home screen integration
- **Data Storage**: SharedPreferences with Gson for JSON serialization

## Project Structure

```
app/src/main/java/com/habitu/tracker/
├── data/                          # Data models and management
│   ├── Habit.kt                   # Habit data model
│   ├── MoodEntry.kt              # Mood entry data model
│   └── DataManager.kt            # SharedPreferences manager
├── ui/                           # UI components
│   ├── habits/                   # Habit tracking screens
│   ├── mood/                     # Mood journal screens
│   ├── calendar/                 # Calendar view screens
│   └── settings/                 # Settings screen
├── notifications/                # Notification system
│   ├── NotificationReceiver.kt   # Handles notification events
│   ├── NotificationScheduler.kt  # Schedules habit reminders
│   └── BootReceiver.kt          # Restores notifications after reboot
├── widget/                       # Home screen widget
│   └── HabitWidgetProvider.kt   # Widget implementation
└── MainActivity.kt               # Main entry point
```

## Setup Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK API 24+ (Android 7.0)
- Kotlin 1.9.10+

### Installation
1. Clone or download the project to your local machine
2. Open Android Studio and select "Open an existing project"
3. Navigate to the HabitU folder and open it
4. Wait for Gradle sync to complete
5. Build and run the project on an emulator or physical device

### Permissions
The app requires the following permissions:
- `POST_NOTIFICATIONS` - For habit reminders (Android 13+)
- `SCHEDULE_EXACT_ALARM` - For precise notification timing
- `RECEIVE_BOOT_COMPLETED` - To restore notifications after device restart
- `WAKE_LOCK` - For reliable notification delivery

## Usage Guide

### Adding Habits
1. Navigate to the Habits tab
2. Tap the floating action button (+)
3. Fill in habit details (name, description, category)
4. Optionally set up reminders with specific times and days
5. Save the habit

### Tracking Progress
- Tap the checkbox next to any habit to mark it complete/incomplete
- View your progress percentage for the current week
- Check your streak counter to see consecutive completion days

### Mood Journaling
1. Go to the Mood tab
2. Tap the floating action button (+)
3. Select an emoji that represents your current mood
4. Add an optional note describing your feelings
5. Save the entry

### Calendar View
- Switch to the Calendar tab to see historical data
- Tap any date to view habits and moods for that specific day
- See completion summaries and mood entries organized by date

### Settings
- Enable/disable notifications
- Set daily reminder times
- Choose whether the week starts on Sunday or Monday
- Toggle dark mode (UI preference)

## Widget Setup
1. Long-press on your home screen
2. Select "Widgets" from the menu
3. Find "HabitU" in the widget list
4. Drag the "Habit Progress" widget to your home screen
5. The widget will automatically update to show your current completion percentage

## Data Storage
All data is stored locally using SharedPreferences:
- **Habits**: Stored as JSON array with completion dates
- **Moods**: Stored as JSON array with timestamps and notes
- **Settings**: User preferences for notifications and UI

## Responsive Design
The app automatically adapts to different screen sizes:
- **Phones**: Optimized single-pane layout
- **Tablets**: Enhanced spacing and larger text sizes
- **Landscape**: Adjusted layouts for horizontal orientation
- **Dark Mode**: Full support with appropriate color schemes

## Contributing
This is a complete, production-ready habit tracking application. The codebase follows Android development best practices and is well-documented for easy maintenance and extension.

## License
This project is created as a demonstration of Android development skills and comprehensive app architecture.
