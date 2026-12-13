# ০৫. শুধু Android ফোন ও ক্লাউড দিয়ে কীভাবে বিল্ড ও টেস্ট হবে

## মূল কথা
Android অ্যাপ বিল্ড করতে বড় কম্পিউটার লাগে। আপনার ফোনে সেটা হবে না। তাই **GitHub Actions** (GitHub এর ফ্রি ক্লাউড মেশিন) আপনার হয়ে বিল্ড করবে। আপনি শুধু কোড GitHub এ পাঠাবেন, আর বিল্ড শেষে APK ফোনে নামিয়ে ইনস্টল করবেন।

## আপনার ফোনে যা লাগবে
| অ্যাপ/সেবা | কাজ |
|---|---|
| GitHub অ্যাপ (বা ব্রাউজারে github.com) | কোড দেখা, Actions এর ফল দেখা, APK নামানো |
| Claude | কোড লেখা, ফাইল তৈরি, GitHub এ পাঠানো |
| ব্রাউজার | Supabase ড্যাশবোর্ড (supabase.com) |
| ফাইল ম্যানেজার | ডাউনলোড করা APK ইনস্টল |
| (ঐচ্ছিক) Termux | ফোনেই git ব্যবহার, ZIP খোলা |

## কোড GitHub এ কীভাবে যাবে
- **পদ্ধতি ১ (সবচেয়ে সহজ):** GitHub repo টা Claude এর সাথে যুক্ত করা। তাহলে Claude সরাসরি ফাইল commit করতে পারবে। (আপনার অ্যাকাউন্ট/প্ল্যানে এই সুবিধা চালু আছে কিনা পরের ধাপে একসাথে দেখে নেব।)
- **পদ্ধতি ২ (ZIP দিয়ে):** ZIP টা Termux এ খুলে `git push`। README.md তে ধাপগুলো দেওয়া আছে।
- **পদ্ধতি ৩:** GitHub ওয়েবসাইটে ফাইল একটা একটা করে আপলোড। ছোট বদলের জন্য ঠিক আছে, বড় প্রজেক্টের জন্য কষ্টকর।

## বিল্ড ফ্লো
```
Claude কোড লেখে ──► GitHub এ push
                         │
                         ▼
              GitHub Actions (ক্লাউড)
              ├─ ১. Gradle wrapper যাচাই, JDK 17, Android SDK (Platform 36, Build Tools 36.0.0)
              ├─ ২. Kotlin কোড কম্পাইল ও Debug APK তৈরি (assembleDebug)
              ├─ ৩. APK-র সাইন ও package নাম যাচাই
              ├─ ৪. APK "Artifacts" এ সংরক্ষণ (ff-esports-studio-debug-apk)
              └─ (পরে যোগ হবে: Unit test ও Lint, যখন test লেখা শুরু হবে)
                         │
                         ▼
        আপনি ফোনে GitHub থেকে APK নামান ──► ইনস্টল ──► পরীক্ষা
```

## Workflow ফাইলগুলো (`.github/workflows/`)
| ফাইল | কখন চলবে | কাজ |
|---|---|---|
| `android-ci.yml` (**আছে**, Phase 0) | `android/` এ push, Pull Request, বা হাতে চালালে | debug APK বিল্ড ও যাচাই (unit test ও lint পরে যোগ হবে) |
| `supabase-deploy.yml` (Phase 1-এ) | `supabase/` এ বদল হলে | migration ও Edge Function ডিপ্লয় |
| `release.yml` (Phase 6-এ) | আপনি হাতে চালালে | সাইন করা release APK/AAB তৈরি |

## পরীক্ষার ধাপ
1. **Unit test (CI তে স্বয়ংক্রিয়):** roster validation ও flag নিয়ম, publish-এর শর্ত, spec parser, text fitting ও ফন্ট fallback।
2. **Instrumented/UI test:** CI তে Android emulator চালিয়ে (Gradle Managed Devices) বা Firebase Test Lab দিয়ে। পরে যোগ হবে।
3. **ফোনে হাতে পরীক্ষা:** আসল ফোনে debug APK ইনস্টল করে। আপনার আসল ফোনই সবচেয়ে ভালো টেস্ট ডিভাইস।
4. **Crash রিপোর্ট:** Firebase Crashlytics (ঐচ্ছিক), যাতে কোথায় অ্যাপ ভেঙেছে জানা যায়।

## Secrets (গোপন তথ্য) কোথায় থাকবে
GitHub repo → Settings → Secrets and variables → Actions এ:
- `SUPABASE_ACCESS_TOKEN`, `SUPABASE_PROJECT_REF`, `SUPABASE_DB_PASSWORD`
- `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (release সাইনিং)
- AI API key থাকবে **Supabase Secrets** এ, GitHub এ নয়।

ফোন থেকে এগুলো GitHub এর ওয়েব সংস্করণে (Desktop site মোডে) বসানো যায়।

## ভুল হলে কী হবে
Actions এ বিল্ড ফেল করলে লগের লাল অংশ কপি করে আমাকে দিন, আমি ঠিক করে দেব। এটাই আমাদের ডিবাগিং পদ্ধতি।

## Release (Play Store)
- Google Play Console অ্যাকাউন্ট লাগবে (এককালীন ফি)।
- প্রথমে Internal Testing track এ AAB আপলোড, তারপর ধাপে ধাপে প্রকাশ।
- App signing: Play App Signing চালু রাখা হবে।
