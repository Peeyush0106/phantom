# PHANTOM native Android migration (Kotlin)

This is the first native Android migration scaffold based on the uploaded `v1.1.5.zip`.

## Open it

1. Extract this folder somewhere convenient, for example `E:\Phantom\PHANTOM-Kotlin`.
2. Open the folder in Android Studio.
3. Use JDK 17.
4. Install Android SDK Platform 36 if Android Studio prompts for it.
5. Let Gradle sync, then run the `app` configuration on your Android device.

The Firebase Android configuration from the uploaded project is in `app/google-services.json`. The package name remains `phantom.app`.

## What has been ported in this first pass

- Native Kotlin + Jetpack Compose project structure.
- Firebase Authentication sign-up and sign-in.
- Firestore profile and onboarding-step persistence.
- Firebase Storage upload of original and cropped profile images.
- Dark purple PHANTOM UI and the three home actions.
- Native MediaStore image gallery query.
- Prototype pixel perturbation port and saving the resulting JPEG to Pictures/PHANTOM.
- Prototype metadata / provenance marker report using EXIF.

## Deliberate changes

- Passwords are **not** written to Firestore. Firebase Authentication is the credential store.
- The detector retains the original limitations: marker strings and EXIF are clues only, not proof of AI generation or authenticity.
- Image perturbation remains experimental and is not guaranteed to prevent AI editing.

## Remaining parity work

This is a migration starter, not a finished feature-complete replacement yet. The following still need implementation and device testing:

- Interactive circular crop editor with pan, pinch zoom, adjustable crop ring and preview. The current first pass uses a centered square crop before upload.
- Full photo + video access handling, including Android 14+ full-vs-selected media permission state and retry/settings flow.
- WorkManager gallery backup worker, paging/cursor persistence, Firebase Storage uploads and Firestore media records. WorkManager is included but the worker is not wired yet.
- Robust handling for very large images and EXIF edge cases.
- Visual polish and transition animations from the React Native version.
- Full build and runtime verification on the target device.

## Firebase rules

Use the rules in `firebase.rules.firestore` and `firebase.rules.storage` as a starting point. Review them against your Firebase project before deploying.

## Important

Do not commit service configuration or user data to a public repository. Keep the Firebase project configuration private to your development workflow.

### Testing-only password field

For parity with the existing PHANTOM test project, sign-up writes the entered
password into the user's Firestore document (`users/{uid}.password`). Sign-in
also updates that field to the password just used, so older test accounts and
password changes remain in sync. Firebase Authentication is still used for
actual authentication. This duplicates credentials in plaintext and is unsafe
for real accounts; use only disposable test accounts and remove this field
before any production release.
