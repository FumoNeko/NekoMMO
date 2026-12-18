package commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilderLiteral;
import net.minecraft.core.net.command.CommandManager;
import net.minecraft.core.net.command.CommandSource;

public class CommandNekoMMO implements CommandManager.CommandRegistry {
    @Override
    public void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
                ArgumentBuilderLiteral.<CommandSource>literal("nekommo")
                        .executes(c -> {
                            c.getSource().sendMessage("Usage: /nekommo stats");
                            return 1;
                        })
                        .then(Stats.node())
        );
    }
}