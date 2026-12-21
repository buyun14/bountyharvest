package com.bountyharvest.config;

import static com.bountyharvest.config.BountyConfig.BALANCE;

import com.bountyharvest.BountyHarvest;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.toml.TomlParser;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.AbstractPackMetadataResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/** Overlay only changed files. Keep the bundled JSON, conditions and external pack overrides at defaults. */
public final class BalancePack extends AbstractPackMetadataResources implements PackResources {
    private final Map<Identifier, IoSupplier<InputStream>> files = new HashMap<>();

    public static void register(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;
        var name = Component.literal("Bounty Harvest Balance");
        var location = new PackLocationInfo("bountyharvest:balance", name, PackSource.BUILT_IN, Optional.empty());
        var metadata = new Pack.Metadata(name, PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of());
        event.addRepositorySource(out -> out.accept(new Pack(location, new Pack.ResourcesSupplier() {
            @Override
            public PackResources openMetadata(PackLocationInfo info) {
                return new BalancePack(info, false);
            }

            @Override
            public Stream<PackResources> openResources(PackLocationInfo info, Pack.Metadata meta) {
                return Stream.of(new BalancePack(info, true));
            }
        }, metadata, new PackSelectionConfig(true, Pack.Position.TOP, false))));
    }

    private BalancePack(PackLocationInfo info, boolean resources) {
        super(info);
        if (!resources) return;
        Config early = earlyConfig();
        feed(early, "strange_roots", BALANCE.STRANGE_ROOTS_OXYGEN, BALANCE.STRANGE_RATE);
        feed(early, "strange_wheat", BALANCE.STRANGE_WHEAT_OXYGEN, BALANCE.STRANGE_RATE);
        feed(early, "bountiful_roots", BALANCE.BOUNTIFUL_ROOTS_OXYGEN, BALANCE.BOUNTIFUL_RATE);
        feed(early, "bountiful_wheat", BALANCE.BOUNTIFUL_WHEAT_OXYGEN, BALANCE.BOUNTIFUL_RATE);
        damage("starch_strike", setting(early, BALANCE.SWORD_DAMAGE_MULTIPLIER));
        damage("crimson_draw", setting(early, BALANCE.BOW_DAMAGE_MULTIPLIER));
    }

    // The first registry and recipe passes precede NeoForge's SYNCED config binding.
    // Read only the pack options; never save or modify the user's config here.
    private static Config earlyConfig() {
        var path = FMLPaths.CONFIGDIR.get().resolve(BountyHarvest.MOD_ID + "-synced.toml");
        if (!BountyConfig.SPEC.isLoaded() && Files.isRegularFile(path)) {
            try (var reader = Files.newBufferedReader(path)) {
                var parsed = new TomlParser().parse(reader);
                BountyConfig.SPEC.correct(parsed);
                return parsed;
            } catch (IOException | RuntimeException ex) {
                BountyHarvest.LOGGER.warn("Could not read early balance settings from {}", path, ex);
            }
        }
        return null;
    }

    private static <T> T setting(Config early, ModConfigSpec.ConfigValue<T> value) {
        if (early == null) return BountyConfig.read(value);
        Object raw = early.get(value.getPath());
        if (raw == null || !value.getSpec().test(raw)) return value.getDefault();
        return value.getRaw(early, value.getPath(), value::getDefault);
    }

    private void feed(Config early, String name, ModConfigSpec.IntValue oxygen, ModConfigSpec.IntValue rate) {
        if (setting(early, oxygen).equals(oxygen.getDefault()) && setting(early, rate).equals(rate.getDefault())) return;
        String path = "recipe/compat/unbound/" + name + ".json";
        JsonObject json = template(path);
        json.addProperty("oxygen", setting(early, oxygen));
        json.addProperty("rate", setting(early, rate));
        add(path, json);
    }

    private void damage(String name, double multiplier) {
        if (multiplier == 1) return;
        String path = "enchantment/" + name + ".json";
        JsonObject json = template(path);
        var value = json.getAsJsonObject("effects").getAsJsonArray("minecraft:damage")
                .get(0).getAsJsonObject().getAsJsonObject("effect").getAsJsonObject("value");
        for (String key : List.of("base", "per_level_above_first")) {
            value.addProperty(key, value.get(key).getAsDouble() * multiplier);
        }
        add(path, json);
    }

    private static JsonObject template(String path) {
        try (var input = BalancePack.class.getResourceAsStream("/data/bountyharvest/" + path)) {
            if (input == null) throw new IllegalStateException("Missing balance template " + path);
            return JsonParser.parseString(new String(input.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load balance template " + path, e);
        }
    }

    private void add(String path, JsonObject json) {
        BountyHarvest.LOGGER.info("Applying balance override for {}", path);
        var data = json.toString().getBytes(StandardCharsets.UTF_8);
        files.put(Identifier.fromNamespaceAndPath(BountyHarvest.MOD_ID, path), () -> new ByteArrayInputStream(data));
    }

    @Override public IoSupplier<InputStream> getRootResource(String... path) { return null; }
    @Override public void close() {}

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.SERVER_DATA && !files.isEmpty() ? Set.of(BountyHarvest.MOD_ID) : Set.of();
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType type, Identifier id) {
        return type == PackType.SERVER_DATA ? files.get(id) : null;
    }

    @Override
    public void listResources(PackType type, String namespace, String prefix, ResourceOutput out) {
        if (!getNamespaces(type).contains(namespace)) return;
        files.forEach((id, resource) -> {
            if (prefix.isEmpty() || id.getPath().startsWith(prefix + "/")) out.accept(id, resource);
        });
    }
}
