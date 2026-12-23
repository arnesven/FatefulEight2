package model.characters;

import control.GameExitedException;
import model.characters.appearance.PortraitClothing;
import model.characters.appearance.SkeletonAppearance;
import model.classes.*;
import model.combat.*;
import model.Model;
import model.Party;
import model.characters.appearance.CharacterAppearance;
import model.combat.abilities.*;
import model.combat.conditions.*;
import model.enemies.Enemy;
import model.enemies.behaviors.EnemyAttackBehavior;
import model.items.*;
import model.items.accessories.Accessory;
import model.items.accessories.HigherTierAccessory;
import model.items.accessories.OffhandItem;
import model.items.accessories.ShieldItem;
import model.items.clothing.Clothing;
import model.items.clothing.JustClothes;
import model.items.weapons.*;
import model.map.UrbanLocation;
import model.races.ColoredRace;
import model.races.Race;
import model.states.CombatEvent;
import sound.SoundEffects;
import util.MyLists;
import util.MyPair;
import util.MyRandom;
import view.BorderFrame;
import view.LogView;
import view.MyColors;
import view.ScreenHandler;
import view.sprites.*;
import view.subviews.CombatSubView;
import view.widget.HealthBar;

import java.awt.Point;
import java.util.*;

public class GameCharacter extends Combatant {
    private static final MyColors[] xpColors = new MyColors[]{MyColors.LIGHT_PINK, MyColors.CYAN, MyColors.WHITE, MyColors.LIGHT_YELLOW, MyColors.LIGHT_GREEN,
                                                        MyColors.LIGHT_BLUE, MyColors.BEIGE, MyColors.WHITE, MyColors.LIGHT_PINK, MyColors.LIGHT_YELLOW};
    private static final MyColors DEFAULT_TEXT_COLOR = MyColors.LIGHT_GRAY;
    private static final int MAX_ATTITUDE = 40;
    private static final int MIN_ATTITUDE = -40;
    public static final int[] XP_LEVELS = new int[]{
            // 0   1    2    3    4     5     6
               0, 100, 250, 450, 700, 1100, 1600,
            // 7      8     9    10    11    12    13     14      15
              2200, 3000, 4000, 5000, 6000, 7000, 8000, 10_000, 12_000};

    private final String firstName;
    private final String lastName;
    private final Race race;
    private AvatarSprite avatarSprite;
    private CharacterClass charClass;
    private CharacterAppearance appearance;
    private SkeletonAppearance deadAppearance;
    private int level;
    private Equipment equipment;
    private final Map<Skill, SkillBonus> temporarySkillBonuses = new HashMap<>();
    private int currentSp = 1;
    private int currentXp = 0;
    private Party party;
    private int xpGivenCounter = 0;
    private final Map<GameCharacter, Integer> attitudes = new HashMap<>();
    private final Personality personality;
    private final SpellMasteries spellMasteries = new SpellMasteries();
    private String homeTownName = null;

    public GameCharacter(String firstName, String lastName, Race race, CharacterClass charClass, CharacterAppearance appearance, Equipment equipment) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.race = race;
        this.appearance = appearance;
        this.level = 1;
        this.equipment = equipment;
        deadAppearance = new SkeletonAppearance(appearance.getShoulders(), appearance.getGender());
        setClass(charClass);
        personality = new Personality();
        super.setCurrentHp(getMaxHP());
    }

    public GameCharacter(String firstName, String lastName, Race race,
                         CharacterClass charClass, CharacterAppearance appearance) {
        this(firstName, lastName, race, charClass, appearance, charClass.getDefaultEquipment());
    }

    public static int getXPForNextLevel(int level) {
        if (level >= XP_LEVELS.length) {
            return XP_LEVELS[XP_LEVELS.length-1];
        }
        return XP_LEVELS[level];
    }

    private AvatarSprite makeAvatarSprite() {
        if (appearance.hasAlternateSkinColor()) {
            return charClass.getAvatar(new ColoredRace(appearance.getAlternateSkinColor(), race), appearance);
        }
        return charClass.getAvatar(race, appearance);
    }

    public void drawYourself(ScreenHandler screenHandler, int col, int row, MyColors color) {
        String nameString = this.getFullName();
        if (this.getFullName().length() > BorderFrame.CHARACTER_WINDOW_COLUMNS) {
            nameString = getFirstName().charAt(0) + ". " + getLastName();
        }
        BorderFrame.drawString(screenHandler, nameString, col, row, color);

        String raceAndClassString = this.getRace().getName() + " " + this.getGameClass() + " Lvl " + this.getLevel();
        BorderFrame.drawString(screenHandler, raceAndClassString, col, row+1, DEFAULT_TEXT_COLOR);
        HealthBar.drawHealthBar(screenHandler, this, col, row+2);

        if (party != null && party.getBench().contains(this)) {
            BorderFrame.drawString(screenHandler, "ABSENT", col+1, row+5, DEFAULT_TEXT_COLOR);
        } else {
            drawAppearance(screenHandler, col, row + 3);
        }
        MyColors xpColor = DEFAULT_TEXT_COLOR;
        String xPString = String.format("%5d XP", this.getXP());
        if (xpGivenCounter > 0) {
            xpColor = xpColors[--xpGivenCounter];
            xPString = String.format("%5d*XP", this.getXP());
        }
        BorderFrame.drawString(screenHandler, xPString, col+8, row+2, xpColor);
        int ap = this.getAP();
        int mp = this.getMP();
        char filledShield = (char)(0x8F);
        char emptyShield = (char)(0x8E);
        char physArmorShieldToUse = filledShield;
        if (equipment.anyHeavy()) {
            physArmorShieldToUse = emptyShield;
        }
        if (ap > 0 && mp > 0) {
            BorderFrame.drawString(screenHandler, String.format("%2d" + filledShield, mp), col+16, row+2, MyColors.PURPLE);
            BorderFrame.drawString(screenHandler, String.format("%2d" + physArmorShieldToUse, ap), col+19, row+2, DEFAULT_TEXT_COLOR);
        } else if (ap > 0) {
            BorderFrame.drawString(screenHandler, String.format("%2d" + physArmorShieldToUse, ap), col+19, row+2, DEFAULT_TEXT_COLOR);
        } else if (mp > 0) {
            BorderFrame.drawString(screenHandler, String.format("%2d" + filledShield, mp), col+19, row+2, MyColors.PURPLE);
        }
        BorderFrame.drawString(screenHandler, String.format("%2d/%2d HP", this.getHP(), this.getMaxHP()), col+8, row+3, HealthBar.getHealthColor(this.getHP(), this.getMaxHP()));
        BorderFrame.drawString(screenHandler, String.format("%2d SP", this.getSP()), col+17, row+3, getStaminaColor());
        BorderFrame.drawString(screenHandler, String.format("SPEED %2d", this.getSpeed()), col+8, row+4, DEFAULT_TEXT_COLOR);

        drawStatus(screenHandler, col+8, row+5);
        String leaderIcon = new String(new char[]{0xC3, 0xC4, 0xC5, 0xC6});
        BorderFrame.drawString(screenHandler, String.format("%s", isLeader() ? leaderIcon : ""), col+18, row+4, MyColors.WHITE);

        equipment.drawYourself(screenHandler, col, row);
    }

    private void drawStatus(ScreenHandler screenHandler, int x, int y) {
        String status = this.getStatus();
        if (status.length() <= 7) {
            BorderFrame.drawString(screenHandler, String.format("STATUS %s", this.getStatus()), x, y, DEFAULT_TEXT_COLOR);
        } else if (status.length() <= 15) {
            BorderFrame.drawString(screenHandler, String.format("%s", this.getStatus()), x, y, DEFAULT_TEXT_COLOR);
        } else {
            status = status.substring(0, 3) + "...";
            BorderFrame.drawString(screenHandler, String.format("STATUS %s", status), x, y, DEFAULT_TEXT_COLOR);
        }
    }


    public void drawAbbreviated(ScreenHandler screenHandler, int x, int y, MyColors partyMemberColor) {
        String nameString = getFirstName() + (getLastName().equals("") ? "" : (" " + getLastName().charAt(0)));
        BorderFrame.drawString(screenHandler, nameString, x, y, partyMemberColor);
        HealthBar.drawHealthBar(screenHandler, this, x, y+1);
        BorderFrame.drawString(screenHandler, String.format("%2d/%2d", this.getHP(), this.getMaxHP()), x+7, y+1,
                HealthBar.getHealthColor(this.getHP(), this.getMaxHP()));
        if (party != null && party.getBench().contains(this)) {
            BorderFrame.drawString(screenHandler, "ABSENT", x+1, y+2, DEFAULT_TEXT_COLOR);
        }
        BorderFrame.drawString(screenHandler, String.format("%1d SP", this.getSP()), x+8, y+2, getStaminaColor());
        String leaderIcon = new String(new char[]{0xC3, 0xC4, 0xC5, 0xC6});
        drawStatus(screenHandler, x, y+3);
        BorderFrame.drawString(screenHandler, String.format("%s", isLeader() ? leaderIcon : ""), x+9, y+3, MyColors.WHITE);
    }

    private MyColors getStaminaColor() {
        return getSP() == 0 ? MyColors.YELLOW : (getSP() >= getMaxSP() ? MyColors.GREEN : DEFAULT_TEXT_COLOR);
    }

    public void drawAppearance(ScreenHandler screenHandler, int col, int row) {
        if (!isDead()) {
            appearance.drawYourself(screenHandler, col, row);
        } else {
            deadAppearance.drawYourself(screenHandler, col, row);
        }
    }

    public boolean isLeader() {
        if (party == null) {
            return false;
        }
        return party.getLeader() == this;
    }

    public int getSpeed() {
        int levelBonus = speedBonusForLevel(level);
        int heavyClothing = equipment.getClothing().isHeavy() ? -2 : 0;
        int heavyAccessory = equipment.getAccessory() != null && equipment.getAccessory().isHeavy() ? -1 : 0;
        int conditionBonus = MyLists.intAccumulate(getConditions(), Condition::getSpeedBonus);
        return charClass.getSpeed() + race.getSpeedModifier() + levelBonus +
                equipment.getSpeedModifiers() + heavyClothing +
                heavyAccessory + conditionBonus;
    }

    public static int speedBonusForLevel(int level) {
        return Math.max(0, (level-2) / 3);
    }

    @Override
    public int getInitBonus(boolean firstTime) {
        if (firstTime) {
            return equipment.getWeapon().getInitBonus();
        }
        return getSpeed();
    }

    @Override
    public void addToHP(int i) {
        super.addToHP(i);
    }

    public boolean canAttackInCombat() {
        if (party == null) {
            return true;
        }
        return !party.getBackRow().contains(this) || mayAttackFromBackRow();
    }

    public void performAttack(Model model, CombatEvent combatEvent, Combatant target) {
        model.getTutorial().combatAttacks(model);
        for (int i = 0; i < equipment.getWeapon().getNumberOfAttacks(); i++) {
            if (target.isDead()) {
                if (CombatProwessAbility.checkForMultiTargetAttack(this) && !combatEvent.getEnemies().isEmpty()) {
                    List<Enemy> others = MyLists.filter(combatEvent.getEnemies(), e -> e.canBeAttackedBy(this));
                    target = MyRandom.sample(others);
                    combatEvent.println(getName() + " also attacks " + target.getName() + " (Combat Prowess).");
                } else {
                    return;
                }
            }
            doOneAttack(model, combatEvent, target, false, 0, equipment.getWeapon().getCriticalTarget());
            if (i < equipment.getWeapon().getNumberOfAttacks() - 1) {
                model.getLog().waitForAnimationToFinish();
            }
        }
    }

    public void doOneAttack(Model model, CombatEvent combatEvent, Combatant target,
                            boolean sneakAttack, int extraDamage, int crit) {
        doOneAttack(model, combatEvent, target, sneakAttack, extraDamage,
                crit, equipment.getWeapon().getEffectSprite());
    }

    public void doOneAttack(Model model, CombatEvent combatEvent, Combatant target,
                            boolean sneakAttack, int extraDamage, int crit, RunOnceAnimationSprite effectSprite) {
        combatEvent.print(getFirstName() + " attacks " + target.getName());
        int bonus = getAttackBonusesFromConditions();
        if (target.hasCondition(ExposedCondition.class)) {
            bonus += 2;
        }
        bonus += equipment.getWeapon().getAttackBonus(this);
        SkillCheckResult result = testSkill(model, equipment.getWeapon().getSkillToUse(this),
                SkillCheckResult.NO_DIFFICULTY, bonus);
        applyAttack(model, combatEvent, target, sneakAttack, extraDamage, crit, effectSprite, result);
    }

    public void applyAttack(Model model, CombatEvent combatEvent, Combatant target, boolean sneakAttack,
                             int extraDamage, int crit, RunOnceAnimationSprite effectSprite, SkillCheckResult result) {
        if (result.getUnmodifiedRoll() == 1) {
            combatEvent.println(", but misses the target.");
            combatEvent.addFloatyText(target, CombatSubView.MISS_TEXT);
            return;
        }
        int damage = equipment.getWeapon().getDamage(result.getModifiedRoll(), this);
        if (hasCondition(WerewolfFormCondition.class)) {
            extraDamage += 1;
        }
        String extraInfo = " (" + result.asString() + " on [" + equipment.getWeapon().getDamageTableAsString() + "]";
        if (extraDamage > 0) {
            damage += extraDamage;
            extraInfo += " +" + extraDamage;
        }
        if (sneakAttack) {
            damage *= 3;
            extraInfo += " x3 Sneak Attack";
        }
        if (result.isCritical(crit) && equipment.getWeapon().allowsCriticalHits()) {
            damage *= 2;
            extraInfo += LogView.YELLOW_COLOR +  " x2 Critical Hit" + LogView.DEFAULT_COLOR;
        }
        extraInfo += ")";
        combatEvent.println(", dealing " + damage + " damage." + extraInfo);
        if (damage > 0 || equipment.getWeapon().isRangedAttack()) {
            effectSprite.reset();
            combatEvent.addSpecialEffect(target, effectSprite);
        }

        Damage dmg = equipment.getWeapon().isPhysicalDamage() ? new PhysicalDamage(damage) : new MagicDamage(damage);
        dmg = target.reduceDamage(combatEvent, dmg, this);

        if (damage == 0) {
            combatEvent.addFloatyText(target, CombatSubView.MISS_TEXT);
        } else {
            SoundEffects.playSound(equipment.getWeapon().getAttackSound());
            MyColors damageColor = dmg.getColor();
            if (result.isCritical(crit) && equipment.getWeapon().allowsCriticalHits()) {
                damageColor = DamageValueEffect.CRITICAL_DAMAGE;
            }
            combatEvent.addFloatyDamage(target, dmg.getAmount(), damageColor);
        }

        combatEvent.waitUntil(effectSprite, RunOnceAnimationSprite::isDone);
        combatEvent.doDamageToEnemy(target, dmg, this);
        equipment.getWeapon().didOneAttackWith(model, combatEvent, this, target, damage, crit);
        combatEvent.blockSneakAttackFor(this);
    }


    private boolean mayAttackFromBackRow() {
        return equipment.getWeapon().isRangedAttack();
    }

    public int getUnmodifiedRankForSkill(Skill skill) {
        return charClass.getWeightForSkill(skill).getRank(getLevel()) + race.getBonusForSkill(skill);
    }

    private int internalGetRankForSkill(Skill skill) {
        int tempBonus = 0;
        if (temporarySkillBonuses.containsKey(skill)) {
            tempBonus = temporarySkillBonuses.get(skill).getBonus();
        }
        int conditionBonus = MyLists.intAccumulate(getConditions(), (Condition cond) -> cond.getBonusForSkill(skill));
        return getUnmodifiedRankForSkill(skill) + equipment.getBonusForSkill(skill) + tempBonus + conditionBonus;
    }

    public int getRankForSkill(Skill skill) {
        if (skill.areEqual(Skill.MagicAny)) {
            int best = 0;
            for (Skill s : Skill.values()) {
                int internalRank = internalGetRankForSkill(s);
                if (s.isMagic() && internalRank > best) {
                    best = internalRank;
                    skill = s;
                }
            }
        }
        return internalGetRankForSkill(skill);
    }

    @Override
    public String getName() {
        return getFullName();
    }

    public int getSP() {
        return currentSp;
    }

    public int getAP() {
        int bonus = 0;
        for (Condition cond : getConditions()) {
            bonus += cond.getArmorBonus();
        }
        return equipment.getTotalAP() + bonus;
    }

    public int getMP() {
        int bonus = 0;
        for (Condition cond : getConditions()) {
            bonus += cond.getMagicArmorBonus();
        }
        return equipment.getTotalMP() + bonus;
    }

    public int getXP() {
        return currentXp;
    }

    public int getMaxHP() {
        int conditionBonus = MyLists.intAccumulate(getConditions(), Condition::getHealthBonus);
        return charClass.getHP() + race.getHPModifier() + equipment.getHealthBonus() + level + conditionBonus;
    }

    public int getLevel() {
        return level;
    }

    private String getGameClass() {
        return charClass.getShortName();
    }

    public Race getRace() {
        return this.race;
    }

    public String getFullName() {
        if (this.getLastName().equals("")) {
            return this.getFirstName();
        }
        return this.getFirstName() + " " + this.getLastName();
    }

    private String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void addToSP(int i) {
        currentSp = Math.max(0, Math.min(currentSp + i, getMaxSP()));
    }

    public void drawAvatar(ScreenHandler screenHandler, int xpos, int ypos) {
        if (isDead()) {
            screenHandler.register("avatarfor" + getFullName() + "dead", new Point(xpos, ypos), avatarSprite.getDead());
        } else {
            int weaponStance = equipment.getWeapon().getStance();
            screenHandler.register("avatarfor" + getFullName(), new Point(xpos, ypos), avatarSprite.getStance(weaponStance));
            int yShift = getCharClass().getWeaponShift(this, weaponStance);
            if (!(equipment.getWeapon() instanceof NaturalWeapon)) {
                Sprite spr = equipment.getWeapon().getOnAvatarSprite();
                if (spr != null) {
                    screenHandler.register("avatarweapon" + getFullName(), new Point(xpos, ypos), spr, 0, 0, -yShift);
                }
            }
            if (equipment.getAccessory() != null && equipment.getAccessory().isOfType(ShieldItem.class)) {
                Sprite spr = null;
                if (equipment.getAccessory() instanceof ShieldItem) {
                    spr = ((OffhandItem) equipment.getAccessory()).getOnAvatarSprite();
                }
                if (equipment.getAccessory() instanceof HigherTierAccessory) {
                    spr = ((HigherTierAccessory) equipment.getAccessory()).getOnAvatarSprite();
                }
                if (spr != null) {
                    screenHandler.register("avatarshield" + getFullName(), new Point(xpos, ypos), spr, 0, 0, -yShift);
                }
            }
        }
    }

    @Override
    public void drawYourself(ScreenHandler screenHandler, int xpos, int ypos, Sprite initiativeSymbol) {
        if (!hasCondition(InvisibilityCondition.class)) {
            Condition cond = MyLists.find(getConditions(), Condition::hasAlternateAvatar); // FEATURE: Handle multiple conditions which has alternate avatar, e.g. werewolf + casting full round
            if (cond != null) {
                cond.drawYourself(screenHandler, xpos, ypos);
            } else {
                drawAvatar(screenHandler, xpos, ypos);
            }
        }
        screenHandler.register(getName() + "inittoken", new Point(xpos+3, ypos+3), initiativeSymbol);
        drawConditions(screenHandler, xpos, ypos);
    }

    @Override
    public Sprite getCombatCursor(Model model) {
        return party.getCursorForPartyMember(this);
    }

    @Override
    public int getWidth() {
        return 1;
    }

    @Override
    public String getDeathSound() {
        if (getGender()) {
            return "female_scream";
        }
        return "male_scream";
    }

    public AvatarSprite getAvatarSprite() {
        return avatarSprite;
    }

    public CharacterClass getCharClass() {
        return charClass;
    }

    private int getRankAndRemoveTempBonus(Skill skill) {
        int total = getRankForSkill(skill);
        if (temporarySkillBonuses.containsKey(skill) && !temporarySkillBonuses.get(skill).isPersistent()) {
            temporarySkillBonuses.remove(skill);
        }
        return total;
    }

    public SkillCheckResult testSkillHidden(Skill skill, int difficulty, int bonus) {
        return new SkillCheckResult(getRankAndRemoveTempBonus(skill), difficulty, bonus);
    }

    public SkillCheckResult testSkill(Model model, Skill skill, int difficulty, int bonus) {
        SkillCheckResult result = new SkillCheckResult(getRankAndRemoveTempBonus(skill), difficulty, bonus);
        if (party != null && model.getSettings().animateDieRollsEnabled()) {
            DieRollAnimation die = party.addDieRollAnimation(this, result.getUnmodifiedRoll());
            while (die.blocksGame() && !model.gameExited()) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            if (model.gameExited()) {
                throw new GameExitedException();
            }
            if (result.isSuccessful()) {
                SoundEffects.successSkill();
            } else if (result.isFailure()) {
                SoundEffects.failedSkill();
            }
        }
        return result;
    }

    public SkillCheckResult testSkill(Model model, Skill skill, int difficulty) {
        return testSkill(model, skill, difficulty, 0);
    }

    public SkillCheckResult testSkill(Model model, Skill skill) {
        return testSkill(model, skill, SkillCheckResult.NO_DIFFICULTY, 0);
    }

    public int getMaxSP() {
        int levelBonus = staminaBonusPerLevel(level);
        int equipmentBonus = 0;
        if (equipment.getAccessory() != null) {
            equipmentBonus = equipment.getAccessory().getSPBonus();
        }
        int conditionBonus = MyLists.intAccumulate(getConditions(), Condition::getStaminaBonus);
        return 2 + levelBonus + equipmentBonus + conditionBonus;
    }

    public static int staminaBonusPerLevel(int level) {
        int bonus = 0;
        if (level > 6) {
            bonus = (level - 5) / 2;
        }
        return bonus;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public void setParty(Party party) {
        this.party = party;
    }

    public double calcAverageDamage() {
        double sum = 0.0;
        int rank = getRankForSkill(equipment.getWeapon().getSkillToUse(this));
        int bonus = equipment.getWeapon().getAttackBonus(this);
        for (int i = 0; i < equipment.getWeapon().getNumberOfAttacks(); ++i) {
            for (int roll = 1; roll <= 10; roll++) {
                int modified = roll + rank + bonus;
                if (roll >= equipment.getWeapon().getCriticalTarget()) {
                    sum += equipment.getWeapon().getDamage(modified, this) * 2;
                } else {
                    sum += equipment.getWeapon().getDamage(modified, this);
                }
            }
        }
        return sum / 10.0;
    }

    public void unequipWeapon() {
        if (!(equipment.getWeapon() instanceof UnarmedCombatWeapon)) {
            party.getInventory().add(equipment.getWeapon());
        }
        if (ClawsVampireAbility.canDoAbility(this)) {
            equipment.setWeapon(new VampireClawsWeapon());
        } else if (hasCondition(WerewolfFormCondition.class)) {
            equipment.setWeapon(new WerewolfClawsWeapon());
        } else {
            equipment.setWeapon(new UnarmedCombatWeapon());
        }
    }

    public void equipWeaponFromInventory(Weapon weapon) {
        unequipWeapon();
        party.removeFromInventory(weapon);
        equipment.setWeapon(weapon);
    }

    public void unequipArmor() {
        if (!(equipment.getClothing() instanceof JustClothes)) {
            if (party != null) {
                party.getInventory().add(equipment.getClothing());
            }
        }
        equipment.setClothing(new JustClothes());
    }

    public void equipClothingFromInventory(Clothing clothing) {
        unequipArmor();
        party.removeFromInventory(clothing);
        equipment.setClothing(clothing);
    }

    public void unequipAccessory() {
        if (equipment.getAccessory() != null && party != null) {
            party.getInventory().add(equipment.getAccessory());
        }
        equipment.setAccessory(null);
    }

    public void equipAccessoryFromInventory(Accessory item) {
        unequipAccessory();
        party.removeFromInventory(item);
        equipment.setAccessory(item);
    }

    public Set<Skill> getSkillSet() {
        Set<Skill> skillSet = new TreeSet<>();
        skillSet.addAll(getCharClass().getSkills());
        skillSet.addAll(race.getSkills());
        return skillSet;
    }

    public void setClass(CharacterClass newClass) {
        if (newClass == charClass) { // No need to change anything.
            return;
        }
        if (charClass != null) {
            charClass.takeClothesOff(appearance);
        }
        this.charClass = newClass;
        this.appearance.reset(); // Fix hair sprites.
        this.appearance.setClass(charClass);
        this.deadAppearance.setClass(charClass);
        this.avatarSprite = makeAvatarSprite();
        if (!newClass.canUseHeavyArmor()) {
            if (equipment.getClothing().isHeavy()) {
                unequipArmor();
            }
            if (equipment.getAccessory() != null && equipment.getAccessory().isHeavy()) {
                unequipAccessory();
            }
        }
        if (getHP() > getMaxHP()) {
            addToHP(getMaxHP() - getHP());
        }
    }

    public GameCharacter copy() {
        GameCharacter clone = new GameCharacter(firstName, lastName, race, charClass, appearance.copy(), equipment);
        clone.setLevel(getLevel());
        for (Condition cond : getConditions()) {
            clone.addCondition(cond);
        }
        return clone;
    }

    public void addToXP(int toAdd) {
        if (level == 0) {
            return;
        }
        currentXp += toAdd;
        xpGivenCounter = xpColors.length;
        for (int i = 0; i < XP_LEVELS.length; ++i) {
            if (currentXp < XP_LEVELS[i]) {
                break;
            }
            level = i+1;
        }
    }

    public int getXpToNextLevel() {
        if (level == XP_LEVELS.length) {
            return 99999;
        }
        return XP_LEVELS[level] - currentXp;
    }

    public void setLevel(int i) {
        this.level = i;
        if (i > 0) {
            this.currentXp = XP_LEVELS[i - 1];
        }
        this.setCurrentHp(getMaxHP());
    }

    public void setEquipment(Equipment equipment) {
        this.equipment = equipment;
    }

    public boolean getGender() {
        return appearance.isFemale();
    }

    public void transferEquipmentToParty(Party party) {
        equipment.transferToParty(party.getInventory());
    }

    public void getAttackedBy(Enemy enemy, Model model, CombatEvent combatEvent, EnemyAttackBehavior behavior) {
        boolean isPhysicalAttack = behavior.isPhysicalAttack();
        combatEvent.blockSneakAttackFor(this);
        combatEvent.addSpecialEffect(this, behavior.getStrikeEffect());
        MyPair<Integer, Boolean> pair = enemy.calculateBaseDamage(model.getParty().getBackRow().contains(this), behavior);
        int damage = Math.max(0, pair.first + model.getSettings().getGameDifficulty().ordinal() - 1);
        Damage dmg = isPhysicalAttack ? new PhysicalDamage(damage) : new MagicDamage(damage);
        boolean critical = pair.second;
        if (checkForEvade(enemy)) {
            combatEvent.addFloatyText(this, CombatSubView.EVADE_TEXT);
            combatEvent.println(getFirstName() + " evaded " + enemy.getName() + "'s attack! ");
            model.getTutorial().evading(model);
            if (!behavior.canAttackBackRow()) {
                RiposteCombatAction.doRiposte(model, combatEvent, this, enemy);
            }
            combatEvent.getStatistics().addToAvoidedDamage(damage);
            return;
        }
        SoundEffects.playSound(behavior.getSound());
        if ((checkForBlock(enemy) && isPhysicalAttack)) {
            combatEvent.addFloatyText(this, CombatSubView.BLOCK_TEXT);
            combatEvent.println(getFirstName() + " blocked " + enemy.getName() + "'s attack!");
            model.getTutorial().blocking(model);
            combatEvent.getStatistics().addToAvoidedDamage(damage);
        } else if (ParryAbility.checkForParry(model, combatEvent, this, enemy)) {
            model.getTutorial().parry(model);
            combatEvent.getStatistics().addToAvoidedDamage(damage);
            combatEvent.addFloatyText(this, CombatSubView.PARRY_TEXT);
        } else {
            dmg = reduceDamage(combatEvent, dmg, this);
            takeCombatDamage(combatEvent, dmg, enemy);
            String critString = "";
            if (pair.second) {
                critString = ", " + LogView.YELLOW_COLOR + "Critical Hit" + LogView.DEFAULT_COLOR;
            }
            combatEvent.println(enemy.getName() + " deals " + dmg.getAmount() + " damage to " + getFirstName() + critString + ".");
            combatEvent.addFloatyDamage(this, dmg.getAmount(),
                    critical ? DamageValueEffect.CRITICAL_DAMAGE
                            : (isPhysicalAttack ? DamageValueEffect.STANDARD_DAMAGE
                                                : DamageValueEffect.MAGICAL_DAMAGE));
            if (party != null) {
                combatEvent.tookDamageTalk(this, dmg.getAmount());
            }
            combatEvent.getStatistics().addEnemyDamage(damage);
        }
        equipment.wielderWasAttackedBy(enemy, combatEvent);
        for (Condition cond : new ArrayList<>(getConditions())) {
            cond.wasAttackedBy(this, combatEvent, enemy, dmg);
        }
    }

    @Override
    public Damage reduceDamage(CombatEvent combatEvent, Damage dmg, GameCharacter gameCharacter) {
        if (dmg instanceof PhysicalDamage && getAP() > 0 || equipment.applyArmorToMagicAttacks()) {
            int reduction = Math.min(dmg.getAmount(), calculateDamageReduction(getAP()));
            dmg.reduceBy(reduction);
            combatEvent.getStatistics().addToReduced(reduction);
        }
        if (dmg instanceof MagicDamage && getMP() > 0) {
            int reduction = Math.min(dmg.getAmount(), calculateDamageReduction(getMP()));
            dmg.reduceBy(reduction);
            combatEvent.getStatistics().addToReduced(reduction);
        }
        return dmg;
    }

    private boolean checkForBlock(Enemy enemy) {
        int defendBonus = DefendCombatAction.isDefending(this) ? 2 : 0;
        int blockFromAccessory = equipment.getAccessory() instanceof BlockingItem
                ? ((BlockingItem) equipment.getAccessory()).getBlockChance() : 0;
        int blockFromWeapon = equipment.getWeapon() instanceof BlockingItem
                ? ((BlockingItem) equipment.getWeapon()).getBlockChance() : 0;
        int total = defendBonus + blockFromAccessory + blockFromWeapon;
        return MyRandom.rollD10() <= total;
    }

    private boolean checkForEvade(Enemy enemy) {
        int speedDiff = Math.max(getSpeed() - enemy.getSpeed(), 0) / 2;
        speedDiff += RiposteCombatAction.getEvadeBonus(this);
        int roll = MyRandom.rollD10();
        return roll <= speedDiff && roll != 10;
    }

    private static int calculateDamageReduction(int armorAmount) {
        //                       1  2  3  4  5  6  7   8   9  10
        int[] levels = new int[]{4, 4, 5, 6, 7, 8, 9, 10, 10, 10,
                10, 10, 10, 10, 10, 10, 10, 10, 10, 10}; // assuming 20 AP is absolute maximum.
        int ap = armorAmount;
        while (ap > 0) {
            int roll = MyRandom.rollD10();
            if (roll >= levels[ap-1]) {
                return ap;
            }
            ap--;
        }
        return 0;
    }

    public boolean canAssumeClass(int id) {
        return MyLists.any(new ArrayList<>(ClassGraph.get(charClass.id())), cls -> cls.id() == id);
    }

    public void addTemporaryBonus(Skill skill, int bonus, boolean persistent) {
        temporarySkillBonuses.put(skill, new SkillBonus(bonus, persistent));
    }

    public void removeTemporaryBonus(Skill skill) {
        temporarySkillBonuses.remove(skill);
    }

    public CharacterAppearance getAppearance() {
        return appearance;
    }

    public boolean canChangeClothing() {
        return true;
    }

    public boolean canChangeAccessory() {
        return true;
    }

    public int getAttitude(GameCharacter target) {
        if (!attitudes.containsKey(target)) {
            attitudes.put(target, 0);
        }
        return attitudes.get(target);
    }

    public void addToAttitude(GameCharacter target, int i) {
        if (!attitudes.containsKey(target)) {
            attitudes.put(target, 0);
        }
        int result = Math.max(MIN_ATTITUDE, Math.min(MAX_ATTITUDE, attitudes.get(target) + i));
        attitudes.put(target, result);
    }

    public int getCharacterStrength() {
        return 14 + getLevel();
    }

    public void setSpecificClothing(PortraitClothing clothes) {
        appearance.setSpecificClothing(clothes);
        if (clothes.hasSpecialAvatar()) {
            avatarSprite = clothes.makeAvatar(race, appearance);
        }
    }

    public void removeSpecificClothing() {
        avatarSprite = makeAvatarSprite();
        appearance.setClass(charClass);
    }

    public boolean isSpecialCharacter() {
        return charClass.isSpecialCharacter();
    }

    public boolean hasPersonality(PersonalityTrait trait) {
        return personality.contains(trait);
    }

    protected void addToPersonality(PersonalityTrait trait) {
        personality.add(trait);
    }

    public SpellMasteries getMasteries() {
        return spellMasteries;
    }

    public void setAppearance(CharacterAppearance appearance) {
        appearance.setClass(charClass);
        this.appearance = appearance;
        deadAppearance = new SkeletonAppearance(appearance.getShoulders(), appearance.getGender());
        avatarSprite = makeAvatarSprite();
    }

    @Override
    protected boolean hasConditionImmunity(Condition cond) {
        return equipment.grantsConditionImmunity(cond);
    }

    public int getCarryCap() {
        int conditionBonus = MyLists.intAccumulate(getConditions(), Condition::getCarryCapBonus);
        return getRace().getCarryingCapacity() + conditionBonus;
    }

    public void setHomeTown(String townOrCastleName) {
        this.homeTownName = townOrCastleName;
    }

    public boolean hasHomeTown() {
        return homeTownName != null;
    }

    public UrbanLocation getHomeTown(Model model) {
        if (homeTownName == null) {
            throw new IllegalStateException("Cannot get home town for character that doesn't have one!");
        }
        return model.getWorld().getUrbanLocationByPlaceName(homeTownName);
    }
}
