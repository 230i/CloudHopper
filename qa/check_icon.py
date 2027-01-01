"""Preserve the original v0.6.28 launcher artwork restored in v0.6.33."""
from hashlib import sha256
from pathlib import Path
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[1]
EXPECTED = {
    "res/drawable/hopper_mark.xml": "8712e5bea7be440f0171591755d00bcfd952787e3946ff8199de31d7c412858e",
    "res/drawable-xxxhdpi/hopper_flight.png": "34b80d3cc3cd1850b8457cf73a3f2ea8eb13b80f1ca86c757c74805bbe1df09e",
    "res/drawable-xxxhdpi/hopper_sky.png": "af9ef3d2901071bbe1a66fdc34e2ae3b4ae9a9b76a61d6c6626711c1fad12c92",
    "res/mipmap-anydpi-v26/cloud.xml": "b5fff18e5de13f1ed489f24dfdd71e30f79ba81f7430ae58b9dcf02f6a3cad68",
    "res/mipmap-anydpi-v33/cloud.xml": "92bee8272f2a3f4f07685af7d6569c535886850e05c3a6fb96d2d064ecc5946a",
}

def main():
    names = {Path(name).stem for name in EXPECTED}
    actual = {p.relative_to(ROOT).as_posix() for p in (ROOT / "res").glob("*/*")
              if p.stem in names and p.parent.name.startswith(("drawable", "mipmap"))}
    if actual != EXPECTED.keys():
        raise SystemExit(f"Unexpected launcher resource set: {sorted(actual ^ EXPECTED.keys())}")
    for name, digest in EXPECTED.items():
        if sha256((ROOT / name).read_bytes()).hexdigest() != digest:
            raise SystemExit(f"Classic icon changed: {name}")
    app = ElementTree.parse(ROOT / "AndroidManifest.xml").find("application")
    for key in ("icon", "roundIcon"):
        if app.get("{http://schemas.android.com/apk/res/android}" + key) != "@mipmap/cloud":
            raise SystemExit(f"Unexpected Android launcher reference: {key}")
    print("PASS Cloud Hopper classic launcher icon")


if __name__ == "__main__":
    main()
