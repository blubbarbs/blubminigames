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
    private int size = 0;
    private boolean visible = true;

    public Sidebar(Collection<Player> players) {
        if (players != null)
            players.forEach(this::sendInitializationPackets);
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

    public Component getLine(int lineNumber) {
        assert lineNumber >= 0 && lineNumber < size;

        return lines[lineNumber];
    }

    public Component getScore(int lineNumber) {
        assert lineNumber >= 0 && lineNumber < size;

        return scores[lineNumber];
    }

    public List<Player> getPlayers() {
        return players.values().stream().toList();
    }

    public List<Component> getLines() {
        ArrayList<Component> lineList = new ArrayList<>(size);

        for (int i = 0; i < size; i++) {
            lineList.add(lines[i]);
        }

        return lineList;
    }

    public List<Component> getScores() {
        ArrayList<Component> scoreList = new ArrayList<>(size);

        for (int i = 0; i < size; i++) {
            scoreList.add(scores[i]);
        }

        return scoreList;
    }

    protected void sendInitializationPackets(Player player) {
        if (!visible)
            return;

        PacketHandler.sendPacket(player, PacketHandler.createObjectivePacket(PacketHandler.ObjectivePacketActions.ADD, title));
        PacketHandler.sendPacket(player, PacketHandler.createDisplaySidebarPacket());

        for (int i = 0; i < size; i++) {
            Component line = lines[i];
            Component score = scores[i];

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

    public synchronized void registerPlayer(Player player) {
        if (players.containsKey(player.getUniqueId()) && players.get(player.getUniqueId()) == player)
            return;

        players.put(player.getUniqueId(), player);
        sendInitializationPackets(player.getPlayer());
    }

    public synchronized void unregisterPlayer(OfflinePlayer player) {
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

    public synchronized void updateLinesAndScores(List<Component> newLines, List<Component> newScores) {
        boolean hasLines = newLines != null;
        boolean hasScores = newScores != null;

        if (!hasLines && !hasScores)
            return;

        assert !hasScores || !hasLines || newLines.size() == newScores.size();

        int newSize = hasLines ? newLines.size() : newScores.size();

        for (int i = 0; i < newSize; i++) {
            boolean needsUpdate = false;

            if (hasLines && !Objects.equals(newLines.get(i), lines[i])) {
                needsUpdate = true;
                lines[i] = newLines.get(i);
            }

            if (hasScores && !Objects.equals(newScores.get(i), scores[i])) {
                needsUpdate = true;
                scores[i] = newScores.get(i);
            }

            if (needsUpdate)
                sendPacketToAll(PacketHandler.createScoreUpdatePacket(i, lines[i], scores[i]));
        }

        for (int i = newSize; i < size; i++) {
            lines[i] = null;
            scores[i] = null;
            sendPacketToAll(PacketHandler.createScoreResetPacket(i));
        }

        size = newSize;
    }

    public synchronized void updateLines(List<Component> lines) {
        updateLinesAndScores(lines, null);
    }

    public synchronized void updateLines(Component... lines) {
        updateLines(Arrays.stream(lines).toList());
    }

    public synchronized void updateScores(List<Component> scores) {
        updateLinesAndScores(null, scores);
    }

    public synchronized void updateScores(Component... scores) {
        updateScores(Arrays.stream(scores).toList());
    }

    public synchronized void addLineAndScore(Component line, Component score) {
        assert size != MAX_LINES;

        lines[size] = line;
        scores[size] = score;
        sendPacketToAll(PacketHandler.createScoreUpdatePacket(size, line, score));
        size++;
    }

    public synchronized void addLine(Component line) {
        addLineAndScore(line, null);
    }

    public synchronized void updateLineAndScore(int lineNumber, Component line, Component score) {
        assert lineNumber >= 0 && lineNumber < size;

        lines[lineNumber] = line;
        scores[lineNumber] = score;
        sendPacketToAll(PacketHandler.createScoreUpdatePacket(size, line, score));
    }

    public synchronized void updateLine(int lineNumber, Component line) {
        updateLineAndScore(lineNumber, line, scores[lineNumber]);
    }

    public synchronized void updateScore(int lineNumber, Component score) {
        updateLineAndScore(lineNumber, lines[lineNumber], score);
    }

    public synchronized void deleteLine(int lineNumber) {
        assert lineNumber >= 0 && lineNumber < size;

        for (int i = lineNumber; lineNumber < size - 1; lineNumber++) {
            lines[i] = lines[i + 1];
            sendPacketToAll(PacketHandler.createScoreUpdatePacket(i, lines[i], scores[i]));
        }

        lines[size - 1] = null;
        scores[size - 1] = null;
        sendPacketToAll(PacketHandler.createScoreResetPacket(size - 1));
        size--;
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
}