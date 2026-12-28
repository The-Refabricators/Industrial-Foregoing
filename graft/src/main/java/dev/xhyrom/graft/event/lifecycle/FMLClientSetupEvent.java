package dev.xhyrom.graft.event.lifecycle;

import dev.xhyrom.graft.event.Event;

public class FMLClientSetupEvent extends Event {
    /** Setup is single threaded on Fabric, so the work runs immediately. */
    public void enqueueWork(Runnable work) {
        work.run();
    }
}
