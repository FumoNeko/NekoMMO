//package turniplabs.examplemod;
//
//public class ExampleMod implements ModInitializer {
//	public static final String MOD_ID = HalpLibe.registerMod("examplemod", true);
//	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
//
//	@Override
//	public void onInitialize() {
//		CommonEvents.BEFORE_GAME_START.listen(Key.of(MOD_ID), this::beforeGameStart);
//		CommonEvents.AFTER_GAME_START.listen(Key.of(MOD_ID), this::afterGameStart);
//		LOGGER.info("ExampleMod initialized.");
//	}
//
//	public void beforeGameStart() {
//
//	}
//
//	public void afterGameStart() {
//
//	}
//}

package master;

import data.AutoSave;
import data.PlayerData;
import data.TreasureTable;
import data.XPTable;
import defaults.DefaultFiles;
import net.fabricmc.api.ModInitializer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import net.minecraft.core.net.command.CommandManager;
import commands.CommandNekoMMO;
import org.yaml.snakeyaml.Yaml;

import static java.lang.System.in;

// problems:
// no gigadrill
//test

public class NekoMMO implements ModInitializer {
	public static PlayerData playerData;
	public static AutoSave autoSave;
	public static XPTable xpTable;
	public static TreasureTable treasures = new TreasureTable();
	@Override
	public void onInitialize() {
		// initialize commands
		CommandManager.registerServerCommand(new CommandNekoMMO());
		Path configDir = Paths.get("config");
		try {

			// create any missing config files from the bundled defaults
			DefaultFiles.ensure(configDir.resolve("config.yml"), "config.yml");
			DefaultFiles.ensure(configDir.resolve("treasures.yml"), "treasures.yml");
			DefaultFiles.ensure(configDir.resolve("experiencebases.yml"), "experiencebases.yml");

			try (InputStream in = Files.newInputStream(configDir.resolve("experiencebases.yml"))) {
				xpTable = XPTable.load(in);
			}

			// construct PlayerData.yml
			playerData = new PlayerData(configDir.resolve("PlayerData.yml"));

			// Start the autosave background process
			// read from config.yml to get SaveInterval
			try (InputStream configIn = Files.newInputStream(configDir.resolve("config.yml"))) {
				Map<String, Object> cfg = new Yaml().load(configIn);
				int saveInterval = ((Number) cfg.getOrDefault("SaveInterval", 300)).intValue();
				autoSave = new AutoSave(playerData, saveInterval);
				autoSave.start();
			}

			// load the treasure table
			try (InputStream in = Files.newInputStream(configDir.resolve("treasures.yml"))) {
				treasures = TreasureTable.load(in, "excavation");
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
