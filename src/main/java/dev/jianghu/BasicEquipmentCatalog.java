package dev.jianghu;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.registries.DeferredRegister;

final class BasicEquipmentCatalog {
    private BasicEquipmentCatalog() {}

    static List<Entry> register(DeferredRegister.Items items) {
        List<Entry> catalog = new ArrayList<>();
        add(items, catalog, Kind.FIST, """
                training_band knuckle_duster riveted_knuckles talon_glove
                iron_gauntlet:2 hooked_gauntlet:2 white_silk_glove:2 verdigris_glove:3
                ebony_claw:3 deck_glove:2 mountain_gauntlet:3 oven_glove:2
                """);
        add(items, catalog, Kind.SABER, """
                tailor_shears melon_knife folded_saber garden_shears
                replica_war_saber hand_saw iron_saber butcher_knife
                heavy_cleaver:2 ringback_saber:2 curved_longblade:2 redsteel_saber:3
                blackridge_saber:3 gilded_war_saber:3 carving_knife:2 splitback_saber:3
                feather_saber:2 hatchet:2
                """);
        add(items, catalog, Kind.WHIP, """
                hemp_rope silk_ribbon leather_strap iron_whip
                braided_bronze_whip:2 long_leather_whip:2 segmented_whip:3 floral_whip:3
                silver_whip:3 scarlet_whip:3 scarlet_tassel:3 feather_duster:2
                thunder_whip:2 climbing_line horse_reins bamboo_pointer:2
                """);
        add(items, catalog, Kind.STAFF, """
                polished_stick wooden_stool cane_fishing_rod plain_staff
                iron_staff smith_hammer:2 walking_cane:2 spiked_club:2
                fire_poker:2 purple_bamboo_staff:3 bronze_pestle:3 ironbound_staff:3
                pilgrim_staff:3 bone_flute:2 gilt_staff:2 linked_batons:2
                hardwood_roller:3
                """);
        add(items, catalog, Kind.SWORD, """
                peachwood_sword ink_brush dagger longsword
                iron_jian painted_fan:2 keen_edge_jian:2 ceremonial_jian:2
                river_song_jian:2 folded_steel_jian:3 white_crane_jian:3 ink_bamboo_jian:3
                empty_valley_jian:3 jetstone_jian:3 dipper_jian:3 temple_jian:3
                bamboo_sprig corsair_jian:3 cloud_copper_jian:2
                """);
        add(items, catalog, Kind.CONCEALED, """
                glass_marble river_pebble silver_throwing_blade throwing_knife
                embroidery_needle coin_dart reed_dart weighted_die:2
                triangular_dart:3 brass_spike:2 feather_dart:3 dark_iron_needle:3
                petal_dart:2 star_dart:2 meteor_needle:2 tide_needle:2
                prism_shard:3 steel_pellet frost_bead:3
                """);
        add(items, catalog, Kind.COAT, """
                rose_bib night_cloak homespun_tunic rain_cape
                quilted_silk_vest hide_armor water_pattern_tunic gauze_skirt
                chainmail_vest:2 captain_dress_coat:2 swallow_robe:2 bronze_cuirass:2
                gilded_mail:2 winter_plum_tunic:2 brocade_cassock:3 shell_silk_coat:3
                crane_feather_robe:3 mist_robe:3 blacksteel_cuirass:3 violet_cloud_coat:3
                """);
        add(items, catalog, Kind.HEAD, """
                carved_hairpin round_spectacles straw_hat floral_circlet
                black_eye_wrap hide_cap wool_scarf greenstone_pin
                filigree_hairpin deck_hat:2 folded_taoist_cap:2 black_cloth_cap:2
                square_headcloth:2 gilt_lacquer_pin:2 iron_visor:3 serpent_mask:3
                tied_headcloth:2 court_hat:2 little_flower_crown gold_thread_veil:2
                """);
        add(items, catalog, Kind.FOOT, """
                straw_sandals cloth_shoes embroidered_shoes wooden_clogs
                peach_leaf_slippers:2 hide_boots taoist_shoes snow_boots:2
                runner_boots:2 flat_sole_shoes:2 venom_guard_boots:3 red_lacquer_boots:3
                wind_step_boots:3 official_boots:2
                """);
        add(items, catalog, Kind.CHARM, """
                bronze_necklace paper_amulet gold_necklace bone_pendant
                wooden_prayer_beads:2 temple_jade_pendant:2 river_jade_pendant:3 longevity_pendant:2
                blackstone_lock:3 sandalwood_beads:3 bone_jade_chain:3 obsidian_necklace:3
                """);
        add(items, catalog, Kind.RING, """
                woven_grass_ring bronze_ring gold_ring greenstone_thumb_ring:3
                filigree_ring:2 ice_crystal_ring:3 blacksteel_ring:3 inlaid_ring:2
                """);
        add(items, catalog, Kind.WRIST, """
                coarse_cloth_bracer leather_gloves shagreen_bracer:2 gilt_thread_bracer:2
                wood_bead_bracelet:2 white_jade_bracelet:2 bronze_handguard:2 concealed_bracer:3
                black_iron_bracer:3 scarlet_handguard:3 serpent_scale_bracer:3 forged_bracer:3
                """);
        registerAdditionalEquipment(items, catalog);
        return List.copyOf(catalog);
    }

    private static void registerAdditionalEquipment(DeferredRegister.Items items, List<Entry> catalog) {
        var resource = Objects.requireNonNull(BasicEquipmentCatalog.class.getResourceAsStream("additional_equipment.tsv"),
                "Missing additional equipment catalog");
        try (var reader = new BufferedReader(new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null;) {
                if (!line.isBlank() && !line.startsWith("#")) {
                    String[] fields = line.split("\t");
                    String id = "equipment_" + Integer.parseInt(fields[0]);
                    registerEntry(items, catalog, Kind.valueOf(fields[1]), id, Integer.parseInt(fields[2]));
                }
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read the additional equipment catalog", exception);
        }
    }

    private static void add(DeferredRegister.Items items, List<Entry> catalog, Kind kind, String group) {
        for (String entry : group.strip().split("\\s+")) {
            String[] fields = entry.split(":");
            String id = fields[0];
            int grade = fields.length == 1 ? 1 : Integer.parseInt(fields[1]);
            registerEntry(items, catalog, kind, id, grade);
        }
    }

    private static void registerEntry(DeferredRegister.Items items, List<Entry> catalog, Kind kind, String id, int grade) {
        var item = items.register(id, () -> kind.create(id, grade));
        catalog.add(new Entry(id, kind, grade, item));
    }

    record Entry(String id, Kind kind, int grade, Supplier<Item> item) {}

    enum Kind {
        FIST, SABER, WHIP, STAFF, SWORD, CONCEALED, COAT, HEAD, FOOT, CHARM, RING, WRIST;

        private Item create(String id, int grade) {
            Tier tier = switch (grade) {
                case 1 -> Tiers.WOOD;
                case 2 -> Tiers.STONE;
                case 3 -> Tiers.IRON;
                default -> throw new IllegalArgumentException("Unknown equipment grade: " + grade);
            };
            return switch (this) {
                case FIST -> JianghuEquipment.weapon(id, tier, 1, -1.6F, 3 + grade);
                case SABER -> JianghuEquipment.weapon(id, tier, 4, -2.7F, grade);
                case WHIP -> JianghuEquipment.whip(id, tier, 1 + grade);
                case STAFF -> JianghuEquipment.staff(id, tier, 2 + grade);
                case SWORD -> JianghuEquipment.weapon(id, tier, 3, -2.4F, 3 + grade);
                case CONCEALED -> new ConcealedWeaponItem(tier, 2 + grade);
                case COAT -> armor(id, grade, ArmorItem.Type.CHESTPLATE, JianghuAttributes.CONSTITUTION, grade);
                case HEAD -> armor(id, grade, ArmorItem.Type.HELMET, JianghuAttributes.ACCURACY, grade + 1);
                case FOOT -> armor(id, grade, ArmorItem.Type.BOOTS, JianghuAttributes.DODGE, grade + 2);
                case CHARM, RING, WRIST -> new Item(new Item.Properties().stacksTo(1));
            };
        }

        Holder<Attribute> accessoryAttribute() {
            return switch (this) {
                case CHARM -> Attributes.MAX_HEALTH;
                case RING -> JianghuAttributes.STRENGTH;
                case WRIST -> JianghuAttributes.ACCURACY;
                default -> null;
            };
        }

        private static Item armor(String id, int grade, ArmorItem.Type type, Holder<Attribute> bonus, int amount) {
            Holder<ArmorMaterial> material = switch (grade) {
                case 1 -> ArmorMaterials.LEATHER;
                case 2 -> ArmorMaterials.CHAIN;
                case 3 -> ArmorMaterials.IRON;
                default -> throw new IllegalArgumentException("Unknown armor grade: " + grade);
            };
            return new ArmorItem(material, type, new Item.Properties().durability(type.getDurability(grade * 5))) {
                @Override
                public ItemAttributeModifiers getDefaultAttributeModifiers() {
                    return super.getDefaultAttributeModifiers().withModifierAdded(bonus,
                            JianghuEquipment.modifier(id, "catalog_bonus", amount), EquipmentSlotGroup.bySlot(getEquipmentSlot()));
                }
            };
        }
    }
}
