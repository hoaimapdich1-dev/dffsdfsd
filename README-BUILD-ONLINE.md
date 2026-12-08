# Build APK online with GitHub Actions

## What this project does

This is a personal dialer-style Android app. It displays the number entered in its keypad, asks for confirmation, and then places a real SIM call to the destination number saved in Settings. The default destination is `0388496505`. It does **not** silently intercept calls made by other apps or change the system dialer's caller-ID display.

## One-time setup

1. Sign in to GitHub and create a new **Private** repository (for example `DialerRedirect`).
2. Extract this ZIP on your computer.
3. Open the extracted `DialerRedirect` folder. Upload the **contents** of that folder to the repository root (including the hidden `.github` folder). Do not upload the outer folder as an extra nested level.
   - Easiest: use GitHub's web interface, **Add file → Upload files**, drag the extracted files/folders into the page, and commit to `main`.
   - Make sure `.github/workflows/build-apk.yml` is included. If the browser hides dot-folders, use GitHub Desktop or the git commands below.
4. Open the repository's **Actions** tab. Select **Build Android APK** and press **Run workflow**. A push to `main` also starts a build automatically.
5. When the run finishes green, open that run, scroll to **Artifacts**, and download `DialerRedirect-debug-apk.zip`.
6. Extract it; the installable file is `app-debug.apk`. Transfer it to your Android phone and install it. Android may ask you to allow installation from that source.

## Optional upload using Git

From inside the extracted `DialerRedirect` folder:

```bash
git init
git add .
git commit -m "Add Dialer Redirect Android app"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/DialerRedirect.git
git push -u origin main
```

## Build details

- GitHub-hosted Ubuntu runner
- JDK 17
- Gradle 8.9
- Android SDK platform 35 / build-tools 35.0.0
- Output: `app/build/outputs/apk/debug/app-debug.apk`

This workflow produces a **debug APK** for personal testing, not a Play Store release. GitHub Actions requires a GitHub account and the repository's Actions feature to be enabled. Do not add signing passwords or keystores to the repository.
