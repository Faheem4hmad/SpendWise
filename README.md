<div align="center">

# 💸 SpendWise

**An Android expense tracker with cloud sync, monthly budgets and spending analytics, built with Kotlin and Jetpack Compose.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=android&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%2B%20Firestore-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![MinSDK](https://img.shields.io/badge/MinSDK-27%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)

</div>

---

## 📸 Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center"><b>Login</b></td>
      <td align="center"><b>Home</b></td>
      <td align="center"><b>Add Expense</b></td>
      <td align="center"><b>Analytics</b></td>
      <td align="center"><b>Budget</b></td>
      <td align="center"><b>Profile</b></td>
    </tr>
    <tr>
      <td><img src="docs/screenshots/login.jpg" width="150" alt="Login" /></td>
      <td><img src="docs/screenshots/home.jpg" width="150" alt="Home" /></td>
      <td><img src="docs/screenshots/add.jpg" width="150" alt="Add Expense" /></td>
      <td><img src="docs/screenshots/analytics.jpg" width="150" alt="Analytics" /></td>
      <td><img src="docs/screenshots/budget.jpg" width="150" alt="Budget" /></td>
      <td><img src="docs/screenshots/profile.jpg" width="150" alt="Profile" /></td>
    </tr>
  </table>
</div>

---

## ✨ Features

### 🔐 Account
- Email and password sign up with validation (6+ characters, password match)
- Login and logout with loading state and friendly error messages
- Auto-login: the app opens straight to Home when you are signed in

### 💰 Expenses
- Add, edit and delete expenses (amount, category, note, date)
- Real-time list synced with Cloud Firestore
- Each user sees only their own data
- Category filter chips and search

### 📊 Budget and analytics
- Monthly budget with a progress bar on the Home card
- Category breakdown donut chart
- 6-month spending trend bar chart
- Month switcher on the Analytics screen

### ⚙️ Settings
- Dark / light theme
- Daily reminder toggle
- Logout

---

## 🏗️ Architecture

The app follows **MVVM** with a Repository layer. Firebase code lives only in the data layer.

```text
  ┌───────────────────────────────────┐
  │   UI (Jetpack Compose)            │
  │   Login, SignUp, Home, Add,       │
  │   Analytics, Settings             │
  └─────────────────▲─────────────────┘
                    │ observes StateFlow
  ┌─────────────────▼─────────────────┐
  │           ViewModels              │
  │   UI state, validation, logic     │
  └─────────────────▲─────────────────┘
                    │ Flow / suspend
  ┌─────────────────▼─────────────────┐
  │   Repositories (AuthRepository,   │
  │   ExpenseRepository, ...)         │
  └─────────────────┬─────────────────┘
                    │
  ┌─────────────────▼─────────────────┐
  │   Firebase Auth + Cloud Firestore │
  └───────────────────────────────────┘
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, Repository pattern |
| State | StateFlow, `collectAsState` |
| Navigation | Navigation Compose |
| Auth | Firebase Authentication |
| Database | Cloud Firestore (real-time listeners via `callbackFlow`) |
| Charts | Custom Compose `Canvas` (no chart library) |
| Settings | <!-- TODO: DataStore? confirm --> |
| Reminders | <!-- TODO: WorkManager? confirm --> |

---

## 📂 Project Structure

```text
com.example.spendwise/
├── data/        # Models, AuthRepository, ExpenseRepository (Firestore)
├── ui/
│   ├── auth/        # Login, SignUp, ViewModels
│   ├── home/        # Home screen and ViewModel
│   ├── expense/     # Add / Edit expense
│   ├── analytics/   # Charts
│   ├── settings/    # Settings
│   ├── navigation/  # Routes, NavGraph
│   └── theme/       # Colors, typography, theme
└── util/        # Formatting helpers
```
<!-- TODO: adjust folder names to match your project -->

---

## 🚀 Getting Started

**Prerequisites:** Android Studio (latest stable), JDK 17+, a device or emulator with Android 8.1 (API 27) or higher.

1. Clone the repository
```bash
   git clone https://github.com/Faheem4hmad/SpendWise.git
```
2. Create your own Firebase project at [console.firebase.google.com](https://console.firebase.google.com)
3. Add an Android app with package name `com.example.spendwise`
4. Enable **Authentication → Email/Password** and create a **Cloud Firestore** database
5. Download `google-services.json` and place it in the `app/` folder
   *(this file is not included in the repo)*
6. Open the project in Android Studio, let Gradle sync, and run

---

## 🔒 Security

- `google-services.json` is excluded from version control.
- Each expense stores the owner's `userId`, and queries are filtered by it.
- [ ] Firestore security rules: users can only read and write their own documents
  <!-- tick this only after you add the rules in the Firebase console -->

---

## ⚠️ Known Limitations
- Reminders are approximate (background work is scheduled by the system)
- Budget is a single monthly total, not per category
- <!-- add real limitations you know of -->

## 🗺️ Roadmap
- [ ] Unit tests (calculations, validation)
- [ ] Hilt for dependency injection
- [ ] CSV export
- [ ] Category-wise budgets
- [ ] CI with GitHub Actions

## 📚 What I learned
- Firebase Auth and Firestore with Kotlin coroutines and Flow
- Real-time data with `callbackFlow` and snapshot listeners
- Compose state hoisting and ViewModel UI state
- Building charts with Compose `Canvas`
- Navigation with back stack control (`popUpTo`)
- Debugging Gradle and Kotlin version mismatches (Firebase BoM vs Kotlin)
