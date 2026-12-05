#!/usr/bin/env python3
"""Validate the completed Lamsa English/Arabic source migration."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / "app"
errors = []

gradle = (APP / "build.gradle.kts").read_text(encoding="utf-8")
if 'namespace = "com.lamsa.agent"' not in gradle:
    errors.append("Android namespace is not com.lamsa.agent")
if 'applicationId = "com.lamsa.mobile"' not in gradle:
    errors.append("Android applicationId is not com.lamsa.mobile")

locales = (APP / "src/main/res/xml/locales_config.xml").read_text(encoding="utf-8")
found = re.findall(r'android:name="([^"]+)"', locales)
if found != ["en", "ar"]:
    errors.append(f"Expected only English and Arabic app locales, found: {found}")

if errors:
    raise SystemExit("Lamsa source validation failed:\n" + "\n".join(errors))

print("Lamsa English/Arabic source validation passed.")
