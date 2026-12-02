@echo off
setlocal
where gradle >nul 2>nul
if errorlevel 1 (
  echo Khong tim thay Gradle trong PATH.
  echo Hay cai Gradle 8.7 va JDK 17, hoac mo project bang Android Studio.
  pause
  exit /b 1
)
echo Tao Gradle Wrapper 8.7...
gradle wrapper --gradle-version 8.7
if errorlevel 1 exit /b 1
echo Dang build APK...
call gradlew.bat assembleDebug
if errorlevel 1 exit /b 1
echo.
echo APK: app\build\outputs\apk\debug\app-debug.apk
pause
