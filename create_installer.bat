@echo off
echo Creating 'Do' Application Installer...
echo Ensure Maven build is complete (target/do-app-1.0-SNAPSHOT-shaded.jar exists).
echo ---------------------------------------------------------------------------

jpackage --input target --name Do --main-jar do-app-1.0-SNAPSHOT-shaded.jar --main-class com.doapp.Launcher --type exe --dest release --win-dir-chooser --win-menu --win-shortcut --description "Offline Task Manager" --vendor "Do App"

echo ---------------------------------------------------------------------------
if %errorlevel% neq 0 (
    echo Error creating installer. Ensure JDK 17+ is installed and jpackage is in PATH.
) else (
    echo Installer created successfully in 'release' folder.
)
pause
