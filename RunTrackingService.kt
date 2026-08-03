name: Build APKs

on:
  push:
    branches: [ main ]
  workflow_dispatch: {}

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'

      - name: Set up Gradle
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.9'

      - name: Build debug APKs (mobile + wear)
        run: gradle assembleDebug

      - name: Upload mobile APK
        uses: actions/upload-artifact@v4
        with:
          name: runcoach-mobile-apk
          path: mobile/build/outputs/apk/debug/*.apk

      - name: Upload wear APK
        uses: actions/upload-artifact@v4
        with:
          name: runcoach-wear-apk
          path: wear/build/outputs/apk/debug/*.apk
