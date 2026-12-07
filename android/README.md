# LINK CLICK for Android

Native Kotlin + Jetpack Compose app with the same features as the web app: sign in / sign up, folders, links with keywords, search, plus Android extras (share-to-save from any app, copy/share/open in Custom Tabs, dark theme).

It talks directly to the same Convex deployment as the website, so data syncs live between both. There is no separate server.

## Build

Requires JDK 17 and the Android SDK.

```bash
cd android
./gradlew :app:assembleDebug          # APK at app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest      # logic + screenshot tests (Robolectric)
./gradlew :app:recordRoborazziDebug   # re-record app/screenshots/
```

The Convex URL comes from `convex.url` in `gradle.properties` (production), overridable in `local.properties`, with `-Pconvex.url=…`, or the `CONVEX_URL` environment variable.

## Backend

The app needs the hardened Convex functions in `../convex` (`auth:login`/`auth:signup` actions and token-based queries and mutations). Deploy them with `npx convex deploy`, or set `CONVEX_DEPLOY_KEY` in Vercel so `scripts/vercel-build.sh` deploys Convex together with the website.
