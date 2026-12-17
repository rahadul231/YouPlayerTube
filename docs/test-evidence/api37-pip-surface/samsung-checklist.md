# Samsung regression checklist — owner v16 update

New results are **UNVERIFIED** until the owner reports them. Earlier Samsung acceptances remain historical, not new v16 executions. Incoming calls, headphone disconnection, removal/relink and spoken TalkBack remain unverified unless specifically reported. No uninstall, clear-data or key change is required.

1. Install `YouPlayerTube-0.0.17-phase03.13-v16-9b382326.apk` over v15 and choose **Update**. In Android Settings → Apps → YouPlayerTube, confirm version `0.0.17-phase03.13`. Confirm Library entries and sort/background preferences remain. If Android requests uninstall or reports a conflicting signature, stop; do not remove the installed app.
2. Open an existing local video, pause at a known position, enter PiP, then expand using Android's PiP expand control. Confirm the same item/position remains paused; press Play and confirm picture and sound return once.
3. Repeat while playing. Close PiP with background playback **off**, reopen the app and verify paused playback resumes from its retained position. Repeat with background playback **on**: sound and notification should continue, reopening should show the same video without duplicate audio. Use Stop to end playback/notification.
4. Enter/exit fullscreen, hide/show controls, seek, and rotate. Confirm the picture stays correctly proportioned and playback/paused state is retained. Try a portrait and landscape video and a queue transition between them.
5. Select a short two-item queue, enter PiP and expand again. Check Previous/Next, queue order and automatic advance, then browse/search Library and reopen an existing import.

Report any black picture, playback error, unexpected pause/restart, duplicate sound, lost queue or data. These manual checks complement actual emulator regressions; automated passing results do not establish Samsung behaviour.
