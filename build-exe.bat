@echo off
rem Membuat dist\SIAKAD\SIAKAD.exe. Butuh JDK 17+ dan Maven di PATH.
cd /d "%~dp0"
call mvn -q clean package || goto gagal
if exist dist rmdir /s /q dist
jpackage --type app-image --name SIAKAD --app-version 2.0.0 --icon packaging\siakad.ico ^
  --input target\app --main-jar siakad.jar --main-class id.ac.unhasy.siakad.App --dest dist || goto gagal
copy db.properties.example dist\SIAKAD\db.properties >nul
echo.
echo Selesai: dist\SIAKAD\SIAKAD.exe
pause
exit /b 0
:gagal
echo Build gagal. Periksa pesan di atas.
pause
exit /b 1
