#!/usr/bin/env python3
"""Fail CI if the manifest, Activity, and build-cache policy drift apart."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"


def fail(message: str) -> None:
    print(f"ERROR: {message}", file=sys.stderr)
    raise SystemExit(1)


manifest_path = ROOT / "app/src/main/AndroidManifest.xml"
activity_path = ROOT / "app/src/main/java/com/udjd2772/anddddd/MainActivity.kt"
workflow_path = ROOT / ".github/workflows/android.yml"

try:
    manifest = ET.parse(manifest_path).getroot()
except (OSError, ET.ParseError) as exc:
    fail(f"cannot parse Android manifest: {exc}")

activity = manifest.find("./application/activity")
if activity is None or activity.get(ANDROID_NS + "name") != ".MainActivity":
    fail("launcher activity .MainActivity was not found in AndroidManifest.xml")
if activity.get(ANDROID_NS + "screenOrientation") != "portrait":
    fail("AndroidManifest.xml must set MainActivity screenOrientation=portrait")

try:
    activity_source = activity_path.read_text(encoding="utf-8")
except OSError as exc:
    fail(f"cannot read MainActivity.kt: {exc}")

if "ActivityInfo.SCREEN_ORIENTATION_PORTRAIT" not in activity_source:
    fail("MainActivity must explicitly request SCREEN_ORIENTATION_PORTRAIT")
if "SCREEN_ORIENTATION_LANDSCAPE" in activity_source:
    fail("MainActivity must not override the portrait manifest with landscape")

try:
    workflow = workflow_path.read_text(encoding="utf-8")
except OSError as exc:
    fail(f"cannot read android.yml: {exc}")

if "gradle/actions/setup-gradle@v4" not in workflow:
    fail("GitHub Actions must use setup-gradle to cache Gradle User Home")
if "--build-cache" not in workflow:
    fail("Gradle build must enable the task output build cache")

print("Android configuration OK: manifest/activity portrait and Gradle caches enabled.")
