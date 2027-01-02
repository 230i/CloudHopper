    for(int pet=0;pet<4;pet++){
        g.animal=pet;g.mask=31;g.voice=true;
        g.start(false,false);g.change(Game.RUN);
        g.f.onGround=false;g.f.celebrate=true;g.f.vy=-290;g.f.y=Flight.CLOUD_LINE-34;
        g.f.chain=3;g.f.time=20;g.f.priorAnswer=-10;g.f.lastAnswer=20;g.pool.fail=true;
        g.event(Flight.ANSWER);
        if(g.f.lastAnswer!=-10||g.voiceStream!=0)throw new AssertionError("declined cloud");
        g.pool.fail=false;
        g.event(Flight.ANSWER);
        if(g.f.lastAnswer!=20||g.playingClip!=Calls.soar(pet)||g.cadence.until<20.68)throw new AssertionError("deep cloud");
        g.f.time+=.24;g.down=true;g.syncVoice();if(g.fadeStart>=0)throw new AssertionError("onset cut");
        g.f.time+=.06;g.syncVoice();if(g.fadeStart<0)throw new AssertionError("missing fade");
        g.f.time+=.18;g.syncVoice();if(g.beak()!=0||g.voiceStream!=0)throw new AssertionError("release");
        g.f.time+=8;g.f.vy=-175;g.down=false;
        if(!g.speak(false,Calls.CLOUD)||g.playingClip==Calls.soar(pet))throw new AssertionError("glance");
        g.f.time+=8;g.f.vy=-325;g.f.chain=1;
        if(!g.speak(false,Calls.CLOUD)||g.playingClip==Calls.soar(pet))throw new AssertionError("regular cloud");
        if(Calls.preview(pet,Calls.CLOUD,2)!=Calls.soar(pet))throw new AssertionError("preview long");
    }
    report("PASS four deep clouds, near miss, ordinary touch, failure retry, protected onset, fade and preview");
