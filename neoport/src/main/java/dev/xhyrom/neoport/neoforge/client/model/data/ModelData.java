package dev.xhyrom.neoport.neoforge.client.model.data;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public final class ModelData {
    public static final ModelData EMPTY = new ModelData(Map.of());
    private final Map<ModelProperty<?>, Object> values;

    private ModelData(Map<ModelProperty<?>, Object> values) {
        this.values = values;
    }

    public boolean has(ModelProperty<?> property) {
        return this.values.containsKey(property);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T> T get(ModelProperty<T> property) {
        return (T) this.values.get(property);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final Map<ModelProperty<?>, Object> values = new HashMap<>();

        public <T> Builder with(ModelProperty<T> property, T value) {
            this.values.put(property, value);
            return this;
        }

        public ModelData build() {
            if (this.values.isEmpty()) return EMPTY;
            return new ModelData(Map.copyOf(this.values));
        }
    }
}
