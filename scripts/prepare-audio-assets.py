#!/usr/bin/env python3
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "app" / "src" / "main" / "assets"
OUTPUT = Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / "web" / "audio"
if not OUTPUT.is_absolute():
    OUTPUT = ROOT / OUTPUT
OUTPUT.mkdir(parents=True, exist_ok=True)

FILES = {
    "আজান -১.mp3": "azan1.mp3",
    "আজান - ৩.mp3": "azan3.mp3",
    "আজান - ৪.mp3": "azan4.mp3",
    "Ringtone Allahu.mp3": "general_ringtone.mp3",
}

def strip_to_mp3_frame(data: bytes) -> bytes:
    # The supplied general ringtone contains a short HTML prefix before its MP3 stream.
    for index in range(len(data) - 1):
        if data[index] == 0xFF and (data[index + 1] & 0xE0) == 0xE0:
            return data[index:]
    raise ValueError("Could not locate an MP3 frame in the supplied general ringtone.")

for source_name, target_name in FILES.items():
    source_path = SOURCE / source_name
    if not source_path.is_file():
        raise FileNotFoundError(f"Required audio asset is missing: {source_path}")
    data = source_path.read_bytes()
    if source_name == "Ringtone Allahu.mp3":
        data = strip_to_mp3_frame(data)
    (OUTPUT / target_name).write_bytes(data)

print(f"Prepared {len(FILES)} ringtone files in {OUTPUT}")
