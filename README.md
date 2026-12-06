# LibertiesEvents
## Map Setup

The map uses the Maps SDK for Android. This is what I did to make it work:
1. Enabled Maps SDK for Android in my Google Cloud Project and created an API key
2. Ran .\gradlew.bat signingReport from the project folder. Used the debug SHA-1 and package name com.example.libertiesevents to restrict my key to my Android build. Restricted its access to Maps SDK for Android also.
3. Add LIBERTIES_MAPS_API_KEY = YOUR_KEY_HERE to  %USERPROFILE%\.gradle\gradle.properties and replace YOUR_KEY_HERE with your actual generated key. This file needs to stay outside the repository.
4. Once added sync gradle, run an emulator that has Google Play services, and click on Open Map
