package com.gmail.blubberalls.ezsidebar;

import net.kyori.adventure.text.Component;
import net.minecraft.network.protocol.Packet;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.*;

public class Sidebar {
    public static int MAX_LINES = 15;

    private HashMap<UUID, Player> players = new HashMap<>();
    private Component title = Component.empty();
    private Component[] lines = new Component[MAX_LINES];
    private Component[] scores = new Component[MAX_LINES];
    private boolean visible = true;

    public Sidebar(Collection<Player> players) {
        if (players != null)
            players.forEach(this::addPlayer);
    }

    public Sidebar(Player... players) {
        this(Arrays.stream(players).toList());
    }

    public Sidebar() {
        this((Collection<Player>) null);
    }

    public Component getTitle() {
        return title;
    }

    public int getSize() {
        int size = 0;

        for (int i = 0; i < MAX_LINES; i++) {
            if (lines[i] != null || scores[i] != null)
                size++;
        }

        return size;
    }

    public Component getLine(int lineNumber) {
        if (lineNumber < 0 || lineNumber >= MAX_LINES)
            return null;

        return lines[lineNumber];
    }

    public Component getScore(int lineNumber) {
        if (lineNumber < 0 || lineNumber >= MAX_LINES)
            return null;

        return scores[lineNumber];
    }

    public List<Player> getPlayers() {
        return players.values().stream().toList();
    }

    public List<Component> getLines() {
        return Arrays.asList(lines).subList(0, getSize());
    }

    public List<Component> getScores() {
        return Arrays.asList(scores).subList(0, getSize());
    }

    protected void sendInitializationPackets(Player player) {
        if (!visible)
            return;

        PacketHandler.sendPacket(player, PacketHandler.createObjectivePacket(PacketHandler.ObjectivePacketActions.ADD, title));
        PacketHandler.sendPacket(player, PacketHandler.createDisplaySidebarPacket());

        for (int i = 0; i < MAX_LINES; i++) {
            Component line = lines[i];
            Component score = scores[i];

            if (line != null || score != null)
                PacketHandler.sendPacket(player, PacketHandler.createScoreUpdatePacket(i, line, score));
        }
    }

    protected void sendPacket(Player player, Packet<?> packet) {
        if (!visible)
            return;

        PacketHandler.sendPacket(player, packet);
    }

    protected void sendPacketToAll(Packet<?> packet) {
        if (!visible)
            return;

        players.values().forEach(p -> PacketHandler.sendPacket(p, packet));
    }

    public synchronized void addPlayer(Player player) {
        if (players.containsKey(player.getUniqueId()) && players.get(player.getUniqueId()) == player)
            return;

        players.put(player.getUniqueId(), player);
        sendInitializationPackets(player.getPlayer());
    }

    public synchronized void removePlayer(OfflinePlayer player) {
        if (!players.containsKey(player.getUniqueId()))
            return;

        players.remove(player.getUniqueId());

        if (player.isOnline())
            sendPacket(player.getPlayer(), PacketHandler.createObjectivePacket(PacketHandler.ObjectivePacketActions.REMOVE, title));
    }

    public synchronized void updateTitle(Component component) {
        title = component != null ? component : Component.empty();
        sendPacketToAll(PacketHandler.createObjectivePacket(PacketHandler.ObjectivePacketActions.CHANGE, title));
    }

    public synchronized void setLinesAndScores(List<Component> newLines, List<Component> newScores) {
        boolean hasLines = newLines != null;
        boolean hasScores = newScores != null;

        if (!hasLines && !hasScores)
            return;

        int numLines = newLines == null ? 0 : newLines.size();
        int numScores =  newScores == null ? 0 : newScores.size();
        boolean[] linesToUpdate = new boolean[Math.max(numLines, numScores)];

        if (hasLines) {
            for (int i = 0; i < newLines.size(); i++) {
                Component line = newLines.get(i);

                if (!Objects.equals(lines[i], line)) {
                    linesToUpdate[i] = true;
                    lines[i] = line;
                }
            }
        }

        if (hasScores) {
            for (int i = 0; i < newScores.size(); i++) {
                Component score = newScores.get(i);

                if (!Objects.equals(scores[i], score)) {
                    linesToUpdate[i] = true;
                    scores[i] = score;
                }
            }
        }

        for (int i = 0; i < linesToUpdate.length; i++) {
            if (linesToUpdate[i])
                sendPacketToAll(PacketHandler.createScoreUpdatePacket(i, lines[i], scores[i]));
        }

        for (int i = MAX_LINES - 1; i > linesToUpdate.length - 1; i++) {
            if (lines[i] == null && scores[i] == null)
                continue;

            lines[i] = null;
            scores[i] = null;
            sendPacketToAll(PacketHandler.createScoreResetPacket(i));
        }
    }

    public synchronized void setLines(List<Component> lines) {
        setLinesAndScores(lines, null);
    }

    public synchronized void setLines(Component... lines) {
        setLines(Arrays.stream(lines).toList());
    }

    public synchronized void setScores(List<Component> scores) {
        setLinesAndScores(null, scores);
    }

    public synchronized void updateScores(Component... scores) {
        setScores(Arrays.stream(scores).toList());
    }

    public synchronized void addLineAndScore(Component line, Component score) {
        int nextFreeIndex = MAX_LINES;

        for (int i = 0; i < MAX_LINES; i++) {
            if (lines[i] == null && scores[i] == null) {
                nextFreeIndex = i;
                break;
            }
        }

        if (nextFreeIndex == MAX_LINES)
            return;

        updateLineAndScore(nextFreeIndex, line, score);
    }

    public synchronized void addLine(Component line) {
        addLineAndScore(line, null);
    }

    public synchronized void updateLineAndScore(int lineNumber, Component line, Component score) {
        if (lineNumber < 0 || lineNumber >= MAX_LINES)
            return;

        lines[lineNumber] = line;
        scores[lineNumber] = score;
        sendPacketToAll(PacketHandler.createScoreUpdatePacket(lineNumber, line, score));
    }

    public synchronized void updateLine(int lineNumber, Component line) {
        updateLineAndScore(lineNumber, line, scores[lineNumber]);
    }

    public synchronized void updateScore(int lineNumber, Component score) {
        updateLineAndScore(lineNumber, lines[lineNumber], score);
    }

    public synchronized void deleteLine(int lineNumber) {
        if (lineNumber < 0 || lineNumber >= MAX_LINES)
            return;

        lines[lineNumber] = null;
        scores[lineNumber] = null;
        sendPacketToAll(PacketHandler.createScoreResetPacket(lineNumber));
    }

    public synchronized void setVisible(boolean visible) {
        if (visible == this.visible)
            return;

        if (visible) {
            this.visible = true;
            getPlayers().forEach(this::sendInitializationPackets);
        }
        else {
            Packet<?> destroyPacket = PacketHandler.createObjectivePacket(PacketHandler.ObjectivePacketActions.REMOVE, title);
            sendPacketToAll(destroyPacket);
            this.visible = false;
        }
    }

    public synchronized void delete() {
        sendPacketToAll(PacketHandler.createObjectivePacket(PacketHandler.ObjectivePacketActions.REMOVE, title));
        players.clear();
    }

    public synchronized void clear() {
        for (int i = 0; i < MAX_LINES; i++) {
            if (this.lines[i] == null && scores[i] == null)
                continue;

            this.lines[i] = null;
            this.scores[i] = null;
            Packet<?> resetScoresPacket = PacketHandler.createScoreResetPacket(i);
            sendPacketToAll(resetScoresPacket);
        }
    }
}