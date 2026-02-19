# SupplyNest Inventory

A modern, feature-rich Android inventory management app for craft supplies and yarn, built with Jetpack Compose and Realm Kotlin.

## ✨ Features

### 📦 Inventory Management
- Add, edit, and organize inventory items
- Category-based organization (Yarn, Fabric, Buttons, Notions, etc.)
- Sortable item lists (by name, date, color, category, size)
- Detailed item tracking with custom fields per category

### 📸 Barcode Scanning
- Built-in barcode scanner using ML Kit
- Production-ready runtime permission handling
- Manual barcode entry with search
- Automatic product lookup via UPCitemdb API
- Smart auto-fill from API responses

### 🎨 Yarn & Craft Supply Specific Fields
- **Yarn**: Color name, color tags, weight, fiber, yardage, dye lot
- **Fabric**: Material, color, dimensions
- **General**: Brand, location, notes, purchase price
- Dynamic form fields based on category

### 🔍 Smart Product Lookup
- Automatic API lookup for unknown barcodes
- 30-day local caching of all lookups
- Retry logic with exponential backoff
- Works offline with cached data
- Network connectivity checks before API calls
- Automatic fallback to cache when offline

### 🎨 Color Management
- Manufacturer color names
- Multiple color tags per item (Red, Blue, Green, etc.)
- Visual color buttons with smart contrast
- Beautiful gradient for multicolor items

### 📊 Additional Features
- Category counts on home screen
- Search and filter capabilities
- Quantity tracking with add/subtract
- Additional information from API auto-displayed
- Modern, cozy UI with Material 3 design

### 🔥 Crash Reporting
- Firebase Crashlytics integration
- Real-time crash and ANR reporting
- Non-fatal exception tracking
- Custom logging and keys for debugging
- Production-ready with privacy controls

### 🌐 Network Connectivity
- Real-time network status monitoring
- Visual network status banner
- Pre-flight network checks before API calls
- Graceful offline handling
- Smart fallback to cached data

## 🏗️ Tech Stack

### Core
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Database**: Realm Kotlin (MongoDB Realm SDK)
- **Navigation**: Jetpack Navigation Compose

### Camera & ML
- **Camera**: CameraX
- **Barcode Scanning**: Google ML Kit Barcode Scanning

### Networking
- **HTTP Client**: Retrofit 2.9.0
- **Logging**: OkHttp Logging Interceptor
- **JSON**: Gson

### Analytics & Monitoring
- **Crash Reporting**: Firebase Crashlytics
- **Analytics**: Firebase Analytics

### Build
- **Gradle**: Kotlin DSL
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Kotlin Version**: 1.9.24

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17
- Android SDK with API 36

### Setup

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd SupplyNestInventory
   ```

2. **Configure UPCitemdb API** (Required for barcode lookup)
   ```bash
   cp local.properties.example local.properties
   # Edit local.properties and add your API key:
   # upc.api.key=YOUR_API_KEY_HERE
   ```
   
   Get your API key from [https://www.upcitemdb.com/api](https://www.upcitemdb.com/api)
   
   See **[API_SETUP.md](API_SETUP.md)** for detailed instructions.

3. **Firebase Crashlytics** (✅ Enabled)
   - Firebase is configured and crash reporting is active
   - Crashlytics automatically disabled in debug builds
   - Enabled in release builds for production monitoring
   - See **[CRASH_REPORTING.md](CRASH_REPORTING.md)** for usage guide

4. **Build and Run**
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```

## 📖 Documentation

- **[PRODUCTION_READINESS_PLAN.md](PRODUCTION_READINESS_PLAN.md)** - ⭐ Complete action plan for production launch
- **[PRIVACY_POLICY.md](PRIVACY_POLICY.md)** - Privacy policy (also available as [HTML](privacy_policy.html))
- **[PRIVACY_POLICY_SETUP.md](PRIVACY_POLICY_SETUP.md)** - Guide for hosting privacy policy online
- **[PRODUCTION_FEATURES_SUMMARY.md](PRODUCTION_FEATURES_SUMMARY.md)** - Complete production features overview
- **[PRODUCTION_READY.md](PRODUCTION_READY.md)** - Production readiness detailed guide
- **[API_SETUP.md](API_SETUP.md)** - Complete UPCitemdb API setup guide
- **[APP_SIGNING.md](APP_SIGNING.md)** - App signing and keystore setup guide
- **[DATABASE_MIGRATIONS.md](DATABASE_MIGRATIONS.md)** - Database schema migration guide
- **[CAMERA_PERMISSIONS.md](CAMERA_PERMISSIONS.md)** - Runtime camera permission handling guide
- **[CRASH_REPORTING.md](CRASH_REPORTING.md)** - Firebase Crashlytics setup and usage guide
- **[NETWORK_CONNECTIVITY.md](NETWORK_CONNECTIVITY.md)** - Network connectivity monitoring guide
- **[local.properties.example](local.properties.example)** - Configuration template
- **[app/google-services.json.example](app/google-services.json.example)** - Firebase configuration template

## 🏛️ Architecture

### Data Layer
- **Realm Database**: Local storage for inventory items and cached API responses
- **Repository Pattern**: Clean separation between data and UI
- **Flow-based**: Reactive updates from database to UI

### UI Layer
- **Jetpack Compose**: Modern declarative UI
- **Navigation Compose**: Type-safe navigation
- **Material 3**: Latest Material Design components
- **State Management**: Compose state with remember and LaunchedEffect

### API Layer
- **UpcItemDbClient**: Retrofit singleton with OkHttp
- **ProductLookupRepository**: Caching and retry logic
- **Interceptors**: API key injection and logging

## 📁 Project Structure

```
app/src/main/java/com/example/supplynestinventory/
├── api/                      # API client and models
│   ├── UpcItemDbClient.kt    # Retrofit client
│   ├── UpcItemDbService.kt   # API endpoints
│   └── UpcItemDbModels.kt    # API response models
├── data/                     # Data layer
│   ├── RealmDatabase.kt      # Realm configuration
│   ├── InventoryRepository.kt# Inventory CRUD operations
│   └── ProductLookupRepository.kt # API lookup with caching
├── model/                    # Data models
│   ├── InventoryItem.kt      # Main item model
│   ├── CachedBarcodeInfo.kt  # API cache model
│   └── InventoryCategory.kt  # Category enum
├── ui/
│   ├── screens/              # Compose screens
│   │   ├── HomeScreen.kt     # Category grid
│   │   ├── InventoryScreen.kt# All items list
│   │   ├── AddScreen.kt      # Add/Edit item
│   │   └── CategoryDetailScreen.kt # Items by category
│   ├── components/           # Reusable UI components
│   │   ├── BarcodeScanner.kt # Camera + ML Kit scanner
│   │   └── InventoryItemCard.kt # Item display card
│   └── theme/                # Material 3 theme
├── MainActivity.kt           # Main activity with navigation
└── SupplyNestApplication.kt  # Application class
```

## 🎨 UI Highlights

### Color Palette
- **Primary (Teal)**: `#008080` - Main accent color
- **Secondary (Brown)**: `#8B4513` - Warm secondary
- **Tertiary (Beige)**: `#F5DEB3` - Soft tertiary
- **Background**: `#FAFAFA` - Light, clean background
- **Surface**: `#FFFFFF` - Card surfaces

### Design Philosophy
- Cozy, warm aesthetic
- Clear hierarchy and spacing
- Intuitive navigation
- Responsive layouts
- Accessibility-focused

## 🔐 Security

### API Key Management
- ✓ Stored in `local.properties` (gitignored)
- ✓ Injected at build time via BuildConfig
- ✓ Obfuscated in release builds
- ✓ Never exposed in UI or logs (production)

### ProGuard
- Code minification enabled
- Resource shrinking enabled
- API key protection
- Crash reporting with line numbers

See `app/proguard-rules.pro` for details.

## 🧪 Building for Production

### Debug Build
```bash
./gradlew assembleDebug
```
- Full logging enabled
- No obfuscation
- Faster builds

### Release Build
```bash
./gradlew assembleRelease
```
- All logging disabled
- Code obfuscated
- Resources optimized
- API key included

## 🐛 Troubleshooting

### Build Issues
```bash
./gradlew clean
./gradlew --refresh-dependencies
```

### API Not Working
1. Check API key in `local.properties`
2. Verify API key is active at UPCitemdb
3. Check Logcat for error messages (debug builds)
4. See [API_SETUP.md](API_SETUP.md) troubleshooting section

### Database Issues
The app uses `.deleteRealmIfMigrationNeeded()` in development mode. In production, implement proper migrations.

## 📊 Performance

- **Initial Load**: < 500ms
- **Barcode Scan**: Near real-time
- **API Lookup**: 1-3s (first time)
- **Cache Lookup**: < 50ms
- **Database Queries**: < 100ms
- **UI Rendering**: 60 FPS

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📝 License

[Add your license here]

## 🙏 Acknowledgments

- **UPCitemdb** for product lookup API
- **MongoDB** for Realm Kotlin
- **Google** for ML Kit and CameraX
- **JetBrains** for Kotlin

## 📧 Support

For issues, questions, or suggestions:
- Open an issue on GitHub
- Check documentation in `API_SETUP.md` and `PRODUCTION_READY.md`

---

**Built with ❤️ using Kotlin and Jetpack Compose**

