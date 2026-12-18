package skills;

public abstract class Skill {
    // initialize currentXP and currentLevel
    public int currentXP = 0;
    public int currentLevel = 0;
    public static final int MAX_LEVEL = 1000;
    // the values are actually read by the inherited classes, no need to do anything here.

    public void onBlockBreak(BlockBreakInfo info) { }   // this is meant to be overridden by child class

    public static int linearCurve(int level) {
        return 1000 + 20 * level;
    }

    /** Raises the level for as long as the given XP covers the next level's cost.
     *  Returns the XP left over (always 0 once max level is reached). */
    private int levelUp(int totalXP) {
        while (this.currentLevel < MAX_LEVEL) {
            int needed = linearCurve(this.currentLevel);
            if (totalXP < needed) {
                return totalXP;          // not enough for another level, so this is the rollover
            }
            totalXP -= needed;
            this.currentLevel++;
        }
        return 0;                        // hit max level: discard the surplus
    }

    public abstract String getName();

    /** Adds XP and returns how many levels were gained (0 if none). */
    public synchronized int addXP(int xp) {
        if (this.currentLevel >= MAX_LEVEL || xp <= 0) {
            return 0;
        }
        int before = this.currentLevel;
        this.currentXP = levelUp(this.currentXP + xp);
        return this.currentLevel - before;
    }

    public synchronized int getXP() {
        // return the current amount of xp of the skill
        return this.currentXP;
    }

    public synchronized void setXP(int xp) {
        // change the xp to whatever value is passed to this function
        this.currentXP = xp;
    }

    public synchronized void addLevel(int level) {
        // Will adding this amount of levels to the skill put it over level 1000?
        if (this.currentLevel + level >= 1000) {
            // Yes: Set the skill to level 1000
            this.currentLevel = 1000;
            this.currentXP = 0;
            return;
        }
        // No: set the player's currentXP back to 0 and increment the level of the skill by the level passed to this function
        this.currentXP = 0;
        this.currentLevel += level;
    }

    public synchronized int getLevel() {
        // return the level of the skill
        return this.currentLevel;
    }

    public synchronized void setLevel(int level) {
        // Will this set the player's skill level to a number over 1000?
        // Yes: Set the player's skill level to 1000.
        // No: change the level of the skill to whatever value is passed to this function
        this.currentLevel = Math.min(level, 1000);
    }
}
