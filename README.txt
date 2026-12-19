ML Installer - Drone View
=========================

រចនាសម្ព័ន្ធឯកសារម៉ូដ (ដាក់ក្នុង assets)៖
  app/src/main/assets/com.mobile.legends/files/dragon2017/assets/Document/android/
      Document.unity3d
      _load_res.bytes

Build៖
  1. Push ទៅ GitHub (រួមទាំងថត .github)
       cd ~/MLInstaller && git add -A && git commit -m "update" && git push
  2. ផ្ទាំង Actions -> ទាញ artifact "ML-Installer-apk" -> ដំឡើង app-debug.apk

ប្រើ៖
  Android 11+ (រួមទាំង 13/14):
    - ដំឡើង Shizuku ហើយ Start (Wireless debugging)
    - បិទហ្គេមឲ្យអស់ -> បើកកម្មវិធី -> ចុច Drone View -> អនុញ្ញាត Shizuku
  Android 10 ចុះក្រោម:
    - ចុច Drone View -> អនុញ្ញាតសិទ្ធិឯកសារ
