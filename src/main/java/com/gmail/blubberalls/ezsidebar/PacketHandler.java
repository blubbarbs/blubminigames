package com.gmail.blubberalls.ezsidebar;

import io.netty.buffer.Unpooled;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.numbers.*;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.Optional;

class PacketHandler {
    public enum ObjectivePacketActions {
        ADD,
        REMOVE,
        CHANGE;
    }

    public static String OBJECTIVE_NAME = "__simplesidebar";

    public static RegistryFriendlyByteBuf buffer() {
        return new RegistryFriendlyByteBuf(Unpooled.buffer(), ((CraftServer) Bukkit.getServer()).getServer().registryAccess());
    }

    public static void sendPacket(Player player, Packet<?> packet) {
        ((CraftPlayer) player).getHandle().connection.send(packet);
    }

    public static Packet<?> createObjectivePacket(ObjectivePacketActions action, Component objectiveTitle) {
        RegistryFriendlyByteBuf buffer = buffer();
        Packet<?> packet;

        buffer.writeUtf(OBJECTIVE_NAME);
        buffer.writeByte(action.ordinal());
        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, PaperAdventure.asVanilla(objectiveTitle));

        // Enum values are written as ints; health will not be displayed for this objective
        buffer.writeVarInt(0);
        // Writing false to indicate that number format will be null. See writeNullable() in PacketSerializer
        buffer.writeBoolean(false);
        packet = ClientboundSetObjectivePacket.STREAM_CODEC.decode(buffer);
        buffer.release();

        return packet;
    }

    public static Packet<?> createDisplaySidebarPacket() {
        FriendlyByteBuf buffer = buffer();
        Packet<?> packet;

        // Setting display slot to sidebar
        buffer.writeVarInt(1);
        buffer.writeUtf(OBJECTIVE_NAME);
        packet = ClientboundSetDisplayObjectivePacket.STREAM_CODEC.decode(buffer);
        buffer.release();

        return packet;
    }

    public static Packet<?> createScoreUpdatePacket(int index, Component line, Component score) {
        RegistryFriendlyByteBuf buffer = buffer();
        Packet<?> packet;
        index = Sidebar.MAX_LINES - index;
        line = line == null ? Component.empty() : line;
        NumberFormat format = score == null ? BlankFormat.INSTANCE : new FixedFormat(PaperAdventure.asVanilla(score));

        // The "name" of who owns the objective; will not be seen
        buffer.writeUtf("" + index);
        buffer.writeUtf(OBJECTIVE_NAME);
        buffer.writeVarInt(index);
        ComponentSerialization.OPTIONAL_STREAM_CODEC.encode(buffer, Optional.of(PaperAdventure.asVanilla(line)));
        NumberFormatTypes.OPTIONAL_STREAM_CODEC.encode(buffer, Optional.of(format));
        packet = ClientboundSetScorePacket.STREAM_CODEC.decode(buffer);
        buffer.release();

        return packet;
    }

    public static Packet<?> createScoreResetPacket(int index) {
        RegistryFriendlyByteBuf buffer = buffer();
        Packet<?> packet;
        index = Sidebar.MAX_LINES - index;

        // The "name" of who owns the objective; will not be seen
        buffer.writeUtf("" + index);
        buffer.writeNullable(OBJECTIVE_NAME, FriendlyByteBuf::writeUtf);
        packet = ClientboundResetScorePacket.STREAM_CODEC.decode(buffer);
        buffer.release();

        return packet;
    }
}