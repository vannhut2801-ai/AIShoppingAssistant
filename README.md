---
AIGC:
    Label: "1"
    ContentProducer: 001191440300708461136T1XGW3
    ProduceID: 86b6d7b0a7e9b6692a2dd23f2b7f716e_8a0ac0bf958411f1b6b5525400287e28
    ReservedCode1: Wc5+w/rKlUuPqSQKibg4PDRspnhwY/ZhRSSBbi4Psk6rp96LZHUb6mkXZw3/+VzJSyfbnnZ5LfrctVeVGCdRPZsEpOaQyGfM69TpvuapygWEaHK6cTOPBUw1CfuKqp2qTzTyYj8dFeAbykEbzDECqpvU1acTUnfXqhmceY90dIG+ZYXnJLvakh5298g=
    ContentPropagator: 001191440300708461136T1XGW3
    PropagateID: 86b6d7b0a7e9b6692a2dd23f2b7f716e_8a0ac0bf958411f1b6b5525400287e28
    ReservedCode2: Wc5+w/rKlUuPqSQKibg4PDRspnhwY/ZhRSSBbi4Psk6rp96LZHUb6mkXZw3/+VzJSyfbnnZ5LfrctVeVGCdRPZsEpOaQyGfM69TpvuapygWEaHK6cTOPBUw1CfuKqp2qTzTyYj8dFeAbykEbzDECqpvU1acTUnfXqhmceY90dIG+ZYXnJLvakh5298g=
---

# AIShoppingAssistant

An AI-enhanced Android e-commerce application built with **Kotlin + Jetpack Compose**, featuring a full customer shopping flow, an **Admin dashboard with 12 management tabs**, **real ZaloPay payment integration** through Cloud Functions, **Flash Sale** and **Promo Banner** systems backed by Firestore, and **AI-powered product image analysis** via the Gemini API.

> Package: `com.example.aishoppingassistant` · App label: **AI Shopping** · minSdk 26 / targetSdk 34

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Environment Setup](#environment-setup)
- [Build & Run](#build--run)
- [Firestore Collections](#firestore-collections)
- [Payment Integration (ZaloPay)](#payment-integration-zalopay)
- [Git Branches](#git-branches)

---

## Features

### Customer side
- **Authentication** — Firebase Auth (email/password); session state guarded in `MainActivity`, first screen is `AuthActivity`.
- **Home** — product feed with real **Flash Sale** section (`flash_sales`) and editable **Promo Banner** carousel (`promo_banners`), both loaded from Firestore.
- **Explore & Search** — category browsing, keyword search with search history (Room), and product lists.
- **Product detail** — gallery, highlights/features/colors, ratings & reviews, stock info.
- **Cart** — local Room database (`cart_items`), quantity/variant management, badge count.
- **Checkout** — shipping address, shipping methods (Standard / Express / Same-day), coupon & voucher discount, payment method selection.
- **Payments** — **COD**, **ZaloPay**, CARD; ZaloPay opens a WebView with a gateway pay URL produced by Cloud Functions (see [Payment Integration](#payment-integration-zalopay)).
- **Orders** — order list, order detail, status tracking (pending → confirmed → shipping → delivered / cancelled).
- **Wishlist, Coupons, Purchase History, Notifications** (FCM push via `MessagingService`), **Product Reviews** (with admin reply support).
- **AI & Scanning**
  - **Gemini image analysis** (`gemini-2.0-flash`) in `CameraScanScreen` — analyze a product photo to suggest matches.
  - **Barcode scanning** with CameraX + ML Kit (`ScannerScreen`) — search products by barcode.
  - **ChatBot** — in-app assistant with rule-based Vietnamese replies (not LLM-backed) plus a **live admin-user chat** stored in `chats`.
- **Maps** — Google Maps store locator (`MapScreen`, `MapViewModel`, `stores`).
- **Profile & Settings** — edit profile, saved addresses, payment methods, privacy, help, about; **EN/VN language switching** and **dark mode** persisted in SharedPreferences.

### Admin dashboard — 12 tabs
| Tab | Description |
|---|---|
| Dashboard | Stats, sales overview |
| Orders | Manage all orders & statuses |
| Products | CRUD products, upload images, stock management |
| Categories | Manage categories |
| Customers | View customer list |
| Coupons | CRUD coupons |
| Flash Sale | Manage flash-sale items (`flash_sales`) |
| Promo | Manage promo banners (`promo_banners`) |
| Reviews | Moderate reviews, reply, hide |
| Analytics | Dashboard analytics with filter/refresh/CSV export |
| Messages | Read user chat messages |
| Settings | Admin settings, shop info |

---

## Tech Stack

| Category | Technology |
|---|---|
| Language | Kotlin (JVM target 17) |
| UI | Jetpack Compose (BOM 2024.02.00), Material 3, Navigation Compose, Coil, material-icons-extended |
| Architecture | MVVM + Repository, StateFlow / Flow, Paging 3 |
| DI | Hilt 2.50 (kapt) |
| Backend | Firebase BoM 32.7.2: Auth, Firestore, Messaging (FCM), Crashlytics, Analytics, Storage |
| Local DB | Room 2.6.1 (`cart_items`, `orders`, `search_history`) |
| Networking | Retrofit 2.9, OkHttp 4.12, Gson |
| Camera | CameraX 1.3.1 (camera2, lifecycle, view) |
| AI / ML | Google AI Generative SDK (`gemini-2.0-flash`) · ML Kit Barcode Scanning |
| Maps | Google Maps SDK 18.2, Location 21.1, Auth 20.7 |
| Misc | TensorFlow Lite 2.14 & TFLite GPU (declared in `build.gradle.kts`), Glide, SwipeRefreshLayout |
| Cloud Functions | Node.js `functions/` — ZaloPay signing & callbacks |
| Testing | JUnit 4, coroutines-test, MockK, Espresso |

---

## Project Structure

```
AIShoppingAssistant/
├── app/                          # Android application module
│   ├── src/main/
│   │   ├── java/com/example/aishoppingassistant/
│   │   │   ├── BaseApplication.kt
│   │   │   ├── data/             # local (Room), remote (api/dto), repository impls
│   │   │   ├── di/               # FirebaseModule, DatabaseModule, NetworkModule, RepositoryModule
│   │   │   ├── domain/           # models, repository interfaces, use cases
│   │   │   ├── navigation/       # AppNavigation, Screen routes
│   │   │   ├── presentation/     # screens per feature (home, explore, cart, checkout,
│   │   │   │                     #   admin, auth, camera, chat, map, orders, profile, ...)
│   │   │   ├── ui/theme/         # Color, Theme, Type, Spacing
│   │   │   └── util/
│   │   └── res/                  # values (EN), values-vi (VN)
│   └── build.gradle.kts
├── functions/                    # Firebase Cloud Functions (payment signing & IPN/callback)
│   ├── index.js
│   └── package.json
├── firestore.rules               # Firestore security rules
├── storage.rules                 # Firebase Storage security rules
├── google-services.json          # Firebase config (app/)
├── local.properties              # Local secrets (git-ignored)
└── build.gradle.kts / settings.gradle.kts / gradlew
```

---

## Environment Setup

### 1. Prerequisites
- Android Studio (Hedgehog or newer) / JDK 17
- Android SDK (compileSdk 34)
- A Firebase project with **Authentication**, **Firestore**, **Storage**, **Cloud Messaging** enabled

### 2. `local.properties` (git-ignored)
Create `local.properties` at the project root with at least:

```properties
sdk.dir=C:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
GEMINI_API_KEY=YOUR_GEMINI_API_KEY
GOOGLE_MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY
```

> These keys are injected at build time into `BuildConfig.GEMINI_API_KEY` / `BuildConfig.GOOGLE_MAPS_API_KEY` and into the manifest placeholder `${GOOGLE_MAPS_API_KEY}`.

### 3. Firebase configuration
- Place your Firebase Android config at `app/google-services.json`.
- Deploy `firestore.rules` and `storage.rules` to your Firebase project.

### 4. Payment credentials (optional, required for live ZaloPay)
See [Payment Integration](#payment-integration-zalopay) for Cloud Functions config keys.

---

## Build & Run

```bash
# Open in Android Studio, or from the command line:
cd D:\AppAndroid\AIShoppingAssistant
.\gradlew assembleDebug
```

The debug APK is generated at:
`app\build\outputs\apk\debug\app-debug.apk`

> Note: PowerShell 5.1 does not support `&&` — use `;` to chain commands, e.g. `Set-Location D:\AppAndroid\AIShoppingAssistant; .\gradlew assembleDebug`.

---

## Firestore Collections

| Collection | Purpose |
|---|---|
| `users` | User profiles, roles (`customer`/`admin`), wishlist IDs |
| `products` | Products with price, stock, barcode, images, highlights, colors |
| `orders` | Orders with items, status, paymentMethod, paymentStatus |
| `coupons` | Promo coupons (percentage/fixed discounts) |
| `user_coupons` | Coupons claimed by users |
| `vouchers` | Vouchers |
| `reviews` | Product reviews with admin replies |
| `promos` | Legacy promo entries |
| `promo_banners` | Home banner carousel items (editable in Admin → Promo) |
| `flash_sales` | Flash-sale products with sale price, stock/sold counts, start/end time |
| `categories` | Category metadata |
| `chats` | Admin–user chat messages |
| `settings` | Admin settings / shop info |
| `payment_callbacks` | ZaloPay server-to-server callback logs (written by Cloud Functions) |

---

## Payment Integration (ZaloPay)

Payments are implemented as **WebView-based gateway flows** — secret keys never live in the app.

### Flow
1. User picks ZaloPay at checkout.
2. App calls the Cloud Function `zalopaySign` via `PaymentRepository` (`OkHttp`, `BuildConfig.CLOUD_FUNCTIONS_BASE_URL`).
3. Cloud Function builds the signature (HMAC-SHA256) with merchant secrets and returns an `orderUrl`.
4. `PaymentProcessingScreen` opens the URL in a `WebView`; completion is detected when the URL contains `payment-result` or `resultCode=0` (or by tapping the "I have paid" fallback button).
5. The order is placed with `paymentStatus = paid` (COD = `pending`).

### Cloud Functions (must be deployed)
The `functions/` folder contains `zalopaySign`, `zalopayCallback`, `zalopayVerify`. Before deploying, configure secrets (sandbox merchant AppId `2553`):

```bash
cd functions
npm install
firebase functions:config:set payment.zalopay_app_id="2553"
firebase functions:config:set payment.zalopay_key1="<KEY1_FROM_ZALOPAY_DASHBOARD>"
firebase functions:config:set payment.zalopay_key2="<KEY2_FROM_ZALOPAY_DASHBOARD>"
firebase deploy --only functions
```

The gateway endpoint used is `https://sandbox.zalopay.com.vn/v001/txn/create`; ZaloPay server-to-server callbacks arrive at `https://us-central1-ai-shopping-assistant-1bde2.cloudfunctions.net/zalopayCallback` and are verified with Key2.

### App-side configuration
In `app/build.gradle.kts` `defaultConfig`:
- `CLOUD_FUNCTIONS_BASE_URL` — already points to `https://us-central1-ai-shopping-assistant-1bde2.cloudfunctions.net`.
- `ZALOPAY_APP_ID` — set to `"2553"`.
- `ZALOPAY_KEY1` / `ZALOPAY_KEY2` — read at build time from `local.properties` (git-ignored, never committed to source control).

> ⚠️ **Known requirement**: payments return errors until the Cloud Functions are actually deployed (un-deployed endpoints respond `404`).

---

## Git Branches

| Branch | Description |
|---|---|
| `main` | Active development branch (default) |
| `origin/main` | Remote tracking branch |

---

## License

Private/internal project — no license specified.
*（内容由AI生成，仅供参考）*
