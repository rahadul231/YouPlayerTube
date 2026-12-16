#!/usr/bin/env bash
set -euo pipefail
# A fixed observation schedule, not retry-until-green: retain every group's XML
# and return failure if ANY group fails. Existing close/reopen assertions stay intact.
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
status=0
for group in ownership portrait-paused close-1 close-2 close-3; do
  if [ "$group" = ownership ]; then
    cases=com.youplayertube.app.PipSurfaceHandoffTest
  elif [ "$group" = portrait-paused ]; then
    cases=com.youplayertube.app.LocalVideoPipTest#portraitPausedPipAndReturnKeepPositionAndAspectRatio
  else
    cases=com.youplayertube.app.LocalVideoPipTest#closingPipWithBackgroundOffPausesAndReturnsSameItem,com.youplayertube.app.LocalVideoPipTest#closingPipWithBackgroundOnContinuesWithNotification
  fi
  adb logcat -c
  if ! timeout 180 adb shell am instrument -r -w -e timeout_msec 120000 -e class "$cases" \
      com.youplayertube.app.test/androidx.test.runner.AndroidJUnitRunner | tee "pip-focus-$group.txt"; then
    status=1
  fi
  if ! python scripts/instrumentation-report.py "pip-focus-$group.txt" "pip-focus-$group.xml"; then
    status=1
  fi
  adb logcat -d > "pip-focus-$group-logcat.txt"
  if [ "$group" = portrait-paused ]; then
    if ! adb exec-out run-as com.youplayertube.app cat files/pip-portrait-paused.png > pip-focus-portrait-paused.png; then
      status=1
    fi
  fi
done
exit "$status"
