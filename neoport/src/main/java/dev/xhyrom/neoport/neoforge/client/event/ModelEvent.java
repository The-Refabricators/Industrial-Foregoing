package dev.xhyrom.neoport.neoforge.client.event;

import dev.xhyrom.neoport.bus.api.Event;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;

import java.util.Map;

public abstract class ModelEvent extends Event {
    private ModelEvent() {}

    public static class RegisterAdditional extends ModelEvent {
        public void register(ModelResourceLocation... models) {
        }
    }

    public static class ModifyBakingResult extends ModelEvent {
        private final Map<ModelResourceLocation, BakedModel> models;

        public ModifyBakingResult(Map<ModelResourceLocation, BakedModel> models) {
            this.models = models;
        }

        public Map<ModelResourceLocation, BakedModel> getModels() {
            return this.models;
        }
    }

    public static class BakingCompleted extends ModelEvent {
        private final Map<ModelResourceLocation, BakedModel> models;
        private final ModelBakery modelBakery;

        public BakingCompleted(Map<ModelResourceLocation, BakedModel> models, ModelBakery modelBakery) {
            this.models = models;
            this.modelBakery = modelBakery;
        }

        public Map<ModelResourceLocation, BakedModel> getModels() {
            return this.models;
        }

        public ModelBakery getModelBakery() {
            return this.modelBakery;
        }
    }
}
