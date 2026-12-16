# Signing, secure backups and update identity

## Current procedure — 2026-12-12

The owner independently started a fresh Cloud-signed installation on 2026-12-08. Its current update identity is the existing Cloud **test/debug** certificate, not Actions build#9. Package remains `com.youplayertube.app`; latest owner-reported installed code16 (see the scoped [Samsung v16 acceptance](test-evidence/phase-03-14-playlists/samsung-v16-acceptance.md)). Public SHA-256 certificate digest:

`1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`

A public certificate fingerprint is safe to compare; it is not a password, private key or APK-file checksum. Current Gradle files do not configure reusable CI secrets/release signing. The workflow uses default CI debug signing; its APK may not update the owner installation. Use [release/update gates](release-and-update.md) for every delivery. A new developer can follow the [unsigned clone build](developer-handover.md) without any owner credential. Never let a missing owner key be silently regenerated or change the verifier fingerprint to accept a different key.

### Secure backup runbook (owner-controlled; owner now reports completion)

1. Verify the existing key is available in its trusted private signing environment; do not print, attach or commit its contents/passwords. Retain its alias, public certificate fingerprint and recovery instructions. An APK only contains the public certificate and cannot recover a lost private key.
2. Arrange an explicitly authorized private transfer to owner-controlled secure storage. Keep **two independent encrypted backups**, for example an encrypted offline drive and a separately controlled encrypted backup service. Keep recovery credentials in a password manager with a recovery plan, separate from the backups. A Cloud workspace, a single disk or base64 encoding is not a secure backup. Do not put the key/passwords in chat, GitHub Releases/artifacts, issues or the public repository.
3. Test restoration in an isolated private environment: decrypt privately, inspect only the public certificate/alias, match the known fingerprint and verify signing capability on a disposable test artifact without exposing key material. Do not install a differently signed artifact on the owner phone. Record backup locations/status and restore date privately, never secret values in public docs.
4. Restrict access and retain encrypted backup copies across Cloud replacement. If the key is unavailable, stop owner-update delivery and investigate authorized backups. Do not generate a replacement, uninstall or change the package to make an update install. Explain data/grant migration consequences before any separate decision.

**Status — OWNER-REPORTED COMPLETE:** the owner explicitly confirms an encrypted signing-key backup and verified restoration. [Exact record and limits](test-evidence/phase-03-12-library-search/samsung-acceptance.md). Codex did not execute or independently audit that restore; copy count, backup locations, restore method and secrets are not supplied or requested. The two-independent-copies procedure above remains guidance, not a claim both copies were verified. No private transfer, key generation or rotation is performed by this documentation. Key continuity does not back up Library metadata or original media. Manifest `allowBackup=false` remains unchanged; see [database/recovery limits](database-migrations.md).

### Future trusted CI configuration (proposal, not enabled)

Suggested encrypted GitHub secret names: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`. Base64 is transport encoding only; secrecy comes from protected encrypted storage/access controls. An owner or authorized administrator enters values through GitHub's secure settings, never chat. Codex can prepare a reviewed workflow/Gradle integration without seeing or publishing values; it cannot infer that a secret exists just because its name is documented.

The reviewed job should materialize the key only under `RUNNER_TEMP` with restricted permissions, pass passwords through protected inputs/environment without echo or shell tracing, sign only trusted reviewed code, verify the expected public certificate and remove temporary material even on failure. Use a protected environment/minimal permissions and do not execute arbitrary fork/PR sources with secrets or use `pull_request_target` to do so. Do not rely on log masking alone. Enabling this configuration or production signing requires its own reviewed decision; nothing here changes the current setup.

### Production is a separate signing line

The existing debug key is not a production release identity. Play App Signing/app-signing certificate and the upload key have separate roles. A future production signer may not update the existing test app in place, particularly on Android9. Explain the exact effect on this package, valuable Library data and SAF grants before approval; no silent key transition, reset or uninstall. [Release planning](release-and-update.md) lists the remaining gates.

## Historical Phase 03.2 investigation

The following evidence explains the old build#9 mismatch; it no longer defines today's owner-installed signing line. Historical blockers/authorization statements apply to that stage. The new-installation note at the end records the subsequent owner decision.


Updated 2026-11-13 (Asia/Dhaka). No custom signing configuration, key generation, key rotation or uninstall is authorized by this document.

## Inspected evidence
The main baseline's app/build.gradle.kts defines no signingConfigs or custom signing assignment. Its workflow assembles the debug variant and references no signing secrets. Android tooling therefore uses its default debug signing identity. Codex Cloud has an existing private debug.keystore outside Git at /workspace/toolchains/android-user/debug.keystore; this is not proof it matches the APK installed from Actions build #9. Gradle dependency caching does not establish retention of the Actions runner's ~/.android/debug.keystore.

We cannot infer that GitHub Secrets is empty from the build files: no existing workflow consumes signing secrets, but secret inventory/key recoverability is unverified. The owner reports no personally configured reusable signing key. Build #9 artifact contains a public certificate, not the private keystore. A private key cannot be recovered from that certificate/APK. If a runner was ephemeral and no secure key backup/cache was retained, that key may be unavailable. Do not claim it is recovered or lost without evidence.

Current branch keeps the existing signing configuration unchanged. It adds a certificate comparison against build #9 and a separate same-key emulator upgrade test. The latter establishes update/data behaviour only for APKs built with the same controlled key in one CI job; it does NOT establish compatibility with the owner's installed APK. The manifest's allowBackup=false remains unchanged.

## Certificate comparison observed
[Actions run #12](https://github.com/rahadul231/YouPlayerTube/actions/runs/43310503010) retrieved build #9 and compared apksigner SHA-256 certificate digests: **DIFFERENT**. Its signing result explicitly reports the owner's in-place upgrade as BLOCKED. Raw public certificate details are in verification-reports/signing. This establishes incompatibility for that review build, not proof of private-key recoverability. Future artifacts must be compared again; no same-key continuity should be assumed.

### Public certificate fingerprints verified in runs #21/#22

These are certificate digests, not private keys or APK-file hashes.

| Candidate | SHA-256 certificate digest | Matches installed build #9? |
|---|---|---|
| Build #9 | `f9a814f1a36023ac619cefb88b816fe310a798ef83dd240bc8ef4b128efd04b5` | Baseline |
| Actions review build #22 | `3999c2cd4d407fbc88051860623bc5113b7f737f19386b4e9bd985cbc1b4686a` | No |
| Existing Cloud debug identity (verified from Cloud APK) | `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2` | No |

The configured Cloud identity does not recover the installed signing line either. No matching private key has been established from currently accessible build configuration; unknown external backups/Secrets remain unverified. Future Actions artifacts must still be compared individually because default debug identities can change between runners.

## Recommended reusable configuration — approval/setup required
1. First search secure backups/runner retention or any deliberately configured secret for the exact build #9 keystore. Compare certificate SHA-256 before using a candidate; never rotate or replace the candidate by assumption.
2. If available, securely retain that key for this package's upgrade line. Otherwise choose a new, long-lived signing key only after the owner approves the migration consequences.
3. Generate/retain a private keystore in secure storage, never the repository or a publicly downloadable Actions artifact. Keep encrypted independent backups, recovery instructions, alias and public certificate fingerprint. Never print passwords/private key material in logs.
4. Supply it to trusted CI through GitHub encrypted secrets (suggested names ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD). Base64 alone is not encryption. Materialize only in RUNNER_TEMP with restricted permissions, sign using injected secrets, remove the temporary file, and verify the expected certificate on every release/review APK.
5. Restrict secret access to reviewed, trusted workflow executions; do not run secret-bearing builds of arbitrary fork code or use pull_request_target to execute untrusted PR sources. Design the signing job/environment for owner review before enabling it.
6. No private keystore, passwords or secret values enter public Git history. The existing signing setup has NOT been changed to this proposal.

## If the build #9 key cannot be recovered
Android requires a compatible signing identity for an in-place update. A newly generated key cannot transparently update that installation under the same package. Signing lineage/key rotation also requires control of the old key; it is not a recovery bypass, particularly on the Android 9 test device.

Safest sequence: leave the installed application intact while reviewing code and testing persistence in isolated emulators. Determine whether it has valuable data before any migration decision. Phase 03.1 did not contain Room/DataStore persistence or media import, but do not assume the device has no valuable state. With allowBackup=false, do not promise a normal Android backup or export path that does not exist. ADB access/export might be possible for a debuggable app but must be assessed and explicitly authorized; never uninstall to discover what was lost.

If needed, agree on and verify an explicit user-authorized export/restore procedure. A temporary separate application ID for side-by-side migration would be a scope/package change and requires separate approval; none is implemented here. If the owner ultimately accepts starting a new signing line by uninstall/reinstall, explain that uninstall deletes private app data and URI grants, verify any available exports first, then obtain explicit approval. Codex will not perform that uninstall or silently change the package/key.

## Current review boundary
Persistence development and emulator validation may continue with the unchanged debug configuration after this documentation. The review APK is not claimed installable over build #9 until certificate equality is demonstrated. New reusable signing/migration configuration remains PLANNED pending owner approval and secure key setup. No device uninstall, data extraction or signing change is performed.

## Owner's new installation — 2026-12-08

Owner reports independently uninstalling old build #9, then freshly installing the Cloud Phase 03.2 APK and opening all four tabs on Samsung. Original build #9 continuity is now historical; use the existing Cloud debug identity for this installation's updates. Its public certificate is RSA 2048, SHA256withRSA, expires 2056-11-04; fingerprint in the table above. Phase 03.3 increments code 3 → 4 without changing signing configuration, key or package. `scripts/verify-owner-apk.py` is the delivery gate. Default Actions artifacts may use different keys and must not be installed as compatible updates without equality verification.

The existing development debug key is not recommended as a permanent secure release identity. No owner-held encrypted backup or secure CI secret provisioning is established. Backup requires a private transfer to owner-controlled storage, two independently stored encrypted copies, and credentials/alias plus public fingerprint in a password manager. Never upload the keystore/passwords in Releases, artifacts, issues, chat or Git. Cloud workspace retention is not a backup. No backup/private transfer/key rotation was performed in this milestone. A later permanent-key decision must explain migration/data consequences and obtain approval.
