package com.tuvachronicles.campaign;

import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

import java.util.HashSet;
import java.util.Set;

public class CampaignState extends PersistentState {
    public static final int MAX_ERAS = 25;

    public int currentEraIndex = 0;
    public int currentWave = 0;
    public boolean battleStarted = false;
    public boolean eraCompleted = false;
    public boolean campaignFinished = false;
    public boolean starterHouseBuilt = false;
    public boolean shanghaiEnteredBuilding = false;
    public boolean universeBroken = false;
    public BlockPos homePos = new BlockPos(0, 70, 0);

    // 5 Side Quest Slots per Era: 0=Relic, 1=Ritual, 2=Resident/Horse/Dog, 3=Cafe Quest, 4=Negative NPC Ambush!
    public final int[] sideQuestProgress = new int[MAX_ERAS];
    public final boolean[] sideQuestRewarded = new boolean[MAX_ERAS];
    public final boolean[] relicQuestDone = new boolean[MAX_ERAS];
    public final boolean[] ritualQuestDone = new boolean[MAX_ERAS];
    public final boolean[] errandQuestDone = new boolean[MAX_ERAS];
    public final boolean[] cafeQuestDone = new boolean[MAX_ERAS];
    public final boolean[] ambushQuestDone = new boolean[MAX_ERAS];
    public final boolean[] cafeUnlocked = new boolean[MAX_ERAS];
    public final boolean[] horseRideDone = new boolean[MAX_ERAS];

    public final int[] cafeQuestStage = new int[MAX_ERAS];
    public final int[] errandQuestStage = new int[MAX_ERAS];

    public final Set<Integer> builtArenas = new HashSet<>();
    public final Set<String> claimedCafeMeals = new HashSet<>();
    public final Set<String> claimedArmorRewards = new HashSet<>();
    public final Set<String> givenStarterBackpacks = new HashSet<>();

    public static CampaignState get(MinecraftServer server) {
        ServerWorld overworld = server.getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(
                CampaignState::fromNbt, CampaignState::new, "tuvachronicles_campaign_state_v8"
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

    private static void readSet(NbtCompound nbt, String key, Set<String> target) {
        NbtList list = nbt.getList(key, NbtElement.STRING_TYPE);
        for (int i = 0; i < list.size(); i++) target.add(list.getString(i));
    }

    private static void writeSet(NbtCompound nbt, String key, Set<String> src) {
        NbtList list = new NbtList();
        for (String s : src) list.add(NbtString.of(s));
        nbt.put(key, list);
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
        s.universeBroken = nbt.getBoolean("UniverseBroken");
        if (nbt.contains("HomeX")) s.homePos = new BlockPos(nbt.getInt("HomeX"), nbt.getInt("HomeY"), nbt.getInt("HomeZ"));
        readInts(nbt, "SideQuestProgress", s.sideQuestProgress);
        readInts(nbt, "CafeQuestStage", s.cafeQuestStage);
        readInts(nbt, "ErrandQuestStage", s.errandQuestStage);
        readBools(nbt, "SideQuestRewarded", s.sideQuestRewarded);
        readBools(nbt, "RelicDone", s.relicQuestDone);
        readBools(nbt, "RitualDone", s.ritualQuestDone);
        readBools(nbt, "ErrandDone", s.errandQuestDone);
        readBools(nbt, "CafeQuestDone", s.cafeQuestDone);
        readBools(nbt, "AmbushDone", s.ambushQuestDone);
        readBools(nbt, "CafeUnlocked", s.cafeUnlocked);
        readBools(nbt, "HorseRideDone", s.horseRideDone);
        for (int a : nbt.getIntArray("BuiltArenas")) s.builtArenas.add(a);
        readSet(nbt, "ClaimedMeals", s.claimedCafeMeals);
        readSet(nbt, "ClaimedArmors", s.claimedArmorRewards);
        readSet(nbt, "GivenBackpacks", s.givenStarterBackpacks);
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
        nbt.putBoolean("UniverseBroken", universeBroken);
        nbt.putInt("HomeX", homePos.getX()); nbt.putInt("HomeY", homePos.getY()); nbt.putInt("HomeZ", homePos.getZ());
        nbt.putIntArray("SideQuestProgress", sideQuestProgress);
        nbt.putIntArray("CafeQuestStage", cafeQuestStage);
        nbt.putIntArray("ErrandQuestStage", errandQuestStage);
        writeBools(nbt, "SideQuestRewarded", sideQuestRewarded);
        writeBools(nbt, "RelicDone", relicQuestDone);
        writeBools(nbt, "RitualDone", ritualQuestDone);
        writeBools(nbt, "ErrandDone", errandQuestDone);
        writeBools(nbt, "CafeQuestDone", cafeQuestDone);
        writeBools(nbt, "AmbushDone", ambushQuestDone);
        writeBools(nbt, "CafeUnlocked", cafeUnlocked);
        writeBools(nbt, "HorseRideDone", horseRideDone);
        nbt.putIntArray("BuiltArenas", builtArenas.stream().mapToInt(Integer::intValue).toArray());
        writeSet(nbt, "ClaimedMeals", claimedCafeMeals);
        writeSet(nbt, "ClaimedArmors", claimedArmorRewards);
        writeSet(nbt, "GivenBackpacks", givenStarterBackpacks);
        return nbt;
    }

    public void resetAll(BlockPos newHome) {
        this.currentEraIndex = 0; this.currentWave = 0;
        this.battleStarted = false; this.eraCompleted = false;
        this.campaignFinished = false; this.shanghaiEnteredBuilding = false;
        this.universeBroken = false; this.homePos = newHome;
        this.claimedCafeMeals.clear(); this.claimedArmorRewards.clear(); this.givenStarterBackpacks.clear();
        for (int i = 0; i < MAX_ERAS; i++) {
            sideQuestProgress[i] = 0; cafeQuestStage[i] = 0; errandQuestStage[i] = 0;
            sideQuestRewarded[i] = false; relicQuestDone[i] = false; ritualQuestDone[i] = false;
            errandQuestDone[i] = false; cafeQuestDone[i] = false; ambushQuestDone[i] = false;
            cafeUnlocked[i] = false; horseRideDone[i] = false;
        }
        this.markDirty();
    }
}
