"""Verify a Cloud-built owner update APK without reading private key material.
Usage: python scripts/verify-owner-apk.py APK
Requires ANDROID_HOME, JDK on PATH. Fails closed on signature/package/version mismatch.
"""
import hashlib, os, pathlib, re, subprocess, sys
apk = pathlib.Path(sys.argv[1])
tools = pathlib.Path(os.environ['ANDROID_HOME']) / 'build-tools' / '36.0.0'
certificate = subprocess.check_output([str(tools/'apksigner'), 'verify', '--print-certs', str(apk)], text=True)
digests = re.findall(r'^Signer #\d+ certificate SHA-256 digest: (\w+)$', certificate, re.M)
assert digests == ['1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2'], 'Signer differs from owner Phase 03.2 APK; DO NOT deliver as an update'
badging = subprocess.check_output([str(tools/'aapt'), 'dump', 'badging', str(apk)], text=True)
assert "name='com.youplayertube.app'" in badging.splitlines()[0], 'Wrong package'
assert "versionCode='10'" in badging.splitlines()[0], 'Expected versionCode 10, upgrading installed versionCode 9'
print('VERIFIED: same certificate as owner Phase 03.2 APK; package unchanged; versionCode 10 > 9')
print('Public certificate SHA-256:',digests[0])
print('APK file SHA-256:',hashlib.sha256(apk.read_bytes()).hexdigest())
