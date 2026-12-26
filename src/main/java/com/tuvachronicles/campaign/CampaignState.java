package com.tuvachronicles.campaign;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

import java.util.HashSet;
import java.util.Set;

public class CampaignState extends PersistentState {
    public int currentEraIndex = 0;
    public int currentWave = 0;
    public boolean eraCompleted = false;
    public boolean campaignFinished = false;
    public boolean starterHouseBuilt = false;
    public boolean shanghaiEnteredBuilding = false;
    public BlockPos homePos = new BlockPos(0, 70, 0);

    public final int[] sideQuestProgress = new int[10];
    public final boolean[] sideQuestRewarded = new boolean[10];
    public final Set<Integer> builtArenas = new HashSet<>();

    public static CampaignState get(MinecraftServer server) {
        ServerWorld overworld = server.getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(
                CampaignState::fromNbt,
                CampaignState::new,
                "tuvachronicles_campaign_state"
        );
    }

    public static CampaignState fromNbt(NbtCompound nbt) {
        CampaignState s = new CampaignState();
        s.currentEraIndex = nbt.getInt("CurrentEra");
        s.currentWave = nbt.getInt("CurrentWave");
        s.eraCompleted = nbt.getBoolean("EraCompleted");
        s.campaignFinished = nbt.getBoolean("CampaignFinished");
        s.starterHouseBuilt = nbt.getBoolean("StarterHouseBuilt");
        s.shanghaiEnteredBuilding = nbt.getBoolean("ShanghaiEntered");
        if (nbt.contains("HomeX")) {
            s.homePos = new BlockPos(nbt.getInt("HomeX"), nbt.getInt("HomeY"), nbt.getInt("HomeZ"));
        }
        int[] sq = nbt.getIntArray("SideQuestProgress");
        for (int i = 0; i < Math.min(sq.length, s.sideQuestProgress.length); i++) {
            s.sideQuestProgress[i] = sq[i];
        }
        byte[] rw = nbt.getByteArray("SideQuestRewarded");
        for (int i = 0; i < Math.min(rw.length, s.sideQuestRewarded.length); i++) {
            s.sideQuestRewarded[i] = rw[i] != 0;
        }
        for (int a : nbt.getIntArray("BuiltArenas")) {
            s.builtArenas.add(a);
        }
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putInt("CurrentEra", currentEraIndex);
        nbt.putInt("CurrentWave", currentWave);
        nbt.putBoolean("EraCompleted", eraCompleted);
        nbt.putBoolean("CampaignFinished", campaignFinished);
        nbt.putBoolean("StarterHouseBuilt", starterHouseBuilt);
        nbt.putBoolean("ShanghaiEntered", shanghaiEnteredBuilding);
        nbt.putInt("HomeX", homePos.getX());
        nbt.putInt("HomeY", homePos.getY());
        nbt.putInt("HomeZ", homePos.getZ());
        nbt.putIntArray("SideQuestProgress", sideQuestProgress);
        byte[] rw = new byte[sideQuestRewarded.length];
        for (int i = 0; i < sideQuestRewarded.length; i++) rw[i] = (byte) (sideQuestRewarded[i] ? 1 : 0);
        nbt.putByteArray("SideQuestRewarded", rw);
        nbt.putIntArray("BuiltArenas", builtArenas.stream().mapToInt(Integer::intValue).toArray());
        return nbt;
    }

    public void resetAll(BlockPos newHome) {
        this.currentEraIndex = 0;
        this.currentWave = 0;
        this.eraCompleted = false;
        this.campaignFinished = false;
        this.shanghaiEnteredBuilding = false;
        this.homePos = newHome;
        for (int i = 0; i < sideQuestProgress.length; i++) {
            sideQuestProgress[i] = 0;
            sideQuestRewarded[i] = false;
        }
        this.markDirty();
    }
}
