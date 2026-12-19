ML Installer - Drone View
=========================

1. ដាក់ឯកសារម៉ូដរបស់អ្នកក្នុងថតនេះ (ពន្លាពី camera_1_5x.zip)៖

   app/src/main/assets/com.mobile.legends/files/dragon2017/assets/Document/android/
       Document.unity3d
       _load_res.bytes

2. Upload ទាំងអស់ (រួមទាំងថត .github) ទៅ GitHub។
   ក្នុង Termux៖
       cd ~/MLInstaller
       git add -A
       git commit -m "update"
       git push

3. GitHub Actions នឹង build APK ស្វ័យប្រវត្តិ (ផ្ទាំង Actions)
   ទាញ artifact "ML-Installer-apk" រួចដំឡើង app-debug.apk

4. បើកកម្មវិធី ចុច Drone View ជ្រើសថត Android/data (លើកដំបូង)។
   បិទហ្គេមឲ្យអស់មុនចុច។
