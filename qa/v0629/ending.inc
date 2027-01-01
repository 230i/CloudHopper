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
      g.tap(g.mx+(pet%2==0?-53:133)*zoom,g.my+151*zoom);
      if(g.state!=(pet%2==0?Game.READY:Game.HOME))throw new AssertionError("exit");
    }
    g.start(false,true);g.change(Game.RUN);g.f.over=true;
    g.finish();int wins=g.won;g.saveRun();g.finish();
    if(g.state!=Game.STATS||g.won!=wins)throw new AssertionError("race");
    report("PASS pause/quit in all modes, 4 sleepers, frozen background clock, blocked inputs, score saved once, journal/replay/home and race finish");
