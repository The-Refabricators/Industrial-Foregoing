package dev.xhyrom.graft.event;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** A small event bus. Listeners also receive subclasses of the event type they were registered for. */
public class EventBus implements IEventBus {
    private record Listener(EventPriority priority, boolean receiveCanceled, Class<?> type, Consumer<Event> consumer) {}

    private record Targets(Listener[] listeners, boolean cancellable) {
        static final Targets NONE = new Targets(new Listener[0], false);
    }

    private final List<Listener> listeners = new ArrayList<>();
    private final Map<Class<?>, Targets> cache = new ConcurrentHashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public void register(Object target) {
        boolean isStatic = target instanceof Class<?>;
        Class<?> owner = isStatic ? (Class<?>) target : target.getClass();
        for (Method method : owner.getMethods()) {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
            if (annotation == null || Modifier.isStatic(method.getModifiers()) != isStatic) continue;
            if (method.getParameterCount() != 1 || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                throw new IllegalArgumentException("@SubscribeEvent method " + method + " must take exactly one event");
            }
            MethodHandle handle;
            try {
                method.setAccessible(true);
                handle = MethodHandles.lookup().unreflect(method);
            } catch (IllegalAccessException e) {
                throw new IllegalArgumentException("Cannot access " + method, e);
            }
            MethodHandle bound = isStatic ? handle : handle.bindTo(target);
            Class<Event> eventType = (Class<Event>) method.getParameterTypes()[0];
            this.addListener(annotation.priority(), annotation.receiveCanceled(), eventType, event -> {
                try {
                    bound.invoke(event);
                } catch (RuntimeException | Error e) {
                    throw e;
                } catch (Throwable e) {
                    throw new RuntimeException("Error in event listener " + method, e);
                }
            });
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Class<T> eventType, Consumer<T> consumer) {
        this.listeners.add(new Listener(priority, receiveCanceled, eventType, (Consumer<Event>) (Consumer<?>) consumer));
        this.cache.clear();
    }

    private synchronized Targets collect(Class<?> type) {
        Targets cached = this.cache.get(type);
        if (cached != null) return cached;
        List<Listener> matched = new ArrayList<>();
        for (Listener listener : this.listeners) {
            if (listener.type().isAssignableFrom(type)) matched.add(listener);
        }
        matched.sort(Comparator.comparing(Listener::priority));
        Targets targets = matched.isEmpty()
                ? new Targets(Targets.NONE.listeners(), ICancellableEvent.class.isAssignableFrom(type))
                : new Targets(matched.toArray(new Listener[0]), ICancellableEvent.class.isAssignableFrom(type));
        this.cache.put(type, targets);
        return targets;
    }

    @Override
    public <T extends Event> T post(T event) {
        Targets targets = this.cache.get(event.getClass());
        if (targets == null) targets = this.collect(event.getClass());
        Listener[] listeners = targets.listeners();
        if (listeners.length == 0) return event;
        if (!targets.cancellable()) {
            for (Listener listener : listeners) listener.consumer().accept(event);
            return event;
        }
        ICancellableEvent cancellable = (ICancellableEvent) event;
        for (Listener listener : listeners) {
            if (!listener.receiveCanceled() && cancellable.isCanceled()) continue;
            listener.consumer().accept(event);
        }
        return event;
    }
}
