package dev.xhyrom.neoport.neoforge.client.event;

import dev.xhyrom.neoport.bus.api.Event;
import net.minecraft.world.entity.player.Player;

public abstract class RenderPlayerEvent {
    private RenderPlayerEvent() {}

    public static class Pre extends Event {
        private final Player player;

        public Pre(Player player) {
            this.player = player;
        }

        public Player getEntity() {
            return this.player;
        }
    }
}
