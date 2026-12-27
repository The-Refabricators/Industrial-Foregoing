package com.buuz135.industrial.gametest;

import com.buuz135.industrial.utils.BlockUtils;
import dev.ftb.mods.ftbchunks.api.ChunkTeamData;
import dev.ftb.mods.ftbchunks.api.ClaimResult;
import dev.ftb.mods.ftbchunks.api.ClaimedChunk;
import dev.ftb.mods.ftbchunks.api.ClaimedChunkManager;
import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.math.ChunkDimPos;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;

import java.util.UUID;

/**
 * Exercises the FTB Chunks claim protection hook; only loaded when ftbchunks is present.
 */
final class FTBChunksGameTestHelper {

    private FTBChunksGameTestHelper() {
    }

    private static String ownerId() {
        return "00000000-0000-0000-0000-00000000c0de";
    }

    static void run(GameTestHelper ctx) {
        ServerLevel level = ctx.getLevel();
        BlockPos abs = ctx.absolutePos(new BlockPos(6, 1, 6));
        ChunkDimPos chunkPos = new ChunkDimPos(level, abs);
        ClaimedChunkManager manager = FTBChunksAPI.api().getManager();
        ctx.assertTrue(manager.getChunk(chunkPos) == null, "Test chunk is unexpectedly already claimed");
        ctx.assertTrue(BlockUtils.canBlockBeBrokenPlugin(level, abs), "Unclaimed chunk should be breakable by machines");
        ctx.assertTrue(BlockUtils.canBlockBeBroken(level, abs, ownerId()), "Unclaimed chunk should be breakable through the break event path");

        CommandSourceStack source = level.getServer().createCommandSourceStack();
        UUID owner = UUID.randomUUID();
        Team team;
        try {
            team = FTBTeamsAPI.api().getManager().createServerTeam(source, "gametest-" + owner.toString().substring(0, 8), "gametest", Color4I.rgb(0xFFFFFF), owner);
        } catch (Exception e) {
            throw new AssertionError("Could not create FTB team for the claim test", e);
        }
        ChunkTeamData teamData = manager.getOrCreateData(team);
        ClaimResult result = teamData.claim(source, chunkPos, false);
        ctx.assertTrue(result.isSuccess(), "Could not claim test chunk: " + result.getResultId());
        try {
            ClaimedChunk claimed = manager.getChunk(chunkPos);
            ctx.assertTrue(claimed != null, "Claimed chunk not returned by manager");
            ctx.assertFalse(BlockUtils.canBlockBeBrokenPlugin(level, abs), "Claimed chunk should be protected from machines");
            ctx.assertFalse(BlockUtils.canBlockBeBroken(level, abs, ownerId()), "Claimed chunk should be protected through the break event path");
        } finally {
            teamData.unclaim(source, chunkPos, false, false);
        }
        ctx.assertTrue(BlockUtils.canBlockBeBrokenPlugin(level, abs), "Unclaimed chunk should be breakable again after unclaiming");
        ctx.assertTrue(BlockUtils.canBlockBeBroken(level, abs, ownerId()), "Unclaimed chunk should be breakable again through the break event path");
    }
}
