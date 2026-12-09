# Phase03.6 actual test evidence

Implementation/build/runtime verification in progress, not acceptance. New Android tests cover shared-player background audio/video, screen-off, native media controls, transient focus, notification Stop, return without duplicate player, disabled policy and notification removal. Existing suites retained. DataStore persistence test now also checks default-off/background preference after reopen while sort remains. Actual system-protected headphone-disconnection broadcasts, real incoming phone calls and Samsung lock-screen/OEM behavior remain manual. Compiler/lint failures are not passing tests. Exact final results will be recorded after execution.

Cloud app/test APK builds completed and48 JVM tests passed; an early nullable native callback signature compile failure was fixed. NotificationPermission lint exemption is narrowly documented for active-session MediaStyle notifications, which Android13 exempts; no POST_NOTIFICATIONS workaround or broad suppressions. Last source/manifest and Android runtime checks still pending.

First Actions run48301485052 build job failed before compilation/test execution while resolving the existing Kotlin Compose2.4.10 plugin. This is not a passing CI build; other runtime jobs were still preparing. Follow-up source also corrects explicit Play after end-of-file and adds a real notification restart test.
