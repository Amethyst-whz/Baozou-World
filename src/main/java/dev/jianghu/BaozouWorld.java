package dev.jianghu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;
import java.util.List;

@Mod(BaozouWorld.ID)
public final class BaozouWorld {
    public static final String ID = "baozou_world";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "jianghu");

    public static final Supplier<ArrivalTerminal> TERMINAL = BLOCKS.register("arrival_terminal",
            () -> new ArrivalTerminal(BlockBehaviour.Properties.of().strength(2.0F).noOcclusion()));
    private static final Supplier<?> TERMINAL_ITEM = ITEMS.registerSimpleBlockItem("arrival_terminal", TERMINAL);
    static final Supplier<StoneMillBlock> STONE_MILL = BLOCKS.register("stone_mill",
            () -> new StoneMillBlock(BlockBehaviour.Properties.of().strength(2.0F, 6.0F).noOcclusion()));
    private static final Supplier<?> STONE_MILL_ITEM = ITEMS.registerSimpleBlockItem("stone_mill", STONE_MILL);
    static final Supplier<WardrobeBlock> WARDROBE = BLOCKS.register("wardrobe",
            () -> new WardrobeBlock(BlockBehaviour.Properties.of().strength(2.5F).noOcclusion()));
    private static final Supplier<?> WARDROBE_ITEM = ITEMS.register("wardrobe",
            () -> new net.minecraft.world.item.DoubleHighBlockItem(WARDROBE.get(), new Item.Properties()));
    public static final Supplier<MenuType<ArrivalMenu>> ARRIVAL_MENU =
            MENUS.register("arrival_terminal", () -> IMenuTypeExtension.create(ArrivalMenu::new));
    public static final Supplier<AttachmentType<ArrivalProfile>> PROFILE = ATTACHMENTS.register("arrival_profile",
            () -> AttachmentType.builder(() -> ArrivalProfile.EMPTY).serialize(ArrivalProfile.CODEC).copyOnDeath().build());

    public static final Supplier<AttachmentType<ArrivalGold>> ARRIVAL_GOLD = ATTACHMENTS.register("arrival_gold",
            () -> AttachmentType.builder(() -> ArrivalGold.EMPTY).serialize(ArrivalGold.CODEC).copyOnDeath().build());

    static final Supplier<AttachmentType<BlockPos>> RETURN_TERMINAL = ATTACHMENTS.register("return_terminal",
            () -> AttachmentType.builder(() -> BlockPos.ZERO).serialize(BlockPos.CODEC).copyOnDeath().build());

    static final Supplier<AttachmentType<JianghuProgress>> JIANGHU_PROGRESS = ATTACHMENTS.register("character_progress",
            () -> AttachmentType.builder(() -> JianghuProgress.EMPTY).serialize(JianghuProgress.CODEC).copyOnDeath().build());

    static final Supplier<EntityType<ConcealedWeaponProjectile>> CONCEALED_PROJECTILE = ENTITY_TYPES.register("concealed_projectile",
            () -> EntityType.Builder.<ConcealedWeaponProjectile>of(ConcealedWeaponProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(2).build(ID + ":concealed_projectile"));

    static final Supplier<Item> SANDALWOOD_FAN = ITEMS.register("sandalwood_fan",
            () -> JianghuEquipment.weapon("sandalwood_fan", Tiers.WOOD, 3, -2.1F, 4));
    static final Supplier<Item> FUR_COAT = ITEMS.register("fur_coat",
            () -> JianghuEquipment.leatherArmor("fur_coat", ArmorItem.Type.CHESTPLATE, false, JianghuAttributes.CONSTITUTION, 2));
    static final Supplier<Item> DIAMOND_RING = ITEMS.register("diamond_ring", () -> new Item(new Item.Properties().stacksTo(1)));
    static final Supplier<Item> JADE_BRACELET = ITEMS.register("jade_bracelet", () -> new Item(new Item.Properties().stacksTo(1)));

    static final Supplier<Item> REWARD_POUCH = ITEMS.register("red_reward_pouch",
            () -> new RewardPouchItem(new Item.Properties().stacksTo(1)));

    static final Supplier<Item> PRACTICE_SWORD = ITEMS.register("practice_sword",
            () -> JianghuEquipment.weapon("practice_sword", Tiers.WOOD, 3, -2.4F, 6));
    static final Supplier<Item> SHORT_SABER = ITEMS.register("short_saber",
            () -> JianghuEquipment.weapon("short_saber", Tiers.IRON, 4, -2.7F, 1));
    static final Supplier<Item> ASH_STAFF = ITEMS.register("ash_staff",
            () -> JianghuEquipment.staff("ash_staff", Tiers.WOOD, 3));
    static final Supplier<Item> PRACTICE_WRAPS = ITEMS.register("practice_wraps",
            () -> JianghuEquipment.weapon("practice_wraps", Tiers.WOOD, 1, -1.6F, 5));
    static final Supplier<Item> ROPE_WHIP = ITEMS.register("rope_whip",
            () -> JianghuEquipment.whip("rope_whip", Tiers.WOOD, 2));
    static final Supplier<Item> CLOTH_HOOD = ITEMS.register("cloth_hood",
            () -> JianghuEquipment.leatherArmor("cloth_hood", ArmorItem.Type.HELMET, false, JianghuAttributes.INSIGHT, 1));
    static final Supplier<Item> CLOTH_ROBE = ITEMS.register("cloth_robe",
            () -> JianghuEquipment.leatherArmor("cloth_robe", ArmorItem.Type.CHESTPLATE, false, JianghuAttributes.CONSTITUTION, 1));
    static final Supplier<Item> CLOTH_BOOTS = ITEMS.register("cloth_boots",
            () -> JianghuEquipment.leatherArmor("cloth_boots", ArmorItem.Type.BOOTS, true, JianghuAttributes.AGILITY, 1));
    static final Supplier<Item> COPPER_BRACER = ITEMS.register("copper_bracer", () -> new Item(new Item.Properties().stacksTo(1)));
    static final Supplier<Item> CLOTH_TALISMAN = ITEMS.register("cloth_talisman", () -> new Item(new Item.Properties().stacksTo(1)));
    static final Supplier<Item> BRASS_RING = ITEMS.register("brass_ring", () -> new Item(new Item.Properties().stacksTo(1)));
    static final List<BasicEquipmentCatalog.Entry> BASIC_EQUIPMENT = BasicEquipmentCatalog.register(ITEMS);

    static final Supplier<CreativeModeTab> CREATIVE_TAB = CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.baozou_world.main"))
            .icon(() -> TERMINAL.get().asItem().getDefaultInstance())
            .displayItems((parameters, output) -> ITEMS.getEntries().forEach(entry -> output.accept(entry.get())))
            .build());

    public BaozouWorld(IEventBus bus) {
        ResourceLocation oldTerminal = ResourceLocation.fromNamespaceAndPath("jianghu", "arrival_terminal");
        BLOCKS.addAlias(oldTerminal, id("arrival_terminal"));
        ITEMS.addAlias(oldTerminal, id("arrival_terminal"));
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITY_TYPES.register(bus);
        CREATIVE_TABS.register(bus);
        MENUS.register(bus);
        JianghuAttributes.register(bus);
        ATTACHMENTS.register(bus);
        bus.addListener(ArrivalPayload::register);
        bus.addListener(this::registerCurios);
        bus.addListener(this::fillCreativeTab);
        NeoForge.EVENT_BUS.addListener(ArrivalTerminal::rescueFallingPlayer);
        NeoForge.EVENT_BUS.addListener(StarterVillage::onLogin);
        NeoForge.EVENT_BUS.addListener(JianghuStats::tick);
        NeoForge.EVENT_BUS.addListener(JianghuStats::onDeath);
        NeoForge.EVENT_BUS.addListener(JianghuCombat::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(JianghuStats::registerCommand);
    }

    private void registerCurios(FMLCommonSetupEvent event) {
        if (ModList.get().isLoaded("curios")) {
            event.enqueueWork(CuriosIntegration::register);
        }
    }

    private void fillCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(TERMINAL.get().asItem());
            event.accept(REWARD_POUCH.get());
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
