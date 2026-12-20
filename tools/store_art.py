"""Render the app vector and Jakarta artwork with an existing Chrome installation."""
import base64
from pathlib import Path
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res"
OUT = ROOT / "build/phase-10/store"
OUT.mkdir(parents=True, exist_ok=True)
attr = "{http://schemas.android.com/apk/res/android}"
paths = "".join(f'<path fill="{p.get(attr+"fillColor")}" d="{p.get(attr+"pathData")}"/>'
                for p in ET.parse(RES / "drawable/courier_mark.xml").getroot())
mark = f'<svg viewBox="0 0 108 108">{paths}</svg>'
bg = base64.b64encode((RES / "drawable-nodpi/manggarai.png").read_bytes()).decode()

def render(name, width, height, content):
    with tempfile.TemporaryDirectory() as tmp:
        html = Path(tmp) / "art.html"
        html.write_text('<meta charset=utf-8><style>body{margin:0;background:#212526;color:#fafaf8;'
                        'font-family:Arial,sans-serif;overflow:hidden}</style>' + content, encoding="utf8")
        subprocess.run([sys.argv[1], "--headless", "--disable-gpu", "--no-first-run",
                        *(["--default-background-color=00000000"] if name == "icon" else []),
                        "--disable-background-networking", "--hide-scrollbars",
                        "--user-data-dir=" + str(Path(tmp)/"profile"),
                        "--force-device-scale-factor=1", f"--window-size={width},{height}",
                        "--screenshot=" + str(OUT / (name+".png")), html.as_uri()],
                       check=True, timeout=60, stderr=subprocess.DEVNULL)

render("icon",512,512,'<style>body{background:rgba(33,37,38,.996)}</style><div style="width:690px;margin:-89px">'+mark+'</div>')
render("feature",1024,500,f"""
<div style="height:500px;background:url(data:image/png;base64,{bg}) center/cover">
<div style="width:620px;height:500px;background:#212526;transform:skewX(-13deg);
margin-left:-90px;border-right:14px solid #ff762e"></div></div>
<div style="position:absolute;left:72px;top:119px;font-weight:900;font-size:122px;
line-height:.91;letter-spacing:-8px">REL<br><span style="color:#ff762e">NEON</span></div>
<div style="position:absolute;top:84px;left:592px;width:320px;
background:#212526;border-radius:50%">{mark}</div>""")
