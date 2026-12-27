package com.gmail.blubberalls.minigames.command;

import com.gmail.blubberalls.command.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver;
import io.papermc.paper.math.Position;

public class TestCommand extends Command {
    @Override
    public void run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        FinePositionResolver position = context.getArgument("position", FinePositionResolver.class);

        context.getSource().sendRichReply("KABOOM");
    }
}
