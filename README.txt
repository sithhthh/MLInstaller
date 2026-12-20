ML Installer v2.0
=================

Architecture (Clean Architecture + MVVM, manual DI)
---------------------------------------------------
core/     constants and small pure helpers
domain/   business logic, no Android: models, ports (AssetSource, FileSink,
          AccessChecker), InstallFilesUseCase, ProgressTracker
data/     adapters: AndroidAssetSource, DirectFileSink, ShizukuFileSink,
          ShizukuShell, ShizukuGateway, AndroidAccessChecker
ui/       MainViewModel (state + events), MainScreen (Jetpack Compose,
          stateless), Theme (design tokens)
AppGraph  the only place that creates concrete classes
MainActivity  thin shell: permissions and settings screens

Tests: app/src/test  (JUnit4 + coroutines-test, run with: gradle testDebugUnitTest)

Model files (put them here, do not forget):
  app/src/main/assets/com.mobile.legends/files/dragon2017/assets/Document/android/
      Document.unity3d
      _load_res.bytes

Build: push to GitHub -> Actions -> artifact "ML-Installer-apk".
