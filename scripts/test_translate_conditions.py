import copy
import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from translate_conditions import translate_document


class TranslateConditionsTest(unittest.TestCase):
    def test_item_exists_maps_to_registry_contains(self):
        doc = {
            "type": "minecraft:crafting_shaped",
            "neoforge:conditions": [
                {"type": "neoforge:item_exists", "item": "patchouli:guide_book"}
            ],
        }
        result = translate_document(doc)
        self.assertNotIn("neoforge:conditions", result)
        self.assertEqual(
            result["fabric:load_conditions"],
            [
                {
                    "condition": "fabric:registry_contains",
                    "registry": "minecraft:item",
                    "values": ["patchouli:guide_book"],
                }
            ],
        )
        self.assertEqual(result["type"], "minecraft:crafting_shaped")

    def test_not_tag_empty_maps_to_not_tags_populated(self):
        doc = {
            "neoforge:conditions": [
                {
                    "type": "neoforge:not",
                    "value": {
                        "type": "neoforge:tag_empty",
                        "tag": "c:raw_materials/yellorium",
                    },
                }
            ]
        }
        result = translate_document(doc)
        self.assertEqual(
            result["fabric:load_conditions"],
            [
                {
                    "condition": "fabric:not",
                    "value": {
                        "condition": "fabric:not",
                        "value": {
                            "condition": "fabric:tags_populated",
                            "registry": "minecraft:item",
                            "values": ["c:raw_materials/yellorium"],
                        },
                    },
                }
            ],
        )

    def test_mod_loaded_and_multiple_conditions(self):
        doc = {
            "neoforge:conditions": [
                {"type": "neoforge:mod_loaded", "modid": "pneumaticcraft"},
                {"type": "neoforge:item_exists", "item": "minecraft:iron_ingot"},
            ]
        }
        result = translate_document(doc)
        self.assertEqual(
            result["fabric:load_conditions"],
            [
                {"condition": "fabric:all_mods_loaded", "values": ["pneumaticcraft"]},
                {
                    "condition": "fabric:registry_contains",
                    "registry": "minecraft:item",
                    "values": ["minecraft:iron_ingot"],
                },
            ],
        )

    def test_and_or_conditions_translate_recursively(self):
        doc = {
            "neoforge:conditions": [
                {
                    "type": "neoforge:or",
                    "values": [
                        {"type": "neoforge:mod_loaded", "modid": "a"},
                        {
                            "type": "neoforge:and",
                            "values": [
                                {"type": "neoforge:item_exists", "item": "b:item"}
                            ],
                        },
                    ],
                }
            ]
        }
        result = translate_document(doc)
        self.assertEqual(
            result["fabric:load_conditions"],
            [
                {
                    "condition": "fabric:or",
                    "values": [
                        {"condition": "fabric:all_mods_loaded", "values": ["a"]},
                        {
                            "condition": "fabric:and",
                            "values": [
                                {
                                    "condition": "fabric:registry_contains",
                                    "registry": "minecraft:item",
                                    "values": ["b:item"],
                                }
                            ],
                        },
                    ],
                }
            ],
        )

    def test_unknown_condition_raises_and_does_not_mutate_input(self):
        doc = {
            "neoforge:conditions": [{"type": "neoforge:mystery", "x": 1}],
            "other": "keep",
        }
        original = copy.deepcopy(doc)
        with self.assertRaises(ValueError) as ctx:
            translate_document(doc)
        self.assertIn("neoforge:mystery", str(ctx.exception))
        self.assertEqual(doc, original)

    def test_no_conditions_untouched(self):
        doc = {"type": "minecraft:crafting_shapeless", "ingredients": []}
        self.assertEqual(translate_document(doc), doc)
        self.assertIsNot(translate_document(doc), doc)


if __name__ == "__main__":
    unittest.main()
