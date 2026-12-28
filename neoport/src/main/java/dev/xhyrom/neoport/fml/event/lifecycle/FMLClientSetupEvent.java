package dev.xhyrom.neoport.fml.event.lifecycle;

import dev.xhyrom.neoport.bus.api.Event;

public class FMLClientSetupEvent extends Event {
    /** Setup is single threaded on Fabric, so the work runs immediately. */
    public void enqueueWork(Runnable work) {
        work.run();
    }
}
