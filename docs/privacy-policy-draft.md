# Privacy policy drafting notes — NOT PUBLISHED OR APPROVED

## Browser pilot amendment — draft, not a published policy

Version20 adds Internet access for user-requested browsing and external provider links. App-owned WebView websites can contact their servers/third-party resources and store cookies/site data in the WebView profile; browser shortcuts and filter exceptions stay in a separate on-device store. The app adds no advertising/tracking SDK, credential-reading bridge or browser-cookie transfer. This is not a promise that third-party websites collect no data. Known provider/account pages use an external browser/app, whose session/data/filtering is outside our control.

The confirmed Clear website cookies/cache action clears cookies/HTTP cache and requests WebStorage deletion. Other engine-managed data may remain. It does not delete external sessions, local media or app Library/history/preferences. Local native playback history is separate from website navigation. Do not log sensitive URL queries, credentials or cookies. Provider restrictions, open-web versus controlled-WebView Data safety treatment, site behavior, SDK disclosures, contact/retention/deletion details and ads/reviewer-access declarations still require review before publication. No automatic “no data collected” declaration or Play submission is authorized.

This is a preparation artifact, not a finished policy or declaration. Replace every bracketed field, implement the stated release controls, verify the final bundle/SDK behavior and current official policy, then obtain owner approval before hosting/submitting.

- App/public brand: [owner-approved distinct app name]. Current development name: YouPlayerTube.
- Responsible developer and contact: [legal/developer name], [support email], [required contact details].
- Public policy URL and effective date: [not configured]. Use an accessible HTML page; do not submit a placeholder URL.

## Current behavior to describe accurately
The app lets you select audio/video documents through Android's system picker. It reads the selected media and metadata to play it and stores references, display names, media type/duration/size where available, library metadata and preferences on your device. Playback position is kept for current-session/task restoration; Phase03.16 adds optional durable latest-played local history with remove/clear and opt-out; permanent per-item resume is separate. Files remain with the chosen document provider; moving/deleting a file or losing its access grant can prevent playback. Cloud document providers can require Internet independently of this app and have their own policies.

Historical pre-browser release-source inventory had no Internet permission or app-owned network workflow. That inventory does not describe version20: the browser now requests websites/resources over the network as described above. No app server, app account system, analytics/ad SDK or YouTube search/embed integration is added. Before stating “no data collected/shared” in Play Data safety, confirm final release behavior and third-party SDK obligations against the current form definitions.

Android media notifications/lock-screen and connected media devices may display the current filename/title. Explain this and available system notification privacy controls. Optional background playback continues when Home/screen lock is used, until paused/stopped or terminated by Android. PiP is a system-controlled local-video window; it does not require a draw-over-other-apps permission.

The app uses user-selected document access and normal Internet/media-playback/wake-lock/network-state permissions; it does not request broad storage, contacts, location, camera or microphone access. MediaStyle notification exemption and any future non-media notification permission must be reviewed for the shipped build. Do not describe SAF as full access to all phone files.

## Retention, deletion and security drafting gates
Private metadata/preferences are stored in the app sandbox; do not claim database encryption or end-to-end encryption that is not implemented. The app requests allowBackup=false; OEM/system transfer behavior needs a separate reviewed policy, and user media/document-provider backups are separate.

The production policy must match working metadata-removal/clear controls and explain that removing a library reference is different from deleting the original file. Phase03.8 implements confirmed removal of one Library entry and its collection/history associations without deleting the original document, and file relinking. Bulk clear/cache/export controls remain unfinished; do not promise them. This draft still requires owner review and final verification before publication. Do not advise the owner to uninstall/clear this test app to exercise deletion; preserving current data is required during the audit/signing migration.

Add accurate retention/contact/support wording, audience decision, update-notice process and complaint route after owner review. No app-account deletion workflow is relevant unless app accounts are later added; reassess if they are. Do not invent a children's audience or a legal jurisdiction decision for the owner.

Future YouTube APIs/embedding, authorized remote downloads, crash/analytics SDKs or network services require a new data-flow/SDK assessment, updated policy and Data safety declarations before release. Never reuse a “no collection” answer automatically after adding network features.

Phase03.9 development note: selected local Library entries can form an in-memory session queue. Editing that queue does not delete Library records or original files. The Android MediaSession/notification can expose the queued titles/IDs and current item to authorized local media controls; private document URIs are not added to session queue descriptions. Existing public lock-screen title visibility is retained for now and still needs release privacy review. Session queues are cleared on Stop/process loss and are not advertised as saved playlists.
