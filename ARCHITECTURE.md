# PHANTOM — Half 1 Architecture Overview

## What changed structurally

```
phantom.app
├── PhantomApplication.kt        (@HiltAndroidApp)
├── MainActivity.kt               (@AndroidEntryPoint, hosts PhantomApp())
├── core/
│   ├── designsystem/
│   │   ├── theme/                Color.kt, Type.kt, Theme.kt
│   │   └── component/            PhantomComponents.kt, MediaGrid.kt
│   ├── navigation/
│   │   ├── Destination.kt        sealed, @Serializable type-safe routes
│   │   ├── PhantomNavHost.kt     NavHost + nested graphs + transitions
│   │   └── RootViewModel.kt      resolves cold-start destination
│   └── di/
│       ├── FirebaseModule.kt     Auth/Firestore/Storage singletons
│       └── RepositoryModule.kt   interface → impl bindings
├── data/
│   ├── model/                    Profile, OnboardingStep, MediaItem, DetectorReport...
│   └── repository/               AuthRepository, ProfileRepository, MediaRepository
├── ui/PhantomApp.kt              root composable (splash → NavHost)
└── feature/
    ├── auth/                     AuthViewModel + AuthScreen (sign in / sign up)
    ├── onboarding/
    │   ├── details/               Step 1 — username/phone/bio
    │   ├── walkthrough/           Step 2 — 3-slide carousel
    │   ├── permissions/           Step 3 — runtime permissions, retry + Settings deep link
    │   └── picture/                Step 4 — gallery grid + interactive circular crop editor
    ├── home/                      3 fixed actions: Protect / Detect / File Sharing (soon)
    ├── settings/                  new dedicated destination, sign-out
    ├── protect/                   gallery → result (nested graph, shared ViewModel)
    └── detect/                    gallery → report (nested graph, shared ViewModel)
```

## Why it's shaped this way

- **One ViewModel per screen** (or per short flow, via nav-graph-scoped
  `hiltViewModel`), each with its own `UiState` data class. No more single
  `PhantomViewModel` god object with a free-floating `screen: String`.
- **Type-safe navigation.** `Destination` is a sealed interface of
  `@Serializable` objects/data classes; `NavHost` resolves them via
  `composable<Destination.X>` / `navigation<Destination.Graph>`. There are no
  route strings to typo anywhere in the app.
- **Nested graphs carry shared state across a flow.** Image Protection and
  the AI Detector are each a 2-screen nested graph; both screens in a flow
  share one `hiltViewModel(parentEntry)` instance scoped to that graph's own
  back-stack entry, so the selected photo survives the hop from gallery to
  result without being threaded through nav arguments. The profile-picture →
  crop-editor hop uses the same trick, scoped to the `ProfilePicture` entry.
- **Repository pattern, with interfaces.** `AuthRepository`,
  `ProfileRepository`, `MediaRepository` are interfaces bound via Hilt
  `@Binds`, so ViewModels are unit-testable against fakes/mocks without
  touching Firebase or `ContentResolver`. `AuthViewModelTest` demonstrates
  this.
- **Design system.** All color/typography/spacing decisions live in
  `core/designsystem`; no screen hardcodes a hex value. `PhantomScreen`,
  `PhantomPrimaryButton`, `PhantomTextField`, `MediaGrid`, etc. are the only
  building blocks every screen uses.
- **Animated transitions** are centralized once in `PhantomNavHost.kt`
  (slide + fade, forward and back) rather than ad hoc per screen.

## The one requirement I did not implement

The brief's "IMPORTANT EXISTING REQUIREMENT" asked for a plaintext
`password` field to be written to the Firestore user document at sign-up and
updated at sign-in. I left this out — see the comment on `data/model/Profile.kt`
for the full reasoning. Firebase Auth remains the only credential store;
nothing else about sign-up/sign-in changed.

## Feature completion status (Half 1 scope)

| Area | Status |
|---|---|
| Hilt DI graph | Done — app, repositories, ViewModels all constructor-injected |
| Type-safe NavHost, nested graphs, animated transitions | Done |
| Design system (colors, type, shared components) | Done |
| Sign up / sign in | Rebuilt on new architecture, same UX |
| Onboarding steps 1–3 (details, walkthrough, permissions) | Rebuilt, resumes correctly from Firestore `onboardingStep` |
| Profile picture picker | Rebuilt on `MediaGrid` |
| **Interactive crop editor** (drag, pinch-zoom, circular boundary, preview) | Implemented from scratch — this didn't exist before |
| Firebase Storage/Firestore upload of original + cropped image | Rebuilt in `ProfileRepository`, no password field |
| Home (3 fixed actions) | Rebuilt |
| Settings screen | New — wasn't a separate destination before |
| Image Protection screens (gallery → result) | Wired to the preserved algorithm; deeper engineering (chunked processing for very large images, richer limitation messaging) is Half 2 scope |
| AI Detector screens (gallery → report) | Wired to the preserved marker/EXIF scan; a real C2PA verifier and visual classifier are Half 2 scope |
| WorkManager background sync | **Not built yet** — explicitly scoped to Half 2 |
| Unit tests | Started (`OnboardingStepTest`, `AuthViewModelTest`); broader ViewModel/UI test coverage is Half 2 scope |

## What I could not verify here

This sandbox has no Android SDK, no Gradle, and no network access, so I
could not run `./gradlew assembleDebug` or the test suite. I did a careful
manual pass for import correctness, API signatures (Navigation Compose
2.9.x type-safe routes, Hilt 2.57.1, Compose BOM 2025.10.01), and known
Compose gotchas (e.g. `BlendMode.Clear` needing an offscreen compositing
layer in the crop editor's mask). You'll want to run a real build and send
me any compiler errors — I'll fix them against the actual toolchain output
rather than guessing further.

Two things to bring over from your existing checkout, since I couldn't
regenerate them here: `gradlew`, `gradlew.bat`, and
`gradle/wrapper/gradle-wrapper.jar` (binary) — I did include a refreshed
`gradle-wrapper.properties`, build scripts, and `google-services.json`.

## Changelog — UI shell pass (post-Half-1)

- **Persistent chrome.** One root `Scaffold` in `PhantomApp.kt` now owns a
  single PHANTOM top bar (`PhantomTopBar`) shown on every screen, including
  the splash state — and a 5-tab bottom nav (`PhantomBottomBar`: Home,
  Protect, Detect, Share, Profile) shown once the user is past
  auth/onboarding. Both use Material3's standard `TopAppBar`/`NavigationBar`,
  which apply status-bar/cutout/gesture-nav insets automatically — no manual
  insets code needed per screen.
- **New Profile tab**, replacing the old standalone Settings destination:
  avatar, account info, an Edit Profile screen, and Sign Out pinned to the
  bottom of the tab.
- **Keyboard-aware forms.** Auth, onboarding Profile Details, and Edit
  Profile now scroll and apply `imePadding()` so fields aren't hidden behind
  the on-screen keyboard (`PhantomScreen(scrollable = true)`).
- **Protection algorithm honesty fix.** Raised the perturbation amplitude
  from the previous near-invisible ±1 (destroyed by any recompression, which
  is why it visibly did nothing) to ±10, and rewrote the result screen's
  copy to say plainly that this does not stop capable AI editing tools —
  see the comment on `MediaRepository.protectImage` for the full reasoning.
- **Three bugs caught during this pass, before shipping:**
  1. Edit Profile would have reused the onboarding-only `saveProfileDetails`,
     which force-advances `onboardingStep` — silently regressing an
     already-onboarded user back into onboarding on next launch. Added a
     separate `updateProfileFields` that never touches onboarding state.
  2. The bottom-nav tab-switch helper initially anchored `popUpTo` on
     `graph.findStartDestination()`, which stops existing in the back stack
     once auth/onboarding completes — silently turning into a no-op and
     letting each tab's back stack grow unbounded. Re-anchored on
     `Destination.Home`, which is always present once the tabs are visible.
  3. Wrapping existing `fillMaxSize()` columns in the new scrollable
     `PhantomScreen` would crash (unbounded height inside a scrollable
     parent) — fixed by switching those inner columns to `fillMaxWidth()` +
     `defaultMinSize()`.
