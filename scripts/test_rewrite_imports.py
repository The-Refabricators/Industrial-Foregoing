import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from rewrite_imports import check_text, rewrite_text


class RewriteImportsTest(unittest.TestCase):
    def test_capabilities_map_to_capability_package(self):
        self.assertEqual(
            "import dev.xhyrom.graft.capability.Capabilities;",
            rewrite_text("import dev.xhyrom.neoport.neoforge.capabilities.Capabilities;"),
        )
        self.assertEqual(
            "import dev.xhyrom.graft.capability.Capabilities;",
            rewrite_text("import net.neoforged.neoforge.capabilities.Capabilities;"),
        )

    def test_fluids_map_to_fluid_package(self):
        self.assertEqual(
            "import dev.xhyrom.graft.fluid.FluidStack;",
            rewrite_text("import net.neoforged.neoforge.fluids.FluidStack;"),
        )
        self.assertEqual(
            "import dev.xhyrom.graft.fluid.capability.IFluidHandler;",
            rewrite_text("import dev.xhyrom.neoport.neoforge.fluids.capability.IFluidHandler;"),
        )

    def test_bus_api_flattens_into_event_package(self):
        self.assertEqual(
            "import dev.xhyrom.graft.event.SubscribeEvent;",
            rewrite_text("import net.neoforged.bus.api.SubscribeEvent;"),
        )

    def test_fml_util_maps_to_util_package(self):
        self.assertEqual(
            "dev.xhyrom.graft.util.ObfuscationReflectionHelper.findMethodWithReturnType",
            rewrite_text("dev.xhyrom.neoport.fml.util.ObfuscationReflectionHelper.findMethodWithReturnType"),
        )

    def test_root_client_entrypoint_renames(self):
        self.assertEqual(
            "import dev.xhyrom.graft.client.GraftClient;",
            rewrite_text("import net.neoforged.NeoPortClient;"),
        )
        self.assertEqual(
            "dev.xhyrom.graft.Graft",
            rewrite_text("dev.xhyrom.neoport.NeoPort"),
        )

    def test_common_tags_nested_field_preserved(self):
        self.assertEqual(
            "dev.xhyrom.graft.tag.Tags.Items",
            rewrite_text("dev.xhyrom.neoport.neoforge.common.Tags.Items"),
        )

    def test_deleted_classes_are_rejected(self):
        for old in (
            "dev.xhyrom.neoport.neoforge.fluids.SimpleFluidContent",
            "net.neoforged.neoforge.items.wrapper.SidedInvWrapper",
        ):
            with self.assertRaises(ValueError):
                rewrite_text(old)

    def test_external_forge_config_api_classes_are_left_alone(self):
        text = "import net.neoforged.fml.config.ModConfig;\nimport net.neoforged.neoforge.common.ModConfigSpec;"
        self.assertEqual(text, rewrite_text(text))
        self.assertEqual([], check_text(text))

    def test_check_flags_unknown_references(self):
        problems = check_text("import net.neoforged.fml.common.Mod;")
        self.assertEqual(1, len(problems))


if __name__ == "__main__":
    unittest.main()
