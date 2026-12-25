"""Android 16 release smoke test. Never grant overlay or notification access here."""
import time
from test_capsule import pkg, shell, capture, tap_control, check_dispatch

def check():
    assert pkg in shell("dumpsys","window").split("mCurrentFocus=")[-1][:150]
    assert "DEBUGGABLE" not in shell("dumpsys","package",pkg)

try:
    shell("am","start","-W","-n",pkg+"/.MainActivity")
    time.sleep(5)
    check()
    check_dispatch()
    tap_control("Pengaturan")
    shell("input","swipe",540,1380,540,480,460)
    time.sleep(1)
    tap_control("Kebijakan privasi")
    capture("privacy")
    tap_control("Tutup")
    tap_control("Kembali")
    tap_control("Buka tas")
    capture("02-equipment")
    tap_control("Bekal")
    capture("03-supplies")
    tap_control("Kembali")
    tap_control("Rute")
    capture("04-routes")
    tap_control("Lihat")
    tap_control("Mulai tahap 1")
    time.sleep(4)
    check()
    capture("01-battle")
    tap_control("Lihat hasil")
    capture("05-rewards")
    tap_control("Kembali")
    tap_control("Jeda")
    shell("am","force-stop",pkg)
    shell("am","start","-W","-n",pkg+"/.MainActivity")
    time.sleep(4)
    check()
    tap_control("Lanjutkan")
    time.sleep(2)
    check()
    assert "CapsuleService" not in shell("dumpsys","activity","services",pkg)
    assert "FATAL EXCEPTION" not in shell("logcat","-d","-s","AndroidRuntime:E")
finally:
    capture("release-final")
