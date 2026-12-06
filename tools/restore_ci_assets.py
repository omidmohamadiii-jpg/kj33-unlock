"""Restore binary assets (gradle wrapper jar, launcher icons, Windows icon)
that cannot be pushed through the text-only snapshot push. Run in CI before
building. Only writes files that are missing."""
import base64
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)

with open(os.path.join(HERE, "ci-assets.json"), encoding="utf-8") as f:
    assets = json.load(f)

for rel, b64 in assets.items():
    target = os.path.join(ROOT, rel)
    if os.path.exists(target):
        print(f"exists, skip: {rel}")
        continue
    os.makedirs(os.path.dirname(target), exist_ok=True)
    with open(target, "wb") as f:
        f.write(base64.b64decode(b64))
    print(f"restored: {rel}")
