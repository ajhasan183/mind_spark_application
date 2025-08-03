package com.example.mindspark.Classes;

public class Badge {
    private String id;
    private String name;
    private boolean unlocked;
    private String lockedImageName;
    private String unlockedImageName;
    private String description;
    private boolean isUnlocked;


    public Badge() {
    }

    public Badge(String id, String name, boolean unlocked,String description, String lockedImageName, String unlockedImageName) {
        this.name = name;
        this.unlocked = unlocked;
        this.description = description;
        this.lockedImageName = lockedImageName;
        this.unlockedImageName = unlockedImageName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }

    public void setLockedImageName(String lockedImageName) {
        this.lockedImageName = lockedImageName;
    }

    public void setUnlockedImageName(String unlockedImageName) {
        this.unlockedImageName = unlockedImageName;
    }

    public boolean isUnlocked() { return unlocked; }
    public String getLockedImageName() { return lockedImageName; }
    public String getUnlockedImageName() { return unlockedImageName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }


}

