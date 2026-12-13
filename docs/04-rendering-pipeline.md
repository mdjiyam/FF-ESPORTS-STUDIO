# ০৪. Artwork তৈরি ও Rendering পাইপলাইন (সংশোধিত, v2)

## মূল ধারণা: দুটো আলাদা কাজ, আলাদা দায়িত্ব
| কাজ | কে করে | কী করে |
|---|---|---|
| **ছবি/ব্যাকগ্রাউন্ড তৈরি** | AI (Image Generation) অথবা procedural generator | পরিবেশ, আলো, প্যাটার্ন, esports মেজাজ। **কোনো লেখা নয়, কোনো নাম নয়** |
| **হুবহু লেখা ও লোগো বসানো** | **Renderer** (আমাদের নিজের কোড) | verified টিম নাম, প্লেয়ার নাম, লোগো, ফ্রেম, সব layer |

AI ছবির ভেতরে নাম লিখলে বানান ভুল বা অর্থহীন অক্ষর আসার ঝুঁকি থাকে। তাই **AI-কে কোনো নামই দেওয়া হবে না**। তার প্রম্পটে থাকবে শুধু স্টাইল, রং, থিম ও আকার।

## "Design Spec" (JSON)
প্রতিটা ডিজাইন আসলে একটা JSON বর্ণনা: কোথায় কোন layer, কী আকার, কী রং। Renderer সেটা পড়ে ছবি আঁকে।

```json
{
  "schema_version": 1,
  "canvas": { "width": 1080, "height": 1350 },
  "layers": [
    { "id": "bg", "type": "background", "source": "ai_or_procedural" },
    { "id": "frame", "type": "shape", "style": "$palette.accent" },
    { "id": "title", "type": "text", "bind": "tournament.name", "font": "...", "color": "$palette.text", "fit": "shrink_then_wrap" },
    { "id": "team", "type": "text", "bind": "team.name" },
    { "id": "logo", "type": "image", "bind": "team.logo" },
    { "id": "players", "type": "player_list", "bind": "team.players" }
  ]
}
```
- `bind`: verified ডেটার কোন অংশ বসবে (`tournament.name`, `team.name`, `team.logo`, `team.players`)।
- `$palette.*`: color style-এর রঙ। একই template অনেক রঙে চলে।
- Layer ধরন: `background`, `text`, `image`, `shape`, `player_list`, `group`।
- Template-এ `min_players`/`max_players` থাকে। `player_list` প্লেয়ার সংখ্যা অনুযায়ী নিজে সাজে।

## হুবহু লেখার নিয়ম (Renderer-এর অঙ্গীকার)
1. নামের string **কখনো বদলাবে না**: বড়/ছোট হাতের অক্ষর পাল্টানো, অক্ষর ছাঁটা বা "..." বসানো নয়।
2. জায়গা কম হলে: আগে ফন্ট সাইজ ছোট করা, তারপর লাইনে ভাঙা। এতেও না হলে ডিজাইনারকে সতর্কবার্তা, লেখা কাটা নয়।
3. **ফন্ট glyph যাচাই:** ফ্রি ফায়ারের নামে বিশেষ Unicode চিহ্ন থাকে। নির্বাচিত ফন্ট কোনো অক্ষর দেখাতে না পারলে fallback ফন্ট চেইন (যেমন Noto ফন্ট পরিবার) ব্যবহার হবে। তবুও না পারলে ইউজারকে আগেই জানানো হবে, চুপচাপ বর্গ ▯ দেখানো নয়।
4. Verified ডেটা থেকে আসা layer-এ "linked" চিহ্ন থাকবে।

## Automatic Design প্রবাহ
```
verified team + tournament (published roster)
        +
template + color style (ইউজারের বাছাই)
        │
        ▼
Data Binding: spec-এ নাম/লোগো বসানো, $palette রঙ প্রয়োগ
        │
        ▼
ব্যাকগ্রাউন্ড: procedural (ডিফল্ট)  ──অথবা──  AI ব্যাকগ্রাউন্ড (generate-background)
        │
        ▼
Renderer (Canvas → Bitmap): হুবহু লেখা + লোগো + layer
        │
        ▼
প্রিভিউ ─► Export PNG/JPG ─► Gallery / Share / Storage (artworks)
```

## AI ব্যাকগ্রাউন্ড (Phase 5)
- Edge Function `generate-background` ইউজারের অনুরোধ নিয়ে Image Generation API ডাকে। API key শুধু Supabase Secrets-এ।
- ইনপুট: থিম (যেমন আগুন, নিয়ন, শহর), রঙ, aspect ratio। **নাম বা প্লেয়ারের তথ্য নয়।**
- Prompt-এর সাথে স্থায়ী নিয়ম: "কোনো লেখা, অক্ষর, লোগো বা গেমের ক্যারেক্টার নয়"।
- Template-এর "safe zone" (যেখানে লেখা বসবে) ফাঁকা বা অন্ধকারাচ্ছন্ন রাখতে বলা হবে, যাতে লেখা পড়া যায়।
- ফল আসার পর moderation যাচাই। ছবিতে লেখা ঢুকে গেছে বলে সন্দেহ হলে একবার আবার চেষ্টা (ঐচ্ছিক)।
- ব্যর্থ হলে বা quota শেষ হলে procedural ব্যাকগ্রাউন্ডে ফিরে যাওয়া, ইউজারের কাজ আটকে না থাকে।
- ইউজার নিজে লেখা প্রম্পট দিতে পারলে সেটা sanitize ও moderation করতে হবে।
- Provider এখনো ঠিক হয়নি। Provider-নিরপেক্ষ interface রাখা হবে।

## Procedural ব্যাকগ্রাউন্ড (ডিফল্ট, কোনো AI খরচ নেই)
Gradient, জ্যামিতিক প্যাটার্ন, আলোর রেখা, noise, vignette ইত্যাদি Renderer নিজেই আঁকে। অফলাইনে চলে, বিনামূল্যে, প্রতিবার একই ফল।

## Custom Design
- Layer তালিকা, টেনে সরানো, আকার বদল, লেখা সম্পাদনা, ফন্ট, রং, লোগো/ছবি যোগ, ব্যাকগ্রাউন্ড বদল (নিজের ছবি, procedural বা AI)।
- ইউজার চাইলে লেখা layer verified ডেটার সাথে bind করতে পারে (যেমন "Player 1") বা সম্পূর্ণ নিজের লেখা বসাতে পারে।
- Undo/Redo spec-এর পরিবর্তনের stack দিয়ে।
- Room-এ অটো-সেভ (অফলাইন), সুযোগ পেলে Supabase `projects`-এ সিঙ্ক।
- Custom Design-ও **একই Renderer** ব্যবহার করে, তাই লেখার নিয়ম একই।

## Export (high quality)
- ফরম্যাট: PNG (ডিফল্ট), JPG (quality বাছাই)।
- আকার: ১০৮০×১৩৫০ (ডিফল্ট), ১০৮০×১০৮০, ১০৮০×১৯২০। প্রিমিয়ামে ২× রেজোলিউশন।
- Android MediaStore দিয়ে Gallery-তে সেভ, ShareSheet দিয়ে WhatsApp/Facebook/Discord-এ শেয়ার।
- ফ্রি ইউজারে watermark থাকবে কিনা আপনার ব্যবসার সিদ্ধান্ত।
- `generated_artworks`-এ তখনকার verified ডেটার `data_snapshot` সংরক্ষণ হয়, তাই পরে roster বদলালেও পুরোনো artwork-এর উৎস জানা থাকে।

## Renderer কোথায়: সিদ্ধান্ত
**On-device (Android Canvas)।** কারণ: লাইভ প্রিভিউ দ্রুত, অফলাইনে চলে, সার্ভার খরচ নেই। এর কোড থাকবে `android/core/renderer/`। Top-level `renderer/` ফোল্ডারে থাকবে Spec-এর JSON Schema ও নমুনা template, যা ভবিষ্যতে ক্লাউড renderer বানালেও কাজে লাগবে।

## ফন্ট ও অ্যাসেট
- শুধু ওপেন লাইসেন্সের ফন্ট (Google Fonts / OFL), প্রতিটার লাইসেন্স `docs/`-এ নথিভুক্ত।
- **Free Fire / Garena-র অফিসিয়াল লোগো, ক্যারেক্টার, আর্ট অ্যাপে বান্ডল হবে না।** AI-কেও এসব আঁকতে বলা হবে না। টিমের লোগো Admin আপলোড করবে।

## পরীক্ষা
- Spec parser, data binding, text fitting, glyph fallback-এর unit test।
- "Golden image" test: নির্দিষ্ট spec ও ডেটা দিয়ে আঁকলে সবসময় একই ছবি আসছে কিনা, CI-তে যাচাই।
- কঠিন নামের নমুনা (খুব লম্বা নাম, বিশেষ চিহ্ন, ইমোজি) দিয়ে আলাদা test।
