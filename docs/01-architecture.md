# ০১. সামগ্রিক আর্কিটেকচার (সংশোধিত, v2)

## অ্যাপটা আসলে কী
FF ESPORTS STUDIO হলো **শুধু Free Fire-এর জন্য AI-চালিত Team Roster Artwork Studio**।

- **Admin** টুর্নামেন্টের ২–৩টা screenshot আপলোড করে। AI সেগুলো থেকে টিমের নাম ও প্লেয়ারের নাম পড়ে। Admin ভুল শুধরে verified টিম তালিকা প্রকাশ (publish) করে।
- **User** প্রকাশিত টুর্নামেন্ট ও টিম দেখে, নিজের পছন্দের টিম বাছে, template বা color style বেছে নেয়, আর প্রফেশনাল esports artwork বানিয়ে PNG/JPG ডাউনলোড করে।

এটা match result, kill count বা leaderboard ম্যানেজমেন্টের অ্যাপ **নয়**।

## প্রথম ভার্সনে যা থাকবে না
- Match result OCR, placement ও kill পড়া
- পয়েন্ট হিসাব ও leaderboard
- Free Fire ছাড়া অন্য গেম

(পরে দরকার হলে আলাদা সিদ্ধান্তে যোগ হবে। এখন এসবের জন্য কোনো টেবিল, ফাংশন বা স্ক্রিন বানানো হবে না।)

## মূল ওয়ার্কফ্লো (১৩ ধাপ)

**Admin অংশ**

1. Admin টুর্নামেন্ট বানায়, ২–৩টা screenshot আপলোড করে।
2. Cloud Vision AI সব screenshot **একসাথে** বিশ্লেষণ করে।
3. AI টিমের নাম ও প্লেয়ারের নাম বের করে।
4. Screenshot-এ যেভাবে দেখা যায় সেই অনুযায়ী কোন প্লেয়ার কোন টিমের তা ঠিক করে।
5. AI কোনো নাম বা টিম-সদস্যতা বানাবে না।
6. অনিশ্চিত তথ্যে flag বসবে।
7. Admin রিভিউ করে ভুল শুধরায়।
8. Admin verified তালিকা publish করে।

**User অংশ**

9. User টুর্নামেন্ট ও প্রকাশিত টিম দেখে।
10. টিম বাছে, তারপর template বা color style বাছে।
11. AI পেশাদার esports ব্যাকগ্রাউন্ড/ভিজ্যুয়াল তৈরি করে।
12. আলাদা **renderer** verified টিম নাম, প্লেয়ার নাম, লোগো ও লেখা হুবহু বসায়।
13. User উচ্চমানের PNG/JPG ডাউনলোড করে।

## চারটা মূল নিয়ম
1. **AI কিছু বানাবে না।** নাম ও টিম-সদস্যতা শুধু screenshot-এ যা আছে তা থেকেই আসবে।
2. **অনিশ্চিত হলে flag।** চুপচাপ অনুমান করা বা ঠিক করে ফেলা নিষেধ।
3. **Admin verify না করলে publish নয়।**
4. **Artwork-এর লেখা ও লোগো শুধু renderer বসাবে।** ছবি-তৈরির AI কোনো নাম লিখবে না। এতে বানান ভুল বা উল্টোপাল্টা অক্ষর আসার সুযোগ থাকে না।

## ব্যবহারকারীর ধরন
| ধরন | কী করতে পারে |
|---|---|
| **Admin** | টুর্নামেন্ট বানানো, screenshot আপলোড, AI বিশ্লেষণ চালানো, roster সংশোধন, publish/unpublish |
| **User** | প্রকাশিত টুর্নামেন্ট ও টিম দেখা, নিজের ডিজাইন বানানো, সেভ ও export |

Admin হওয়ার অনুমতি অ্যাপ থেকে নেওয়া যাবে না। এটা আপনি Supabase ড্যাশবোর্ড থেকে হাতে দেবেন।

## টেকনোলজি স্ট্যাক

| অংশ | টেকনোলজি | কেন |
|---|---|---|
| ভাষা | Kotlin | Android-এর অফিসিয়াল ভাষা |
| UI | Jetpack Compose | কম কোডে আধুনিক UI |
| আর্কিটেকচার | MVVM + Clean Architecture | কোড গোছানো থাকে |
| DI | Hilt | |
| Navigation | Navigation Compose | |
| Backend | Supabase (Postgres + RLS, Auth, Storage, Edge Functions) | |
| Supabase সংযোগ | supabase-kt (অফিসিয়াল Kotlin SDK) | |
| Local database | Room | অফলাইনে প্রজেক্ট ড্রাফট |
| Image | Coil | |
| Async | Coroutines + Flow | |
| Build | Gradle (Kotlin DSL) + Version Catalog | |
| CI/CD | GitHub Actions | ফোনে বিল্ড হয় না, ক্লাউডে হবে |
| **AI #১: পড়া** | একটি Vision-সক্ষম LLM API (প্রস্তাব: Claude API) | screenshot থেকে নাম পড়া |
| **AI #২: ছবি তৈরি** | একটি আলাদা Image Generation API (provider এখনো ঠিক হয়নি) | ব্যাকগ্রাউন্ড ও ভিজ্যুয়াল তৈরি |
| Renderer | Android Canvas (on-device) | হুবহু লেখা, লোগো ও layer বসানো |

**গুরুত্বপূর্ণ:** Vision API ছবি *পড়তে* পারে, কিন্তু ছবি *তৈরি* করতে আলাদা Image Generation API লাগবে। দুটো আলাদা সেবা, আলাদা খরচ। Provider পরিবর্তন সহজ রাখতে ফাংশনগুলো provider-নিরপেক্ষভাবে লেখা হবে। এজন্য Phase ৪ পর্যন্ত AI ছাড়াই চলে এমন "procedural" ব্যাকগ্রাউন্ড (gradient, pattern, আকৃতি) দিয়ে শুরু করার প্রস্তাব, AI ব্যাকগ্রাউন্ড আসবে Phase ৫ এ।

## লেয়ার নিয়ম
```
feature/*  ──►  domain  ◄──  data
    │                          │
    └────────► core/* ◄────────┘
```
- `domain`: শুধু বিজনেস নিয়ম (Kotlin), Android বা Supabase জানে না।
- `data`: Supabase ও Room থেকে ডেটা আনে, `domain`-এর interface বাস্তবায়ন করে।
- `feature/*`: প্রতিটা ফিচারের স্ক্রিন + ViewModel। এক feature আরেক feature-কে সরাসরি import করবে না।
- `core/*`: সবার ব্যবহারের জিনিস।

## মডিউল তালিকা

| মডিউল | কাজ | অবস্থা |
|---|---|---|
| `android/app` | প্রবেশদ্বার, Navigation graph, Hilt setup | আগের মতো |
| `android/core/common` | Result wrapper, extension, utils | আগের মতো |
| `android/core/design` | Theme, রং, font, reusable Compose component | আগের মতো |
| `android/core/network` | Supabase client, error handling | আগের মতো |
| `android/core/database` | Room database | আগের মতো |
| `android/core/renderer` | **Design Spec থেকে ছবি আঁকার engine**, text fitting, font fallback, export | **নতুন** |
| `android/data` | repository implementation | আগের মতো |
| `android/domain` | model, use case, repository interface | আগের মতো |
| `feature/auth` | লগইন, সাইন আপ | আগের মতো |
| `feature/home` | হোম, সাম্প্রতিক টুর্নামেন্ট | আগের মতো |
| `feature/tournaments` | **প্রকাশিত** টুর্নামেন্টের তালিকা ও বিস্তারিত (user-র জন্য) | কাজ বদলেছে |
| `feature/teams` | প্রকাশিত টিম ও প্লেয়ার দেখা, টিম বাছা | কাজ বদলেছে |
| `feature/admin` | টুর্নামেন্ট তৈরি, screenshot আপলোড, AI বিশ্লেষণ, roster রিভিউ ও সংশোধন, publish | **নতুন** |
| `feature/automatic_design` | টিম + template/color style থেকে অটো artwork | কাজ বদলেছে |
| `feature/custom_editor` | ম্যানুয়াল এডিটর (layer, লেখা, লোগো, ফন্ট, রং, অবস্থান) | আগের মতো |
| `feature/projects` | সেভ করা প্রজেক্ট ও তৈরি করা artwork-এর গ্যালারি | কাজ বদলেছে |
| `feature/templates` | template ও color style লাইব্রেরি | কাজ বদলেছে |
| `feature/premium` | সাবস্ক্রিপশন, পেওয়াল | আগের মতো |
| `feature/profile` | প্রোফাইল, সেটিংস, ডেটা মোছা | আগের মতো |

**কেন দুটো নতুন মডিউল:** Admin-এর কাজ (আপলোড, রিভিউ, publish) সাধারণ user-র কাজ থেকে একদম আলাদা, তাই `feature/admin`। আর Automatic ও Custom দুটোই একই আঁকার engine ব্যবহার করে, তাই সেটা `core/renderer`-এ একবারই লেখা হবে।

## Domain-এর মূল ধারণা
`Tournament`, `Team`, `Player`, `VerificationStatus`, `RosterFlag`, `DesignSpec`, `ArtworkTemplate`, `ColorStyle`, `Project`, `GeneratedArtwork`।

`domain` লেয়ারে publish-এর শর্ত যাচাইয়ের নিয়ম (সব টিম ও প্লেয়ার verified কিনা) Kotlin-এ লেখা হবে। সার্ভারেও একই নিয়ম থাকবে, যাতে অ্যাপ বাইপাস করলেও অযাচাই করা তালিকা প্রকাশ না হয়।

## তিনটা বড় প্রবাহ (সংক্ষেপে)
```
১. Roster তৈরি (Admin)
screenshots(২-৩) ─► Edge Function ─► Vision AI ─► validation + flags
                                                     │
                                  Admin রিভিউ ও সংশোধন ◄┘
                                                     │
                                         publish (verified হলে তবেই)

২. Automatic Design (User)
verified team + template/color style ─► (ঐচ্ছিক) AI ব্যাকগ্রাউন্ড
                              ─► Renderer: হুবহু নাম/লোগো ─► PNG/JPG

৩. Custom Design (User)
Editor: layer, লেখা, লোগো, ফন্ট, রং ─► একই Renderer ─► PNG/JPG
```
বিস্তারিত: `03-ai-screenshot-pipeline.md` ও `04-rendering-pipeline.md`।

## ডেভেলপমেন্ট ধাপ (Roadmap)
1. **Phase 0:** প্রজেক্ট স্কেলেটন, Gradle, GitHub Actions দিয়ে খালি অ্যাপ বিল্ড (APK ফোনে ইনস্টল)।
2. **Phase 1:** Supabase প্রজেক্ট, migrations, Auth, Admin/User role।
3. **Phase 2:** Admin: টুর্নামেন্ট তৈরি ও screenshot আপলোড।
4. **Phase 3:** AI roster বিশ্লেষণ, flag, Admin রিভিউ-সংশোধন, publish।
5. **Phase 4:** User: টুর্নামেন্ট/টিম ব্রাউজ, Renderer, template ও color style, Automatic Design (procedural ব্যাকগ্রাউন্ডসহ), export।
6. **Phase 5:** AI ব্যাকগ্রাউন্ড তৈরি, Custom editor, projects।
7. **Phase 6:** Premium (Google Play Billing), polish, Play Store প্রস্তুতি।
