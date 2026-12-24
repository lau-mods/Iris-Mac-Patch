package net.claustra01.irismacpatch;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

@Mod(value = "irismacpatch", dist = Dist.CLIENT)
public final class IrisMacPatch {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int DEFAULT_LIMIT = 32;

    public static int allocationLimit(int original, int combined) {
        int requested = readLimit(FMLPaths.CONFIGDIR.get().resolve("irismacpatch.properties"));
        int limit = Math.max(original, Math.min(requested, combined));
        LOGGER.info("Iris Mac Patch: texture units {} (original {}, requested {}, combined {})",
                limit, original, requested, combined);
        return limit;
    }

    // Iris can query the limits before the NeoForge client config has loaded.
    static int readLimit(Path path) {
        try {
            if (Files.notExists(path)) {
                Files.writeString(path, """
                        # Total texture unit slots including reserved slots. Restart Minecraft after editing.
                        # Set to 0 to keep the original Iris limit.
                        maxTextureUnits=%d
                        """.formatted(DEFAULT_LIMIT), StandardOpenOption.CREATE_NEW);
                return DEFAULT_LIMIT;
            }
            Properties config = new Properties();
            try (var reader = Files.newBufferedReader(path)) {
                config.load(reader);
            }
            int value = Integer.parseInt(config.getProperty("maxTextureUnits", "").trim());
            if (value >= 0) return value;
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn("Cannot read or create {}. Using {}.", path, DEFAULT_LIMIT, e);
            return DEFAULT_LIMIT;
        }
        LOGGER.warn("Negative maxTextureUnits in {}. Using {}.", path, DEFAULT_LIMIT);
        return DEFAULT_LIMIT;
    }
}
