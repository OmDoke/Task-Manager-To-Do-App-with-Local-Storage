@echo off
echo Creating 'Do' Portable Application...
echo Ensure Maven build is complete (target/do-app-1.0-SNAPSHOT-shaded.jar exists).
echo ---------------------------------------------------------------------------

:: Using 'app-image' type avoids the need for WiX Toolset
jpackage --input target --name Do --main-jar do-app-1.0-SNAPSHOT-shaded.jar --main-class com.doapp.Launcher --type app-image --dest release

echo ---------------------------------------------------------------------------
if %errorlevel% neq 0 (
    echo Error creating app. Ensure JDK 17+ is installed.
) else (
    echo Portable app created successfully in 'release/Do' folder.
    echo you can Zip the 'Do' folder inside 'release' and share it!
)
pause
