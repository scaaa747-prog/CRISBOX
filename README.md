# 🎬 CRISBOX - Movie Streaming Android App

CRISBOX is a modern, high-performance Movie Streaming Android application powered by Google Media3 ExoPlayer, Glide, Retrofit, and automated CI/CD via GitHub Actions.

---

## ✨ Features
- 🔥 **Hero Spotlight Banner:** Featured blockbuster movie banner with 1-click instant playback.
- 🍿 **Categorized Movie Rows:** Trending, Action & Adventure, Sci-Fi & Fantasy, with smooth horizontal scroll.
- ⚡ **ExoPlayer (Media3) Engine:** Hardware-accelerated streaming support for MP4, HLS (m3u8), and DASH video streams with custom UI.
- 🎨 **Sleek Netflix-Style Dark UI:** Built with Material 3 components and high contrast typography.
- 🤖 **Automated GitHub Actions CI/CD:** Auto-compiles and releases APK on every Git push!

---

## 🚀 GitHub Actions Auto-Build Setup

Whenever you push code to GitHub:
1. GitHub Actions automatically starts the `Build Android APK` workflow.
2. It sets up JDK 17, compiles the Kotlin project, and generates `CRISBOX-Debug-APK`.
3. You can download the compiled `.apk` directly from GitHub Actions **Artifacts** or **Releases** tab on your phone!

---

## 🛠️ Local Build Instructions
```bash
# Clone the repository
git clone https://github.com/your-username/CRISBOX.git
cd CRISBOX

# Build debug APK
./gradlew assembleDebug
```
