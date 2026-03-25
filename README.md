#  Face Detection Gallery App (Jetpack Compose + ML Kit)

A modern Android gallery application that loads images from the device and detects faces using on-device machine learning. Built with **Jetpack Compose**, **MVVM architecture**, and background processing for a smooth and efficient user experience.

---

##  Features

*  Load all images from device storage (MediaStore)
*  Detect faces using ML Kit (on-device)
*  Show face badge on images containing faces
*  Detail screen with face bounding overlays (circles)
*  Fast performance using caching
*  Background face detection using WorkManager
*  Toggle to filter only images with faces
*  Runtime permission handling (Android 10–14+)

---

##  Architecture

The app follows **MVVM (Model–View–ViewModel)** with a clean separation of concerns.

```
UI (Jetpack Compose)
   ↓
ViewModel (State + Logic)
   ↓
Repository (Data handling)
   ↓
Data Sources:
   - MediaStore (device images)
   - ML Kit (face detection)
   - Local Cache (SharedPreferences)
   ↓
Background Processing:
   - WorkManager
```

---

##  Project Structure

```
com.example.logic
│
├── data
│   ├── repository
│   │   └── GalleryRepository.kt
│   ├── local
│   │   └── FaceCacheManager.kt
│
├── domain
│   └── model
│       └── ImageItem.kt
│
├── ui
│   ├── screens
│   │   ├── home
│   │   │   ├── HomeScreen.kt
│   │   │   └── GalleryViewModel.kt
│   │   └── detail
│   │       └── DetailScreen.kt
│
├── worker
│   └── FaceDetectionWorker.kt
│
├── util
│   └── FaceDetectorHelper.kt
│
├── navigation
│   └── AppNavHost.kt
│
└── MainActivity.kt
```

---

## Tech Stack

* **Kotlin**
* **Jetpack Compose**
* **MVVM Architecture**
* **ML Kit (Face Detection)**
* **WorkManager**
* **Coil (Image Loading)**
* **Accompanist Permissions**
* **MediaStore API**

---

##  Performance Optimizations

* Lazy loading with `LazyVerticalGrid`
* Background face detection using WorkManager
* Image caching using Coil
* Face detection results cached locally
* Avoids blocking main thread

---

##  Known Limitations

* Face detection can be slow on very large images
* SharedPreferences cache is not ideal for large datasets
* No face recognition (only detection)
* WorkManager execution is not guaranteed to be immediate
* Android 13+ may restrict image access based on user selection

---

## Future Improvements

* Replace SharedPreferences with Room Database
* Add Paging 3 for large image datasets
* Implement face clustering (same person grouping)
* Add image albums/folders support
* Improve UI animations and transitions

---


## Setup Instructions

1. Clone the repository
2. Open in Android Studio
3. Run on a real device (recommended)
4. Grant storage/media permissions

---

## Key Learnings

* Handling large datasets efficiently in Android
* Integrating ML Kit with Jetpack Compose
* Background processing with WorkManager
* Building scalable MVVM architecture

---

##  Author

**Rajat Dashore**

 If you like this project

Give it a ⭐ on GitHub and feel free to contribute!
