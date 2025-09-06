package com.leclowndu93150.perfectspawn.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.leclowndu93150.perfectspawn.PerfectSpawn;
import com.leclowndu93150.perfectspawn.config.internal.Bool;
import com.leclowndu93150.perfectspawn.config.internal.Rule;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class PSConfigHandler {
    private PSConfig activeConfig;

    public PSConfigHandler() {
        activeConfig = null;
    }

    public PSConfig getActiveConfig() {
        return activeConfig;
    }

    public void serverStarting(ServerStartingEvent event) {
        reloadConfig();
    }

    public void reloadConfig() {
        PerfectSpawn.debug("Reloading PerfectSpawn config");
        activeConfig = null;

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }

        File worldDirectory = server.getServerDirectory();

        if (server.isSingleplayer()) {
            File worldConfig = new File(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toFile(), "perfectspawn.json");
            PerfectSpawn.debug(" - Trying world config: " + worldConfig.getAbsolutePath());

            if (!worldConfig.exists()) {
                createDefaultConfig(worldConfig);
            }

            if (worldConfig.isFile()) {
                activeConfig = loadConfig(worldConfig);
            }
        }

        if (activeConfig == null) {
            File globalConfigFile = new File(worldDirectory, "perfectspawn.json");
            PerfectSpawn.debug(" - Trying global config: " + globalConfigFile.getAbsolutePath());

            if (!globalConfigFile.exists()) {
                createDefaultConfig(globalConfigFile);
            }

            if (globalConfigFile.exists()) {
                activeConfig = loadConfig(globalConfigFile);
            }
        }
    }

    private void createDefaultConfig(File configFile) {
        try {
            PerfectSpawn.debug("Creating default config at: " + configFile.getAbsolutePath());

            String defaultConfig = """
                {
                  "general": {
                    "initialSpawnDimension": 0
                  },
                  "rules": [
                    {
                      "appliesTo": ["overworld", 0],
                      "canRespawnHere": true,
                      "canSleepHere": true
                    },
                    {
                      "appliesTo": ["the_nether", -1],
                      "canRespawnHere": false,
                      "canSleepHere": false
                    },
                    {
                      "appliesTo": ["the_end", 1],
                      "canRespawnHere": false,
                      "canSleepHere": false
                    }
                  ]
                }
                """;

            configFile.getParentFile().mkdirs();
            java.nio.file.Files.write(configFile.toPath(), defaultConfig.getBytes());
            PerfectSpawn.debug("Default config created successfully");

        } catch (IOException e) {
            PerfectSpawn.warn("Failed to create default config: " + e.getMessage());
        }
    }

    private PSConfig loadConfig(File file) {
        JsonParser jsonParser = new JsonParser();
        FileReader fileReader = null;

        try {
            fileReader = new FileReader(file);
        } catch (FileNotFoundException e) {
            PerfectSpawn.warn("Couldn't read " + file.getAbsolutePath());
            return null;
        }

        JsonElement jsonElement = jsonParser.parse(fileReader);
        try {
            fileReader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        JsonObject jsonObject = jsonElement.getAsJsonObject();
        boolean rulesExist = jsonObject.has("rules");
        boolean generalExists = jsonObject.has("general");

        PSConfig config = new PSConfig();

        if (generalExists) {
            JsonObject generalObject = jsonObject.getAsJsonObject("general");
            if (generalObject.has("initialSpawnDimension")) {
                config.setInitialSpawnDimension(generalObject.get("initialSpawnDimension").getAsInt());
            }
        }

        if (rulesExist) {
            JsonArray rulesArray = jsonObject.getAsJsonArray("rules");
            ArrayList<Rule> ruleList = new ArrayList<>();

            for (int i = 0; i < rulesArray.size(); i++) {
                Rule rule = new Rule();
                JsonObject ruleObject = rulesArray.get(i).getAsJsonObject();
                JsonArray appliesArray = ruleObject.getAsJsonArray("appliesTo");

                Object[] appliesTo = new Object[appliesArray.size()];
                for (int a = 0; a < appliesArray.size(); a++) {
                    JsonElement element = appliesArray.get(a);
                    if (element.getAsJsonPrimitive().isNumber()) {
                        appliesTo[a] = element.getAsInt();
                    } else {
                        appliesTo[a] = element.getAsString();
                    }
                }

                rule.setAppliesTo(appliesTo);

                if (ruleObject.has("respawnDimension")) {
                    rule.setRespawnDimension(ruleObject.get("respawnDimension").getAsInt());
                }

                if (ruleObject.has("canSleepHere")) {
                    rule.setCanSleepHere(ruleObject.get("canSleepHere").getAsBoolean() ? Bool.TRUE : Bool.FALSE);
                }

                if (ruleObject.has("canRespawnHere")) {
                    rule.setCanRespawnHere(ruleObject.get("canRespawnHere").getAsBoolean() ? Bool.TRUE : Bool.FALSE);
                }

                if (ruleObject.has("spawnPoint")) {
                    JsonObject spawnPointObject = ruleObject.getAsJsonObject("spawnPoint");
                    int posX = spawnPointObject.get("posX").getAsInt();
                    int posY = spawnPointObject.get("posY").getAsInt();
                    int posZ = spawnPointObject.get("posZ").getAsInt();
                    BlockPos pos = new BlockPos(posX, posY, posZ);
                    rule.setSpawnPoint(pos);
                }

                ruleList.add(rule);
            }

            config.setRules(ruleList.toArray(new Rule[0]));
        }

        return config;
    }
}