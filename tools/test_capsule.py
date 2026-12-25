"""Exercise the overlay on the disposable CI emulator."""
import re
import subprocess
import time
import sqlite3
import tempfile
from pathlib import Path
import xml.etree.ElementTree as ET

pkg = "id.relneon.game"

def shell(*args):
    return subprocess.check_output(["adb", "shell", *map(str, args)], text=True)

def tap(x, y):
    shell("input", "tap", x, y)
    time.sleep(2)

def tap_control(text):
    for attempt in range(5):
        shell("uiautomator","dump","/sdcard/window.xml")
        tree = ET.fromstring(shell("cat","/sdcard/window.xml"))
        # A stalled Pixel Launcher can cover the freshly booted test AVD.
        # Dismiss only its dialog. A game ANR must fail this test.
        labels = [node.get("text", "") for node in tree.iter()]
        launcher = any("Pixel Launcher" in label and "responding" in label for label in labels)
        if "Wait" in labels and not launcher:
            raise AssertionError(labels)
        target = "Close app" if launcher else text
        for node in tree.iter():
            label = node.get("text")
            if label == target:
                x,y,r,b = map(int,re.findall(r"\d+",node.get("bounds")))
                tap((x+r)//2,(y+b)//2)
                if label == text:
                    return
                break
        else:
            if not launcher and text == "Aktifkan kapsul" and attempt < 2:
                _, _, width, height = map(int, re.findall(r"\d+", tree[0].get("bounds")))
                shell("input", "swipe", width // 2, height * 7 // 10, width // 2, height // 3, 450)
        time.sleep(2)
    # Fixed-viewport fallbacks for existing secondary screens.
    assert pkg in shell("dumpsys","window").split("mCurrentFocus=")[-1][:130]
    capture("before")
    fallback = {"Musik": (580, 372), "Hemat baterai": (580, 675),
                "Lihat": (630, 525), "Mulai tahap 1": (360, 1410), "Atur": (620, 473),
                "Bekal": (360, 343), "Bawa": (601, 532), "Bahan": (570, 343), "Kembali": (133, 90)}
    assert text in fallback, text
    tap(*fallback[text])

def check_dispatch():
    shell("uiautomator", "dump", "/sdcard/window.xml")
    nodes = ET.fromstring(shell("cat", "/sdcard/window.xml")).iter("node")
    labels = {n.get("text", "") for n in nodes}
    assert {"Level 1", "HP 160 / 160", "STR", "AGI", "INT", "VIT", "Mulai pengiriman"} <= labels, labels
    tap_control("Skill")
    shell("uiautomator", "dump", "/sdcard/window.xml")
    assert 'text="Daya 0 / 5"' in shell("cat", "/sdcard/window.xml")
    tap_control("Tutup")

def progress():
    # Read a snapshot of the debug emulator's local Room store, including its WAL.
    with tempfile.TemporaryDirectory() as tmp:
        db = Path(tmp) / "rel-neon.db"
        for suffix in ("", "-wal"):
            name = db.name + suffix
            result = subprocess.run(["adb", "exec-out", "run-as", pkg, "cat", "databases/" + name],
                                    stdout=subprocess.PIPE, check=True)
            if not suffix or result.stdout[:4] in (b"7\x7f\x06\x82", b"7\x7f\x06\x83"):
                (db.parent / name).write_bytes(result.stdout)
        con = sqlite3.connect(db)
        try:
            row = con.execute("SELECT kills, coins, xp, playing, equipped, provision FROM Progress WHERE id = 1").fetchone()
            print("Battle checkpoint", row)
            return row
        finally:
            con.close()

def bounds():
    dump = shell("dumpsys", "window", "windows")
    for section in re.split(r"Window #\d+ Window", dump):
        if "Rel Neon Capsule" in section[:200] and "mHasSurface=true" in section:
            m = re.search(r"\b(?:mFrame|frame)=\[(\d+),(\d+)\]\[(\d+),(\d+)\]", section)
            if m:
                return tuple(map(int, m.groups()))
            print(section[:3500])
    return None

def capture(name):
    with open(name + ".png", "wb") as f:
        subprocess.run(["adb","exec-out","screencap","-p"], stdout=f, check=True)

def test():
    shell("appops","set",pkg,"SYSTEM_ALERT_WINDOW","allow")
    shell("pm","grant",pkg,"android.permission.POST_NOTIFICATIONS")
    shell("am","start","-W","-n",pkg+"/.MainActivity")
    time.sleep(4)
    check_dispatch()
    tap_control("Pengaturan")
    capture("settings")
    tap_control("Musik")
    tap_control("Hemat baterai")
    capture("saver")
    tap_control("Kembali")
    tap_control("Buka tas")
    capture("bag")
    tap_control("Atur")
    capture("gear")
    tap_control("Pasang")
    tap_control("Bekal")
    capture("supplies")
    tap_control("Bawa")
    tap_control("Bahan")
    capture("materials")
    tap_control("Kembali")
    assert progress()[4:] == (1, 1)
    tap_control("Rute")
    capture("routes")
    tap_control("Lihat")
    capture("route-detail")
    tap_control("Mulai tahap 1")
    time.sleep(5)
    capture("battle")
    for frame in range(6):
        time.sleep(.09)
        capture(f"motion-{frame}")
    initial = progress()
    assert initial[0] > 0 and initial[3] == 1
    tap_control("Jeda")
    paused = progress()
    assert paused[3] == 0
    time.sleep(5)
    assert progress() == paused
    capture("paused")
    tap_control("Lanjutkan")
    assert progress()[3] == 1
    tap_control("Lihat hasil")
    capture("report")
    tap_control("Kembali")
    tap_control("Aktifkan kapsul")
    capture("active")
    assert "CapsuleService" in shell("dumpsys","activity","services",pkg)
    # Android Settings can suppress overlays. Exercise a normal foreground app.
    shell("am","start","-W","-a","android.intent.action.DIAL")
    time.sleep(2)
    print(shell("dumpsys","window").split("mCurrentFocus=")[-1][:130])
    capture("mini")
    mini = bounds()
    print("Mini",mini)
    x,y,r,b = mini
    cx,cy = (x+r)//2,(y+b)//2
    shell("input","swipe",cx,cy,cx,cy+250,500)
    time.sleep(1)
    x,y,r,b = bounds()
    assert y > mini[1]
    tap((x+r)//2,(y+b)//2)
    capture("panel")
    live = progress()
    assert live[0] > initial[0] and live[1] > initial[1]
    x,y,r,b = bounds()
    assert b-y > mini[3]-mini[1]
    tap((x+r)//2,y+(b-y)//4)
    x,y,r,b = bounds()
    assert b-y == mini[3]-mini[1]
    tap((x+r)//2,(y+b)//2)
    x,y,r,b = bounds()
    tap(x+(r-x)//4,b-(b-y)//6)
    assert bounds() is None
    capture("away")
    assert any("mCurrentFocus" in line and pkg in line
               for line in shell("dumpsys","window").splitlines())
    shell("input","keyevent","HOME")
    time.sleep(5)
    x,y,r,b = bounds()
    assert y > mini[1]
    for _ in range(3):
        if b-y > mini[3]-mini[1]:
            break
        tap((x+r)//2,(y+b)//2)
        x,y,r,b = bounds()
    print("Home panel", x,y,r,b)
    assert b-y > mini[3]-mini[1]
    capture("home-panel")
    tap(x+3*(r-x)//4,b-(b-y)//6)
    for _ in range(5):
        if bounds() is None:
            break
        time.sleep(1)
    assert bounds() is None
    assert "ServiceRecord" not in shell("dumpsys","activity","services",pkg)
    saved = progress()
    shell("am","force-stop",pkg)
    time.sleep(12)
    shell("am","start","-W","-n",pkg+"/.MainActivity")
    time.sleep(3)
    capture("offline")
    resumed = progress()
    assert resumed[4:] == (1, 1)
    assert resumed[0] > saved[0] and resumed[2] > saved[2]
    prefs = ET.fromstring(shell("run-as",pkg,"cat","shared_prefs/capsule.xml"))
    flags = {n.get("name"): n.get("value") for n in prefs.findall("boolean")}
    assert flags.get("music") == flags.get("saver") == "true", flags
    print("Capsule checks passed")

if __name__ == "__main__":
    try:
        test()
    finally:
        capture("final")
        print([line for line in shell("dumpsys","window","windows").splitlines()
               if "Capsule" in line or "mCurrentFocus" in line or "relneon" in line][:15])
        print(shell("logcat","-d","-s","AndroidRuntime:E")[-2000:])
