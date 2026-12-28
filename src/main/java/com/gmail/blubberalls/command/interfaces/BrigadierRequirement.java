package com.gmail.blubberalls.command.interfaces;

import com.gmail.blubberalls.command.Command;
import io.papermc.paper.command.brigadier.CommandSourceStack;

public interface BrigadierRequirement {
    boolean testRequirement(Command command, CommandSourceStack source);
}
