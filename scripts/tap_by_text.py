#!/usr/bin/env python3
"""Clique sur l'element dont le texte (ou la description) contient la chaine donnee.

Usage : python3 scripts/tap_by_text.py "Suivant"
Utilise uiautomator dump + parsing XML pour trouver les coordonnees du centre.
"""
import os
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

ANDROID_HOME = os.environ.get("ANDROID_HOME", "")
ADB = os.path.join(ANDROID_HOME, "platform-tools", "adb") if ANDROID_HOME else "adb"


def adb(*args):
    return subprocess.run([ADB, *args], capture_output=True, text=True)


def center(bounds):
    left, top, right, bottom = (int(v) for v in bounds.strip("[]").split(","))
    return (left + right) // 2, (top + bottom) // 2


def main():
    target = sys.argv[1]
    for _ in range(15):
        adb("shell", "uiautomator", "dump", "/sdcard/window.xml")
        adb("pull", "/sdcard/window.xml", "/tmp/window.xml")
        try:
            tree = ET.parse("/tmp/window.xml")
        except ET.ParseError:
            time.sleep(1)
            continue
        for node in tree.getroot().iter("node"):
            text = node.get("text") or ""
            desc = node.get("content-desc") or ""
            if target in text or target in desc:
                bounds = node.get("bounds")
                if bounds:
                    x, y = center(bounds)
                    print(f'tap "{target}" en ({x},{y})')
                    adb("shell", "input", "tap", str(x), str(y))
                    return 0
        time.sleep(1)
    print(f"introuvable : {target}", file=sys.stderr)
    return 1


if __name__ == "__main__":
    sys.exit(main())
