"""Re-edit the project’s licensed, in-game animal sounds. Input: v0.6.35 assets."""
import numpy as np,sys,hashlib,csv
from scipy.io import wavfile
from scipy.signal import butter,sosfilt
from pathlib import Path
root=Path(__file__).resolve().parents[2]
old=Path(sys.argv[1])
g=root/'src/studio/cloudhopper/game/Calls.java'
names=[];env=[]
r=32000
table=[]
for pet in ['finch','gentoo','cat','glider']:
 for k,src in enumerate([2,4,3,2,5,1,5]):
  source=pet+str(src)
  sr,raw=wavfile.read(old/(source+'.wav'));assert sr==r
  s=raw.astype(float)/32768.
  # Different attacks, scans and releases, selected to leave short arcs quiet.
  offset=[.04,.025,.012,.03,.04,.01,.025][k]
  length=[.22,.41,.32,.48,.15,.225,.225][k]
  if pet=='cat':length=[.21,.37,.30,.43,.137,.188,.22][k]
  if pet=='gentoo':offset*=.32
  start=int(offset*r)
  s=s[start:start+int(length*r)]
  a,b=[(1.01,1.095),(.97,1.035),(1.085,.985),(1.01,1.07),(.99,.855),(.91,1.01),(.965,.83)][k]
  n=round(2*len(s)/(a+b));t=np.arange(n)/n
  x=np.interp(n*(a*t+(b-a)*t*t*.5),np.arange(len(s)),s)
  hi={'finch':6850,'gentoo':3740,'cat':3310,'glider':4650}[pet]
  x=sosfilt(butter(2,[150,hi*(.74 if k>=4 else 1)],btype='bandpass',fs=r,output='sos'),x)
  x*=(np.sin(np.pi*.5*np.clip(t/.095,0,1))*np.sin(np.pi*.5*np.clip((1-t)/(.43 if k>=4 else .27),0,1)))**2
  x*=10**(([-26,-26,-26,-25,-28,-29,-32][k]-(1.6 if pet=='cat' else .5))/20)/np.sqrt(np.mean(x*x))
  x=.43*np.tanh(x/.43)
  x=np.pad(x,(0,(-len(x))%640))
  name=pet+('alt'+str(k+1) if k<5 else 'wake' if k==5 else 'rest')
  path=root/'assets'/(name+'.wav')
  wavfile.write(path,r,np.round(x*32766).astype(np.int16))
  power=np.sqrt(np.mean(x.reshape(-1,640)**2,axis=1))
  env.append('        {'+','.join(map(str,np.round(98*power/max(power)).astype(int)))+',0}, // '+name)
  names.append('"'+name+'"')
  table.append([name,source,len(x)//32,round(20*np.log10(abs(x).max()),2),hashlib.sha256(path.read_bytes()).hexdigest()])
with open(Path(__file__).parent/'variants.csv','w') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['clip','source','ms','peak_dbfs','sha256']);w.writerows(table)
s=g.read_text()
for marker,txt in [('String[] FILES','        '+', '.join(names)),('int[][] LEVELS','\n'.join(env))]:
 pos=s.index(marker);end=s.index('    };',pos)
 s=s[:pos]+s[pos:end].split('        // Alternate')[0].rstrip().rstrip(',')+(',' if 'FILES' in marker else '')+'\n        // Alternate\n'+txt+'\n'+s[end:]
g.write_text(s)
