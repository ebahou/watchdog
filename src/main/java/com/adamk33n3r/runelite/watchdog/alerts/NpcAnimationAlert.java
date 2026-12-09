package com.adamk33n3r.runelite.watchdog.alerts;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NpcAnimationAlert extends Alert {
    private int npcId = 0;
    private int animationId = 0;

    public NpcAnimationAlert() {
        super("New NPC Animation Alert");
    }

    public NpcAnimationAlert(String name) {
        super(name);
    }
}
