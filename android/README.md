# LINK CLICK for Android

Native Kotlin + Jetpack Compose app with the same features as the web app: Clerk sign-in, folders, links and uploaded files with keywords, search, plus Android extras (share-to-save from any app, copy/share/open in Custom Tabs).

The UI is **Flick**, a mobile-only design: spaces are a stack of coloured cards, a catch island at the top offers the link on your clipboard, rows swipe right to copy (a tomato liquid follows the row) and left to move or delete, a long press opens an action ring, and items copy with slide-to-copy. Type is Funnel Display / Funnel Sans (SIL OFL, bundled in `res/font`). Photos and files (up to 64 MB) upload from the add sheet's Photos and Files tiles, or by sharing them to Link Click from any app. They go through the website's `/api/uploadthing` route (the same UploadThing endpoint the web app uses, signed in with the Clerk session token), so set `web.url` in `local.properties` (or `WEB_URL` in CI) when testing against a different deployment; it defaults to the production site.

It talks directly to the same Convex deployment as the website, so data syncs live between both. There is no separate server.

## Build

Requires JDK 17–21 (Gradle 8.14 does not run on newer JDKs) and the Android SDK with platform 36.

```bash
cd android
./gradlew :app:assembleDebug          # APK at app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest      # logic + screenshot tests (Robolectric)
./gradlew :app:recordRoborazziDebug   # re-record app/screenshots/
```

The Convex URL comes from `convex.url` in `gradle.properties` (production), overridable in `local.properties`, with `-Pconvex.url=…`, or the `CONVEX_URL` environment variable.


CI: `.github/workflows/android.yml` runs the unit tests and builds a release APK (debug-signed, for sideloading) on every pull request that touches `android/`, using the `CONVEX_URL` repository variable. Run it by hand (Actions → Android APK → Run workflow) with a version such as `0.0.1`, and tick *release* to publish the APK as a GitHub pre-release.

## Auth (Clerk)

Sign-in is Clerk's prebuilt `AuthView` from `com.clerk:clerk-android-ui`, themed to match the app. Whatever sign-in methods the Clerk dashboard enables (email code, password, social, passkeys) show up automatically.

- `LinkClickApp` initializes Clerk with the publishable key in `app/src/main/res/values/clerk.xml` (a public `pk_test_…` key, safe to commit).
- `ClerkConvexAuthProvider` gives the Convex client (`ConvexClientWithAuth`) a token from the Clerk JWT template named `convex`, the same template the website uses. `convex/auth.config.ts` accepts it (`applicationID: "convex"`).
- `ClerkSession` watches Clerk's user: when someone signs in it logs the Convex client in (retrying with backoff while offline), and when they sign out it clears Convex's credentials. Folder and link subscriptions start only once Convex has accepted the token.
- Convex functions take no `token` argument; the backend reads the user from the JWT.

### Registering the app with Clerk

The Android app is registered on Clerk application `app_3NCb6Gl3jypLlES1RljsuORtp4U` (a development instance). Clerk needs each signing certificate's SHA-256 fingerprint, for passkeys and native sign-in. On a new machine, or for a release key, rerun from `android/`:

```bash
npx clerk@4.6.0 init --framework android --android-module app --android-sdk ui --app app_3NCb6Gl3jypLlES1RljsuORtp4U
```

It reads the debug keystore (`~/.android/debug.keystore`; build once to create it). Add a release certificate with `--android-fingerprint <sha256>` (from `./gradlew signingReport`). Before shipping, move Clerk to a production instance, put its `pk_live_…` key in `clerk.xml`, and point `CLERK_JWT_ISSUER_DOMAIN` on the production Convex deployment at it.

Native Google sign-in needs a Google Web client ID configured in Clerk (`--sign-in-with-google`); until then Google sign-in uses the browser flow.

## Backend

The app calls the Convex functions in `../convex` (`folders:*`, `links:*`). Deploy them with `npx convex deploy`, or set `CONVEX_DEPLOY_KEY` in Vercel so `scripts/vercel-build.sh` deploys Convex together with the website.
