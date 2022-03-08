package net.orbitgames.brawl.timers;

import java.util.HashMap;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;
 
@Getter
public class TimerType {
 
    public String ability = "";
    public UUID player;
    public long time;
    @Setter public boolean xp;
    private boolean announce;
 
    public HashMap<String, TimerType> timerMap = new HashMap<String, TimerType>();
 
    public TimerType(UUID UUID, long time, boolean announce) {
        this.player = UUID;
        this.time = time;
        this.announce = announce;
    }
}