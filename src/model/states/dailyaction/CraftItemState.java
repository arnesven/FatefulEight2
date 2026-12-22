package model.states.dailyaction;

import model.GameStatistics;
import model.Model;
import model.characters.GameCharacter;
import model.classes.Skill;
import model.classes.SkillCheckResult;
import model.items.*;
import model.items.clothing.Clothing;
import model.items.clothing.HalflingHeavyArmor;
import model.items.clothing.JustClothes;
import model.items.designs.CraftingDesign;
import model.items.weapons.UnarmedCombatWeapon;
import model.races.Race;
import model.states.DailyActionState;
import model.states.GameState;
import util.MyLists;
import util.MyRandom;
import util.MyTriplet;
import view.subviews.*;

import java.util.*;

public class CraftItemState extends GameState {

    private static final Skill SALVAGE_SKILL = Skill.Labor;
    private static final int CHANCE_TO_LEARN_DESIGN = 2;

    public CraftItemState(Model model) {
        super(model);
    }

    @Override
    public GameState run(Model model) {
        WorkbenchSubView subView = new WorkbenchSubView();
        CollapsingTransition.transition(model, subView);
        println("What would you like to do at the workbench?");
        do { // FEATURE: Add improvise: write name of item, make something randomly!
            int selected = multipleOptionArrowMenu(model, 24, 26,
                    List.of("Craft Item", "Upgrade Item", "Customize Item", "Salvage Item", "Cancel"));
            if (selected == 1) {
                upgradeItem(model);
            } else if (selected == 2) {
                customizeItem(model);
            } else if (selected == 3) {
                salvageItem(model);
            } else if (selected == 0) {
                craftItem(model);
            } else {
                return model.getCurrentHex().getDailyActionState(model);
            }
        } while (true);
    }

    private void craftItem(Model model) {
        model.getTutorial().crafting(model);
        List<Item> allItems = getCraftableItems(model);

        if (allItems.isEmpty()) {
            println("You cannot craft since you do not have any suitable items or crafting designs.");
        }

        List<String> optionNames = new ArrayList<>();
        for (Item it : allItems) {
            int cost = hasDesignFor(model, it) ? craftingDesignCost(it) : normalCraftCost(it);
            if (model.getParty().getInventory().getMaterials() >= cost) {
                optionNames.add(it.getName() + " (" + cost + ")");
            }
        }
        if (optionNames.isEmpty()) {
            println("You do not have enough materials to craft anything.");
            return;
        }
        MyTriplet<Item, Integer, Boolean> triplet = getSelectedItem(model, optionNames, allItems);
        if (triplet == null) {
            return;
        }
        SubView previous = model.getSubView();
        CraftItemSubView subView = new CraftItemSubView(previous, triplet.first, triplet.second, triplet.third);
        model.setSubView(subView);

        int multiplier = 1;
        if (triplet.second * 2 <= model.getParty().getInventory().getMaterials()) {
            print("You have enough materials to craft more than one " + triplet.first.getName() + ", do you want to? (Y/N) ");
            int max = model.getParty().getInventory().getMaterials() / triplet.second;
            if (yesNoInput()) {
                do {
                    print("How many do you want to craft (max " + max + ")? ");
                    try {
                        multiplier = Integer.parseInt(lineInput());
                    } catch (NumberFormatException nfe) {
                        multiplier = 0;
                    }
                } while (multiplier <= 0 || multiplier > max);
            }
        }

        if (multiplier > 1) {
            subView.setMultiplier(multiplier);
        }

        print("Are you sure you want to spend " + (triplet.second * multiplier) +
                " materials to attempt to craft " + multiplier + " " + triplet.first.getName() + "(s)? (Y/N) ");
        if (yesNoInput() && makeItemFromMaterials(model, this, triplet.first, triplet.second, "craft", triplet.third, multiplier)) {
            for (int i = 0; i < multiplier; ++i) {
                GameStatistics.incrementItemsCrafted(1);
                model.getParty().addToInventory(triplet.first.copy());
                if (MyRandom.rollD10() <= CHANCE_TO_LEARN_DESIGN && !hasDesignFor(model, triplet.first)) {
                    println("While crafting you've gained special insight! You got a crafting design for " + triplet.first.getName() + ".");
                    model.getParty().getInventory().add(new CraftingDesign(triplet.first));
                }
            }
        }
        model.setSubView(previous);
    }

    private boolean hasDesignFor(Model model, Item it) {
        return MyLists.any(model.getParty().getInventory().getCraftingDesigns(),
                cd -> cd.getCraftable().getName().equals(it.getName())) ||
                MyLists.any(model.getParty().getLearnedCraftingDesigns(),
                        cd -> cd.getCraftable().getName().equals(it.getName()));
    }

    public static boolean makeItemFromMaterials(Model model, GameState state, Item selectedItem, Integer materialCost,
                                                String actionName, boolean fromCraftingDesign, int multiplier) {
        GameCharacter crafter = null;
        if (model.getParty().size() > 1) {
            state.println("Which party member should attempt to " + actionName + " the " + selectedItem.getName() + "?");
            crafter = model.getParty().partyMemberInput(model, state, model.getParty().getPartyMember(0));
        } else {
            crafter = model.getParty().getPartyMembers().get(0);
            state.print(crafter.getName() + " is preparing to " + actionName + " an item. Press enter to continue.");
            state.waitForReturn();
        }
        int difficulty = calculateDifficulty(selectedItem);
        Skill[] steps;
        if (fromCraftingDesign) {
             steps = new Skill[]{Skill.Logic, Skill.Labor};
        } else {
             steps = new Skill[]{Skill.Perception, Skill.Logic, Skill.Labor};
        }
        boolean failure = false;
        for (Skill step : steps) {
            SkillCheckResult result = model.getParty().doSkillCheckWithReRoll(model, state, crafter, step,
                    difficulty + MyRandom.randInt(-1, 1), 5, 0);
            if (!result.isSuccessful()) {
                failure = true;
                break;
            }
        }
        int cost = materialCost * multiplier;
        model.getParty().getInventory().addToMaterials(-cost);
        if (failure) {
            state.println(crafter.getName() + " has failed to " + actionName + " " + selectedItem.getName() +
                    " and wasted " + cost + " materials while doing so.");
            return false;
        }
        state.println(crafter.getName() + " used " + cost + " materials to " +
                actionName + " " + selectedItem.getName() + "!");
        return true;
    }

    public static int calculateDifficulty(Item selectedItem) {
        return Math.min(4 + selectedItem.getCost() / 10, 16);
    }

    private MyTriplet<Item, Integer, Boolean> getSelectedItem(Model model, List<String> options, List<Item> allItems) {
        options.add("Cancel");
        println("What item would you like to craft?");
        int chosen = showMenu(model, options);
        String selected = options.get(chosen);
        for (Item it : allItems) {
            boolean hasDesign = hasDesignFor(model, it);
            Integer cost = hasDesign ? craftingDesignCost(it) : normalCraftCost(it);
            if (selected.contains(it.getName())) {
                return new MyTriplet<>(it, cost, hasDesign);
            }
        }
        return null; // Cancel chosen
    }

    private Integer normalCraftCost(Item it) {
        return it.getCost() / 2;
    }

    public static int craftingDesignCost(Item it) {
        return it.getCost() / 3;
    }

    private List<Item> getCraftableItems(Model model) {
        List<Item> allItems = new ArrayList<>(model.getParty().getInventory().getAllItems());
        for (GameCharacter gc : model.getParty().getPartyMembers()) {
            if (!(gc.getEquipment().getWeapon() instanceof UnarmedCombatWeapon)) {
                allItems.add(gc.getEquipment().getWeapon());
            }
            if (!(gc.getEquipment().getClothing() instanceof JustClothes)) {
                allItems.add(gc.getEquipment().getClothing());
            }
            if (gc.getEquipment().getAccessory() != null) {
                allItems.add(gc.getEquipment().getAccessory());
            }
        }
        if (model.getParty().getInventory().getLockpicks() > 0) {
            allItems.add(new Lockpick());
        }
        List<Item> itemsFromDesigns = MyLists.transform(
                model.getParty().getInventory().getCraftingDesigns(), CraftingDesign::getCraftable);
        itemsFromDesigns.addAll(MyLists.transform(
                model.getParty().getLearnedCraftingDesigns(), CraftingDesign::getCraftable));
        allItems.addAll(itemsFromDesigns);
        allItems.removeIf((Item it) -> !it.isCraftable());
        allItems = MyLists.uniqueify(allItems, Item::getName);
        allItems.sort(Comparator.comparing(Item::getName));
        return allItems;
    }


    private void salvageItem(Model model) {
        model.getTutorial().salvaging(model);
        List<Item> salvageableItems = new ArrayList<>(model.getParty().getInventory().getWeapons());
        salvageableItems.addAll(model.getParty().getInventory().getClothing());
        salvageableItems.addAll(model.getParty().getInventory().getAccessories());
        if (salvageableItems.isEmpty()) {
            println("You have no items in your inventory which are salvageable.");
            return;
        }
        println("Which item would you like to salvage?");
        List<String> names = new ArrayList<>();
        for (Item it : salvageableItems) {
            names.add(it.getName());
        }
        names.add("Cancel");
        int selected = showMenu(model, names);

        if (selected >= salvageableItems.size()) {
            return;
        }
        Item itemToSalvage = salvageableItems.get(selected);

        SubView previous = model.getSubView();
        SalvageItemSubView salvageView = new SalvageItemSubView(previous, itemToSalvage);
        model.setSubView(salvageView);
        print("Which party member should attempt to salvage the " + itemToSalvage.getName() + "? ");
        GameCharacter salvager = model.getParty().partyMemberInput(model, this, model.getParty().getPartyMember(0));
        setMinMaxInView(salvageView, salvager, itemToSalvage);
        print("Are you sure you want " + salvager.getFirstName() + " to attempt to salvage materials from " +
                itemToSalvage.getName() + "? (Y/N) ");
        if (yesNoInput()) {
            SkillCheckResult result = model.getParty().doSkillCheckWithReRoll(model, this, salvager, SALVAGE_SKILL, 5, 5, 0);
            int materialsGained = materialsFromSalvage(itemToSalvage.getCost(), result.getModifiedRoll());
            println("The " + itemToSalvage.getName() + " was destroyed.");
            if (result.isSuccessful() && materialsGained > 0) {
                GameStatistics.incrementItemsSalvaged();
                println(salvager.getFirstName() + " managed to salvage " + materialsGained +
                        " material" + (materialsGained == 1 ? "" : "s") + " from the " + itemToSalvage.getName() + ".");
                model.getParty().partyMemberSay(model, salvager, List.of("Why throw something away just because it's old?",
                        "We can probably use these materials for something.",
                        "These are good quality materials, let's save them for later.",
                        "Nice!"));
                model.getParty().getInventory().addToMaterials(materialsGained);
            } else {
                println(salvager.getFirstName() + " failed to salvage any materials.");
                model.getParty().partyMemberSay(model, salvager, List.of("Darn it!#", "Doh!#", "Phooey!#",
                        "That's too bad.", "What a waste...", "I'm sorry. This is ruined now.",
                        "Hmm. I really thought I could do it.", "Trash...", "What, it broke?"));
            }
            model.getParty().removeFromInventory(itemToSalvage);
        }
        model.setSubView(previous);
    }

    private void setMinMaxInView(SalvageItemSubView salvageView, GameCharacter salvager, Item itemToSalvage) {
        int min = 0;
        int salvagerRank = salvager.getRankForSkill(SALVAGE_SKILL);
        for (int roll = 1; roll <= 10 && min == 0; ++roll) {
            min = materialsFromSalvage(itemToSalvage.getCost(), salvagerRank + roll);
        }
        int max = materialsFromSalvage(itemToSalvage.getCost(), salvagerRank + 10);
        salvageView.setMinAndMax(min, max);
    }

    public static int materialsFromSalvage(int cost, int modifiedRoll) {
        return Math.max(0, (cost + modifiedRoll - 5) / 5);
    }

    private int showMenu(Model model, List<String> names) {
        final int[] selected = new int[1];
        model.setSubView(new ArrowMenuSubView(model.getSubView(), names, 24, 40, ArrowMenuSubView.SOUTH_WEST) {
            @Override
            protected void enterPressed(Model model, int cursorPos) {
                selected[0] = cursorPos;
                model.setSubView(getPrevious());
            }
        });
        waitForReturnSilently();
        return selected[0];
    }

    private void upgradeItem(Model model) {
        model.getTutorial().upgrading(model); // FEATURE: If design, upgrade cost is halved.
        List<Item> upgradeableItems = new ArrayList<>(model.getParty().getInventory().getWeapons());
        upgradeableItems.addAll(model.getParty().getInventory().getClothing());
        upgradeableItems.addAll(model.getParty().getInventory().getAccessories());
        upgradeableItems.removeIf((Item it ) -> !it.supportsHigherTier());
        if (upgradeableItems.isEmpty()) {
            println("You have no items in your inventory which can be upgraded.");
            return;
        }
        println("Which item would you like to upgrade?");
        List<String> names = new ArrayList<>();
        for (Item it : upgradeableItems) {
            if (it.getCost() <= model.getParty().getInventory().getMaterials()) {
                names.add(it.getName() + " (" + it.getCost() + ")");
            }
        }
        if (names.isEmpty()) {
            println("You do not have enough materials to upgrade any items in your inventory.");
            return;
        }
        names.add("Cancel");
        int selected = showMenu(model, names);
        Item selectedItem = null;
        for (Item it : upgradeableItems) {
            if (names.get(selected).contains(it.getName())) {
                selectedItem = it;
            }
        }
        if (selectedItem == null) { // Cancel chosen
            return;
        }
        model.setMenuLock(true);
        Item potentialItem;
        if (selectedItem instanceof HigherTierItem) {
            HigherTierItem higherItem = (HigherTierItem)selectedItem;
            potentialItem = higherItem.getInnerItem().makeHigherTierCopy(higherItem.getTier()+1);
        } else {
            potentialItem = selectedItem.makeHigherTierCopy(1);
        }
        SubView oldSubview = model.getSubView();
        UpgradeItemOverview overview = new UpgradeItemOverview(model, selectedItem, potentialItem);
        model.setSubView(overview);
        print("Are you sure you want to attempt to upgrade " + selectedItem.getName() + " to " +
                potentialItem.getName() + " (cost of " + selectedItem.getCost() + " materials)" +"? (Y/N) ");
        if (yesNoInput()) {
            if (makeItemFromMaterials(model, this, selectedItem, selectedItem.getCost(), "upgrade", false, 1)) {
                GameStatistics.incrementItemsUpgraded(1);
                model.getParty().removeFromInventory(selectedItem);
                potentialItem.addYourself(model.getParty().getInventory());
            }
        }
        model.setSubView(oldSubview);
        model.setMenuLock(false);
    }

    private void customizeItem(Model model) {
        List<Clothing> customizableItems = new ArrayList<>(model.getParty().getInventory().getClothing());
        customizableItems.removeIf(c -> !c.isHeavy());
        if (customizableItems.isEmpty()) {
            println("You have no items in your inventory which can be customized.");
            return;
        }
        println("Which item would you like to customize?");
        List<String> names = MyLists.transform(customizableItems, Item::getName);
        names.add("Cancel");
        int selected = showMenu(model, names);
        Clothing selectedItem = null;
        for (Clothing it : customizableItems) {
            if (names.get(selected).contains(it.getName())) {
                selectedItem = it;
            }
        }
        if (selectedItem == null) { // Cancel chosen
            return;
        }
        model.setMenuLock(true);
        if (selectedItem.isHalflingArmor()) {
            convertToBigPeopleArmor(model, selectedItem);
        } else {
            convertToHalflingArmor(model, selectedItem);
        }
        model.setMenuLock(false);
    }

    private void convertToBigPeopleArmor(Model model, Clothing selectedItem) {
        int cost = HalflingHeavyArmor.CONVERT_BACK_MATERIALS_COST;
        println(selectedItem.getName() + " is customized for Halflings.");
        if (cost > model.getParty().getInventory().getMaterials()) {
            println("Converting it to non-halfling armor costs " + cost + " materials, but you do not have that many materials.");
            return;
        }
        print("Do you want to convert it to non-halfling armor (costs " + cost + " materials)? (Y/N) ");
        if (yesNoInput()) {
            println("Who should perform the conversion?");
            GameCharacter performer = model.getParty().partyMemberInput(model, this, model.getParty().getPartyMember(0));
            model.getParty().getInventory().addToMaterials(-cost);

            SkillCheckResult result = model.getParty().doSkillCheckWithReRoll(model, this, performer, Skill.Labor,
                    HalflingHeavyArmor.CONVERT_SKILL_DIFFICULTY, 10, 0);
            model.getParty().removeFromInventory(selectedItem);
            if (result.isSuccessful()) {
                partyMemberSay(performer, "There we go. Now anybody should be able to wear it.");
                if (selectedItem instanceof HigherTierClothing) {
                    int tier = ((HigherTierClothing) selectedItem).getTier();
                    Clothing hlArmor = (Clothing) ((HigherTierClothing) selectedItem).getInnerItem();
                    Clothing normalArmor = ((HalflingHeavyArmor) hlArmor).getInnerItem();
                    Item higher = normalArmor.makeHigherTierCopy(tier);
                    higher.addYourself(model.getParty().getInventory());
                } else {
                    Clothing normalArmor = ((HalflingHeavyArmor) selectedItem).getInnerItem();
                    normalArmor.addYourself(model.getParty().getInventory());
                }
                println(cost + " materials were used to convert " + selectedItem.getName() + " to non-halfling armor.");
            } else {
                partyMemberSay(performer, MyRandom.sample(List.of("Darn it!", "Uh-oh", "Oops.", "Shoot!",
                        "I may have screwed up here.")));
                println("The " + selectedItem.getName() + " was ruined!");
                println("You lost " + cost + " materials.");
            }
        }
    }

    private void convertToHalflingArmor(Model model, Clothing selectedItem) {
        model.getTutorial().halflingArmor(model);
        print("Do you want to customize " + selectedItem.getName() + " for halflings? (Y/N) ");
        if (yesNoInput()) {
            println("Who should perform the conversion?");
            GameCharacter performer = model.getParty().partyMemberInput(model, this, model.getParty().getPartyMember(0));
            SkillCheckResult result = model.getParty().doSkillCheckWithReRoll(model, this, performer, Skill.Labor,
                    HalflingHeavyArmor.CONVERT_SKILL_DIFFICULTY, 10, 0);
            model.getParty().removeFromInventory(selectedItem);
            if (result.isSuccessful()) {
                if (performer.getRace().id() == Race.HALFLING.id()) {
                    partyMemberSay(performer, "There we go. Now it's more suitable for somebody like me.");
                } else {
                    partyMemberSay(performer, "There we go. Now it's perfect for a little person.");
                }
                HalflingHeavyArmor halflingHeavyArmor = new HalflingHeavyArmor(selectedItem);
                halflingHeavyArmor.addYourself(model.getParty().getInventory());
                println(selectedItem.getName() + " was converted to halfling armor.");
            } else {
                partyMemberSay(performer, MyRandom.sample(List.of("Darn it!", "Uh-oh", "Oops.", "Shoot!",
                        "I may have screwed up here.")));
                println("The " + selectedItem.getName() + " was ruined!");
            }
        }
    }
}
