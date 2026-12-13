# FF ESPORTS STUDIO

**শুধু Free Fire-এর জন্য AI-চালিত Team Roster Artwork Studio** (Android)।

- **Admin:** ২–৩টা tournament screenshot আপলোড → AI একসাথে বিশ্লেষণ করে টিম ও প্লেয়ারের নাম বের করে → Admin ভুল শুধরায় → verified তালিকা publish।
- **User:** প্রকাশিত টিম বাছে → template বা color style বাছে → AI ব্যাকগ্রাউন্ড + আলাদা renderer দিয়ে হুবহু নাম/লোগো বসানো artwork → PNG/JPG ডাউনলোড।
- **দুই মোড:** Automatic Design ও Custom Design।

**অবস্থা:** Phase 0 কোড লেখা হয়েছে (খালি অ্যাপ: splash, home, navigation)। Supabase এখনো যুক্ত হয়নি।

> ⚠️ **এই কোড এখনো কম্পাইল করে দেখা হয়নি।** GitHub Actions-এ একটা সত্যিকারের সবুজ ✓ বিল্ড না আসা পর্যন্ত ধরে নেবেন না যে এটা কাজ করে।

## Phase 0: APK বানানোর নিয়ম (ফোন থেকে)
1. ZIP থেকে পুরো প্রজেক্ট আপনার **Private** GitHub repo-তে push করুন (নিচে Termux ধাপ)। যেকোনো branch-এ push করলেই **Android CI** নিজে চলে।
2. নিজে চালাতে চাইলে: GitHub অ্যাপ/ব্রাউজারে repo → **Actions** ট্যাব → বাঁ পাশে **Android CI** → **Run workflow**। (ফোনের অ্যাপে না পেলে ব্রাউজারে "Desktop site" চালু করুন।)
3. Workflow ধাপে ধাপে যা করে: Gradle wrapper যাচাই → JDK 17 → Android SDK Command-line Tools → `sdkmanager` দিয়ে Platform 36 ও Build Tools 36.0.0 → Gradle 8.14.3 যাচাই → `assembleDebug` বিল্ড → APK-র সাইন ও package নাম যাচাই → আপলোড।
4. সবুজ ✓ এলে ওই run খুলে একদম নিচে **Artifacts** থেকে `ff-esports-studio-debug-apk` নামান (ZIP আকারে আসে, খুলে `app-debug.apk` ইনস্টল করুন)।
5. লাল ✗ এলে: ব্যর্থ ধাপ খুলে লগের **লাল অংশ** কপি করে আমাকে দিন। ওই run-এর Artifacts-এ `gradle-build-reports` নামে বিস্তারিত রিপোর্টও থাকবে।

Phase 0 মডিউল: `:app`, `:core:design`, `:feature:home`। বাকি মডিউল সংশ্লিষ্ট ধাপে যোগ হবে।

**টুলের ভার্সন (সব একসাথে মিলিয়ে রাখা আছে):** Gradle 8.14.3, Android Gradle Plugin 8.13.2, Kotlin 2.2.20, Compose BOM 2025.08.00, JDK 17, compileSdk/targetSdk 36, minSdk 26। ভার্সন বদলাতে হলে `android/gradle/libs.versions.toml` ও `android/gradle/wrapper/gradle-wrapper.properties` একসাথে দেখুন।

> এটা match result বা leaderboard অ্যাপ নয়। সেসব প্রথম ভার্সনে নেই।

## এই ZIP এ কী আছে
- `docs/`: পুরো পরিকল্পনা (সহজ বাংলায়)
  - `01-architecture.md`: আর্কিটেকচার, ওয়ার্কফ্লো ও মডিউল
  - `02-supabase-database.md`: ডাটাবেস, RLS, Storage
  - `03-ai-screenshot-pipeline.md`: screenshot থেকে roster বের করা ও যাচাই
  - `04-rendering-pipeline.md`: artwork ও renderer
  - `05-build-and-test-phone-only.md`: ফোন ও ক্লাউড দিয়ে বিল্ড
  - `06-external-apis-and-security.md`: বাইরের API ও নিরাপত্তা
- `CLAUDE.md`: Claude-এর জন্য প্রজেক্টের নিয়ম
- `android/`: আসল Gradle প্রজেক্ট (Phase 0: `:app`, `:core:design`, `:feature:home`)। বাকি ফোল্ডারগুলো ফাঁকা কাঠামো, পরের ধাপে ভরা হবে।
- `.github/workflows/android-ci.yml`: ক্লাউডে debug APK বানানোর workflow
- `supabase/`, `renderer/`: ফাঁকা কাঠামো (Phase 1 থেকে ভরা হবে)
- `.gitignore`: গোপন ফাইল যেন GitHub-এ না যায় (শুধু সবার-জানা debug চাবি `android/app/debug.keystore` ব্যতিক্রম, ওটা secret নয়)

## ফোন থেকে GitHub-এ তোলার সহজ উপায় (Termux দিয়ে)
1. Termux ইনস্টল করুন (F-Droid থেকে)।
2. `pkg install git unzip` চালান।
3. `termux-setup-storage` চালিয়ে ফাইলের অনুমতি দিন।
4. ZIP খুলুন: `unzip ~/storage/downloads/FF-ESPORTS-STUDIO-phase0-ci.zip` (আপনার ডাউনলোড করা ZIP-এর আসল নাম দিন)
5. GitHub-এ একটা **Private** repo বানান (নাম: `FF-ESPORTS-STUDIO`)।
6. Termux-এ:
```
cd FF-ESPORTS-STUDIO
git init
git add .
git commit -m "Phase 0: Android project and CI"
git branch -M main
git remote add origin https://github.com/আপনার-ইউজারনেম/FF-ESPORTS-STUDIO.git
git push -u origin main
```
(পাসওয়ার্ডের জায়গায় GitHub-এর Personal Access Token লাগবে।)

## পরের ধাপ
Push করে **Android CI**-র ফল (সবুজ ✓ বা লাল ✗) আমাকে জানান। বিল্ড সফল হলে APK ফোনে ইনস্টল করে splash ও home screen দেখে মতামত দিন। আপনার রিভিউ ও অনুমোদনের পরেই Phase 1 (Supabase) শুরু হবে।
