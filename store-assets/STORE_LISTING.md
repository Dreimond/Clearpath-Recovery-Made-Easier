# ClearPath — Google Play Store Submission Asset Library

All graphic assets in this folder are sized to exact **Google Play Console** specifications (32-bit PNG, under file-size limits, zero device bezels, zero policy-violating badges).

---

## 1. Visual Assets Included

| File | Play Console Slot | Exact Size | Notes |
| :--- | :--- | :--- | :--- |
| `icon_512x512.png` | **App icon** | `512 × 512 px` | Exact match to ClearPath's installed launcher icon (Play adds rounding automatically) |
| `feature_graphic_1024x500.png` | **Feature graphic** | `1024 × 500 px` | Forest-teal & dawn sunrise banner with ClearPath logo and tagline |
| `screenshots/phone/01_meetings_finder.png` | **Phone screenshot 1** | `1080 × 1920 px` | A.A. & N.A. meeting finder with filters, distance, and list/map toggle |
| `screenshots/phone/02_my_recovery_hub.png` | **Phone screenshot 2** | `1080 × 1920 px` | Private on-device sobriety counter, milestones, sponsor quick-dial & reflections |
| `screenshots/phone/03_resources_247_help.png` | **Phone screenshot 3** | `1080 × 1920 px` | 24/7 crisis hotlines (988, SAMHSA) & A.A. / N.A. literature |
| `screenshots/phone/04_newcomer_guide.png` | **Phone screenshot 4** | `1080 × 1920 px` | First-meeting welcome guide, 4-4-6 breathing tool, FAQs & glossary |
| `screenshots/tablet/01_tablet_meetings_and_recovery.png` | **7-inch & 10-inch tablet 1** | `1920 × 1200 px` | Dual-view showcase of Meetings & My Recovery |
| `screenshots/tablet/02_tablet_resources_and_guide.png` | **7-inch & 10-inch tablet 2** | `1920 × 1200 px` | Dual-view showcase of 24/7 Resources & Newcomer Guide |

---

## 2. Store Listing Metadata

- **Package Name (Application ID):** `com.aistudio.clearpath.mrxkqv`
- **App Name (max 30 chars):** `ClearPath: AA & NA Meetings` *(27 chars — or `ClearPath`)*
- **Short Description (max 80 chars):**
  `Find A.A. & N.A. meetings, track recovery privately, and reach 24/7 support.` *(76 chars)*
- **Category:** `Health & Fitness`
- **Contact Email:** `christopherburkett@gmail.com`
- **Privacy Policy HTML File:** `docs/privacy-policy.html` *(host via GitHub Pages `/docs` folder)*

### Full Description
```text
ClearPath is a calm, private, ad-free companion for finding Alcoholics Anonymous (A.A.) and Narcotics Anonymous (N.A.) meetings, tracking your recovery milestones on your own device, and reaching 24/7 crisis support whenever you need it.

No account, no sign-in, and no ads—just reliable recovery tools built with anonymity in mind.

FIND A.A. & N.A. MEETINGS
• Switch between A.A. and N.A. meetings with one tap.
• Browse 30 built-in regional and 24/7 online directories, or connect a custom TSML or BMLT JSON feed.
• Tap Locate / Near Me to sort nearby A.A. meetings by distance or run a live worldwide GPS search for nearby N.A. meetings.
• Explore meetings in List view or on an interactive OpenStreetMap map with one-tap directions, calendar reminders, and online video join links.
• Filter by day of week, Starting Soon, Time of Day, In-Person or Online, Wheelchair Accessible, Newcomer, Open/Closed, Big Book, Basic Text, Just for Today, Step Study, Women, Men, LGBTQ+, and Spanish.

PRIVATE "MY RECOVERY" HUB (ON-DEVICE ONLY)
• Track your days sober with an optional sobriety start date, progress ring, and milestone medallions.
• Make a daily "Just for Today" check-in.
• Save your sponsor and trusted support contacts for one-tap calling or texting—pinned right at the top of the 24/7 Help sheet.
• Record private daily mood, gratitude, and reflection entries stored strictly on your phone.

24/7 CRISIS HELP & RECOVERY RESOURCES
• One-tap access to 988 Suicide & Crisis Lifeline, SAMHSA National Helpline, Crisis Text Line, Never Use Alone, and Narcotics Anonymous / Alcoholics Anonymous resources.
• Direct links to official A.A. and N.A. literature, pamphlets, daily readings, and evidence-based addiction recovery guides.

NEWCOMER GUIDE & GROUNDING TOOLS
• Clear, welcoming answers to common first-meeting questions.
• Guided 4-4-6 breathing exercise to ease pre-meeting nerves or ride out an urge.
• Complete A.A. and N.A. meeting format glossary, the Serenity Prayer, and the Twelve Steps.

BUILT FOR PRIVACY
• No accounts, no tracking SDKs, and no advertisements.
• Your sobriety date, reflections, contacts, and saved meetings stay strictly on your device and can be erased anytime from Settings.
• Optional location access is used only in the moment when you tap Locate / Near Me.

MEDICAL & FELLOWSHIP NOTICE
ClearPath provides public peer-support meeting listings and informational resources only and does not offer medical advice, diagnosis, or treatment. Sudden withdrawal from heavy alcohol or sedative use can be life-threatening; in any medical emergency or suspected overdose, call 911 immediately. ClearPath is an independent app and is not affiliated with or endorsed by Alcoholics Anonymous World Services, Inc. (AAWS) or Narcotics Anonymous World Services, Inc. (NAWS).
```

### Release Notes (Version 1.0)
```text
Welcome to ClearPath 1.0!
• Live A.A. & N.A. meeting finder with list and interactive map views
• Private on-device sobriety counter, sponsor quick-dial, and daily reflections
• 24/7 confidential crisis helplines, A.A. & N.A. literature, and newcomer guide
• Ad-free, anonymous, and requires no sign-in
```

---

## 3. Optional Google Play Tip Products (`billing-ktx:8.3.0`)

| Product ID | Name | Description | Suggested Price |
| :--- | :--- | :--- | :--- |
| `clearpath_tip_coffee` | Warm Coffee | A small thank-you cup | `$3.00` |
| `clearpath_tip_supporter` | Kind Supporter | Helps fund monthly updates | `$5.00` |
| `clearpath_tip_builder` | Keep It Growing | Supports new features & feeds | `$10.00` |
| `clearpath_tip_champion` | Sustaining Gift | Powers long-term maintenance | `$25.00` |
