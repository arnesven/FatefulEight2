package model.items.weapons;

import model.Model;
import model.characters.GameCharacter;
import model.classes.Skill;
import model.combat.Combatant;
import model.combat.conditions.Condition;
import model.items.BlockingItem;
import model.items.Item;
import model.items.Prevalence;
import model.items.imbuements.WeaponImbuement;
import model.races.Race;
import model.states.CombatEvent;
import util.MyPair;
import view.GameView;
import view.MyColors;
import view.ScreenHandler;
import view.YesNoMessageView;
import view.party.SelectableListMenu;
import view.sprites.*;

import java.util.ArrayList;
import java.util.List;

public class WeaponPair extends Weapon implements BlockingItem {
    private final Weapon mainHand;
    private final Weapon offHand;
    private final Sprite sprite;
    private int attackCounter = 0;
    private WeaponPairOnAvatarSprite combinedOnAvatarSprite;

    public WeaponPair(Weapon weapon1, Weapon weapon2) {
        super(makeName(weapon1, weapon2), weapon1.getCost() + weapon2.getCost(),
                weapon1.getSkill(), makeDamageTable(weapon1, weapon2));
        this.mainHand = weapon1;
        this.offHand = weapon2;
        WeaponPairSprite baseSprite = new WeaponPairSprite(getName(), (PairableWeapon) weapon1, (PairableWeapon) weapon2);

        int tier1 = weapon1 instanceof HigherTierWeapon ? ((HigherTierWeapon) weapon1).getTier() : 0;
        int tier2 = weapon2 instanceof HigherTierWeapon ? ((HigherTierWeapon) weapon2).getTier() : 0;
        if (tier1 > 0 || tier2 > 0) {
            sprite = new HigherTierItemSprite(baseSprite, tier1, tier2);
        } else {
            sprite = baseSprite;
        }
        combinedOnAvatarSprite = new WeaponPairOnAvatarSprite(weapon1.getOnAvatarSprite(), weapon2.getOnAvatarSprite());
    }

    private static int[] makeDamageTable(Weapon weapon1, Weapon weapon2) {
        int[] table1 = weapon1.getDamageTable();
        int[] table2 = weapon2.getDamageTable();
        int[] result = new int[Math.min(table1.length, table2.length)];
        for (int i = result.length-1; i >= 0; --i) {
            result[i] = (int)Math.floor((table1[i] + table2[i]) / 2.0);
        }
        return result;
    }

    @Override
    public Skill getSkillToUse(GameCharacter gc) {
        if (attackCounter % 2 == 0) {
            return mainHand.getSkillToUse(gc);
        }
        return offHand.getSkillToUse(gc);
    }

    @Override
    protected Sprite getSprite() {
        return sprite;
    }

    @Override
    public boolean isCraftable() {
        return false;
    }

    @Override
    public boolean isSellable() {
        return true;
    }

    @Override
    public boolean isRangedAttack() {
        return mainHand.isRangedAttack() && offHand.isRangedAttack();
    }

    @Override
    public boolean isTwoHanded() {
        return true;
    }

    @Override
    public int getWeight() {
        return mainHand.getWeight() + offHand.getWeight();
    }

    @Override
    public Item copy() {
        throw new IllegalStateException("Should not be called!");
    }

    @Override
    public String getSound() {
        if (attackCounter % 2 == 0) {
            return mainHand.getSound();
        }
        return offHand.getSound();
    }

    @Override
    public AvatarItemSprite getOnAvatarSprite() {
        return combinedOnAvatarSprite;
    }

    private static String makeName(Weapon w1, Weapon w2) {
        if (w1.getName().equals(w2.getName())) {
            return "Twin " + w1.getName() + "s";
        }
        return w1.getName() + "/" + w2.getName();
    }

    @Override
    public boolean allowsCriticalHits() {
        return mainHand.allowsCriticalHits() && offHand.allowsCriticalHits();
    }

    @Override
    public int getNumberOfAttacks() {
        return 2;
    }

    @Override
    public boolean supportsHigherTier() {
        return false;
    }

    @Override
    public int getCriticalTarget() {
        return Math.max(mainHand.getCriticalTarget(),
                offHand.getCriticalTarget());
    }

    @Override
    public RunOnceAnimationSprite getEffectSprite() {
        return mainHand.getEffectSprite();
    }

    @Override
    public <E> boolean isOfType(Class<E> weaponClass) {
        return weaponClass.isAssignableFrom(mainHand.getClass()) ||
                weaponClass.isAssignableFrom(offHand.getClass());
    }

    @Override
    public void didOneAttackWith(Model model, CombatEvent combatEvent, GameCharacter gameCharacter, Combatant target, int damage, int critical) {
        if (attackCounter % 2 == 0) {
            mainHand.didOneAttackWith(model, combatEvent, gameCharacter, target, damage, critical);
        } else {
            offHand.didOneAttackWith(model, combatEvent, gameCharacter, target, damage, critical);
        }
        attackCounter++;
    }

    @Override
    public String getAttackSound() {
        if (attackCounter % 2 == 0) {
            return mainHand.getAttackSound();
        }
        return offHand.getAttackSound();
    }

    @Override
    public boolean isPhysicalDamage() {
        if (attackCounter % 2 == 0) {
            return mainHand.isPhysicalDamage();
        }
        return offHand.isPhysicalDamage();
    }

    @Override
    public String getExtraText() {
        String base = super.getExtraText();
        if (getBlockChance() > 0) {
            if (!base.isEmpty()) {
                base += ",";
            }
            base += "Block " + getBlockChance() + ",";
        }
        if (base.equals("")) {
            return "(Paired Weapons)";
        }
        return base + ", (Paired Weapons)";
    }


    @Override
    public List<MyPair<Skill, Integer>> getSkillBonuses() {
        List<MyPair<Skill, Integer>> bonuses = new ArrayList<>(mainHand.getSkillBonuses());
        bonuses.addAll(offHand.getSkillBonuses());
        int penalty;
        if (mainHand.getClass() == offHand.getClass() ||
                mainHand.isOfType(offHand.getClass()) ||
                offHand.isOfType(mainHand.getClass())) {
            penalty = -2;
        } else if (offHand.isOfType(mainHand.getClass().getSuperclass()) ||
                    mainHand.isOfType(offHand.getClass().getSuperclass())) {
            penalty = -3;
        } else {
            penalty = -4;
        }
        if (offHand.isOfType(SmallBladedWeapon.class)) {
            penalty += 1;
        }
        if (mainHand.getSkill() != Skill.MagicAny) {
            if (Skill.isMagicSkill(mainHand.getSkill())) {
                bonuses.add(new MyPair<>(mainHand.getSkill(), penalty+1));
            } else {
                bonuses.add(new MyPair<>(mainHand.getSkill(), penalty));
            }
        }
        if (mainHand.getSkill() != offHand.getSkill() && offHand.getSkill() != Skill.MagicAny) {
            if (Skill.isMagicSkill(offHand.getSkill())) {
                bonuses.add(new MyPair<>(offHand.getSkill(), penalty+1));
            } else {
                bonuses.add(new MyPair<>(offHand.getSkill(), penalty));
            }
        }
        return bonuses;
    }

    @Override
    public Prevalence getPrevalence() {
        return Prevalence.rare;
    }

    @Override
    public int getSpeedModifier() {
        return Math.max(mainHand.getSpeedModifier(), offHand.getSpeedModifier());
    }

    @Override
    public boolean grantsConditionImmunity(Condition cond) {
        return mainHand.grantsConditionImmunity(cond) ||
                offHand.grantsConditionImmunity(cond);
    }

    @Override
    public boolean hasDualUseInMenu() {
        return true;
    }

    @Override
    public String getDualUseLabel() {
        return "Split";
    }

    @Override
    public SelectableListMenu getDualUseMenu(GameView innerView, int x, int y) {
        return new YesNoMessageView(innerView, "Split this weapon into the two underlying weapons?") {
            @Override
            protected void doAction(Model model) {
                splitToInventory(model);
            }
        };
    }

    public void splitToInventory(Model model) {
        model.getParty().removeFromInventory(this);
        mainHand.addYourself(model.getParty().getInventory());
        offHand.addYourself(model.getParty().getInventory());
    }

    @Override
    public int getBlockChance() {
        int mainBlock = mainHand instanceof BlockingItem ? ((BlockingItem) mainHand).getBlockChance() : 0;
        int offBlock = offHand instanceof BlockingItem ? ((BlockingItem) offHand).getBlockChance() : 0;
        return mainBlock + offBlock;
    }

    @Override
    protected int getAttackBonusForRace(Race race) {
        if (mainHand.getAttackBonusForRace(race) > 0 && offHand.getAttackBonusForRace(race) > 0) {
            return mainHand.getAttackBonusForRace(race);
        }
        return 0;
    }

    @Override
    protected MyPair<Integer, String> getAttackBonusForRace() {
        if (mainHand.getAttackBonusForRace() == null || offHand.getAttackBonusForRace() == null) {
            return null;
        }
        if (mainHand.getAttackBonusForRace().second.equals(offHand.getAttackBonusForRace().second)) {
            return mainHand.getAttackBonusForRace();
        }
        return null;
    }

    @Override
    protected WeaponImbuement getImbuement() {
        if (mainHand.isImbued()) {
            return mainHand.getImbuement();
        }
        if (offHand.isImbued()) {
            return offHand.getImbuement();
        }
        return super.getImbuement();
    }

    @Override
    public void drawYourself(ScreenHandler screenHandler, int col, int row) {
        super.drawYourself(screenHandler, col, row);
        if (mainHand.isImbued() || offHand.isImbued()) {
            getImbuement().drawYourself(screenHandler, col + 3, row + 3);
        }
    }
}
