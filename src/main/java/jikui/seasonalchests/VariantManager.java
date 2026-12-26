package jikui.seasonalchests;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.List;

/** Date resolution, runtime resource pack writing, switching and reloading. */
public final class VariantManager {

    public static final String PACK_ID = "file/SeasonalChests";
    private static final String PACK_DIR = "SeasonalChests";

    public static final List<String> VARIANTS = List.of(
            "vanilla", "christmas", "halloween", "cny", "valentine", "spring", "summer", "autumn", "winter");

    private static final String[] TEXTURES = {
            "normal.png", "normal_left.png", "normal_right.png",
            "trapped.png", "trapped_left.png", "trapped_right.png"
    };
    private static final String[] ITEMS = {"chest.json", "trapped_chest.json"};

    /** Lunar New Year (first day of the first lunar month), 2026-2040. */
    private static final int[][] CNY = {
            {2026, 2, 17}, {2027, 2, 6}, {2028, 1, 26}, {2029, 2, 13}, {2030, 2, 3},
            {2031, 1, 23}, {2032, 2, 11}, {2033, 1, 31}, {2034, 2, 19}, {2035, 2, 8},
            {2036, 1, 28}, {2037, 2, 15}, {2038, 2, 4}, {2039, 1, 24}, {2040, 2, 12}
    };

    private static String current = "vanilla";

    private VariantManager() {
    }

    public static String current() {
        return current;
    }

    public static boolean isManual() {
        String f = readConfig();
        return f != null && !f.equals("auto");
    }

    // ---------- date resolution ----------

    public static String resolveForDate(LocalDate d) {
        MonthDay md = MonthDay.from(d);
        if (inRange(md, 12, 24, 12, 26)) {
            return "christmas";
        }
        if (inRange(md, 10, 24, 11, 2)) {
            return "halloween";
        }
        if (isChineseNewYear(d)) {
            return "cny";
        }
        if (inRange(md, 2, 7, 2, 14)) {
            return "valentine";
        }
        int m = d.getMonthValue();
        if (m >= 3 && m <= 5) {
            return "spring";
        }
        if (m >= 6 && m <= 8) {
            return "summer";
        }
        if (m >= 9 && m <= 11) {
            return "autumn";
        }
        return "winter";
    }

    private static boolean inRange(MonthDay md, int sm, int sd, int em, int ed) {
        MonthDay start = MonthDay.of(sm, sd);
        MonthDay end = MonthDay.of(em, ed);
        if (start.isAfter(end)) {
            return !md.isBefore(start) || !md.isAfter(end);
        }
        return !md.isBefore(start) && !md.isAfter(end);
    }

    private static boolean isChineseNewYear(LocalDate d) {
        for (int[] c : CNY) {
            LocalDate cny = LocalDate.of(c[0], c[1], c[2]);
            if (!d.isBefore(cny.minusDays(3)) && !d.isAfter(cny.plusDays(14))) {
                return true;
            }
        }
        return false;
    }

    // ---------- config ----------

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("seasonalchests.txt");
    }

    /** Reads the force value; null when the file or line is absent, or set to auto. */
    public static String readConfig() {
        try {
            Path p = configPath();
            if (!Files.exists(p)) {
                return null;
            }
            for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                line = line.trim();
                if (line.startsWith("force=")) {
                    String v = line.substring(6).trim();
                    return v.isEmpty() ? null : v;
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static void writeConfig(String value) {
        try {
            Files.createDirectories(configPath().getParent());
            Files.writeString(configPath(), "force=" + value + "\n", StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.out.println("[seasonalchests] failed to write config: " + e);
        }
    }

    // ---------- resource pack writing ----------

    private static Path packRoot() {
        return Minecraft.getInstance().getResourcePackDirectory().resolve(PACK_DIR);
    }

    private static void writeFromJar(String variant, String relPath, Path target) throws Exception {
        String res = "/packs/" + variant + "/assets/minecraft/" + relPath;
        try (InputStream in = VariantManager.class.getResourceAsStream(res)) {
            if (in == null) {
                throw new IllegalStateException("missing bundled resource: " + res);
            }
            Files.createDirectories(target.getParent());
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Writes one variant's textures and item models into the runtime pack (no reload). */
    public static void writeVariant(String variant) throws Exception {
        Path root = packRoot();
        Files.createDirectories(root);
        for (String tex : TEXTURES) {
            writeFromJar(variant, "textures/entity/chest/" + tex,
                    root.resolve("assets/minecraft/textures/entity/chest/" + tex));
        }
        for (String item : ITEMS) {
            writeFromJar(variant, "items/" + item,
                    root.resolve("assets/minecraft/items/" + item));
        }
        try (InputStream in = VariantManager.class.getResourceAsStream("/packs/" + variant + "/pack.mcmeta")) {
            if (in == null) {
                throw new IllegalStateException("missing bundled pack.mcmeta: " + variant);
            }
            Files.copy(in, root.resolve("pack.mcmeta"), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Makes sure the runtime pack is enabled in the game. */
    public static void ensurePackEnabled() {
        Minecraft mc = Minecraft.getInstance();
        PackRepository repo = mc.getResourcePackRepository();
        repo.reload();
        if (!repo.getSelectedIds().contains(PACK_ID)) {
            repo.addPack(PACK_ID);
            mc.options.updateResourcePacks(repo);
        }
    }

    // ---------- public actions ----------

    /** Called on startup: write the textures picked by config/date and enable the pack. */
    public static void applyOnStartup() {
        String forced = readConfig();
        String variant = (forced == null || forced.equals("auto"))
                ? resolveForDate(LocalDate.now())
                : forced;
        try {
            writeVariant(variant);
            current = variant;
            ensurePackEnabled();
            Minecraft.getInstance().reloadResourcePacks();
        } catch (Exception e) {
            System.out.println("[seasonalchests] startup apply failed: " + e);
        }
    }

    /** Manual switch: write textures, remember the config, reload. */
    public static void apply(String variant, boolean manual) {
        try {
            writeVariant(variant);
            current = variant;
            writeConfig(manual ? variant : "auto");
            ensurePackEnabled();
            Minecraft.getInstance().reloadResourcePacks();
        } catch (Exception e) {
            System.out.println("[seasonalchests] switch failed: " + e);
        }
    }

    /** Reset to whatever the current date calls for. */
    public static void resetToCurrentFestival() {
        apply(resolveForDate(LocalDate.now()), false);
    }

    /** Reset to the plain vanilla chest. */
    public static void resetToVanilla() {
        apply("vanilla", true);
    }
}
