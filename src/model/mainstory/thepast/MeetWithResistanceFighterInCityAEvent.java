package model.mainstory.thepast;

import model.Model;
import model.characters.GameCharacter;
import model.characters.PersonalityTrait;
import model.characters.appearance.CharacterAppearance;
import model.characters.appearance.FacialExpression;
import model.classes.Classes;
import model.combat.CombatAdvantage;
import model.enemies.Enemy;
import model.enemies.ResistanceFighterEnemy;
import model.items.Equipment;
import model.items.accessories.LeatherCap;
import model.items.clothing.LeatherArmor;
import model.items.weapons.HeavyCrossbow;
import model.journal.JournalEntry;
import model.journal.PartSevenStoryPart;
import model.mainstory.MainStory;
import model.map.UrbanLocation;
import model.quests.GangWarsQuest;
import model.states.DailyEventState;
import model.states.events.QuadGoonsEvent;
import view.combat.AncientCityCombatTheme;
import view.subviews.CollapsingTransition;
import view.subviews.PortraitSubView;
import view.subviews.SubView;

import java.util.List;

public class MeetWithResistanceFighterInCityAEvent extends DailyEventState {
    private final PartSevenStoryPart storyPart;

    public MeetWithResistanceFighterInCityAEvent(Model model, PartSevenStoryPart storyPart) {
        super(model);
        this.storyPart = storyPart;
    }

    @Override
    protected void doEvent(Model model) {
        println("As you walk down the street you are surprised to see barricades and heavily " +
                "armed individuals in almost every corner.");
        CharacterAppearance app = PortraitSubView.makeRandomPortrait(Classes.MAR);
        showExplicitPortrait(model, app, "Armed Individual");
        leaderSay("Uhm. What's going on here?");
        portraitSay("We're taking back the town, that's what's going on!", FacialExpression.excited);
        leaderSay("Taking back the town, from whom?");
        portraitSay("The goons of course. We're kicking the Quadrificus out for good.");
        leaderSay("I see. So you're the resistance...");
        portraitSay("Me? Not really. I'm just fighting for my family and what's right. But yeah, don't think " +
                "this little rebellion would have gotten off the ground without the resistance guys.");
        leaderSay("Maybe you could take " + meOrUs() + " to them. " + iOrWeCap() + " would like to have a word.");
        portraitSay("Well...");
        println("Suddenly a group of individuals, clad in purple appear from around the corner.");
        portraitSay("It's another Goon squad! Let's get them!", FacialExpression.angry);
        print("Do you stay and fight the approaching goons? (Y/N) ");
        if (!yesNoInput()) {
            println("As the armed individual charges into the approaching group, you turn and head the other way.");
            randomSayIfPersonality(PersonalityTrait.cowardly, List.of(),
                    "Some would call this cowardice. I say it's cleverness.");
            return;
        }
        SubView prev = model.getSubView();
        List<Enemy> enemyList = QuadGoonsEvent.makeQuadGoonEnemyGroup(6);
        GameCharacter ally = new GameCharacter("Fighter", "", app.getRace(), Classes.MAR, app,
                new Equipment(new HeavyCrossbow(), new LeatherArmor(), new LeatherCap()));
        ally.setLevel(6);
        runCombat(enemyList, new AncientCityCombatTheme(), CombatAdvantage.Neither,
                List.of(ally));
        if (haveFledCombat()) {
            return;
        }
        if (ally.isDead()) {
            println("The armed individual has died.");
            leaderSay("Dead, and so is our hope of finding the resistance movement. For now.");
            return;
        }
        CollapsingTransition.transition(model, prev);
        portraitSay("Many thanks friend. You must be an ally to the resistance! I'll take you to Rigor, " +
                "she's the one leading the Resistance here.");
        model.getLog().waitForAnimationToFinish();
        removePortraitSubView(model);
        UrbanLocation loc = (UrbanLocation) model.getCurrentHex().getLocation();
        println("The fighter leads you through the chaotic streets of " + loc.getPlaceName() + ". " +
                "More than once you have to take a detour to avoid further fights between the resistance fighters " +
                "and the Quad troops. You finally arrive at a battered building - " +
                "the temporary headquarters of the Resistance. You are lead down into a basement, where many " +
                "guerilla fighters have gathered around a large table upon which a crude map of the town has " +
                "been spread out.");
        leaderSay("We appear to have arrived in the middle of some kind of briefing.");
        println("The woman speaking appears to be a gruelled fighter, with plenty of scars in her face " +
                "and an eye-patch covering one eye. You wait until the briefing is concluded. Then you are introduced " +
                "to her by the man who brought you here.");

        CharacterAppearance rigorApp = storyPart.getRigorAppearance();
        showExplicitPortrait(model, rigorApp, "Rigor");
        portraitSay("I'm Rigor.");
        println("Rigor looks you over with suspicion.");
        int align = DailyEventState.calculatePartyAlignment(model, this);
        if (align < 0) {
            portraitSay("If you hadn't been vouched for by one of ours I would have thought you were working " +
                    "for the Quadrificus.");
            leaderSay("Don't judge us by our looks.");
            portraitSay("You don't look like Reccans. Who are you?");
        } else {
            portraitSay("You lot obviously aren't from Recca. Who are you?");
        }
        leaderSay(model.getParty().getLeader().getName() + " and company. " +
                imOrWereCap() + " travellers from... from far away. But I assure you, " +
                imOrWere() + " no friends of the Quad...rificus. " +
                "In fact, we are tracking one of their associates, a woman named Arabella.");
        portraitSay("Arabella? Never heard of her. Is she one of their lieutenants?");
        leaderSay("Uhm, no... I don't think so, not yet at least.");
        portraitSay("I don't follow.");
        leaderSay("It's hard to explain. In any case, she has information valuable to and the Quadrificus " +
                "may as well. " + imOrWereCap() + " here to try to bargain or coerce them into giving " +
                meOrUs() + " what we want.");
        portraitSay("The Quadrificus bargains with nobody. They are the ones who take what they want. " +
                "Coercion may be possible, with the right leverage...");
        leaderSay("What kind of leverage?");
        portraitSay("As you may have heard, I belong to a group called the Resistance. We are a few who banded " +
                "together after it became apparent that the Quadrificus would be even more tyrannic " +
                "than the king they deposed. We have sworn to fight until they are one day overthrown!");
        leaderSay("A very noble mission. How do you intend to do that?");
        portraitSay("Our goal is two expel their minions from our cities, shut down their " +
                "inhumane mining operations, and finally destroy the evil sorcerers themselves, or " +
                "banish them from Recca. Unfortunately the details of our plans are classified to outsiders.");
        leaderSay("A wise strategy. But perhaps we could help each other out? If you let " + meOrUs() +
                " in on your plans. Perhaps we can both get what what we want?");
        portraitSay("Hmm... perhaps. Well, even if I trusted you, which I don't, I don't have the authority to " +
                "do divulge our plans to you. Only our leader can do that.");
        leaderSay("I see.. And who is...?");
        portraitSay("Hold your horses. If you're serious about joining up with the Resistance, you have to show " +
                "us where your loyalties lie. Just beating up a few goons isn't going to convince me.");
        leaderSay("What do " + iOrWe() + " have to do then?");
        portraitSay("Help me finish my mission here.");
        println("Rigor gestures to the map on the table.");
        portraitSay("I've been tasked with leading a rebellion in this city. We've off to a good start, " +
                "but the Quadrificus minions aren't going to give up so easily. We need all the help we can get.");
        leaderSay("I understand. " + iOrWeCap() + " will help you run them out of town. Is that what you want?");
        portraitSay("Exactly. Once we've got the city under Resistance control, I'll take you to our leader myself.");
        leaderSay("You've got a deal.");
        model.getParty().getQuestHandler().offerQuest(model, MainStory.getQuest(GangWarsQuest.QUEST_NAME));
        JournalEntry.printJournalUpdateMessage(model);
    }
}
