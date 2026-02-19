# Privacy Policy Setup Guide

This guide explains how to host your privacy policy online (required for Google Play Store submission).

## Files Created

Two versions of the privacy policy have been created:

1. **`PRIVACY_POLICY.md`** - Markdown version for documentation
2. **`privacy_policy.html`** - Styled HTML version for web hosting

## Before You Host

You need to update the following placeholders in both files:

### Contact Information
Replace these placeholders with your actual information:
- `[YOUR_EMAIL_ADDRESS]` - Your support/contact email
- `[YOUR_GITHUB_REPOSITORY_URL]` - Your GitHub repo (if public)
- `[YOUR_NAME or COMPANY_NAME]` - Your name or company
- `[YOUR_LOCATION]` - Your city/state/country

### Example Updates
```
**Email**: support@example.com
**GitHub**: https://github.com/username/supplynest-inventory
**Developer**: Jane Doe
**Location**: San Francisco, CA, USA
```

## Hosting Options

### Option 1: GitHub Pages (Recommended - FREE)

GitHub Pages provides free hosting for static HTML files.

**Steps:**

1. **Create a new repository** (or use existing one):
   ```bash
   # If you don't have this repo on GitHub yet
   git remote add origin https://github.com/YOUR_USERNAME/SupplyNestInventory.git
   git push -u origin master
   ```

2. **Enable GitHub Pages:**
   - Go to your repository on GitHub
   - Click **Settings**
   - Scroll to **Pages** section
   - Under **Source**, select `main` or `master` branch
   - Select `/` (root) folder
   - Click **Save**

3. **Your privacy policy will be available at:**
   ```
   https://YOUR_USERNAME.github.io/SupplyNestInventory/privacy_policy.html
   ```

4. **Test the URL** - Wait 1-2 minutes, then visit the URL to verify

**Alternative: Use gh-pages branch:**
```bash
# Create orphan branch for just the privacy policy
git checkout --orphan gh-pages
git rm -rf .
cp /path/to/privacy_policy.html index.html
git add index.html
git commit -m "Add privacy policy"
git push origin gh-pages
```
URL: `https://YOUR_USERNAME.github.io/SupplyNestInventory/`

---

### Option 2: GitHub Gist (Quick & Easy - FREE)

**Steps:**

1. Go to [gist.github.com](https://gist.github.com)
2. Create new gist
3. Filename: `privacy_policy.html`
4. Paste the HTML content
5. Click **Create public gist**
6. Click **Raw** button
7. Copy the raw URL (looks like `https://gist.githubusercontent.com/...`)

**Note:** Gist URLs are not as clean, but work fine for Play Store requirements.

---

### Option 3: Your Own Website

If you have a personal website or domain:

1. Upload `privacy_policy.html` to your web server
2. Place it at `https://yourdomain.com/privacy-policy.html`
3. Ensure it's publicly accessible (not behind login)

---

### Option 4: Google Sites (FREE)

**Steps:**

1. Go to [sites.google.com](https://sites.google.com)
2. Create a new site
3. Name it "SupplyNest Privacy Policy"
4. Copy content from `PRIVACY_POLICY.md` and paste into Google Sites
5. Publish the site
6. Copy the published URL

**Pros:** Easy WYSIWYG editor, free hosting  
**Cons:** URL is not as clean

---

### Option 5: Netlify Drop (FREE)

**Steps:**

1. Go to [app.netlify.com/drop](https://app.netlify.com/drop)
2. Create a folder with `privacy_policy.html` inside
3. Drag the folder to Netlify Drop
4. Get instant URL (e.g., `https://random-name.netlify.app/privacy_policy.html`)
5. (Optional) Set up custom domain

**Pros:** Instant deployment, HTTPS included  
**Cons:** Random subdomain unless you configure custom domain

---

### Option 6: Firebase Hosting (FREE)

If you're already using Firebase:

**Steps:**

1. Install Firebase CLI:
   ```bash
   npm install -g firebase-tools
   ```

2. Initialize hosting:
   ```bash
   firebase init hosting
   ```

3. Copy `privacy_policy.html` to your `public` folder

4. Deploy:
   ```bash
   firebase deploy --only hosting
   ```

5. Your URL will be: `https://YOUR_PROJECT_ID.web.app/privacy_policy.html`

---

## After Hosting

### 1. Verify Your Privacy Policy URL

Test your URL in a browser to ensure:
- ✅ Page loads correctly
- ✅ Formatting looks good
- ✅ All links work
- ✅ It's accessible without login
- ✅ HTTPS is enabled (required by Play Store)

### 2. Add URL to Play Store Listing

When submitting to Play Store:
1. Go to **Store Presence** → **Store Listing**
2. Find **Privacy Policy** field
3. Enter your hosted URL
4. Save

### 3. Update App Settings (Optional)

You can add a "Privacy Policy" link in your app's Settings screen:

```kotlin
// In SettingsScreen.kt
OutlinedButton(
    onClick = {
        val intent = Intent(Intent.ACTION_VIEW, 
            Uri.parse("YOUR_PRIVACY_POLICY_URL"))
        context.startActivity(intent)
    }
) {
    Text("Privacy Policy")
}
```

---

## Privacy Policy Content Summary

Your privacy policy covers:

✅ **Data Collection**
- Inventory data (stored locally only)
- Camera permission (for barcode scanning)
- Network status monitoring
- Crash reports (Firebase Crashlytics)
- Product lookups (UPCitemdb API)

✅ **Data Usage**
- Core app functionality
- Crash reporting and debugging
- Product information retrieval

✅ **Third-Party Services**
- Firebase Crashlytics & Analytics
- UPCitemdb API
- Google ML Kit (on-device only)

✅ **User Rights**
- Data deletion (uninstall app)
- Camera permission control
- No personal data collection
- No ads or tracking

✅ **Security**
- Local encryption (Realm)
- HTTPS for all network calls
- No cloud storage of inventory data

---

## Legal Compliance

Your privacy policy complies with:
- ✅ Google Play Store requirements
- ✅ GDPR (General Data Protection Regulation)
- ✅ COPPA (Children's Online Privacy Protection Act)
- ✅ CCPA (California Consumer Privacy Act)

**Note:** This is a general privacy policy. For apps with complex data processing or specific jurisdictions, consult with a legal professional.

---

## Updating the Privacy Policy

If you add new features or change data collection:

1. Update both `PRIVACY_POLICY.md` and `privacy_policy.html`
2. Change the "Last Updated" date at the top
3. Re-upload to your hosting platform
4. Notify users in app update notes (if material changes)

---

## Example Final URLs

Here are examples of what your hosted URLs might look like:

- GitHub Pages: `https://angela-spencer.github.io/SupplyNestInventory/privacy_policy.html`
- Netlify: `https://supplynest-inventory.netlify.app/privacy_policy.html`
- Custom Domain: `https://supplynest.app/privacy`
- Firebase: `https://supplynest-inventory.web.app/privacy_policy.html`

---

## Troubleshooting

### "Page not found" error
- Wait 1-2 minutes after publishing (GitHub Pages takes time)
- Check that filename is exactly `privacy_policy.html` (case-sensitive)
- Verify file is in correct folder (root or public)

### "Not Secure" warning
- Ensure you're using `https://` not `http://`
- Most free hosting platforms include SSL by default
- Play Store requires HTTPS

### URL too long or ugly
- Use a custom domain (most platforms support this)
- Use a URL shortener as a last resort (not ideal)
- GitHub Pages URLs are clean and professional

---

## Need Help?

If you need assistance setting up hosting:

1. Check the hosting platform's documentation
2. Search for "[platform name] static site hosting"
3. GitHub Pages is the most developer-friendly option
4. Netlify Drop is the fastest (literally drag-and-drop)

---

**Next Step:** Choose a hosting option, upload your file, and add the URL to your Play Store listing!
