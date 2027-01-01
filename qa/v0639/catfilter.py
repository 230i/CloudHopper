from pathlib import Path
import numpy as np,scipy.signal as s,scipy.io.wavfile as wav,re
root=Path('CloudHopper')
j=root/'src/studio/cloudhopper/game/Calls.java'
text=j.read_text()
for p in sorted((root/'assets').glob('cat*.wav')):
 sr,z=wav.read(Path('../v38')/p)
 x=z.astype(float);n=len(x)
 f,px=s.welch(x,sr,nperseg=1024)
 hi=px[f>2300].sum()/px.sum()
 print(p.stem,round(hi,3),int(f[px.argmax()]))
 # Broad gentle de-essing in the upper midrange. Keep original pitch and phrase length.
 y=s.sosfiltfilt(s.butter(2,170,btype='highpass',fs=sr,output='sos'),x)
 if p.stem in ("cat4","catalt2","cat1","catalt1"):
  b,a=s.iirpeak(f[px.argmax()],Q=2,fs=sr);y-=.36*s.filtfilt(b,a,y)
 y=.35*y+.65*s.sosfiltfilt(s.butter(2,2450,fs=sr,output='sos'),y)
 t=np.arange(n)/sr
 y*=np.sin(np.minimum(1,t/.019)*np.pi/2)**2*np.sin(np.minimum(1,t[::-1]/.046)*np.pi/2)**2
 y*=.84 if hi>.20 or '5' in p.stem else .95
 z=np.rint(y.clip(-31000,31000)).astype(np.int16)
 wav.write(p,sr,z)
 rms=np.sqrt(np.mean(z.astype(float).reshape(-1,sr//50)**2,axis=1))
 env=','.join(map(str,np.rint(rms/rms.max()*98).astype(int)))+',0'
 text,c=re.subn(r'\{[0-9,]+\}, // '+p.stem+r'\n','{'+env+'}, // '+p.stem+'\n',text)
 assert c==1
j.write_text(text)
