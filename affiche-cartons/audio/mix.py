import subprocess,sys
V=[("l0",0.35),("l1",3.55),("l2",8.3),("l3",13.85),("l4",20.1)]
X=[("pop",0.15,.8),("whoosh",2.4,.35),("whoosh",3.05,.5),("whoosh",7.85,.5),("whoosh",13.45,.5),("whoosh",18.85,.5),
   ("flaps",3.6,.6)]+[("snip",t,.7) for t in (5.04,5.43,5.81,6.20,6.58,6.97)]+[
   ("fold",8.95,.8),("fold",10.85,.8),("lidopen",14.1,.7),("drop",15.68,.9),("lidclose",16.47,.8),
   ("good",19.45,.6),("bad",19.75,.45),("drop",20.5,.35),("mess",20.6,.7),("sparkle",21.4,.5),("boxfloor",21.6,.7)]
music = len(sys.argv)>2 and sys.argv[2]=="music"
D=26.5
inp=[];fc=[]
for i,(k,t) in enumerate(V):
    inp+=["-i",f"trim/{k}.wav"]; fc.append(f"[{i}]adelay={int(t*1000)}:all=1,volume=1.0[v{i}]")
fc.append("".join(f"[v{i}]" for i in range(len(V)))+f"amix=inputs={len(V)}:normalize=0,apad=whole_dur={D}[voice]")
n=len(V)
for j,(k,t,g) in enumerate(X):
    inp+=["-i",f"trim/sfx_{k}.wav"]; fc.append(f"[{n+j}]adelay={int(t*1000)}:all=1,volume={g*0.5}[x{j}]")
fc.append("".join(f"[x{j}]" for j in range(len(X)))+f"amix=inputs={len(X)}:normalize=0,apad=whole_dur={D}[sfx]")
mixin="[voice][sfx]"; cnt=2
if music:
    m=n+len(X); inp+=["-stream_loop","-1","-i","bed.mp3"]
    fc.append("[voice]asplit=2[voice][vkey]")
    fc.append(f"[{m}]aresample=48000,atrim=0:{D},volume=0.26,afade=t=in:d=0.6,afade=t=out:st={D-2.2}:d=2.2[bed0]")
    fc.append("[bed0][vkey]sidechaincompress=threshold=0.03:ratio=6:attack=30:release=400[bed]")
    mixin+="[bed]"; cnt=3
fc.append(f"{mixin}amix=inputs={cnt}:normalize=0,atrim=0:{D},loudnorm=I=-16:TP=-1.5:LRA=11,aresample=48000[out]")
cmd=["ffmpeg","-v","error","-y"]+inp+["-filter_complex",";".join(fc),"-map","[out]","-c:a","pcm_s16le",sys.argv[1]]
subprocess.run(cmd,check=True)
