package com.bountyharvest;

import static com.bountyharvest.config.BountyConfig.BALANCE;

import com.bountyharvest.config.BountyConfig;
import com.bountyharvest.crop.VariantKind;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;

/** Server-thread only. Never retain a player in the value of the weak map. */
public final class HarvestNotice {
    private static final Map<ServerPlayer, HarvestNotice> PENDING = new WeakHashMap<>();
    private long busyUntil;
    private long inspectAfter;
    private BlockPos inspected;
    private long summaryAt;
    private int strange;
    private int bountiful;
    private Component single;
    private Component last;
    private Component king;
    private Component guide;
    private final ArrayDeque<Component> warnings = new ArrayDeque<>();

    private HarvestNotice() {}

    private static HarvestNotice state(ServerPlayer player) {
        return PENDING.computeIfAbsent(player, ignored -> new HarvestNotice());
    }

    public static boolean beginInspection(ServerPlayer player, BlockPos pos) {
        HarvestNotice queue = state(player);
        long now = player.level().getGameTime();
        if (now < queue.inspectAfter && pos.equals(queue.inspected)) return false;
        queue.inspected = pos.immutable();
        queue.inspectAfter = now + BALANCE.INSPECTION_TICKS.get();
        return true;
    }

    public static void action(Player player, Component message) {
        if (!(player instanceof ServerPlayer server)) return;
        HarvestNotice queue = state(server);
        long now = server.level().getGameTime();
        if (now < queue.busyUntil && message.equals(queue.last)) return;
        queue.show(server, message, now);
    }

    public static void unlocked(ServerPlayer player) {
        state(player).guide = Component.translatable("message.bountyharvest.guide.unlocked")
                .withStyle(ChatFormatting.GOLD);
    }

    public static void warning(ServerPlayer player, Component message) {
        var warnings = state(player).warnings;
        if (!warnings.contains(message)) warnings.addLast(message);
    }

    public static void mutation(ServerPlayer player, VariantKind kind, Component message) {
        HarvestNotice queue = state(player);
        if (kind == VariantKind.KING) {
            queue.king = message;
            return;
        }
        if (queue.single == null) {
            queue.single = message;
            queue.summaryAt = player.level().getGameTime() + BALANCE.SUMMARY_TICKS.get();
        }
        if (kind == VariantKind.STRANGE) queue.strange++;
        else queue.bountiful++;
    }

    private void show(ServerPlayer player, Component message, long now) {
        last = message;
        busyUntil = now + BALANCE.MESSAGE_TICKS.get();
        player.sendOverlayMessage(message);
    }

    public static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HarvestNotice queue = PENDING.get(player);
            if (queue != null) queue.flush(player, player.level().getGameTime());
        }
    }

    private void flush(ServerPlayer player, long now) {
        if (now < busyUntil) return;
        if (!BountyConfig.ANNOUNCE_MUTATIONS.get() || BALANCE.RADIUS.get() == 0) {
            single = king = null;
            strange = bountiful = 0;
        }
        if (!warnings.isEmpty()) {
            show(player, warnings.removeFirst(), now);
        } else if (king != null) {
            show(player, king, now);
            king = null;
        } else if (guide != null) {
            show(player, guide, now);
            guide = null;
        } else if (single != null && now >= summaryAt) {
            show(player, strange + bountiful == 1 ? single
                    : Component.translatable("message.bountyharvest.summary", strange, bountiful)
                            .withStyle(ChatFormatting.GOLD), now);
            single = null;
            strange = bountiful = 0;
        } else if (single == null && now >= inspectAfter) {
            PENDING.remove(player);
        }
    }
}
