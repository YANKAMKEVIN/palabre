import sys, os, json
sys.path.insert(0, os.path.dirname(__file__))
from embleme import emblem, NIGHT
from PIL import Image, ImageDraw
root = sys.argv[1]
res = root + "/androidApp/src/main/res"
dens = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
big = emblem(1024); fg = emblem(1024, bg=False, pad=0.20); sp = emblem(1024, bg=False, pad=0.18)
def mask(im, radius_ratio):
    n = im.size[0] * 4
    m = Image.new("L", (n, n), 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, n - 1, n - 1], radius=int(n * radius_ratio), fill=255)
    out = im.copy(); out.putalpha(m.resize(im.size, Image.LANCZOS)); return out
for d, k in dens.items():
    os.makedirs(f"{res}/mipmap-{d}", exist_ok=True); os.makedirs(f"{res}/drawable-{d}", exist_ok=True)
    for f in os.listdir(f"{res}/mipmap-{d}"): os.remove(f"{res}/mipmap-{d}/{f}")
    s = int(48 * k)
    mask(big.resize((s, s), Image.LANCZOS), 0.22).save(f"{res}/mipmap-{d}/ic_launcher.webp", lossless=True)
    mask(big.resize((s, s), Image.LANCZOS), 0.5).save(f"{res}/mipmap-{d}/ic_launcher_round.webp", lossless=True)
    a = int(108 * k)
    fg.resize((a, a), Image.LANCZOS).save(f"{res}/mipmap-{d}/ic_launcher_foreground.webp", lossless=True)
    p = int(288 * k)
    sp.resize((p, p), Image.LANCZOS).save(f"{res}/drawable-{d}/splash_icon.webp", quality=92)
os.makedirs(f"{res}/mipmap-anydpi-v26", exist_ok=True)
xml = '<?xml version="1.0" encoding="utf-8"?>\n<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n    <background android:drawable="@color/ic_launcher_background" />\n    <foreground android:drawable="@mipmap/ic_launcher_foreground" />\n</adaptive-icon>\n'
for n in ("ic_launcher", "ic_launcher_round"): open(f"{res}/mipmap-anydpi-v26/{n}.xml", "w").write(xml)
ios = root + "/iosApp/iosApp/Assets.xcassets"
big.convert("RGB").save(f"{ios}/AppIcon.appiconset/AppIcon-512@2x.png")
for f in os.listdir(f"{ios}/Splash.imageset"):
    if f.endswith(".png"): os.remove(f"{ios}/Splash.imageset/{f}")
emblem(600, bg=False).save(f"{ios}/Splash.imageset/splash.png")
json.dump({"images": [{"idiom": "universal", "filename": "splash.png", "scale": "1x"}, {"idiom": "universal", "scale": "2x"}, {"idiom": "universal", "scale": "3x"}], "info": {"version": 1, "author": "xcode"}}, open(f"{ios}/Splash.imageset/Contents.json", "w"), indent=2)
cr = root + "/composeApp/src/commonMain/composeResources/drawable"; os.makedirs(cr, exist_ok=True)
emblem(512, bg=False).save(f"{cr}/embleme.webp", quality=92)
