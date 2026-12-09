package com.adamk33n3r.runelite.watchdog;

import com.adamk33n3r.runelite.watchdog.alerts.Alert;
import com.adamk33n3r.runelite.watchdog.alerts.NpcAnimationAlert;
import com.adamk33n3r.runelite.watchdog.serialization.WatchdogGsonFactory;

import net.runelite.api.Actor;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.events.AnimationChanged;

import com.google.gson.Gson;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.stream.Stream;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;

@RunWith(MockitoJUnitRunner.Silent.class)
public class NpcAnimationAlertEventHandlerTest extends AlertTestBase {
    private static final int NPC_ID = 8615;
    private static final int ANIMATION_ID = 8430;

    @InjectMocks
    EventHandler eventHandler;

    @Before
    public void setup() {
        Mockito.doNothing().when(this.watchdogPlugin).processAlert(any(), any(), anyBoolean());
    }

    // region Helpers

    private NpcAnimationAlert makeAlert(int npcId, int animationId) {
        NpcAnimationAlert alert = new NpcAnimationAlert("test");
        alert.setNpcId(npcId);
        alert.setAnimationId(animationId);
        return alert;
    }

    private void mockAlertManager(NpcAnimationAlert alert) {
        Mockito.doAnswer(inv -> {
            Class<?> clazz = inv.getArgument(0);
            if (clazz == NpcAnimationAlert.class) return Stream.of(alert);
            return Stream.empty();
        }).when(this.alertManager).getAllEnabledAlertsOfType(any());
    }

    private NPC mockNpc(String name, int id, int animation) {
        NPC npc = Mockito.mock(NPC.class);
        Mockito.when(npc.getName()).thenReturn(name);
        Mockito.when(npc.getId()).thenReturn(id);
        Mockito.when(npc.getAnimation()).thenReturn(animation);
        return npc;
    }

    private AnimationChanged animationChanged(Actor actor) {
        AnimationChanged event = new AnimationChanged();
        event.setActor(actor);
        return event;
    }

    // endregion

    @Test
    public void matchingNpcAndAnimation_fires() {
        NpcAnimationAlert alert = this.makeAlert(NPC_ID, ANIMATION_ID);
        this.mockAlertManager(alert);

        this.eventHandler.onAnimationChanged(this.animationChanged(this.mockNpc("Vardorvis", NPC_ID, ANIMATION_ID)));

        Mockito.verify(this.watchdogPlugin).processAlert(eq(alert), any(), eq(false));
    }

    @Test
    public void matchingNpcAndAnimation_passesNameIdAndAnimationAsTriggerValues() {
        NpcAnimationAlert alert = this.makeAlert(NPC_ID, ANIMATION_ID);
        this.mockAlertManager(alert);

        this.eventHandler.onAnimationChanged(this.animationChanged(this.mockNpc("Vardorvis", NPC_ID, ANIMATION_ID)));

        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(this.watchdogPlugin).processAlert(eq(alert), captor.capture(), eq(false));
        assertArrayEquals(new String[]{ "Vardorvis", "" + NPC_ID, "" + ANIMATION_ID }, captor.getValue());
    }

    @Test
    public void differentAnimation_doesNotFire() {
        NpcAnimationAlert alert = this.makeAlert(NPC_ID, ANIMATION_ID);
        this.mockAlertManager(alert);

        this.eventHandler.onAnimationChanged(this.animationChanged(this.mockNpc("Vardorvis", NPC_ID, ANIMATION_ID + 1)));

        Mockito.verify(this.watchdogPlugin, Mockito.never()).processAlert(any(), any(), anyBoolean());
    }

    @Test
    public void differentNpcId_doesNotFire() {
        NpcAnimationAlert alert = this.makeAlert(NPC_ID, ANIMATION_ID);
        this.mockAlertManager(alert);

        this.eventHandler.onAnimationChanged(this.animationChanged(this.mockNpc("Vardorvis", NPC_ID + 1, ANIMATION_ID)));

        Mockito.verify(this.watchdogPlugin, Mockito.never()).processAlert(any(), any(), anyBoolean());
    }

    @Test
    public void playerAnimation_doesNotFire() {
        NpcAnimationAlert alert = this.makeAlert(NPC_ID, ANIMATION_ID);
        this.mockAlertManager(alert);

        Player player = Mockito.mock(Player.class);
        Mockito.when(player.getAnimation()).thenReturn(ANIMATION_ID);
        this.eventHandler.onAnimationChanged(this.animationChanged(player));

        Mockito.verify(this.watchdogPlugin, Mockito.never()).processAlert(any(), any(), anyBoolean());
    }

    @Test
    public void nullActor_doesNotFire() {
        NpcAnimationAlert alert = this.makeAlert(NPC_ID, ANIMATION_ID);
        this.mockAlertManager(alert);

        this.eventHandler.onAnimationChanged(this.animationChanged(null));

        Mockito.verify(this.watchdogPlugin, Mockito.never()).processAlert(any(), any(), anyBoolean());
    }

    @Test
    public void serialization_roundTripsIdsAndType() {
        Gson gson = WatchdogGsonFactory.create(this.clientGson);
        NpcAnimationAlert alert = this.makeAlert(NPC_ID, ANIMATION_ID);

        String json = gson.toJson(alert, Alert.class);
        Alert result = gson.fromJson(json, Alert.class);

        assertTrue(result instanceof NpcAnimationAlert);
        assertEquals(NPC_ID, ((NpcAnimationAlert) result).getNpcId());
        assertEquals(ANIMATION_ID, ((NpcAnimationAlert) result).getAnimationId());
        assertEquals(TriggerType.NPC_ANIMATION, result.getType());
    }
}
