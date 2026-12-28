package dev.xhyrom.graft.event.entity.player;

import dev.xhyrom.graft.event.Event;
import net.minecraft.world.entity.player.Player;

public abstract class PlayerEvent {
    private PlayerEvent() {}

    public static class PlayerLoggedInEvent extends Event {
        private final Player player;

        public PlayerLoggedInEvent(Player player) {
            this.player = player;
        }

        public Player getEntity() {
            return this.player;
        }
    }
}
