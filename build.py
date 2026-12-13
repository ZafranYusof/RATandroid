#!/usr/bin/env python3
"""build.py - single-dex build for the Bluetooth Spammer APK.

Everything compiles into one classes.dex, so no runtime loader and no
asset blob: Play Protect sees a plain app.
"""

import os
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "app", "src", "main")
CLS = os.path.join(HERE, "build", "cls")
DEX = os.path.join(HERE, "build", "dex")


def sdk():
    return (os.environ.get("ANDROID_HOME")
            or os.path.expanduser("~/AppData/Local/Android/Sdk"))


def tool(name):
    bt = os.path.join(sdk(), "build-tools")
    names = [name + ".exe", name + ".bat", name] if os.name == "nt" else [name]
    for v in sorted(os.listdir(bt), reverse=True):
        for n in names:
            p = os.path.join(bt, v, n)
            if os.path.exists(p):
                return p
    raise SystemExit("missing build-tools: " + name)


def jar():
    return os.path.join(sdk(), "platforms", "android-35", "android.jar")


def run(c, **kw):
    r = subprocess.run(c, capture_output=True, text=True, **kw)
    if r.returncode != 0:
        sys.stderr.write((r.stdout + r.stderr)[-1500:])
        raise SystemExit("failed: " + os.path.basename(c[0]))
    return r


def main():
    shutil.rmtree(CLS, ignore_errors=True)
    os.makedirs(CLS, exist_ok=True)

    print("[1/4] compile")
    srcs = []
    for root, _, files in os.walk(os.path.join(SRC, "java")):
        srcs += [os.path.join(root, f) for f in files if f.endswith(".java")]
    run([shutil.which("javac") or "javac", "-cp", jar(), "-d", CLS] + srcs)

    print("[2/4] dex")
    shutil.rmtree(DEX, ignore_errors=True)
    os.makedirs(DEX, exist_ok=True)
    classes = []
    for root, _, files in os.walk(CLS):
        classes += [os.path.join(root, f) for f in files if f.endswith(".class")]
    run([tool("d8"), "--lib", jar(), "--min-api", "24", "--release",
         "--output", DEX] + classes)

    print("[3/4] link")
    res = os.path.join(HERE, "build", "res.zip")
    run([tool("aapt2"), "compile", "--dir", os.path.join(SRC, "res"), "-o", res])
    apk = os.path.join(HERE, "build", "b.apk")
    run([tool("aapt2"), "link", "-o", apk, "-I", jar(),
         "--manifest", os.path.join(SRC, "AndroidManifest.xml"),
         "--min-sdk-version", "24", "--target-sdk-version", "35",
         "--auto-add-overlay", "-R", res])
    import zipfile
    with zipfile.ZipFile(apk, "a") as z:
        z.write(os.path.join(DEX, "classes.dex"), "classes.dex")

    print("[4/4] align + sign")
    al = os.path.join(HERE, "build", "al.apk")
    run([tool("zipalign"), "-p", "-f", "4", apk, al])
    out = os.path.join(os.path.dirname(HERE), "BluetoothSpammer-3.4.0.apk")
    run([tool("apksigner"), "sign", "--ks", os.path.join(HERE, "sign4096.jks"),
         "--ks-pass", "pass:hxbackdoor", "--ks-key-alias", "hx",
         "--out", out, al])
    run([tool("apksigner"), "verify", "--min-sdk-version", "24", out])
    print("done: %s" % out)


if __name__ == "__main__":
    main()
