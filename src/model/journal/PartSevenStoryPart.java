package model.journal;

import model.Model;
import model.characters.GameCharacter;
import model.characters.PersonalityTrait;
import model.characters.appearance.AdvancedAppearance;
import model.characters.appearance.CharacterAppearance;
import model.characters.appearance.EyePatchDetail;
import model.characters.appearance.FacialExpression;
import model.classes.Classes;
import model.mainstory.thepast.*;
import model.map.Direction;
import model.map.HexLocation;
import model.map.locations.AncientCityLocation;
import model.quests.*;
import model.races.Race;
import model.states.DailyEventState;
import model.states.EveningState;
import model.states.GameState;
import model.states.dailyaction.DailyActionNode;
import model.states.dailyaction.TownDailyActionState;
import util.MyPair;
import view.MyColors;
import view.subviews.PortraitSubView;

import java.awt.*;
import java.util.List;

public class PartSevenStoryPart extends StoryPart {
    private static final int INITIAL_STEP = 0;
    private static final int TRAVELED_TO_THE_PAST = 1;
    private static final int FOUND_OUT_STUFF = 2;
    private static final int COME_UP_WITH_PLAN = 3;
    private static final int ONE_QUEST_DONE = 4;
    private static final int BOTH_QUESTS_DONE = 5;

    private final String castle;
    private int step = INITIAL_STEP;
    private AdvancedAppearance rigorAppearance;
    private boolean isGangWarsQuestCompleted;
    private boolean isHostageQuestCompleted;
    private DailyActionNode rigorNode;

    public PartSevenStoryPart(Model model, String castle) {
        this.castle = castle;
        rigorAppearance = PortraitSubView.makeRandomPortrait(Classes.CAP,
                Race.HIGH_ELF, true);
        rigorAppearance.addFaceDetail(new EyePatchDetail());
        rigorAppearance.setDetailColor(MyColors.DARK_BLUE);
        rigorAppearance.setClass(Classes.CAP);
        this.rigorNode = new RigorNode(rigorAppearance);
    }

    @Override
    public List<JournalEntry> getJournalEntries() {
        JournalEntry mainEntry = new PartSevenJournalEntry();
        return List.of(mainEntry);
    }

    @Override
    public void handleTownSetup(TownDailyActionState townDailyActionState) {

    }

    @Override
    public void progress() {
        step++;
    }

    @Override
    protected StoryPart getNextStoryPart(Model model, int track) {
        return null;
    }

    @Override
    public void setQuestPortrait(Model model, MainQuest quest) {
        System.out.println("TODO: Set quest portrait");
        if (quest instanceof PastMainQuest pqm) {
            MyPair<CharacterAppearance, String> appearanceAndName = pqm.getQuestGiver(model, this);
            prepareQuest(quest, appearanceAndName.first, appearanceAndName.second);
        }
    }

    @Override
    protected boolean isCompleted() {
        return false;
    }

    public void askAboutRegion(Model model, GameState state, PortraitSubView port) {
        port.portraitSay(model, state, "This is the kingdom of Recca.");
        if (step == TRAVELED_TO_THE_PAST) {
            state.leaderSay("'Recca', that sounds familiar... Wait a minute. What year is it?", FacialExpression.questioning);
            port.portraitSay(model, state, "Year? Uhm, I think it's 2425, or is it 26 now?");
            GameCharacter rando = model.getParty().getRandomPartyMember();
            state.partyMemberSay(rando, "Good golly. We've been transported back in time!", FacialExpression.surprised);
            state.randomSayIfPersonality(PersonalityTrait.irritable, List.of(), "Grrr, and I was just getting used to the present!");
            state.randomSayIfPersonality(PersonalityTrait.calm, List.of(), "Let's not freak out about this.");
            state.randomSayIfPersonality(PersonalityTrait.intellectual, List.of(), "But it's fascinating! We are now time-travelling adventurers.");
            port.portraitSay(model, state, "Back in time? Whatever do you mean?", FacialExpression.questioning);
            state.leaderSay("Never mind that. This is the kingdom of Recca? Which is ruled by an evil king?", FacialExpression.questioning);
            port.portraitSay(model, state, "King Maximus, yes, or it was. Until the Quadrificus took over. " +
                    "People thought things would get better now... If only we had known.", FacialExpression.sad);
            state.leaderSay("The Quadrificus? Must be the Quad. Incredible... What do you know about the Quadrificus?", FacialExpression.questioning);
            port.portraitSay(model, state, "They appeared in this kingdom a few years ago. Powerful mages it is said that they are. And they must be, " +
                    "King Maximus ruled Recca with an iron fist, but somehow they overthrew him.");
            state.leaderSay("Where are they?");
            port.portraitSay(model, state, "They're holed up in the capital city and nobody can get close to them. " +
                    "They're hated by everybody, except for their goons, which they send all over the kingdom to collect taxes and harass people.", FacialExpression.disappointed);
            port.portraitSay(model, state, "And they enforce the Quad's stringent laws. Anybody who commits the smallest transgression is " +
                    "arrested and taken to work in their mines.", FacialExpression.angry);
            state.leaderSay("They're in the capital? And where's that?", FacialExpression.questioning);
            HexLocation currentLoc = model.getCurrentHex().getLocation();
            AncientCityLocation capital = getCapitalCity(model);
            if (currentLoc == capital) {
                port.portraitSay(model, state, "This is the capital of Recca.");
            } else {
                model.getWorld().dijkstrasByLand(model.getParty().getPosition());
                List<Point> path = model.getWorld().generalShortestPath(0, worldHex -> worldHex.getLocation() == capital);
                port.portraitSay(model, state, "The " + capital.getName() + ", it's " +
                        Direction.getLongNameForPath(model.getParty().getPosition(), path) + " of here. " +
                        "But it's quite the journey from here.");
            }
            state.leaderSay("Thank you. We'll be on our way.");
            port.portraitSay(model, state, "Just a minute. The thing you were saying before, about going back in time.", FacialExpression.questioning);
            state.leaderSay("Ahh... well.. don't worry about that.", FacialExpression.relief);
            port.portraitSay(model, state, "Well, the thing is. Just a few hours ago, a woman came by and asked the same types of questions. " +
                    "I'm positive she also said something about 'time'. Quite the coincidence, don't you think?", FacialExpression.questioning);
            state.leaderSay("A woman? Was it a " + model.getMainStory().getArabellaAppearance().getRace().getName().toLowerCase() + "? Tall, and fair?");
            port.portraitSay(model, state, "You know her?");
            state.leaderSay("Arabella! So she must be here too...", FacialExpression.surprised);
            state.println(model.getParty().getLeader().getFirstName() + " smacks " + GameState.hisOrHer(model.getParty().getLeader().getGender()) +
                    " fist into " + GameState.hisOrHer(model.getParty().getLeader().getGender()) + " palm.");
            if (currentLoc == capital) {
                port.portraitSay(model, state, "You know, if you want to go to a city, I would not recommend staying here in the capital. " +
                        "This used to be a peaceful place, but since the Quadrificus took over, the city is crawling with their goons.");
            } else {
                port.portraitSay(model, state, "You know, if you want to go to a city, I would not recommend the capital. " +
                        "I went there a few months back and barely made it out alive! If the Quadrificus' goons won't get you, bandits or monsters will!");
            }
            state.leaderSay("That does sound bad...");
            AncientCityLocation cityA = getCityA(model);
            AncientCityLocation cityB = getCityB(model);
            List<Point> path = model.getWorld().generalShortestPath(0, worldHex -> worldHex.getLocation() == cityA);
            if (currentLoc == cityA) {
                port.portraitSay(model, state, "You should stay here or visit the " + cityB.getName() + ". That city and this one is much safer. The " +
                        "Quadrificus doesn't have the same hold there, and I've heard there's something of a resistance movement too.");
                state.leaderSay("People are resisting the Quadrificus?");
            } else if (currentLoc == cityB) {
                port.portraitSay(model, state, "You should stay here or     visit the " + cityA.getName() + ". That city and this one is much safer. The " +
                        "Quadrificus doesn't have the same hold here, and I've heard there's something of a resistance movement too.");
                state.leaderSay("People are resisting the Quadrificus?");
            } else {
                port.portraitSay(model, state, "You should visit the " + cityA.getName() + " or the " + cityB.getName() + ". Those places are much safer. The " +
                        "Quadrificus doesn't have the same hold there, and I've heard there's something of a resistance movement too.");
                state.leaderSay("People are resisting the Quadrificus?");
                port.portraitSay(model, state, "That's what I've heard. Head to the " + cityA.getName() + ", it's the closest. It is " +
                        Direction.getLongNameForPath(model.getParty().getPosition(), path) + " of here.");
            }
            state.leaderSay("This information has been very valuable. Thank you very much.");
            port.portraitSay(model, state, "Safe travels friend.");
            progress();
            JournalEntry.printJournalUpdateMessage(model);
            model.getParty().addDestinationTask(new VisitAncientCityTask(path.getLast(), cityA));
            path = model.getWorld().generalShortestPath(0, worldHex -> worldHex.getLocation() == cityB);
            model.getParty().addDestinationTask(new VisitAncientCityTask(path.getLast(), cityB));
        }
    }

    @Override
    public EveningState generateEveningState(Model model, boolean freeLodging, boolean freeRations) {
        if (step == FOUND_OUT_STUFF) {
            return new MakeUpAPlanForThePastEventEveningState(this, model, freeLodging, freeRations);
        }
        return null;
    }

    private static AncientCityLocation internalGetCity(Model model, String cityName) {
        return (AncientCityLocation) model.getWorld().getUrbanLocationByPlaceName("the City of " + cityName);
    }

    public static AncientCityLocation getCapitalCity(Model model) {
        return internalGetCity(model, model.getMainStory().getPastCapitalCity());
    }

    public static AncientCityLocation getCityA(Model model) {
        return internalGetCity(model, model.getMainStory().getPastCityA());
    }

    public static AncientCityLocation getCityB(Model model) {
        return internalGetCity(model, model.getMainStory().getPastCityB());
    }

    public DailyEventState getAncientCityEvent(Model model) {
        if (step == TRAVELED_TO_THE_PAST) {
            return new AskCommonerAboutRegionEvent(model, this);
        }
        if (step == COME_UP_WITH_PLAN) {
            if (model.getCurrentHex().getLocation() == getCityB(model) && !isOfferedHostageQuest(model)) {
                return new MeetWithResistanceLeaderInCityBEvent(model, this);
            }
            if (model.getCurrentHex().getLocation() == getCityA(model) && !isOfferedGangWarsQuest(model)) {
                return new MeetWithResistanceFighterInCityAEvent(model, this);
            }
        }
        return null;
    }

    private boolean isOfferedHostageQuest(Model model) {
        return model.getParty().getQuestHandler().getOfferedQuest(HostageNegotiationQuest.QUEST_NAME) != null;
    }

    private boolean isOfferedGangWarsQuest(Model model) {
        return model.getParty().getQuestHandler().getOfferedQuest(GangWarsQuest.QUEST_NAME) != null;
    }

    public CharacterAppearance getRigorAppearance() {
        return rigorAppearance;
    }

    public void setGangWarsCompleted() {
        this.isGangWarsQuestCompleted = true;
    }

    @Override
    public DailyActionNode getEveningManagementNode(Model model) {
        if (step == ONE_QUEST_DONE) {
            return rigorNode;
        }
        return null;
    }

    private class PartSevenJournalEntry extends ThePastJournalEntry {

        @Override
        public String getName() {
            return "The Prophecy of the Quad";
        }

        @Override
        public String getText() {
            if (step == INITIAL_STEP) {
                return "Complete the quest " + MindMachineQuest.QUEST_NAME + ".";
            }
            if (step == TRAVELED_TO_THE_PAST) {
                return "In an attempt to stop Arabella's plans you tried to destroy her Mind Machine. " +
                        "The machine malfunctioned and transported you to an unknown location.\n\n" +
                        "Now you need to figure out where you are.";
            }
            if (step == FOUND_OUT_STUFF) {
                return "You have been transported back in time to the time when the " +
                        "Quad took control of the ancient kingdom of Recca.\n\n" +
                        "You need to figure out what to do next.";
            }
            if (step == COME_UP_WITH_PLAN) {
                String base = "You've decided to try to get close to the Quad and potentially meet with them. " +
                        "The Quad's magic seems like your best hope of getting back to your own time. " +
                        "They are apparently located in the capital of Recca.\n\n" +
                        "Another option may be to link up with the group resisting the Quad's authority." +
                        "They are located somewhere in the other cities of Recca.";
                return base;
            }
            if (step == ONE_QUEST_DONE) {
                String base;
                if (isGangWarsQuestCompleted) {
                    base = "You've helped Rigor wrest a Reccan city from the Quad's control. " +
                            "She has promised to introduce you to the Resistance leader at their headquarters. " +
                            "It is located in another Reccan city.";
                } else { // Hostage negotiation quest
                    base = "TODO!";
                }
                return base;
            }

            return "TODO";
        }

        @Override
        public boolean isComplete() {
            return false;
        }

        @Override
        public boolean isFailed() {
            return false;
        }

        @Override
        public boolean isTask() {
            return true;
        }

        @Override
        public Point getPosition(Model model) {
            if (step == COME_UP_WITH_PLAN) {
                AncientCityLocation cap = getCapitalCity(model);
                return model.getWorld().getPositionForLocation(cap);
            }
            if (step == ONE_QUEST_DONE) {
                if (isGangWarsQuestCompleted) {
                    return model.getWorld().getPositionForLocation(getCityB(model));
                }
                if (isHostageQuestCompleted) {
                    return model.getWorld().getPositionForLocation(getCityA(model));
                }
            }
            return null;
        }
    }

}
