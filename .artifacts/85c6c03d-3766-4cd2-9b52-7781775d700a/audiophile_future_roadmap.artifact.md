# 🚀 Future Roadmap & Room for Improvement: Sonixa

While Sonixa is already an exceptional audiophile player, here are strategic, high-value improvements that could elevate the experience to legendary status:

---

## 1. ReplayGain & Loudness Normalization (Shipped in v2.4.0 ✅)
- **Status**: Implemented in v2.4.0. Parses `REPLAYGAIN_TRACK_GAIN` and `REPLAYGAIN_ALBUM_GAIN` tags and applies automatic gain compensation.

## 2. Dedicated Folder Tree Explorer
- **The Challenge**: While folder filtering exists, a direct hierarchical folder tree browser allows users who organize music into custom directory structures (e.g., `Artist/Album/Disc 1/`) to navigate folders instantly.
- **The Solution**: Add a dedicated Folder Tree view under the Library section supporting directory nesting and direct folder playback.

## 3. USB DAC Direct Hardware Volume Control
- **The Challenge**: External USB dongle DACs (such as FiiO, iBasso, or AudioQuest DragonFly) benefit immensely from bypassing Android's software mixer in favor of direct hardware volume steps.
- **The Solution**: Integrate Android USB Audio Peripheral APIs to route volume commands straight to the external DAC chip.

## 4. Customizable Now Playing Gestures
- **The Challenge**: Power users love quick shortcuts.
- **The Solution**: Allow users to customize double-tap or long-press gestures on the Now Playing album art (e.g., double-tap to favorite, swipe up to open lyrics, swipe down to minimize).

## 5. Synchronized Bilingual / Romanized Lyrics (Shipped in v2.4.0 ✅)
- **Status**: Implemented in v2.4.0. Enhanced `.lrc` parser supports dual-line lyrics (primary language + translation sub-lines).
