# NSFW Detector for Android

[![](https://jitpack.io/v/taibanihuzefa/nsfw-detector-android.svg)](https://jitpack.io/#taibanihuzefa/nsfw-detector-android)
[![API](https://img.shields.io/badge/API-21%2B-brightgreen.svg)](https://android-arsenal.com/api?level=21)
[![Kotlin](https://img.shields.io/badge/kotlin-1.9.22-blue.svg)](https://kotlinlang.org)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

On-device NSFW image detection for Android using **ML Kit Custom Image Labeling**.  
No Firebase setup required. No internet needed. Fully private — runs 100% on-device.

---

## Setup

### Step 1 — Add JitPack to your root `settings.gradle`
```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }  // ← add this
    }
}
```

### Step 2 — Add the dependency in `app/build.gradle`
```groovy
dependencies {
    implementation 'com.github.taibanihuzefa:nsfw-detector-android:1.0.0'
}
```

### Step 3 — Sync and use

```kotlin
import com.nipunru.nsfwdetector.NSFWDetector

// Check a bitmap
NSFWDetector.isNSFW(bitmap, confidenceThreshold = 0.75f) { isNSFW, confidence, bitmap ->
    if (isNSFW) {
        // Block — explicit content detected
        Log.d("NSFW", "Blocked at ${(confidence * 100).toInt()}%")
    } else {
        // Safe — proceed
        Log.d("NSFW", "Safe at ${(confidence * 100).toInt()}%")
    }
}

// Free resources when done (call in onDestroy)
NSFWDetector.close()
```

---

## Threshold Guide

| Threshold | Behaviour |
|-----------|-----------|
| `0.60` | Strict — blocks swimwear/lingerie too |
| `0.75` | Recommended — blocks fully explicit only |
| `0.85` | Lenient — only blocks very explicit content |

---

## How it works

The library bundles a TFLite model (`NSFW.tflite`) trained to classify images as:
- `nude` — explicit/NSFW content
- `nonnude` — safe content

ML Kit runs inference on-device. No data ever leaves the device.

---

## Migration from Firebase ML Vision

| Old (broken) | New (this library) |
|---|---|
| `firebase-ml-vision:24.0.1` | `mlkit:image-labeling-custom:17.0.2` |
| `firebase-ml-vision-automl:18.0.3` | Included in ML Kit |
| `firebase-ml-model-interpreter:22.0.4` | Removed |
| Duplicate class build errors | Fixed |

---

## Requirements
- minSdk **21+**
- No `google-services.json` required
- No Firebase project needed

---

## License
[MIT](LICENSE) © taibanihuzefa
