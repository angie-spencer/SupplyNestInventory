# App Signing Configuration Guide

## Overview

Android apps must be digitally signed before they can be installed on devices or published to the Google Play Store. This guide explains how to set up app signing for production releases.

## ⚠️ Why App Signing is Critical

### Without Proper Signing
- ❌ Cannot publish to Google Play Store
- ❌ Cannot update existing apps
- ❌ Users see scary security warnings
- ❌ Not trusted by Android OS

### With Proper Signing
- ✅ Can publish to Play Store
- ✅ Can update apps seamlessly
- ✅ Professional and trusted
- ✅ App identity verified

## 🔑 What is a Keystore?

A **keystore** is a secure container for your signing keys. Think of it as a digital vault that proves your app is really yours.

**Important**: The same keystore must be used for all versions of your app. If you lose it, you cannot update your app on the Play Store!

## 📝 Step-by-Step Setup

### Step 1: Generate a Release Keystore

#### Option A: Using Android Studio (Recommended for beginners)

1. Open Android Studio
2. Go to **Build** → **Generate Signed Bundle / APK**
3. Select **APK** → **Next**
4. Click **Create new...**
5. Fill in the form:
   - **Key store path**: Choose location (e.g., `/Users/yourname/supplynest-release.keystore`)
   - **Password**: Strong password (at least 6 characters)
   - **Alias**: `supplynest-release` (or any memorable name)
   - **Key password**: Strong password (can be same as keystore password)
   - **Validity**: 25 years (or longer)
   - **Certificate**:
     - **First and Last Name**: Your name or company name
     - **Organizational Unit**: Your team/department (optional)
     - **Organization**: Your company name
     - **City or Locality**: Your city
     - **State or Province**: Your state
     - **Country Code**: Your 2-letter country code (e.g., US, UK, CA)
6. Click **OK**
7. Remember or save the passwords!

#### Option B: Using Command Line (keytool)

```bash
keytool -genkey -v \
  -keystore supplynest-release.keystore \
  -alias supplynest-release \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -storepass YOUR_KEYSTORE_PASSWORD \
  -keypass YOUR_KEY_PASSWORD
```

You'll be prompted to enter:
- Your name
- Organization details
- Location information

**Example**:
```bash
keytool -genkey -v \
  -keystore supplynest-release.keystore \
  -alias supplynest-release \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Then answer the prompts:
```
Enter keystore password: [enter strong password]
Re-enter new password: [confirm password]
What is your first and last name? Angela Spencer
What is the name of your organizational unit? Development
What is the name of your organization? SupplyNest
What is the name of your City or Locality? San Francisco
What is the name of your State or Province? CA
What is the two-letter country code for this unit? US
Is CN=Angela Spencer, OU=Development, O=SupplyNest, L=San Francisco, ST=CA, C=US correct? yes

Enter key password for <supplynest-release>: [enter key password]
```

### Step 2: Store Keystore Securely

**Option 1**: Store in project root (simpler)
```bash
# Copy keystore to project root
cp supplynest-release.keystore /path/to/SupplyNestInventory/

# Make sure it's gitignored (it already should be)
echo "*.keystore" >> .gitignore
```

**Option 2**: Store outside project (more secure)
```bash
# Keep keystore in a secure location outside your project
# e.g., ~/Documents/keystores/supplynest-release.keystore
```

### Step 3: Configure local.properties

Copy the example file if you haven't already:
```bash
cp local.properties.example local.properties
```

Edit `local.properties` and add your signing configuration:

**If keystore is in project root**:
```properties
# Signing Configuration
release.keystore.path=supplynest-release.keystore
release.keystore.password=your_keystore_password
release.key.alias=supplynest-release
release.key.password=your_key_password
```

**If keystore is outside project**:
```properties
# Signing Configuration
release.keystore.path=/Users/yourname/Documents/keystores/supplynest-release.keystore
release.keystore.password=your_keystore_password
release.key.alias=supplynest-release
release.key.password=your_key_password
```

### Step 4: Verify Configuration

Build a release APK to test:

```bash
./gradlew assembleRelease
```

If successful, you'll see:
```
BUILD SUCCESSFUL
```

The signed APK will be at:
```
app/build/outputs/apk/release/app-release.apk
```

#### Check the Signature

Verify your APK is properly signed:

```bash
# Using apksigner (comes with Android SDK)
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk

# Or using jarsigner
jarsigner -verify -verbose -certs app/build/outputs/apk/release/app-release.apk
```

You should see your certificate information and "jar verified" message.

## 🔐 Security Best Practices

### DO's ✅

1. **✅ Backup your keystore**
   - Store multiple copies in secure locations
   - Use encrypted cloud storage (1Password, LastPass, etc.)
   - Keep offline backups on external drives
   
2. **✅ Use strong passwords**
   - At least 12 characters
   - Mix of uppercase, lowercase, numbers, symbols
   - Don't use dictionary words
   
3. **✅ Keep passwords secure**
   - Use a password manager
   - Never share passwords via email or chat
   - Never commit to version control
   
4. **✅ Add to .gitignore**
   - Keystore files (*.keystore, *.jks)
   - local.properties
   
5. **✅ Document your setup**
   - Write down keystore location
   - Store passwords in secure password manager
   - Note the alias name used

### DON'Ts ❌

1. **❌ Never commit keystore to git**
   - Even if repository is private
   - Even if you plan to delete it later
   
2. **❌ Never share keystore publicly**
   - Don't upload to cloud services without encryption
   - Don't send via email
   
3. **❌ Never lose your keystore**
   - You cannot recreate it
   - You cannot update your app without it
   
4. **❌ Never use debug keys for production**
   - Debug keys are insecure
   - Cannot publish to Play Store
   
5. **❌ Never hardcode passwords in build files**
   - Always use local.properties or environment variables

## 🎯 For Different Environments

### Local Development

Use `local.properties` as described above. This file is gitignored and stays on your machine.

### CI/CD (GitHub Actions, GitLab CI, etc.)

Use environment variables or encrypted secrets instead of `local.properties`:

#### GitHub Actions Example

1. Add secrets in GitHub Settings:
   - `RELEASE_KEYSTORE_BASE64`: Base64-encoded keystore file
   - `RELEASE_KEYSTORE_PASSWORD`: Keystore password
   - `RELEASE_KEY_ALIAS`: Key alias
   - `RELEASE_KEY_PASSWORD`: Key password

2. Encode your keystore:
   ```bash
   base64 -i supplynest-release.keystore | pbcopy
   ```

3. Update your workflow:
   ```yaml
   name: Build Release APK
   
   on:
     push:
       branches: [ main ]
   
   jobs:
     build:
       runs-on: ubuntu-latest
       
       steps:
       - uses: actions/checkout@v3
       
       - name: Set up JDK 17
         uses: actions/setup-java@v3
         with:
           java-version: '17'
           distribution: 'temurin'
       
       - name: Decode keystore
         run: |
           echo "${{ secrets.RELEASE_KEYSTORE_BASE64 }}" | base64 -d > release.keystore
       
       - name: Build Release APK
         env:
           RELEASE_KEYSTORE_PATH: release.keystore
           RELEASE_KEYSTORE_PASSWORD: ${{ secrets.RELEASE_KEYSTORE_PASSWORD }}
           RELEASE_KEY_ALIAS: ${{ secrets.RELEASE_KEY_ALIAS }}
           RELEASE_KEY_PASSWORD: ${{ secrets.RELEASE_KEY_PASSWORD }}
         run: ./gradlew assembleRelease
       
       - name: Upload APK
         uses: actions/upload-artifact@v3
         with:
           name: app-release
           path: app/build/outputs/apk/release/app-release.apk
   ```

#### GitLab CI Example

1. Add variables in GitLab CI/CD Settings:
   - `RELEASE_KEYSTORE_BASE64` (masked)
   - `RELEASE_KEYSTORE_PASSWORD` (masked)
   - `RELEASE_KEY_ALIAS` (masked)
   - `RELEASE_KEY_PASSWORD` (masked)

2. Update `.gitlab-ci.yml`:
   ```yaml
   build_release:
     image: openjdk:17-jdk
     stage: build
     script:
       - echo "$RELEASE_KEYSTORE_BASE64" | base64 -d > release.keystore
       - export RELEASE_KEYSTORE_PATH=release.keystore
       - ./gradlew assembleRelease
     artifacts:
       paths:
         - app/build/outputs/apk/release/app-release.apk
   ```

## 🐛 Troubleshooting

### "keystore not found" Error

**Problem**: Gradle can't find your keystore file

**Solutions**:
1. Check the path in `local.properties` is correct
2. Use absolute path instead of relative
3. Verify file actually exists at that location
   ```bash
   ls -la release.keystore
   ```

### "Incorrect keystore password" Error

**Problem**: Password is wrong or has typos

**Solutions**:
1. Double-check password (watch for spaces)
2. Try verifying keystore manually:
   ```bash
   keytool -list -v -keystore release.keystore
   ```
3. If truly forgotten, you'll need to generate a new keystore (and can't update existing app)

### "Using debug signing key" Warning

**Problem**: Release signing not configured

**Solutions**:
1. Ensure all 4 properties are set in `local.properties`
2. Ensure keystore file exists
3. Check for typos in property names
4. Check build output for specific error messages

### "alias does not exist" Error

**Problem**: The alias name doesn't match what's in the keystore

**Solutions**:
1. List all aliases in your keystore:
   ```bash
   keytool -list -v -keystore release.keystore
   ```
2. Update `release.key.alias` in `local.properties` to match

### Cannot Install APK on Device

**Problem**: "App not installed" or signature mismatch

**Solutions**:
1. Uninstall existing version first
2. Check if you're mixing debug and release builds
3. Ensure keystore hasn't changed

## 📱 Play Store Publishing

### First-Time Publishing

1. **Build release APK**:
   ```bash
   ./gradlew assembleRelease
   ```

2. **Sign up for Google Play Console**:
   - Go to [Google Play Console](https://play.google.com/console)
   - Pay one-time $25 registration fee

3. **Create your app listing**:
   - Upload APK or AAB (Android App Bundle)
   - Add app details, screenshots, descriptions
   - Set up content ratings
   - Complete store listing

4. **Submit for review**

### App Updates

To update your app:

1. **Increment version in `build.gradle.kts`**:
   ```kotlin
   versionCode = 2  // Increment by 1
   versionName = "1.1"  // Update version string
   ```

2. **Build new release**:
   ```bash
   ./gradlew assembleRelease
   ```

3. **Upload to Play Console**

4. **Submit update for review**

**Critical**: You MUST use the same keystore for updates!

## 🎓 Best Practices Checklist

Before publishing to production:

- [ ] Generated release keystore with strong passwords
- [ ] Backed up keystore to 3+ secure locations
- [ ] Stored passwords in password manager
- [ ] Configured `local.properties` with signing details
- [ ] Verified keystore is in `.gitignore`
- [ ] Successfully built signed release APK
- [ ] Verified APK signature with apksigner
- [ ] Tested installation on physical device
- [ ] Documented keystore details for team
- [ ] Set up CI/CD with environment variables (if applicable)

## 📚 Additional Resources

- [Android Developer: Sign your app](https://developer.android.com/studio/publish/app-signing)
- [Google Play App Signing](https://support.google.com/googleplay/android-developer/answer/9842756)
- [Keytool Documentation](https://docs.oracle.com/javase/8/docs/technotes/tools/unix/keytool.html)

## ⚠️ Emergency: Lost Keystore

If you lose your release keystore:

1. **For unpublished apps**: Generate a new keystore and start over
2. **For published apps**: 
   - You CANNOT update the existing app
   - Options:
     - Publish as a completely new app (new package name)
     - Contact Google Play support (limited options)
     - Users must uninstall and reinstall

**Prevention is the only solution!** Backup your keystore immediately.

## 🆘 Support

If you have issues:
1. Check this guide's troubleshooting section
2. Verify file paths and passwords carefully
3. Check Android Studio's Build output for specific errors
4. Search for specific error messages online

---

**Remember**: Your keystore is irreplaceable. Backup early, backup often! 🔐

