"""Check the actual packaged bytecode. Fail closed if a QA wallet reaches release."""
from zipfile import ZipFile
import sys
apk, variant=sys.argv[1:]
if variant not in ('-public','-test'):raise SystemExit('Unknown variant')
with ZipFile(apk) as z:
    dex=b''.join(z.read(f) for f in z.namelist() if f.endswith('.dex'))
    if b'studio/cloudhopper/game/Shop;' not in dex:raise SystemExit('Missing shop')
    keys=[b'play.build',b'play.start',b'play.spent',b'play.flock',b'play.pet']
    if any((key in dex)!=(variant=='-test') for key in keys):raise SystemExit('Wrong wallet')
    # 31i const, 99999 as little-endian int
    if (b'\x9f\x86\x01\x00' in dex)!=(variant=='-test'):raise SystemExit('Wrong starting funds')
print('PASS shop variant',variant)
