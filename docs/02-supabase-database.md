# ০২. Supabase ডাটাবেস আর্কিটেকচার (সংশোধিত, v2)

## মূল নিয়ম
- প্রতিটা টেবিলে **RLS (Row Level Security)** চালু।
- `service_role` key কখনো অ্যাপে বা GitHub repo-তে নয়, শুধু Edge Function-এ।
- সব বদল `supabase/migrations/` এ SQL ফাইল হিসেবে (`YYYYMMDDHHMMSS_description.sql`)। ড্যাশবোর্ডে হাতে বদলানো নিষেধ।
- আগের ভার্সনের `matches`, `match_screenshots`, `match_results`, `tournament_teams` টেবিল **বাদ**। Match result এখন ভার্সন ১-এর অংশ নয়।

## Enum (নির্দিষ্ট মানের তালিকা)
| নাম | মান |
|---|---|
| `user_role` | `user`, `admin` |
| `tournament_status` | `draft`, `published`, `archived` |
| `analysis_status` | `queued`, `running`, `succeeded`, `failed` |
| `verification_status` | `pending` (AI পড়েছে, কোনো flag নেই), `needs_review` (flag আছে), `verified`, `rejected` |
| `data_source` | `ai`, `manual` |
| `design_kind` | `automatic`, `custom` |

## টেবিল তালিকা

### ইউজার ও পেমেন্ট
| টেবিল | মূল কলাম | কাজ |
|---|---|---|
| `profiles` | `id` (= auth.users.id), `display_name`, `avatar_path`, `role`, `is_premium`, `created_at` | প্রোফাইল। `role` ইউজার নিজে বদলাতে পারবে না |
| `subscriptions` | `id`, `user_id`, `product_id`, `purchase_token_hash`, `status`, `expires_at`, `verified_at` | সার্ভারে যাচাই করা কেনাকাটা, শুধু Edge Function লেখে |
| `usage_quotas` | `user_id`, `period_start`, `ai_analyses_used`, `ai_backgrounds_used`, `exports_used` | সীমা গোনা |

### টুর্নামেন্ট ও screenshot
| টেবিল | মূল কলাম | কাজ |
|---|---|---|
| `tournaments` | `id`, `created_by`, `name`, `slug`, `description`, `organizer_name`, `mode` (solo/duo/squad), `starts_at`, `status`, `banner_path`, `logo_path`, `published_at`, `created_at` | টুর্নামেন্ট |
| `tournament_screenshots` | `id`, `tournament_id`, `uploaded_by`, `storage_path`, `sha256`, `width`, `height`, `created_at` | Admin-এর আপলোড করা screenshot |

### AI বিশ্লেষণ
| টেবিল | মূল কলাম | কাজ |
|---|---|---|
| `analysis_runs` | `id`, `tournament_id`, `requested_by`, `status`, `model`, `prompt_version`, `schema_version`, `raw_result` (jsonb, অপরিবর্তনীয়), `warnings` (jsonb), `error_message`, `created_at`, `finished_at` | একবার বিশ্লেষণ চালানোর রেকর্ড (সব screenshot একসাথে) |
| `analysis_run_screenshots` | `run_id`, `screenshot_id`, `image_index` | কোন run-এ কোন screenshot, কোন ক্রমে |

`raw_result` একবার লেখা হলে আর বদলায় না। AI আসলে কী বলেছিল তার প্রমাণ থাকে।

### Roster (টিম ও প্লেয়ার)
| টেবিল | মূল কলাম | কাজ |
|---|---|---|
| `teams` | `id`, `tournament_id`, `name`, `ai_original_name`, `logo_path`, `display_order`, `source`, `verification_status`, `ai_confidence`, `flags` (text[]), `evidence_screenshot_id`, `evidence_hint`, `analysis_run_id`, `created_at`, `updated_at` | টিম। `name` হুবহু যেভাবে দেখাতে হবে। `ai_original_name` AI যা পড়েছিল |
| `players` | `id`, `team_id`, `ign`, `ai_original_name`, `position`, `source`, `verification_status`, `ai_confidence`, `flags` (text[]), `evidence_screenshot_id`, `evidence_hint`, `created_at`, `updated_at` | প্লেয়ার। `ign` হুবহু ইন-গেম নাম (বিশেষ চিহ্ন সহ) |
| `roster_audit_log` | `id`, `tournament_id`, `entity_type`, `entity_id`, `action`, `old_value`, `new_value`, `actor_id`, `created_at` | কে কী বদলেছে (trigger নিজে লেখে) |
| `roster_reports` | `id`, `tournament_id`, `team_id`, `player_id` (nullable), `reporter_id`, `reason`, `details`, `status`, `created_at` | User-র "ভুল নাম/সরানোর অনুরোধ" রিপোর্ট |

প্লেয়ারের সংখ্যা জোর করে ৪ ধরা হবে না। Squad-এ সাধারণত ৪, তবে substitute থাকতে পারে। কম বা বেশি হলে flag বসবে, বাধা নয়।

### ডিজাইন ও artwork
| টেবিল | মূল কলাম | কাজ |
|---|---|---|
| `artwork_templates` | `id`, `name`, `category`, `min_players`, `max_players`, `aspect_ratio`, `is_premium`, `preview_path`, `spec` (jsonb), `spec_version`, `is_active` | টেমপ্লেট |
| `color_styles` | `id`, `name`, `palette` (jsonb), `is_premium`, `is_active` | রঙের স্টাইল (primary, secondary, accent, background, text) |
| `projects` | `id`, `owner_id`, `tournament_id` (set null), `team_id` (set null), `kind`, `template_id`, `color_style_id`, `name`, `spec` (jsonb), `data_snapshot` (jsonb), `thumbnail_path`, `updated_at` | ইউজারের ডিজাইন প্রজেক্ট। `data_snapshot` এ তখনকার verified ডেটা থাকে, তাই টিম পরে মুছে গেলেও প্রজেক্ট ভাঙে না |
| `background_generations` | `id`, `owner_id`, `project_id`, `status`, `provider`, `model`, `params` (jsonb), `storage_path`, `moderation_status`, `error_message`, `created_at` | AI-তৈরি ব্যাকগ্রাউন্ড (লেখা-বিহীন ছবি) |
| `generated_artworks` | `id`, `owner_id`, `project_id`, `team_id` (set null), `background_generation_id` (nullable), `storage_path`, `format` (png/jpg), `width`, `height`, `data_snapshot` (jsonb), `created_at` | চূড়ান্ত export করা artwork |

## সম্পর্ক
```
auth.users ─ profiles

tournaments ─┬─ tournament_screenshots
             ├─ analysis_runs ─ analysis_run_screenshots ─► tournament_screenshots
             ├─ teams ─ players          (verification_status, flags, evidence)
             ├─ roster_audit_log
             └─ roster_reports

artwork_templates ─┐
color_styles ──────┼─► projects ─┬─ background_generations
tournaments/teams ─┘             └─ generated_artworks
```

## Publish-এর নিয়ম (সার্ভারে, SQL function `publish_tournament`)
Publish তখনই সফল হবে যখন:
- টুর্নামেন্টে অন্তত একটা টিম আছে;
- প্রতিটা টিম ও প্লেয়ারের `verification_status` হয় `verified` অথবা `rejected` (`pending` ও `needs_review` থাকলে ব্যর্থ);
- কোনো খালি নাম নেই।

`rejected` সারি user-দের কাছে কখনো দেখা যায় না। অ্যাপের বাইরে থেকে সরাসরি `status = published` করার চেষ্টাও RLS ও trigger আটকাবে।

## RLS নীতি
`is_admin()` একটা ছোট সুরক্ষিত function: `profiles.role = 'admin'` কিনা দেখে।

| টেবিল | কে পড়তে পারবে | কে লিখতে পারবে |
|---|---|---|
| `profiles` | নিজেরটা | নিজেরটা, কিন্তু `role` ও `is_premium` বাদে |
| `tournaments` | `published` হলে সবাই, নয়তো মালিক-admin | মালিক-admin (`is_admin()` এবং `created_by = auth.uid()`) |
| `tournament_screenshots`, `analysis_runs`, `analysis_run_screenshots` | শুধু মালিক-admin | `analysis_runs` শুধু Edge Function; screenshot মালিক-admin |
| `teams`, `players` | টুর্নামেন্ট `published` **এবং** সারি `verified` হলে সবাই, নয়তো মালিক-admin | মালিক-admin |
| `roster_audit_log` | মালিক-admin | কেউ সরাসরি নয় (trigger) |
| `roster_reports` | রিপোর্টকারী নিজেরটা, মালিক-admin | যেকোনো লগইন করা ইউজার নিজের রিপোর্ট যোগ করতে পারবে |
| `artwork_templates`, `color_styles` | সব লগইন ইউজার (প্রিমিয়ামের পুরো `spec`/`palette` শুধু প্রিমিয়াম ইউজার) | কেউ নয় (migration/seed) |
| `projects`, `background_generations`, `generated_artworks` | শুধু মালিক | শুধু মালিক (`background_generations` শুধু Edge Function) |
| `subscriptions`, `usage_quotas` | নিজেরটা | কেউ নয় (Edge Function) |

## Storage Buckets
| Bucket | ধরন | পাথ | নিয়ম |
|---|---|---|---|
| `tournament-screenshots` | private | `{admin_id}/{tournament_id}/{uuid}.jpg` | শুধু মালিক-admin। সাইজ ও MIME সীমা |
| `team-logos` | private | `{tournament_id}/{team_id}.png` | মালিক-admin লেখে। পড়া যাবে যদি টুর্নামেন্ট published ও টিম verified। দেখাতে signed URL |
| `ai-backgrounds` | private | `{user_id}/{project_id}/{uuid}.png` | শুধু মালিক |
| `artworks` | private | `{user_id}/{project_id}/{uuid}.png` | শুধু মালিক |
| `template-assets` | public read | `{template_id}/...` | লেখা শুধু migration/admin tooling |

## Edge Functions (`supabase/functions/`)
| ফাংশন | কাজ |
|---|---|
| `analyze-screenshots` | ২–৩টা screenshot একসাথে AI দিয়ে পড়া, validation, flag, `teams`/`players` খসড়া তৈরি (০৩ দেখুন) |
| `generate-background` | লেখা-বিহীন AI ব্যাকগ্রাউন্ড তৈরি, moderation, quota যাচাই (০৪ দেখুন) |
| `verify-purchase` | Google Play কেনাকাটা সার্ভারে যাচাই |
| `delete-account` | ইউজারের সব ডেটা মোছা (Play Store-এর নিয়ম) |

## Postgres function (RPC)
`is_admin()`, `publish_tournament(id)`, `unpublish_tournament(id)`, `merge_teams(from_id, to_id)`।

## Seed ডেটা (`supabase/seed/`)
শুধু ডিফল্ট `artwork_templates` ও `color_styles`। নকল টুর্নামেন্ট, টিম বা প্লেয়ার থাকবে না।

## পরিবেশ
দুটো আলাদা Supabase প্রজেক্ট: `ff-studio-dev` ও `ff-studio-prod`। Migration GitHub Actions দিয়ে নিজে প্রয়োগ হবে।
