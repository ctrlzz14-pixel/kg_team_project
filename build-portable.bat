@echo off
rem Сборка портативного приложения. Нужны JDK 17 или новее и Maven.
call mvn clean package || goto :error
if exist dist rmdir /s /q dist
mkdir target\app
copy target\cgvsu.jar target\app\ || goto :error
jpackage --type app-image --name Simple3DViewer --input target\app --main-jar cgvsu.jar --main-class com.cgvsu.Main --dest dist || goto :error
echo Ready: dist\Simple3DViewer\Simple3DViewer.exe
exit /b 0
:error
echo Build failed
exit /b 1
