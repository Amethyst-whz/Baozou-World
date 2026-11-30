package dev.jianghu;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.tags.ItemTags;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.minecraft.world.InteractionHand;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(BaozouWorld.ID)
@PrefixGameTestTemplate(false)
public final class ArrivalGameTest {
    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty")
    public static void creativeTabContainsOnlyBaozouItems(GameTestHelper helper) {
        var tab = BaozouWorld.CREATIVE_TAB.get();
        var level = helper.getLevel();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), false, level.registryAccess()));
        var items = tab.getDisplayItems().stream().map(ItemStack::getItem).toList();
        var registered = BuiltInRegistries.ITEM.stream()
                .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(BaozouWorld.ID)).toList();
        helper.assertTrue(items.getFirst() == BaozouWorld.TERMINAL.get().asItem()
                        && items.size() == registered.size() && items.containsAll(registered),
                "The creative tab must show the terminal first and contain all and only Baozou World items");
        helper.assertTrue(tab.getIconItem().is(BaozouWorld.TERMINAL.get().asItem()), "The tab icon must be the terminal");
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty")
    public static void equipmentCatalogIsRegistered(GameTestHelper helper) {
        var level = helper.getLevel();
        var tab = BaozouWorld.CREATIVE_TAB.get();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), false, level.registryAccess()));
        var craftable = new String[]{"practice_sword", "short_saber", "ash_staff", "practice_wraps", "rope_whip",
                "cloth_hood", "cloth_robe", "cloth_boots", "copper_bracer", "cloth_talisman", "brass_ring"};
        var backgroundRewards = new String[]{"sandalwood_fan", "fur_coat", "diamond_ring", "jade_bracelet"};
        for (String name : craftable) {
            var id = BaozouWorld.id(name);
            var item = BuiltInRegistries.ITEM.get(id);
            helper.assertTrue(BuiltInRegistries.ITEM.getKey(item).equals(id)
                            && tab.getDisplayItems().stream().anyMatch(stack -> stack.is(item)),
                    "Starter equipment is missing from the registry or creative tab: " + id);
            var recipe = level.getRecipeManager().byKey(id);
            helper.assertTrue(recipe.isPresent() && recipe.get().value().getResultItem(level.registryAccess()).is(item),
                    "Starter equipment recipe must produce the registered item: " + id);
        }
        for (String name : backgroundRewards) {
            var id = BaozouWorld.id(name);
            var item = BuiltInRegistries.ITEM.get(id);
            helper.assertTrue(BuiltInRegistries.ITEM.getKey(item).equals(id)
                            && tab.getDisplayItems().stream().anyMatch(stack -> stack.is(item)),
                    "Background equipment is missing from the registry or creative tab: " + id);
        }
        Map<BasicEquipmentCatalog.Kind, Long> expected = Map.ofEntries(
                Map.entry(BasicEquipmentCatalog.Kind.FIST, 56L), Map.entry(BasicEquipmentCatalog.Kind.SABER, 70L),
                Map.entry(BasicEquipmentCatalog.Kind.WHIP, 59L), Map.entry(BasicEquipmentCatalog.Kind.STAFF, 63L),
                Map.entry(BasicEquipmentCatalog.Kind.SWORD, 66L), Map.entry(BasicEquipmentCatalog.Kind.CONCEALED, 66L),
                Map.entry(BasicEquipmentCatalog.Kind.COAT, 80L), Map.entry(BasicEquipmentCatalog.Kind.HEAD, 77L),
                Map.entry(BasicEquipmentCatalog.Kind.FOOT, 57L), Map.entry(BasicEquipmentCatalog.Kind.CHARM, 71L),
                Map.entry(BasicEquipmentCatalog.Kind.RING, 53L), Map.entry(BasicEquipmentCatalog.Kind.WRIST, 57L));
        for (var count : expected.entrySet()) {
            helper.assertTrue(BaozouWorld.BASIC_EQUIPMENT.stream().filter(entry -> entry.kind() == count.getKey()).count()
                            == count.getValue(), "Equipment category is incomplete: " + count.getKey());
        }
        for (var entry : BaozouWorld.BASIC_EQUIPMENT) {
            var id = BaozouWorld.id(entry.id());
            helper.assertTrue(BuiltInRegistries.ITEM.get(id) == entry.item().get()
                            && tab.getDisplayItems().stream().anyMatch(stack -> stack.is(entry.item().get())),
                    "Catalog equipment is missing from the registry or creative tab: " + id);
            if (entry.kind() == BasicEquipmentCatalog.Kind.CONCEALED) {
                ItemStack stack = entry.item().get().getDefaultInstance();
                helper.assertTrue(stack.is(ItemTags.DURABILITY_ENCHANTABLE) && stack.isDamageableItem() && stack.getMaxStackSize() == 1,
                        "Concealed weapons must use normal weapon durability and a single-item stack: " + id);
            }
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty")
    public static void weaponsCanMineBlocks(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        var level = helper.getLevel();
        BlockPos relative = new BlockPos(2, 1, 2);
        BlockPos target = helper.absolutePos(relative);
        var weapons = new ItemStack[]{
                new ItemStack(BuiltInRegistries.ITEM.get(BaozouWorld.id("equipment_1106"))),
                new ItemStack(BaozouWorld.PRACTICE_SWORD.get()),
                new ItemStack(BaozouWorld.PRACTICE_WRAPS.get()),
                new ItemStack(BaozouWorld.ASH_STAFF.get()),
                new ItemStack(BaozouWorld.ROPE_WHIP.get()),
                new ItemStack(BuiltInRegistries.ITEM.get(BaozouWorld.id("throwing_knife")))};
        for (ItemStack weapon : weapons) {
            player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
            player.setGameMode(GameType.SURVIVAL);
            helper.setBlock(relative, Blocks.DIRT);
            helper.assertTrue(weapon.getItem().canAttackBlock(level.getBlockState(target), level, target, player),
                    "Survival block breaking must work with " + weapon.getItem());
            player.setGameMode(GameType.CREATIVE);
            helper.assertTrue(player.gameMode.destroyBlock(target) && level.isEmptyBlock(target),
                    "Creative block breaking must work with " + weapon.getItem());
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty")
    public static void weaponReachAndConcealedProjectile(GameTestHelper helper) {
        for (var item : new net.minecraft.world.item.Item[]{BaozouWorld.ASH_STAFF.get(),
                BuiltInRegistries.ITEM.get(BaozouWorld.id("iron_staff"))}) {
            ItemStack staff = new ItemStack(item);
            helper.assertTrue(weaponAttribute(staff, Attributes.ENTITY_INTERACTION_RANGE, EquipmentSlot.MAINHAND) == 1
                            && weaponAttribute(staff, Attributes.ENTITY_INTERACTION_RANGE, EquipmentSlot.OFFHAND) == 0,
                    "Starter and catalog staffs must add one block of reach only in the main hand");
        }
        for (var item : new net.minecraft.world.item.Item[]{BaozouWorld.ROPE_WHIP.get(),
                BuiltInRegistries.ITEM.get(BaozouWorld.id("iron_whip"))}) {
            ItemStack whip = new ItemStack(item);
            helper.assertTrue(weaponAttribute(whip, Attributes.ENTITY_INTERACTION_RANGE, EquipmentSlot.MAINHAND) == 1
                            && weaponAttribute(whip, Attributes.ENTITY_INTERACTION_RANGE, EquipmentSlot.OFFHAND) == 0
                            && weaponAttribute(whip, Attributes.ATTACK_SPEED, EquipmentSlot.MAINHAND) < -2.4,
                    "Whips must add one block of reach in the main hand and swing slower than swords");
        }
        for (var item : new net.minecraft.world.item.Item[]{BaozouWorld.SHORT_SABER.get(),
                BaozouWorld.PRACTICE_SWORD.get(), BaozouWorld.PRACTICE_WRAPS.get()}) {
            helper.assertTrue(weaponAttribute(new ItemStack(item), Attributes.ENTITY_INTERACTION_RANGE, EquipmentSlot.MAINHAND) == 0,
                    "Sabers, swords and fist weapons must use default melee reach");
        }
        helper.assertTrue(weaponAttribute(new ItemStack(BaozouWorld.SHORT_SABER.get()), Attributes.ATTACK_SPEED, EquipmentSlot.MAINHAND)
                        < weaponAttribute(new ItemStack(BaozouWorld.PRACTICE_SWORD.get()), Attributes.ATTACK_SPEED, EquipmentSlot.MAINHAND),
                "Sabers must swing slower than swords");

        for (int x = 1; x <= 6; x++) {
            helper.setBlock(new BlockPos(x, 0, 2), Blocks.STONE);
            for (int y = 1; y <= 3; y++) {
                helper.setBlock(new BlockPos(x, y, 2), Blocks.AIR);
            }
        }
        var target = helper.spawn(EntityType.HUSK, new BlockPos(5, 1, 2));
        target.setNoAi(true);
        float startingHealth = target.getHealth();
        var player = mockPlayer(helper);
        player.setGameMode(GameType.SURVIVAL);
        Vec3 launchPos = helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(2, 1, 2)));
        player.teleportTo(launchPos.x, launchPos.y, launchPos.z);
        Vec3 direction = target.getBoundingBox().getCenter().subtract(player.getEyePosition().add(0, -0.1, 0));
        player.setYRot((float) Math.toDegrees(Math.atan2(-direction.x, direction.z)));
        player.setXRot((float) Math.toDegrees(Math.atan2(-direction.y, direction.horizontalDistance())));
        player.setDeltaMovement(Vec3.ZERO);
        var dart = new ItemStack(BuiltInRegistries.ITEM.get(BaozouWorld.id("coin_dart")));
        player.setItemInHand(InteractionHand.MAIN_HAND, dart);
        helper.assertTrue(dart.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction()
                        && dart.getDamageValue() == 1 && dart.getCount() == 1,
                "Launching a concealed weapon must cost one durability and keep the weapon in hand");
        helper.succeedWhen(() -> helper.assertTrue(target.getHealth() < startingHealth,
                "The launched projectile must hit and damage the target"));
    }

    private static double weaponAttribute(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
                                          EquipmentSlot slot) {
        var amounts = new HashMap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, Double>();
        stack.forEachModifier(slot, (key, modifier) -> amounts.put(key, modifier.amount()));
        return amounts.getOrDefault(attribute, 0.0);
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty")
    public static void starterEquipmentAndMeleeRatings(GameTestHelper helper) {
        ItemStack sword = new ItemStack(BaozouWorld.PRACTICE_SWORD.get());
        ItemStack boots = new ItemStack(BaozouWorld.CLOTH_BOOTS.get());
        var weapon = new HashMap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, Double>();
        sword.forEachModifier(EquipmentSlot.OFFHAND, (attribute, modifier) -> weapon.put(attribute, modifier.amount()));
        helper.assertTrue(!weapon.containsKey(JianghuAttributes.ACCURACY), "Accuracy must not be granted in the offhand");
        sword.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> weapon.put(attribute, modifier.amount()));
        helper.assertTrue(weapon.getOrDefault(JianghuAttributes.ACCURACY, 0.0) == 6,
                "The sword must give accuracy only in the main hand");
        var armor = new HashMap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, Double>();
        boots.forEachModifier(EquipmentSlot.FEET, (attribute, modifier) -> armor.put(attribute, modifier.amount()));
        helper.assertTrue(armor.getOrDefault(JianghuAttributes.DODGE, 0.0) == 3,
                "The boots must give dodge when worn");
        helper.assertTrue(armor.getOrDefault(Attributes.ARMOR, 0.0) > 0,
                "The boots must preserve vanilla armor modifiers");
        helper.assertTrue(JianghuCombat.missChance(10, 20) == 0.10 && JianghuCombat.missChance(16, 20) == 0.04
                        && JianghuCombat.missChance(20, 20) == 0 && JianghuCombat.missChance(10, 200) == 0.25,
                "Accuracy must counter dodge and miss chance must be capped");
        helper.succeed();
    }
    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 100)
    public static void fixedVillageLanding(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        ArrivalProfile profile = new ArrivalProfile("ArrivalTest", 0, 0, 20, 20, 20, 20);
        helper.assertTrue(net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .get(net.minecraft.resources.ResourceLocation.parse("jianghu:arrival_terminal")) == BaozouWorld.TERMINAL.get(),
                "The old terminal block ID must resolve to the renamed block");
        ServerLevel overworld = player.serverLevel();
        BlockPos terminal = helper.absolutePos(new BlockPos(1, 2, 1));
        overworld.setBlockAndUpdate(terminal, BaozouWorld.TERMINAL.get().defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        BlockPos front = terminal.east();
        overworld.setBlockAndUpdate(front.below(), Blocks.STONE.defaultBlockState());
        overworld.setBlockAndUpdate(front, Blocks.AIR.defaultBlockState());
        overworld.setBlockAndUpdate(front.above(), Blocks.AIR.defaultBlockState());
        ArrivalTerminal.arrive(player, profile, terminal);
        BlockPos spawn = player.blockPosition();

        ServerLevel village = player.serverLevel();
        helper.assertTrue(village.dimension().equals(ArrivalTerminal.ARRIVAL_WORLD), "Player did not teleport to the village dimension");
        helper.assertTrue(village.getChunkSource().getGenerator() instanceof net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator,
                "The destination must use natural terrain");
        helper.assertTrue(spawn.equals(StarterVillage.safeLanding(village)), "Player did not land on the fixed village pad");
        BlockPos villageTerminal = StarterVillage.terminalPosition(village);
        helper.assertTrue(villageTerminal != null && spawn.equals(villageTerminal.east()),
                "Player must arrive in front of the village terminal");
        BlockPos approach = villageTerminal.offset(29, -1, -16);
        helper.assertTrue(village.getBlockState(approach).is(Blocks.DIRT_PATH),
                "The village east street must connect to the training yard");
        BlockPos target = villageTerminal.offset(52, 1, -16);
        helper.assertTrue(village.getBlockState(target).is(Blocks.TARGET),
                "The training yard must have a practice target on its east side");
        BlockPos forge = villageTerminal.offset(42, 0, -23);
        helper.assertTrue(village.getBlockState(forge).is(Blocks.SMITHING_TABLE),
                "The courtyard shelter must contain a smithing table");
        BlockPos arena = villageTerminal.offset(56, -1, -14);
        helper.assertTrue(village.isEmptyBlock(arena.west().above()) && village.getBlockState(arena).is(Blocks.ANDESITE),
                "The old training yard must open directly onto the arena path");
        for (int step = 0; step < 3; step++) {
            var stair = village.getBlockState(arena.offset(4 + step, 1 + step, 0));
            helper.assertTrue(stair.is(Blocks.STONE_BRICK_STAIRS) && stair.getValue(BlockStateProperties.HORIZONTAL_FACING) == Direction.EAST,
                    "The flight must rise east toward the arena floor");
        }
        BlockPos emblem = arena.offset(14, 3, 0);
        helper.assertTrue(village.getBlockState(emblem).is(Blocks.CHISELED_STONE_BRICKS)
                        && village.isEmptyBlock(emblem.above()), "The center of the ring must be open for movement");
        helper.assertTrue(village.getBlockState(arena.offset(20, 9, 0)).is(Blocks.BRICK_STAIRS)
                        && village.getBlockState(arena.offset(23, 14, 0)).is(Blocks.BRICKS),
                "The pavilion must have two distinct roof tiers");
        helper.assertTrue(village.getBlockState(arena.offset(10, 2, -9)).is(Blocks.STRIPPED_OAK_LOG),
                "The side yard must have a wooden practice post");
        village.setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
        village.setBlockAndUpdate(emblem, Blocks.SMOOTH_STONE.defaultBlockState());
        StarterVillage.safeLanding(village);
        helper.assertTrue(village.isEmptyBlock(target), "Using a terminal must not rebuild an existing training yard");
        helper.assertTrue(village.getBlockState(emblem).is(Blocks.SMOOTH_STONE),
                "Using a terminal must preserve edits to a finished martial arena");
        village.setBlockAndUpdate(target, Blocks.TARGET.defaultBlockState());
        village.setBlockAndUpdate(emblem, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        helper.assertTrue(village.getBlockState(spawn.below()).is(Blocks.COBBLESTONE), "Landing pad must have solid ground");
        helper.assertTrue(profile.equals(player.getData(BaozouWorld.PROFILE.get())), "Chosen profile did not persist");

        BlockPos oldSpawn = new BlockPos(0, village.getMinBuildHeight() - 12, 0);
        player.teleportTo(village, oldSpawn.getX(), oldSpawn.getY(), oldSpawn.getZ(), 0, 0);
        ArrivalTerminal.rescueFallingPlayer(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
        helper.assertTrue(player.blockPosition().equals(spawn), "Void recovery did not restore the fixed landing");
        helper.assertTrue(!village.dimension().equals(Level.OVERWORLD), "Village must be separate from the overworld");
        ArrivalTerminal.returnToOverworld(player);
        helper.assertTrue(player.serverLevel() == overworld && player.blockPosition().equals(front),
                "Player must return to the original terminal instead of the world spawn");
        BlockPos side = terminal.south();
        overworld.setBlockAndUpdate(side.below(), Blocks.STONE.defaultBlockState());
        overworld.setBlockAndUpdate(side, Blocks.AIR.defaultBlockState());
        overworld.setBlockAndUpdate(side.above(), Blocks.AIR.defaultBlockState());
        overworld.setBlockAndUpdate(front, Blocks.STONE.defaultBlockState());
        helper.assertTrue(side.equals(ArrivalTerminal.landingByTerminal(overworld, terminal)),
                "Player must land beside the terminal when its front is blocked");
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 100)
    public static void arenaLeavesBlockedSiteAlone(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(new BlockPos(3, 3, 3));
        for (int z = -1; z <= 1; z++) {
            level.setBlockAndUpdate(origin.offset(-1, 1, z), Blocks.SPRUCE_PLANKS.defaultBlockState());
            level.setBlockAndUpdate(origin.offset(-1, 2, z), Blocks.AIR.defaultBlockState());
        }
        BlockPos chest = origin.offset(0, 1, -12);
        level.setBlockAndUpdate(chest.below(), Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
        helper.assertTrue(!MartialArena.build(level, origin) && level.getBlockState(chest).is(Blocks.CHEST)
                        && level.getBlockState(origin.west().above()).is(Blocks.SPRUCE_PLANKS),
                "A blocked site must preserve the obstruction and the existing courtyard wall");
        level.setBlockAndUpdate(chest, Blocks.AIR.defaultBlockState());
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 100)
    public static void chargesGoldOnlyForNewTiers(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        ArrivalProfile paid = new ArrivalProfile("Paid", 1, 1, 20, 20, 20, 20, true, 1);
        player.getInventory().setItem(0, new ItemStack(Items.GOLD_INGOT, 18));
        ArrivalTerminal.arrive(player, paid, null);
        helper.assertTrue(player.serverLevel().dimension().equals(Level.OVERWORLD), "An unaffordable tier must not teleport");
        helper.assertTrue(ArrivalGold.carriedBy(player.getInventory()) == 18, "An unaffordable tier must not charge a partial payment");

        player.getInventory().setItem(6, new ItemStack(Items.GOLD_INGOT, 64));
        player.getInventory().setItem(7, new ItemStack(Items.GOLD_INGOT, 41));
        ArrivalTerminal.arrive(player, paid, null);
        helper.assertTrue(player.serverLevel().dimension().equals(ArrivalTerminal.ARRIVAL_WORLD), "Enough gold must allow arrival");
        helper.assertTrue(ArrivalGold.carriedBy(player.getInventory()) == 3, "The 120 gold price must be taken from multiple stacks");
        helper.assertTrue(player.getAttributeValue(JianghuAttributes.STRENGTH) == 30, "Talent must reach the native strength attribute");
        helper.assertTrue(player.getAttributeValue(JianghuAttributes.AGILITY) == 20
                        && player.getAttributeValue(JianghuAttributes.CONSTITUTION) == 20
                        && player.getAttributeValue(JianghuAttributes.INSIGHT) == 20, "Other native attributes must follow the profile");
        helper.assertTrue(player.getData(BaozouWorld.JIANGHU_PROGRESS.get()).silver() == 0,
                "Starter silver must stay in the pouch before opening");
        ItemStack bag = takePouch(player);
        helper.assertTrue(RewardPouchItem.silverIn(bag) == 10000, "The pouch must contain the correct silver reward");
        openPouch(player, bag);
        helper.assertTrue(player.getItemInHand(InteractionHand.OFF_HAND).isEmpty(), "Opening must consume the pouch");
        helper.assertTrue(player.getData(BaozouWorld.JIANGHU_PROGRESS.get()).silver() == 10000, "Opening must credit silver");

        ArrivalTerminal.returnToOverworld(player);
        ArrivalProfile free = new ArrivalProfile("Free", 0, 0, 20, 20, 20, 20);
        ArrivalTerminal.arrive(player, free, null);
        ArrivalTerminal.returnToOverworld(player);
        ArrivalTerminal.arrive(player, paid, null);
        helper.assertTrue(player.serverLevel().dimension().equals(ArrivalTerminal.ARRIVAL_WORLD), "Already unlocked tiers must stay available");
        helper.assertTrue(ArrivalGold.carriedBy(player.getInventory()) == 3, "Reentry and switching unlocked tiers must not charge again");
        helper.assertTrue(player.getData(BaozouWorld.JIANGHU_PROGRESS.get()).silver() == 10000,
                "Switching back to a previously rewarded origin must not credit silver again");
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 100)
    public static void rewardPouchHoldsAllStarterItems(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        ArrivalRewards.grant(player, 0, 3);
        ItemStack bag = takePouch(player);
        helper.assertTrue(RewardPouchItem.silverIn(bag) == 1000000, "Highest tier must package all silver");
        helper.assertTrue(RewardPouchItem.contents(bag).nonEmptyStream().count() == 4, "All four starter items must fit in one pouch");
        openPouch(player, bag);
        helper.assertTrue(player.getInventory().countItem(BaozouWorld.SANDALWOOD_FAN.get()) == 1
                        && player.getInventory().countItem(BaozouWorld.FUR_COAT.get()) == 1
                        && player.getInventory().countItem(BaozouWorld.DIAMOND_RING.get()) == 1
                        && player.getInventory().countItem(BaozouWorld.JADE_BRACELET.get()) == 1,
                "Opening must transfer every reward to the inventory");
        helper.assertTrue(player.getItemInHand(InteractionHand.OFF_HAND).isEmpty(), "The reward pouch must be consumed");
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 100)
    public static void curiosAreOptionalAndReversible(GameTestHelper helper) {
        if (ModList.get().isLoaded("curios")) {
            CuriosGameTest.verify(helper);
        } else {
            helper.succeed();
        }
    }

    static ServerPlayer mockPlayer(GameTestHelper helper) {
        if (!ModList.get().isLoaded("curios")) {
            return helper.makeMockServerPlayerInLevel();
        }
        // Real NeoForge clients negotiate these channels before the login sync.
        ServerLevel level = helper.getLevel();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "baozou-test");
        ClientInformation settings = ClientInformation.createDefault();
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        NetworkRegistry.configureMockConnection(connection);
        ServerPlayer player = new ServerPlayer(level.getServer(), level, profile, settings);
        var cookie = new CommonListenerCookie(profile, 0, settings, false, ConnectionType.NEOFORGE);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        return player;
    }

    private static ItemStack takePouch(ServerPlayer player) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(BaozouWorld.REWARD_POUCH.get())) {
                return inventory.removeItem(slot, 1);
            }
        }
        throw new IllegalStateException("No starter reward pouch was issued");
    }

    private static void openPouch(ServerPlayer player, ItemStack bag) {
        player.setItemInHand(InteractionHand.OFF_HAND, bag);
        bag.use(player.serverLevel(), player, InteractionHand.OFF_HAND);
    }
}
