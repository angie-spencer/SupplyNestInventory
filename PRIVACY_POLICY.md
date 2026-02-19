# Privacy Policy for SupplyNest Inventory

**Last Updated: February 19, 2026**

## Introduction

SupplyNest Inventory ("we", "our", or "the app") is committed to protecting your privacy. This Privacy Policy explains how we collect, use, and safeguard your information when you use our mobile application.

By using SupplyNest Inventory, you agree to the collection and use of information in accordance with this policy.

## Information We Collect

### 1. Personal Inventory Data
- **What We Collect**: Product names, categories, colors, sizes, quantities, brands, purchase prices, barcodes, storage locations, and notes you enter into the app
- **How We Collect It**: Directly from you when you manually enter information or scan barcodes
- **Storage**: All inventory data is stored **locally on your device only** using Realm database. We do not upload, sync, or store your inventory data on any external servers.

### 2. Camera Access
- **What We Use**: Your device's camera to scan product barcodes
- **How We Use It**: Barcode scanning is performed locally on your device using Google ML Kit
- **Storage**: Camera images are processed in real-time and are **not saved or transmitted** anywhere
- **Permission**: You must grant camera permission to use the barcode scanning feature. You can revoke this permission at any time through your device settings.

### 3. Network Information
- **What We Collect**: Network connectivity status (online/offline, connection type)
- **How We Use It**: To determine whether to make API calls for product lookups and to display network status to you
- **Storage**: Network status is checked in real-time and is not stored

### 4. Crash and Analytics Data (via Firebase)
When crashes or errors occur, we automatically collect:
- Device model and operating system version
- App version and build information
- Crash logs and stack traces
- Custom diagnostic information (e.g., which feature was being used)
- Anonymous usage statistics

**Note**: This data is collected **only in release builds** (not during development/testing). All data is anonymized and cannot be used to identify you personally.

### 5. Product Information from Third-Party APIs
- **What We Request**: When you scan a barcode not in your inventory, we may query the UPCitemdb API to retrieve product information
- **What We Send**: Only the barcode number (UPC/EAN)
- **What We Receive**: Product name, brand, description, and other publicly available product details
- **Caching**: Retrieved product information is cached locally on your device to avoid repeated API calls

## How We Use Your Information

We use the collected information for the following purposes:

1. **Core Functionality**: To provide inventory management features (add, edit, delete, search, categorize items)
2. **Barcode Scanning**: To identify products and auto-fill product information
3. **Product Lookups**: To retrieve product details from public databases when available
4. **Improve App Quality**: To identify and fix crashes, bugs, and performance issues
5. **Enhance User Experience**: To understand how features are used and improve the app

## Data Storage and Security

### Local Storage
- All your inventory data is stored **exclusively on your device** using encrypted Realm database
- We do not have access to your inventory data
- If you uninstall the app, all local data will be deleted from your device

### Data Transmission
- **Barcode Lookups**: Barcode numbers are transmitted over HTTPS to UPCitemdb API servers
- **Crash Reports**: Anonymous crash data is transmitted over HTTPS to Firebase servers
- All network communication uses industry-standard encryption (TLS/SSL)

### No Account Required
- The app does not require account creation, login, or password
- You are not required to provide any personal identification information (name, email, phone number, etc.)

## Third-Party Services

We use the following third-party services that may collect information:

### 1. Firebase Crashlytics (Google)
- **Purpose**: Crash reporting and app stability monitoring
- **Data Collected**: Device information, crash logs, app version
- **Privacy Policy**: [Firebase Privacy Policy](https://firebase.google.com/support/privacy)
- **Data Processing**: Google Firebase (United States)

### 2. Firebase Analytics (Google)
- **Purpose**: Anonymous usage analytics to understand app usage patterns
- **Data Collected**: Anonymous usage events, device type, app version
- **Privacy Policy**: [Firebase Privacy Policy](https://firebase.google.com/support/privacy)
- **Data Processing**: Google Firebase (United States)

### 3. UPCitemdb API
- **Purpose**: Product information lookup for barcodes
- **Data Sent**: Barcode numbers only
- **Privacy Policy**: [UPCitemdb Privacy](https://www.upcitemdb.com/privacy-policy)
- **Data Processing**: UPCitemdb servers

### 4. Google ML Kit (Barcode Scanning)
- **Purpose**: On-device barcode recognition
- **Data Processing**: All processing occurs **locally on your device**
- **Privacy Policy**: [Google ML Kit Privacy](https://developers.google.com/ml-kit/terms)
- **No Data Transmission**: Images are processed on-device and not sent to Google servers

## Data Sharing and Disclosure

We do **NOT**:
- Sell your personal data to third parties
- Share your inventory data with anyone
- Use your data for advertising purposes
- Track your location
- Access your contacts, photos, or other personal files

We may disclose information only in the following circumstances:
- **Legal Requirement**: If required by law, court order, or government request
- **App Functionality**: Anonymous crash data to Firebase for debugging purposes
- **Public APIs**: Barcode numbers to UPCitemdb for product lookup (no personal information)

## Your Rights and Choices

### Camera Permission
- You can enable or disable camera access at any time in your device settings
- The app will still function without camera access (manual barcode entry available)

### Data Deletion
- **Local Data**: You can delete individual items or all data within the app
- **Complete Removal**: Uninstalling the app will permanently delete all local data from your device
- **Cached API Data**: Cached product lookups are stored locally and deleted when you uninstall

### Crash Reporting
- Crash reporting is enabled by default in release builds to help us improve the app
- Crash data is anonymous and cannot identify you
- To completely opt out, you can discontinue use of the app

### No Data Export Currently Available
- The current version does not include a data export/backup feature
- All data remains on your device only
- Future updates may include export functionality

## Children's Privacy

SupplyNest Inventory is not directed to children under the age of 13. We do not knowingly collect personal information from children under 13. If you are a parent or guardian and believe your child has provided us with personal information, please contact us, and we will delete such information.

## International Users

Your data is stored locally on your device in your region. However, crash reports and analytics data may be transmitted to and processed by Firebase (Google) servers located in the United States. By using the app, you consent to the transfer of this anonymous data.

## Changes to This Privacy Policy

We may update our Privacy Policy from time to time. We will notify you of any changes by:
- Posting the new Privacy Policy in the app and on this page
- Updating the "Last Updated" date at the top of this policy
- Showing an in-app notification for material changes (if applicable)

You are advised to review this Privacy Policy periodically for any changes. Changes are effective when posted.

## Data Retention

- **Inventory Data**: Retained locally on your device until you delete items or uninstall the app
- **Cached Product Lookups**: Retained for 30 days, then automatically refreshed on next lookup
- **Crash Reports**: Retained by Firebase for 90 days
- **Analytics Data**: Retained by Firebase for 14 months

## Security Measures

We implement reasonable security measures to protect your data:
- Local database encryption (Realm)
- HTTPS/TLS for all network communications
- No data stored on external servers (except anonymous crash reports)
- Regular security updates and patches
- Minimal permissions (only camera and network access required)

## Your Consent

By using SupplyNest Inventory, you consent to:
- Local storage of inventory data on your device
- Camera access for barcode scanning (if granted)
- Transmission of barcode numbers to UPCitemdb API for product lookups
- Anonymous crash and analytics data collection via Firebase (release builds only)

## Contact Us

If you have any questions, concerns, or requests regarding this Privacy Policy or our privacy practices, please contact us at:

**Email**: [YOUR_EMAIL_ADDRESS]  
**GitHub**: [YOUR_GITHUB_REPOSITORY_URL] (for issue reporting)

## Legal Information

**Developer**: [YOUR_NAME or COMPANY_NAME]  
**Location**: [YOUR_LOCATION]  
**App Name**: SupplyNest Inventory  
**Platform**: Android

---

## Summary (TL;DR)

✅ **Your inventory data stays on YOUR device only** - we never see it  
✅ **Camera is only used for barcode scanning** - images are not saved  
✅ **Barcode lookups** - we send barcode numbers (not your data) to a public product database  
✅ **Anonymous crash reports** - help us fix bugs, no personal data included  
✅ **No ads, no tracking, no selling your data**  
✅ **No account required, no email collection**  

We built this app to help you manage your craft supplies privately and securely. Your inventory is yours alone.

---

**This privacy policy was last updated on February 19, 2026**
