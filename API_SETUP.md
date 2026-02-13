# UPCitemdb API Setup Guide

This document explains how to configure the UPCitemdb API for production use in SupplyNest Inventory.

## Overview

The app uses the UPCitemdb API to look up product information by barcode. All API responses are cached locally to minimize API calls and improve performance.

## Getting an API Key

### 1. Sign Up for UPCitemdb

Visit [https://www.upcitemdb.com/api](https://www.upcitemdb.com/api) and create an account.

### 2. Choose a Plan

- **Trial/Free Plan**: Limited to 100 requests per day
- **Developer Plan**: 10,000 requests/month ($9.99/month)
- **Professional Plan**: 100,000 requests/month ($49.99/month)
- **Business Plan**: 1,000,000 requests/month ($199.99/month)

For personal use or testing, the Trial plan should be sufficient. For production use with multiple users, consider the Developer or Professional plans.

### 3. Get Your API Key

After signing up, you'll receive an API key from your account dashboard.

## Configuration

### 1. Create local.properties File

Copy the example file:

```bash
cp local.properties.example local.properties
```

### 2. Add Your API Key

Open `local.properties` and add your API key:

```properties
upc.api.key=YOUR_ACTUAL_API_KEY_HERE
```

**Important**: 
- Never commit `local.properties` to version control (it's already in `.gitignore`)
- Each developer needs their own copy with their own API key
- For production deployments, configure the API key through your CI/CD environment

### 3. Build the App

The API key will be automatically included in the build through BuildConfig:

```bash
./gradlew assembleRelease
```

## API Features

### Caching Strategy

- All API responses are cached locally in Realm
- Cache validity: 30 days
- Stale cache entries are automatically refreshed
- Reduces API calls and improves performance

### Retry Logic

- Automatic retry with exponential backoff
- Up to 3 retry attempts for transient errors
- Smart error handling:
  - 404 (Not Found): No retry
  - 429 (Rate Limit): Retry with backoff
  - 401/403 (Auth Error): No retry, check API key
  - 500-504 (Server Error): Retry with backoff
  - Network errors: Retry with backoff

### Debug vs Release Builds

**Debug Builds:**
- Full HTTP logging enabled
- Detailed log messages
- API calls visible in Logcat

**Release Builds:**
- All logging disabled
- Code minification enabled
- API key obfuscated by ProGuard
- Optimized for performance and security

## Testing

### Without API Key (Trial Mode)

The app will work without an API key using the trial endpoint, but with severe rate limiting.

### With API Key

Once configured, the app will use your API key for all requests, giving you access to your plan's rate limits.

## Rate Limit Handling

The app gracefully handles rate limit errors:

1. Displays a user-friendly message
2. Falls back to cached data if available
3. Automatically retries after a delay
4. No app crashes or data loss

## Security

### API Key Protection

- API key stored in `local.properties` (gitignored)
- Injected at build time via BuildConfig
- Obfuscated in release builds by ProGuard
- Never exposed in app UI or logs (release builds)

### Best Practices

1. **Never** hardcode API keys in source code
2. **Never** commit `local.properties` to version control
3. Use different API keys for development and production
4. Rotate API keys periodically
5. Monitor API usage in your UPCitemdb dashboard

## CI/CD Configuration

### GitHub Actions Example

```yaml
- name: Create local.properties
  run: |
    echo "upc.api.key=${{ secrets.UPC_API_KEY }}" > local.properties
```

### GitLab CI Example

```yaml
before_script:
  - echo "upc.api.key=${UPC_API_KEY}" > local.properties
```

## Troubleshooting

### "API authentication failed (401/403)"

- Check that your API key is correct in `local.properties`
- Verify your API key is active in your UPCitemdb dashboard
- Ensure you haven't exceeded your plan's rate limits

### "API rate limit exceeded (429)"

- You've hit your plan's rate limit
- The app will automatically retry after a delay
- Consider upgrading your plan if this happens frequently
- Most lookups use cached data, so this should be rare

### API key not working

1. Clean and rebuild the project:
   ```bash
   ./gradlew clean
   ./gradlew assembleDebug
   ```

2. Verify `local.properties` format:
   ```properties
   upc.api.key=your-key-here
   ```
   (No quotes, no spaces around `=`)

3. Check Logcat for authentication errors (debug builds only)

## Monitoring

### API Usage

Monitor your API usage in the UPCitemdb dashboard to:
- Track daily/monthly request counts
- Identify usage patterns
- Plan for plan upgrades if needed

### App Performance

The app logs API performance metrics in debug builds:
- Cache hit/miss rates
- API response times
- Error rates

## Support

- **UPCitemdb API Docs**: https://www.upcitemdb.com/api/docs
- **API Status**: Check the UPCitemdb website for service status
- **App Issues**: Contact your development team

## License & Terms

Make sure you comply with UPCitemdb's Terms of Service when using their API.

