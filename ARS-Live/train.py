import glob,zipfile,io,struct,re,numpy as np,pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.model_selection import GroupKFold
from sklearn.metrics import classification_report,confusion_matrix
L=['dws','ups','wlk','sit','std']; N=128
def feats(a,g,w):
    u=g/(np.linalg.norm(g,axis=1,keepdims=True)+1e-9)
    av=(a*u).sum(1); wv=(w*u).sum(1); am=np.linalg.norm(a,axis=1); wm=np.linalg.norm(w,axis=1)
    ah=np.sqrt(np.maximum(am**2-av**2,0)); wh=np.sqrt(np.maximum(wm**2-wv**2,0))
    out=[]
    for s in (am,av,ah,wm,np.abs(wv),wh):
        m=s.mean(); c=s-m; p=np.abs(np.fft.rfft(c))**2/N
        out+=[m,s.std(),s.min(),s.max(),np.abs(np.diff(s)).mean(),((c[1:]>0)!=(c[:-1]>0)).mean(),float(np.argmax(p[1:])+1)]
        out+=[p[1:6].sum()/N,p[6:9].sum()/N,p[9:16].sum()/N,p[16:32].sum()/N]
    out+=list(np.abs(u).mean(0))
    return np.array(out,dtype=np.float32)
X=[];y=[];sub=[]
z=zipfile.ZipFile('../motion-sense/data/A_DeviceMotion_data.zip')
for n in z.namelist():
    m=re.search(r'/(dws|ups|wlk|sit|std)_\d+/sub_(\d+)\.csv$',n)
    if not m or '__MACOSX' in n: continue
    d=pd.read_csv(io.BytesIO(z.read(n)))
    C=lambda p:d[[p+'.x',p+'.y',p+'.z']].values
    a,g,w=C('userAcceleration'),C('gravity'),C('rotationRate')
    for i in range(0,len(d)-N+1,64):
        X.append(feats(a[i:i+N],g[i:i+N],w[i:i+N]));y.append(L.index(m[1]));sub.append(int(m[2]))
X=np.array(X);y=np.array(y);sub=np.array(sub)
def rf(): return RandomForestClassifier(60,max_depth=14,min_samples_leaf=3,class_weight='balanced',random_state=0,n_jobs=-1)
pred=np.zeros_like(y)
for tr,te in GroupKFold(5).split(X,y,sub): pred[te]=rf().fit(X[tr],y[tr]).predict(X[te])
print(len(y),len(set(sub)));print(classification_report(y,pred,target_names=L,digits=3));print(confusion_matrix(y,pred))
M=rf().fit(X,y)
with open('assets/forest.bin','wb') as f:
    f.write(struct.pack('>i',60))
    for e in M.estimators_:
        t=e.tree_; f.write(struct.pack('>i',t.node_count))
        for i in range(t.node_count):
            f.write(struct.pack('>ifii',int(t.feature[i]),float(t.threshold[i]),int(t.children_left[i]),int(t.children_right[i])))
            if t.children_left[i]<0:
                v=t.value[i][0]; f.write(struct.pack('>5f',*(v/v.sum())))
# parity fixtures
rng=np.random.default_rng(1)
with open('parity.txt','w') as f:
    for _ in range(50):
        a=rng.normal(0,.4,(N,3));g=rng.normal(0,1,3)+rng.normal(0,.05,(N,3));w=rng.normal(0,1,(N,3))
        p=M.predict_proba(feats(a,g,w)[None])[0]
        f.write(' '.join(repr(float(v)) for v in np.concatenate([a.ravel(),g.ravel(),w.ravel(),p]))+'\n')
