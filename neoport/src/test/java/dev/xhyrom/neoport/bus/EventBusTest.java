package dev.xhyrom.neoport.bus;

import dev.xhyrom.neoport.bus.api.CancellableEvent;
import dev.xhyrom.neoport.bus.api.Event;
import dev.xhyrom.neoport.bus.api.EventPriority;
import dev.xhyrom.neoport.bus.api.SubscribeEvent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventBusTest {
    static class BaseEvent extends Event {}
    static class SubEvent extends BaseEvent {}
    static class CancelEvent extends CancellableEvent {}

    static class InstanceHandlers {
        final List<String> calls = new ArrayList<>();

        @SubscribeEvent
        void ignoredPrivate() {
            this.calls.add("private");
        }

        @SubscribeEvent
        public void onBase(BaseEvent event) {
            this.calls.add("base");
        }
    }

    static class StaticHandlers {
        static final List<String> calls = new ArrayList<>();

        @SubscribeEvent
        public static void onSub(SubEvent event) {
            calls.add("static-sub");
        }
    }

    static class InvalidHandler {
        @SubscribeEvent
        public void bad(Event first, Event second) {}
    }

    @Test
    void priorityOrderAndRegistrationOrder() {
        EventBus bus = new EventBus();
        List<String> calls = new ArrayList<>();
        bus.addListener(EventPriority.LOWEST, false, BaseEvent.class, event -> calls.add("lowest"));
        bus.addListener(EventPriority.NORMAL, false, BaseEvent.class, event -> calls.add("normal-1"));
        bus.addListener(EventPriority.HIGHEST, false, BaseEvent.class, event -> calls.add("highest"));
        bus.addListener(EventPriority.NORMAL, false, BaseEvent.class, event -> calls.add("normal-2"));

        bus.post(new BaseEvent());

        assertEquals(List.of("highest", "normal-1", "normal-2", "lowest"), calls);
    }

    @Test
    void cancelledEventSkipsNormalListeners() {
        EventBus bus = new EventBus();
        List<String> calls = new ArrayList<>();
        bus.addListener(EventPriority.HIGHEST, false, CancelEvent.class, event -> {
            calls.add("a");
            event.setCanceled(true);
        });
        bus.addListener(EventPriority.NORMAL, false, CancelEvent.class, event -> calls.add("b"));
        bus.addListener(EventPriority.LOWEST, true, CancelEvent.class, event -> calls.add("c"));

        CancelEvent event = bus.post(new CancelEvent());

        assertTrue(event.isCanceled());
        assertEquals(List.of("a", "c"), calls);
    }

    @Test
    void superclassListenersHearSubclassEvents() {
        EventBus bus = new EventBus();
        List<String> calls = new ArrayList<>();
        bus.addListener(BaseEvent.class, event -> calls.add("base"));
        bus.addListener(SubEvent.class, event -> calls.add("sub"));

        bus.post(new SubEvent());

        assertEquals(List.of("base", "sub"), calls);
    }

    @Test
    void subscribeEventInstanceAndStaticMethods() {
        EventBus bus = new EventBus();
        InstanceHandlers handlers = new InstanceHandlers();
        bus.register(handlers);
        StaticHandlers.calls.clear();
        bus.register(StaticHandlers.class);

        bus.post(new SubEvent());

        assertEquals(List.of("base"), handlers.calls);
        assertEquals(List.of("static-sub"), StaticHandlers.calls);
    }

    @Test
    void invalidSubscribeMethodThrows() {
        EventBus bus = new EventBus();
        assertThrows(IllegalArgumentException.class, () -> bus.register(new InvalidHandler()));
    }

    @Test
    void defaultAddListenerIsNormalAndNotCancelled() {
        EventBus bus = new EventBus();
        List<String> calls = new ArrayList<>();
        bus.addListener(CancelEvent.class, event -> calls.add("normal"));
        bus.addListener(EventPriority.HIGHEST, false, CancelEvent.class, event -> event.setCanceled(true));

        bus.post(new CancelEvent());

        assertEquals(List.of(), calls);
    }
}
