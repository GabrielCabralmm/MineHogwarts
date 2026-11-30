package com.gabriel.hogwartsmod.registry;

import com.gabriel.hogwartsmod.HogwartsMod;
import com.gabriel.hogwartsmod.broom.BroomType;
import com.gabriel.hogwartsmod.item.BroomItem;
import com.gabriel.hogwartsmod.item.WandItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, HogwartsMod.MOD_ID);

    public static final RegistryObject<Item> WAND = ITEMS.register("wand",
            () -> new WandItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BROOM_SPORT = ITEMS.register("vassoura_esportiva",
            () -> new BroomItem(BroomType.SPORT, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BROOM_TRANSPORT = ITEMS.register("vassoura_transporte",
            () -> new BroomItem(BroomType.TRANSPORT, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BROOM_STANDARD = ITEMS.register("vassoura_padrao",
            () -> new BroomItem(BroomType.STANDARD, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BROOM_CARGO = ITEMS.register("vassoura_carga",
            () -> new BroomItem(BroomType.CARGO, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> INVISIBILITY_CLOAK = ITEMS.register("capa_invisibilidade",
            () -> new com.gabriel.hogwartsmod.artifact.CloakItem(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final RegistryObject<Item> TIME_TURNER = ITEMS.register("vira_tempo",
            () -> new com.gabriel.hogwartsmod.artifact.TimeTurnerItem(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final RegistryObject<Item> MARAUDERS_MAP = ITEMS.register("mapa_maroto",
            () -> new com.gabriel.hogwartsmod.artifact.MaraudersMapItem(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));

    public static final RegistryObject<Item> FEIXE_CERDAS = ITEMS.register("feixe_cerdas", () -> new Item(new Item.Properties()));

    public static final java.util.Map<com.gabriel.hogwartsmod.wand.WandWood, RegistryObject<Item>> BROOM_HANDLES = new java.util.EnumMap<>(com.gabriel.hogwartsmod.wand.WandWood.class);

    static {
        for (com.gabriel.hogwartsmod.wand.WandWood wood : com.gabriel.hogwartsmod.wand.WandWood.values()) {
            BROOM_HANDLES.put(wood, ITEMS.register("cabo_vassoura_" + wood.getId(),
                    () -> new com.gabriel.hogwartsmod.broom.BroomHandleItem(wood, new Item.Properties().stacksTo(16))));
        }
    }

    public static final RegistryObject<Item> ZONE_WAND = ITEMS.register("varinha_zonas",
            () -> new com.gabriel.hogwartsmod.item.ZoneWandItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SORTING_HAT = ITEMS.register("chapeu_seletor",
            () -> new com.gabriel.hogwartsmod.item.SortingHatItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> CAIXA_VARINHA = ITEMS.register("caixa_varinha",
            () -> new com.gabriel.hogwartsmod.wand.WandBoxItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> GALEAO = ITEMS.register("galeao", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SICLE = ITEMS.register("sicle", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NUQUE = ITEMS.register("nuque", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> COIN_POUCH = ITEMS.register("bolsa_moedas",
            () -> new com.gabriel.hogwartsmod.money.CoinPouchItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> MUCO_VERMECEGO = ITEMS.register("muco_vermecego", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CASCA_WIGGENTREE = ITEMS.register("casca_wiggentree", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PO_PEDRA_DA_LUA = ITEMS.register("po_pedra_da_lua", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> POCAO_WIGGENWELD = ITEMS.register("pocao_wiggenweld",
            () -> new com.gabriel.hogwartsmod.potion.BrewItem(com.gabriel.hogwartsmod.potion.Brew.WIGGENWELD, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> POCAO_REVIGORANTE = ITEMS.register("pocao_revigorante",
            () -> new com.gabriel.hogwartsmod.potion.BrewItem(com.gabriel.hogwartsmod.potion.Brew.REVIGORANTE, new Item.Properties().stacksTo(16)));

    public static final java.util.List<RegistryObject<Item>> POTION_BOOKS = java.util.stream.IntStream.rangeClosed(1, 5)
            .mapToObj(n -> ITEMS.register("livro_pocoes_" + n,
                    () -> (Item) new com.gabriel.hogwartsmod.potion.PotionBookItem(n, new Item.Properties().stacksTo(1))))
            .toList();

    public static final RegistryObject<Item> BOLSA_CRIATURAS = ITEMS.register("bolsa_criaturas",
            () -> new com.gabriel.hogwartsmod.creature.CreatureBagItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> OVO_HIPOGRIFO = ITEMS.register("ovo_hipogrifo",
            () -> new net.minecraftforge.common.ForgeSpawnEggItem(ModEntities.HIPPOGRIFF, 0x8C8E94, 0xB7895A, new Item.Properties()));

    public static final RegistryObject<Item> ENVELOPE = ITEMS.register("envelope",
            () -> new com.gabriel.hogwartsmod.mail.LetterItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> PACOTE = ITEMS.register("pacote",
            () -> new com.gabriel.hogwartsmod.mail.PackageItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> LICENCA_CRIATURAS = ITEMS.register("licenca_criaturas",
            () -> new com.gabriel.hogwartsmod.shop.CreatureLicenseItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> OVO_CORUJA = ITEMS.register("ovo_coruja",
            () -> new net.minecraftforge.common.ForgeSpawnEggItem(ModEntities.OWL, 0xECECE6, 0x4A4642, new Item.Properties()));

    public static final RegistryObject<Item> OVO_TESTRALIO = ITEMS.register("ovo_testralio",
            () -> new net.minecraftforge.common.ForgeSpawnEggItem(ModEntities.THESTRAL, 0x1E1C22, 0x6E6A78, new Item.Properties()));

    public static Item potion(com.gabriel.hogwartsmod.potion.Brew brew) {
        return switch (brew) {
            case WIGGENWELD -> POCAO_WIGGENWELD.get();
            case REVIGORANTE -> POCAO_REVIGORANTE.get();
        };
    }

    private ModItems() {
    }
}
