import numpy as np,hashlib,csv
from scipy.io import wavfile as wf
from scipy.signal import butter,sosfilt
from pathlib import Path
import sys
# Run from project root and supply the v0.6.35 assets directory.
old=Path(sys.argv[1])
if old.resolve()==Path('assets').resolve():raise ValueError('Use an independent v0.6.35 asset folder')
out=Path('assets')
qa=Path('qa/v0636');qa.mkdir(exist_ok=True)
# Roles: short spring, held climb, light two-part answer, flourish and low hiccup.
Names=['finch','gentoo','cat','glider']
R=32000
def tone(orig,start,end,rate,endrate,high,low=135):
 s=orig[round(R*start):round(R*end)]/32768
 # Continuous pitch contour within the original phrase.
 n=round(len(s)*2/(rate+endrate))
 i=np.arange(n)/float(n)
 x=np.interp((rate*i+(endrate-rate)*i*i/2)*n,np.arange(len(s)),s)
 x=sosfilt(butter(2,[low,high],btype='bandpass',fs=R,output='sos'),x)
 t=np.arange(len(x))/R
 attack=np.minimum(1,t/.014)
 release=np.minimum(1,(t[-1]-t)/min(.068,t[-1]*.26))
 x*=np.sin(np.pi*.5*attack)**2*np.sin(np.pi*.5*release)**2
 return x/(np.mean(x**2)**.5+1e-9)
def read(name):return wf.read(old/(name+'.wav'))[1].astype(float)
levels=[];dur=[];table=[]
for p,pet in enumerate(Names):
 for k in range(5):
  name=pet+str(k+1)
  src=read(name)
  end=len(src)/R
  rate,tail=[(1.02,1.10),(.92,1.07),(1.,1.07),(.96,1.015),(.99,.79)][k]
  a,b=0,end
  if k==0:
   b=min(end,[.236,.195,.305,.233][p])
   if p==2:a=.021;rate=1.045;tail=1.17
  if k==1:
   if p==2:rate=.97;tail=1.09
   if p==0:rate=.875;tail=.99
  if k==2:
   if p==2:a=.03;rate=1.10;tail=1.015
  if k==3 and p==2:rate=.89;tail=.936
  if k==4:
   b=min(end,[.168,.169,.224,.164][p])
   if p==2:a=.021;rate=1.015;tail=.805
  filt=[7000,3600,4050,4900][p]*(.75 if k==4 else 1)
  x=tone(src,a,b,rate,tail,filt)
  note=''
  if k==2:
   # An airborne reply: small lead-in then a longer, quieter trailing call.
   lead=tone(read(pet+'1'),.021,[.135,.138,.177,.15][p],1.04,1.16,filt)
   x=np.r_[lead*.79,np.zeros(round(.061*R)),x*.92]
   note=pet+'1'
  x*=10**(([-25,-25.3,-26,-24.8,-26.6][k]+[-.7,-1.3,-1.4,-.65][p])/20)
  x=.48*np.tanh(x/.48)
  pad=(-len(x))%640
  x=np.pad(x,(0,pad))
  f=out/(name+'.wav')
  wf.write(f,R,np.round(32766*x).astype(np.int16))
  vol=np.sqrt(np.mean(x.reshape(-1,640)**2,axis=1))
  levels.append('        {'+','.join(str(i) for i in np.round(98*vol/max(vol)).astype(int))+',0}, // '+name)
  dur.append(len(x)//32)
  table.append([name, name,note,a,b,rate,tail,len(x)//32,round(20*np.log10(abs(x).max()),1),hashlib.sha256(f.read_bytes()).hexdigest()])
print(dur)
with open(qa/'calls.csv','w') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['clip','v0635_source','lead_in','start_s','end_s','rate_in','rate_out','ms','peak_dbfs','sha256']);w.writerows(table)
p=Path('src/studio/cloudhopper/game/Calls.java')
s=p.read_text();i=s.index('    static final int[][] LEVELS={');j=s.index('    static int index',i)
p.write_text(s[:i]+'    static final int[][] LEVELS={\n'+'\n'.join(levels)+'\n    };\n'+s[j:])
