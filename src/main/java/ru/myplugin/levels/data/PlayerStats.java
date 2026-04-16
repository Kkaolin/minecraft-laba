package ru.myplugin.levels.data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PlayerStats {
    private int level;
    private double experience;
    private int totalKills;
    private int totalBlocksMined;
    private Map<String, Integer> mobKills;
    private Map<String, Integer> blockMines;
    private Set<Integer> claimedRewards;

    public PlayerStats() {
        this.level = 1;
        this.experience = 0.0;
        this.totalKills = 0;
        this.totalBlocksMined = 0;
        this.mobKills = new HashMap<>();
        this.blockMines = new HashMap<>();
        this.claimedRewards = new HashSet<>();
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public double getExperience() {
        return experience;
    }

    public void setExperience(double experience) {
        this.experience = Math.max(0.0, experience);
    }

    public int getTotalKills() {
        return totalKills;
    }

    public void setTotalKills(int totalKills) {
        this.totalKills = totalKills;
    }

    public int getTotalBlocksMined() {
        return totalBlocksMined;
    }

    public void setTotalBlocksMined(int totalBlocksMined) {
        this.totalBlocksMined = totalBlocksMined;
    }

    public Map<String, Integer> getMobKills() {
        return mobKills;
    }

    public void setMobKills(Map<String, Integer> mobKills) {
        this.mobKills = mobKills;
    }

    public Map<String, Integer> getBlockMines() {
        return blockMines;
    }

    public void setBlockMines(Map<String, Integer> blockMines) {
        this.blockMines = blockMines;
    }

    public Set<Integer> getClaimedRewards() {
        return claimedRewards;
    }

    public void setClaimedRewards(Set<Integer> claimedRewards) {
        this.claimedRewards = claimedRewards;
    }

    public void addMobKill(String type) {
        totalKills++;
        mobKills.put(type, mobKills.getOrDefault(type, 0) + 1);
    }

    public void addBlockMine(String type) {
        totalBlocksMined++;
        blockMines.put(type, blockMines.getOrDefault(type, 0) + 1);
    }

    public boolean hasClaimedReward(int level) {
        return claimedRewards.contains(level);
    }

    public void markRewardClaimed(int level) {
        claimedRewards.add(level);
    }
}