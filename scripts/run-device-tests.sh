#!/usr/bin/env bash
set -euo pipefail
# Use exactly the APK pair assembled together, with no Gradle rebuild after installation.
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
# Full regression suite includes history/collection SQLite/UI and native recording cases; individual 90s and aggregate 600s gates stay unchanged.
timeout 600 adb shell am instrument -r -w -e timeout_msec 90000 -e notClass com.youplayertube.app.UpgradePersistenceTest,com.youplayertube.app.BrowserUpgradeTest com.youplayertube.app.test/androidx.test.runner.AndroidJUnitRunner | tee device-tests.txt
python scripts/instrumentation-report.py device-tests.txt app/build/outputs/androidTest-results/connected/TEST-device.xml
