# Synthetic instrumentation fixtures

Existing clip-wide.mp4:256×144 / clip-portrait.mp4:144×256,30s15fps MP4 AVC constrained-baseline / AAC-LC mono44100Hz. Test APK only.

Generated with FFmpeg7.1.5. No user media included. `-display_rotation` is an input option; simple `-metadata rotate` did not produce a display matrix in this version, so it was not used for final fixtures.

```
ffmpeg -y -display_rotation:v:0 90 -i clip-wide.mp4 -map 0 -c copy orientation-rot90.mp4
ffmpeg -y -display_rotation:v:0 270 -i clip-portrait.mp4 -map 0 -c copy orientation-rot270.mp4
ffmpeg -y -f lavfi -i testsrc2=size=128x128:rate=15 -f lavfi -i sine=frequency=480:sample_rate=44100 -t 24 -c:v libx264 -pix_fmt yuv420p -profile:v baseline -c:a aac -shortest orientation-square.mp4
```

ffprobe retains actual matrices:+90° and−90°(270°). Decoder output should therefore be144×256 and256×144, respectively. Square is128×128 AVC/AAC. Raw codec/container/matrix details:fixtures-ffprobe.json. Upstream1.8.0 decoder contract:media3-rotation-contract.txt. Android test execution, not ffprobe alone, establishes playback/orientation support.
