    for(int mode=0;mode<3;mode++){
        g.start(mode==1,mode==2);
        g.change(Game.RUN);
        g.simulate(100);
        g.pause();
        if(g.state!=Game.PAUSE)throw new AssertionError("pause");
        g.finish();
        if(g.state!=Game.STATS)throw new AssertionError("early exit");
        g.home();
    }
    for(int pet=0;pet<4;pet++){
      g.animal=pet;
      g.start(false,false);g.change(Game.RUN);
      g.simulate(100);g.pause();g.back();
      g.f.clock=.002;g.f.stars=9+pet;
      g.down=true;g.waitingCall=true;g.buttonsOnDown=Game.RUN;
      g.simulate(125);
      int writes=db.writes;
      int score=g.f.score(),stars=g.savedStars;
      if(g.state!=Game.SLEEP||!g.f.over||g.down||g.waitingCall||!g.runSaved||g.buttonsOnDown!=-1||g.voiceStream!=0)throw new AssertionError("entry");
      g.back();g.tap(g.mx,g.my);
      g.active=false;g.tickRest(70);g.active=true;
      if(g.rest.age!=0||g.state!=Game.SLEEP)throw new AssertionError("background or tap");
      g.finish();g.saveRun();g.simulate(10000);
      float zoom=g.resultScale();
      g.tap(g.mx+(-53)*zoom,g.my+151*zoom);
      if(g.state!=Game.SLEEP)throw new AssertionError("input leaked");
      for(int frame=0;frame<180;frame++)g.tickRest(1f/60);
      if(g.f.score()!=score||db.writes!=writes||g.savedStars!=stars||!g.rest.ready())throw new AssertionError("duplicate");
      g.tap(g.mx+40*zoom,g.my+79*zoom);
      if(g.state!=Game.MISSIONS)throw new AssertionError("goals");
      g.back();
      if(g.state!=Game.SLEEP||!g.rest.ready())throw new AssertionError("return");
      g.tap(g.mx+(pet%2==0?-164:164)*zoom,g.my+151*zoom);
      if(g.state!=(pet%2==0?Game.READY:Game.HOME))throw new AssertionError("exit");
    }
    g.start(false,true);g.change(Game.RUN);g.f.reset(735,false,true);g.f.over=true;
    g.finish();int wins=g.won;g.saveRun();g.finish();
    if(g.state!=Game.STATS||g.won!=wins)throw new AssertionError("race");
    report("PASS pause/quit in all modes, 4 sleepers, frozen background clock, blocked inputs, score saved once, journal/replay/home and race finish");
    g.home();g.journal.load(0,0,0,0);
    g.start(false,false);g.wake(1000);g.down=true;
    g.simulate(1160);
    if(g.f.time!=0||g.f.clock!=Flight.DAY)throw new AssertionError("daylight during wake");
    g.simulate(1370);g.simulate(1520);g.simulate(1590);
    if(!g.f.held||Math.abs(g.f.time-.07)>Flight.STEP)throw new AssertionError("wake hold");
    g.f.steered=true;g.f.stars=15;g.f.activeSlides=g.f.clean=3;g.f.travel=11000;
    g.collectGoals();g.collectGoals();
    if(g.noticeIn!=4||g.notices[3]!=-101||g.notices[0]!=-1||g.notices[1]!=-2||g.notices[2]!=-3||g.journal.rank!=1)throw new AssertionError("simultaneous goals");
    g.pause();g.simulate(4700);
    if(g.noticeOut!=0)throw new AssertionError("paused notices");
    g.start(false,false);
    if(g.noticeIn!=0||g.waking!=0)throw new AssertionError("stale wake/notice");
    report("PASS nest wake, sunlight, held dive, simultaneous goals, pause, restart");
    for(int pet=0;pet<4;pet++){
        g.animal=pet;g.mask=31;g.voice=true;
        for(int k=0;k<4;k++){
            g.start(false,false);g.change(Game.RUN);g.f.time=20;
            g.f.onGround=false;g.f.vy=-300;g.f.cleanRelease=true;
            if(!g.speak(false,k))throw new AssertionError("missing call");
            g.down=true;g.syncVoice();if(k==Calls.CLOUD||k==Calls.STREAK){if(g.fadeStart>=0)throw new AssertionError("early cut");g.f.time+=.215;g.syncVoice();}
            if(g.fadeStart<0||g.beak()!=Calls.envelope(g.playingClip,(g.f.time-g.lastVoice)*g.voicePitch))throw new AssertionError("fade timing");
            g.f.time+=.13;g.syncVoice();
            if(g.voiceStream!=0||g.beak()!=0)throw new AssertionError("late stop");
        }
    }
    report("PASS 16 dive interruptions, closed mouth and stream stopped after short cloud protection and fade");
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
