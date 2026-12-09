package com.adamk33n3r.runelite.watchdog.ui.alerts;

import com.adamk33n3r.runelite.watchdog.alerts.NpcAnimationAlert;
import com.adamk33n3r.runelite.watchdog.ui.panels.AlertContentPanel;

public class NpcAnimationAlertPanel extends AlertContentPanel<NpcAnimationAlert> {

    public NpcAnimationAlertPanel(NpcAnimationAlert alert, Runnable onChange) {
        super(alert, onChange);
        this.init();
    }

    @Override
    public void buildTypeContent() {
        this.addSpinner("NPC ID", "The ID of the NPC", this.alert.getNpcId(), this.alert::setNpcId)
            .addSpinner("Animation ID", "The ID of the animation the NPC performs", this.alert.getAnimationId(), this.alert::setAnimationId);
    }
}
