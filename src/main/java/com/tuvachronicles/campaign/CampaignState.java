package com.tuvachronicles.campaign;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

import java.util.HashSet;
import java.util.Set;

public class CampaignState extends PersistentState {
    public int currentEraIndex = 0;
    public int currentWave = 0;
    public boolean battleStarted = false;
    public boolean eraCompleted = false;
    public boolean campaignFinished = false;
    public boolean starterHouseBuilt = false;
    public boolean shanghaiEnteredBuilding = false;
    public BlockPos homePos = new BlockPos(0, 70, 0);

    // 4 verified side quest slots per era: 0=Relic, 1=Ritual, 2=Resident/Horse/Dog Errand, 3=Cafe Culinary Quest
    public final int[] sideQuestProgress = new int[10];
    public final boolean[] sideQuestRewarded = new boolean[10];
    public final boolean[] relicQuestDone = new boolean[10];
    public final boolean[] ritualQuestDone = new boolean[10];
    public final boolean[] errandQuestDone = new boolean[10];
    public final boolean[] cafeQuestDone = new boolean[10];
    public final boolean[] cafeUnlocked = new boolean[10];
    public final boolean[] horseRideDone = new boolean[10];

    // Multi-stage physical quest states (0 = not started, 1 = accepted / go to waypoint, 2 = physically completed!)
    public final int[] cafeQuestStage = new int[10];
    public final int[] errandQuestStage = new int[10];

    public final Set<Integer> builtArenas = new HashSet<>();

    // Per-player ONE-TIME free meal & armor tracking ("playerUuid:eraIndex")
    public final Set<String> claimedCafeMeals = new HashSet<>();
    public final Set<String> claimedArmorRewards = new HashSet<>();

    public static CampaignState get(MinecraftServer server) {
        ServerWorld overworld = server.getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(
                CampaignState::fromNbt,
                CampaignState::new,
                "tuvachronicles_campaign_state_v7"
        );
    }

    private static void readBools(NbtCompound nbt, String key, boolean[] arr) {
        byte[] b = nbt.getByteArray(key);
        for (int i = 0; i < Math.min(b.length, arr.length); i++) arr[i] = b[i] != 0;
    }

    private static void writeBools(NbtCompound nbt, String key, boolean[] arr) {
        byte[] b = new byte[arr.length];
        for (int i = 0; i < arr.length; i++) b[i] = (byte) (arr[i] ? 1 : 0);
        nbt.putByteArray(key, b);
    }

    private static void readInts(NbtCompound nbt, String key, int[] arr) {
        int[] src = nbt.getIntArray(key);
        for (int i = 0; i < Math.min(src.length, arr.length); i++) arr[i] = src[i];
    }

    public static CampaignState fromNbt(NbtCompound nbt) {
        CampaignState s = new CampaignState();
        s.currentEraIndex = nbt.getInt("CurrentEra");
        s.currentWave = nbt.getInt("CurrentWave");
        s.battleStarted = nbt.getBoolean("BattleStarted");
        s.eraCompleted = nbt.getBoolean("EraCompleted");
        s.campaignFinished = nbt.getBoolean("CampaignFinished");
        s.starterHouseBuilt = nbt.getBoolean("StarterHouseBuilt");
        s.shanghaiEnteredBuilding = nbt.getBoolean("ShanghaiEntered");
        if (nbt.contains("HomeX")) {
            s.homePos = new BlockPos(nbt.getInt("HomeX"), nbt.getInt("HomeY"), nbt.getInt("HomeZ"));
        }
        readInts(nbt, "SideQuestProgress", s.sideQuestProgress);
        readInts(nbt, "CafeQuestStage", s.cafeQuestStage);
        readInts(nbt, "ErrandQuestStage", s.errandQuestStage);
        readBools(nbt, "SideQuestRewarded", s.sideQuestRewarded);
        readBools(nbt, "RelicDone", s.relicQuestDone);
        readBools(nbt, "RitualDone", s.ritualQuestDone);
        readBools(nbt, "ErrandDone", s.errandQuestDone);
        readBools(nbt, "CafeQuestDone", s.cafeQuestDone);
        readBools(nbt, "CafeUnlocked", s.cafeUnlocked);
        readBools(nbt, "HorseRideDone", s.horseRideDone);
        for (int a : nbt.getIntArray("BuiltArenas")) s.builtArenas.add(a);

        NbtList meals = nbt.getList("ClaimedMeals", NbtElement.STRING_TYPE);
        for (int i = 0; i < meals.size(); i++) s.claimedCafeMeals.add(meals.getString(i));
        NbtList armors = nbt.getList("ClaimedArmors", NbtElement.STRING_TYPE);
        for (int i = 0; i < armors.size(); i++) s.claimedArmorRewards.add(armors.getString(i));
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putInt("CurrentEra", currentEraIndex);
        nbt.putInt("CurrentWave", currentWave);
        nbt.putBoolean("BattleStarted", battleStarted);
        nbt.putBoolean("EraCompleted", eraCompleted);
        nbt.putBoolean("CampaignFinished", campaignFinished);
        nbt.putBoolean("StarterHouseBuilt", starterHouseBuilt);
        nbt.putBoolean("ShanghaiEntered", shanghaiEnteredBuilding);
        nbt.putInt("HomeX", homePos.getX());
        nbt.putInt("HomeY", homePos.getY());
        nbt.putInt("HomeZ", homePos.getZ());
        nbt.putIntArray("SideQuestProgress", sideQuestProgress);
        nbt.putIntArray("CafeQuestStage", cafeQuestStage);
        nbt.putIntArray("ErrandQuestStage", errandQuestStage);
        writeBools(nbt, "SideQuestRewarded", sideQuestRewarded);
        writeBools(nbt, "RelicDone", relicQuestDone);
        writeBools(nbt, "RitualDone", ritualQuestDone);
        writeBools(nbt, "ErrandDone", errandQuestDone);
        writeBools(nbt, "CafeQuestDone", cafeQuestDone);
        writeBools(nbt, "CafeUnlocked", cafeUnlocked);
        writeBools(nbt, "HorseRideDone", horseRideDone);
        nbt.putIntArray("BuiltArenas", builtArenas.stream().mapToInt(Integer::intValue).toArray());

        NbtList meals = new NbtList();
        for (String m : claimedCafeMeals) meals.add(NbtString.of(m));
        nbt.put("ClaimedMeals", meals);
        NbtList armors = new NbtList();
        for (String a : claimedArmorRewards) armors.add(NbtString.of(a));
        nbt.put("ClaimedArmors", armors);
        return nbt;
    }

    public void resetAll(BlockPos newHome) {
        this.currentEraIndex = 0;
        this.currentWave = 0;
        this.battleStarted = false;
        this.eraCompleted = false;
        this.campaignFinished = false;
        this.shanghaiEnteredBuilding = false;
        this.homePos = newHome;
        this.claimedCafeMeals.clear();
        this.claimedArmorRewards.clear();
        for (int i = 0; i < sideQuestProgress.length; i++) {
            sideQuestProgress[i] = 0;
            cafeQuestStage[i] = 0;
            errandQuestStage[i] = 0;
            sideQuestRewarded[i] = false;
            relicQuestDone[i] = false;
            ritualQuestDone[i] = false;
            errandQuestDone[i] = false;
            cafeQuestDone[i] = false;
            cafeUnlocked[i] = false;
            horseRideDone[i] = false;
        }
        this.markDirty();
    }
}
