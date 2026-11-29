package model.states.events;

import model.Model;
import model.characters.GameCharacter;
import model.characters.PersonalityTrait;
import model.classes.Skill;
import model.classes.SkillCheckResult;
import model.items.spells.LevitateSpell;
import model.items.spells.Spell;
import model.states.DailyEventState;
import util.MyLists;
import util.MyRandom;
import view.subviews.CollapsingTransition;
import view.subviews.ImageSubView;
import view.subviews.SubView;

import java.util.ArrayList;
import java.util.List;

public abstract class RiverEvent extends DailyEventState {

    public static SubView subView = new ImageSubView("river", "RIVER", "You are attempting to cross the river.", true);
    private final boolean levitate;
    private boolean levitatedAcross = false;

    public RiverEvent(Model model, boolean levitateAcross) {
        super(model);
        this.levitate = levitateAcross;
    }

    public final boolean isCrossingPrevented(Model model) {
        if (levitatedAcross) {
            return false;
        }
        return eventPreventsCrossing(model);
    }

    public abstract boolean eventPreventsCrossing(Model model);

    @Override
    protected final void doEvent(Model model) {
        Spell levitateSpell = getLevitateSpell(model);
        if (levitate && levitateSpell != null) {
            print("Would you like to attempt to levitate the party across the river? (Y/N) ");
            if (yesNoInput()) {
                levitatedAcross = levitateAcross(model, levitateSpell);
                return;
            }
        }

        doRiverEvent(model);
    }

    private boolean levitateAcross(Model model, Spell levitateSpell) {
        do {
            GameCharacter caster = model.getParty().getPartyMember(0);
            print("Who do you want to cast the levitate spell? ");
            caster = model.getParty().partyMemberInput(model, this, caster);
            println(caster.getFirstName() + " attempts to levitate the party across the river.");
            boolean success = levitateSpell.castYourself(model, this, caster);
            if (!success) {
                if (model.getParty().size() > 1) {
                    partyMemberSay(caster, "Oops!");
                    GameCharacter target = model.getParty().getRandomPartyMember(caster);
                    String targetName = target.getName();
                    if (target == caster) {
                        targetName = himOrHer(target.getGender()) + "self";
                    }
                    println(caster.getFirstName() + " drops " + targetName +
                            " in the shallows on this side of the river.");
                    partyMemberSay(target, "Well, I'm completely soaked and I still haven't crossed the river.");
                }
            } else {
                return true;
            }
            print("Do you want to keep trying to levitate the party across the river? (Y/N) ");
        } while (yesNoInput());
        return false;
    }

    private Spell getLevitateSpell(Model model) {
        return MyLists.find(model.getParty().getSpells(), sp -> sp instanceof LevitateSpell);
    }

    protected abstract void doRiverEvent(Model model);

    public void fallIntoRiver(Model model, GameCharacter gc, String text) {
        SkillCheckResult result;
        do {
            result = gc.testSkill(model, Skill.Endurance, 8);
            println(gc.getName() + " " + text + " " + result.asString() + ".");
            if (gc.getSP() > 0) {
                println("Using stamina to re-roll.");
                gc.addToSP(-1);
            } else {
                break;
            }
        } while (!result.isSuccessful());

        if (result.isSuccessful()) {
            model.getParty().partyMemberSay(model, gc, List.of("I'm okay!", "Gaah, that was tough!#", "Brrr, it was cold!",
                    "I just felt like having a dip."));
            if (model.getParty().size() > 1) {
                GameCharacter other = model.getParty().getRandomPartyMember(gc);
                partyMemberSay(other, "You should really get out of those wet clothes!");
                if (gc.hasPersonality(PersonalityTrait.prudish)) {
                    partyMemberSay(gc, "No way... I'm not taking anything off.");
                } else if (gc.hasPersonality(PersonalityTrait.rude)) {
                    partyMemberSay(gc, "Just mind your own business.");
                }
            }

        } else {
            model.getLog().waitForAnimationToFinish();
            characterDies(model, this, gc," has been swept away by the current and drowns!", false);
        }
    }

    protected void showRiverSubView(Model model) {
        CollapsingTransition.transition(model, RiverEvent.subView);
    }
}
