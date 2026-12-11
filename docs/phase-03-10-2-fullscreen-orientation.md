# Explicit fullscreen display orientation

Scope approved by owner2026-12-11; branding deferred. This is a focused fix layered on unmergedPR12, not permission to merge earlier PRs or publish to Play.

- Classify displayed output (width × pixelWidthHeightRatio / height), not filename, encoded dimensions or device auto-rotate. Media3 v1.8 MediaCodecVideoRenderer swaps width/height and pixel ratio for90°/270° decoder-applied rotation; never apply Format.rotationDegrees twice. A0.1% square tolerance avoids ratio rounding jitter. Unknown geometry waits for real output.
- Only explicit fullscreen/visible local-video windows request SENSOR_LANDSCAPE/SENSOR_PORTRAIT, which select the appropriate axis even when automatic rotation is disabled. Square uses LOCKED, preserving current physical orientation. No forced orientation is added to the manifest and no global setting/permission is changed.
- FullscreenOrientationController owns only Activity.requestedOrientation. Save the exact previous policy once, restore it on normal exit, Back, Close, PiP entry, hidden/finished window and disposal. Save the previous policy in Activity state for recreation. Failed PiP entry resumes the fullscreen request; expanding PiP reapplies the current displayed shape. Current queue item/output-size events re-evaluate without replacing the player or queue.
- PlayerView FIT and existing overlay/tap/seek behavior stay unchanged. Neither showing controls nor setting orientation touches prepare/seek/playWhenReady. Existing lifecycle/service/PiP ownership remains responsible for audio.
- No database or preference migration, uninstall, data clear, source-file removal, signing rotation, codec dependency, launcher branding or provider-boundary change.

## Verification and phone acceptance

Instrumentation-only synthetic MP4 AVC/AAC fixtures include wide256×144, portrait144×256, square128×128, encoded wide with90° display matrix and encoded portrait with270° matrix. ffprobe and the pinned upstream source contract are retained in test-evidence/phase-03-10-2-orientation. JVM shape tests include non-square pixels, invalid/unknown geometry and rounding. Device tests explicitly change/restore both emulator rotation settings in finally; shipping application never does so. Preserve all existing assertions; small-landscape portrait-video expectations now follow the approved portrait-fullscreen requirement while normal-mode controls still fit landscape at200% font.

Results are pending execution. Samsung must separately check auto-rotate off/on, landscape/portrait/square and rotated phone clips; hidden overlay, seek/play/pause; exit button/Back/Close/PiP; mixed queue transitions; background playback and retained Library/sort preferences after an in-place update. Do not uninstall or clear app storage. Android may override orientation requests for some large-screen/multi-window configurations; phone behavior must be checked separately from emulator evidence.
