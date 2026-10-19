package com.necro.raid.dens.common.showdown.loader;

import com.necro.raid.dens.common.CobblemonRaidDens;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

// Implementation of Mega Showdown's Showdown Loader when MSD is not installed.
public abstract class ShowdownLoader {
    protected abstract boolean isMegaShowdownLoaded();

    public void load() {
        if (this.isMegaShowdownLoaded()) return;
        CobblemonRaidDens.LOGGER.info("Initiating showdown files");

        Path showdown_sim = Path.of("./showdown/sim");
        Path showdown_data = Path.of("./showdown/data");
        Path showdown = Path.of("./showdown");
        Path showdown_mod_data = Path.of("./showdown/data/mods/cobblemon");
        Path showdown_index = showdown.resolve("index.js");

        try {
            Files.createDirectories(showdown_sim);
            Files.createDirectories(showdown_data);

            yoink("assets/cobblemonraiddens/showdown/conditions.js", showdown_data.resolve("conditions.js"));

            if (!Files.exists(showdown_mod_data.resolve("conditions.js"))) {
                Files.createDirectories(showdown_mod_data);
                yoink("assets/cobblemonraiddens/showdown/mods/conditions.js", showdown_mod_data.resolve("conditions.js"));
            }

            String index = Files.exists(showdown_index) ? Files.readString(showdown_index, StandardCharsets.UTF_8) : "";
            if (!index.contains("function getCobbledMoves") || !index.contains("function receiveSpeciesData")) {
                restoreCobblemonIndex(showdown_index);
                index = Files.readString(showdown_index, StandardCharsets.UTF_8);
            }
            if (!index.contains("function receiveConditionData")) {
                index += "\n\n" + """
                    function receiveConditionData(conditionId, conditionData) {
                        const conditions = require("./data/mods/cobblemon/conditions");
                        conditions.Conditions[conditionId] = eval(`(${conditionData})`);
                    }
                    """;
                Files.writeString(showdown_index, index, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            CobblemonRaidDens.LOGGER.error("Failed to load showdown files: {}", e.getMessage());
        }
    }

    private void restoreCobblemonIndex(Path target) throws IOException {
        try (InputStream bundledZip = getClass().getClassLoader().getResourceAsStream("assets/cobblemon/showdown.zip")) {
            if (bundledZip == null) throw new IOException("Cobblemon's bundled Showdown archive is missing");
            try (ZipInputStream zip = new ZipInputStream(bundledZip)) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    if ("index.js".equals(entry.getName())) {
                        Files.copy(zip, target, StandardCopyOption.REPLACE_EXISTING);
                        return;
                    }
                }
            }
        }
        throw new IOException("Cobblemon's bundled Showdown archive does not contain index.js");
    }

    private void yoink(String resourcePath, Path targetPath) throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (inputStream == null) return;
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
