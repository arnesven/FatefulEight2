package model.states.events;

import model.Model;
import model.characters.GameCharacter;
import model.classes.Skill;
import model.classes.SkillCheckResult;
import model.combat.loot.StandardCombatLoot;
import model.items.parcels.ChestParcel;
import model.items.weapons.BladedWeapon;
import model.items.weapons.BluntWeapon;
import model.items.weapons.MiningTool;
import model.items.weapons.Weapon;
import model.states.DailyEventState;
import model.states.GameState;
import model.states.dailyaction.CraftItemState;
import model.states.mine.AdvancedMineEvent;
import sound.SoundEffects;
import util.MyLists;
import util.MyPair;
import util.MyRandom;
import util.MyStrings;

import java.util.List;

public class ChestEvent extends DailyEventState {
    public ChestEvent(Model model) {
        super(model);
    }

    @Override
    protected void doEvent(Model model) {
        GameCharacter performer = null;
        MyPair<SkillCheckResult, GameCharacter> result = doPassiveSkillCheck(Skill.Perception, 7);
        if (result.first.isSuccessful()) {
            performer = result.second;
        } else {
            new NoEventState(model).doEvent(model);
            return;
        }

        println(performer.getName() + " spots something! (Perception " + result.first.asString() + ")");
        if (model.getParty().size() > 1) {
            model.getParty().partyMemberSay(model, performer, "It's a chest. Help me dig it up!");
        } else {
            model.getParty().randomPartyMemberSay(model, List.of("It's a chest!"));
        }
        findAChest(model);
    }

    public void findAChest(Model model) {
        println("The chest appears to be locked.");
        boolean success = model.getParty().doSoloLockpickCheck(model, this, 7);

        if (success) {
            chestOpens(model, this, 5);
            return;
        }

        model.getParty().randomPartyMemberSay(model, List.of("Well, " + imOrWere() +" not getting into that thing."));
        do {
            println("What would you like to do with the locked chest?");
            int choice = multipleOptionArrowMenu(model, 24, 24, List.of("Break open", "Keep for later", "Abandon"));
            if (choice == 0) {
                List<GameCharacter> candidates = MyLists.filter(model.getParty().getPartyMembers(),
                        gc -> gc.getEquipment().getWeapon().isOfType(BladedWeapon.class) ||
                        gc.getEquipment().getWeapon().isOfType(BluntWeapon.class));

                print("Who should attempt to break open the chest?");
                GameCharacter chosen = model.getParty().partyMemberInput(model, this, model.getParty().getPartyMember(0));
                if (!candidates.contains(chosen)) {
                    println(chosen.getName() + " does not have a suitable weapon.");
                } else {
                    model.setMenuLock(true);
                    println("Are you sure you want " + chosen.getName() + " to use " + hisOrHer(chosen.getGender()) + " " +
                            chosen.getEquipment().getWeapon().getName() + " to break open the chest (this may damage the weapon) (Y/N)? ");
                    if (yesNoInput()) {
                        SkillCheckResult result = chosen.testSkill(model, Skill.Labor, 8);
                        if (!chosen.getEquipment().getWeapon().isOfType(MiningTool.class)) {
                            if (MyRandom.flipCoin()) {
                                println(chosen.getEquipment().getWeapon().getName() +
                                        " has been destroyed in the attempt to break open the chest!");
                                partyMemberSay(chosen, MyRandom.sample(List.of("Drat.", "Typical.", "Phooey!", "Darn.")));
                                Weapon w = chosen.getEquipment().getWeapon();
                                chosen.unequipWeapon();
                                model.getParty().removeFromInventory(w);
                                int materialsGained = CraftItemState.materialsFromSalvage(w.getCost(), 3);
                                model.getParty().getInventory().addToMaterials(materialsGained);
                                println(materialsGained + " materials were salvaged from the " + w.getName() + ".");
                            }
                        }
                        if (result.isSuccessful()) {
                            chestOpens(model, this, 5);
                        } else {
                            println("The chest is broken, but whatever contents was inside has also been ruined.");
                            partyMemberSay(chosen, MyRandom.sample(List.of("Drat.", "Typical.", "Phooey!", "Darn.")));
                        }
                        model.setMenuLock(false);
                        break;
                    }
                    model.setMenuLock(false);
                }

            } else if (choice == 1) {
                new ChestParcel().addYourself(model.getParty().getInventory());
                println("You keep the chest in your inventory for later.");
                break;
            } else { // Abandon
                model.getParty().randomPartyMemberSay(model, List.of("What a shame!",
                        "But... I really wanted to know what's inside!",
                        "It's just dead weight anyway.",
                        "Best thing to do is to put it out of " + myOrOur() + " mind " + (model.getParty().size() > 1 ? "s":"") + "."));
                break;
            }
        } while (true);
    }

    public static void chestOpens(Model model, GameState state, int loots) {
        model.getParty().randomPartyMemberSay(model, List.of("It's opening!"));
        SoundEffects.playUnlock();
        int gold = 0;
        for (int i = 0; i < loots; ++i) {
            StandardCombatLoot loot = new StandardCombatLoot(model);
            if (!loot.getText().equals("")) {
                state.println("The party finds " + loot.getText());
            }
            gold += loot.getGold();
            loot.giveYourself(model.getParty());
        }
        state.println("The party finds " + gold + " gold!");
        model.getParty().randomPartyMemberSay(model, List.of("Lucky!",
                "One man's treasure is another man's... well treasure.",
                "Who left this here?", "Free stuff!"));
    }
}
