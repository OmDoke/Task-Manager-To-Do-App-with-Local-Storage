@echo off
if not exist "target\do-app-1.0-SNAPSHOT-shaded.jar" (
    echo Build not found. Running build...
    call build.bat
)

echo Starting Do...
java -jar target\do-app-1.0-SNAPSHOT-shaded.jar
