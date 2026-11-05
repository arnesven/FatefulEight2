package model.quests;

import model.Model;
import model.characters.GameCharacter;
import model.characters.appearance.AdvancedAppearance;
import model.characters.appearance.CharacterAppearance;
import model.characters.appearance.SilhouetteAppearance;
import model.classes.Classes;
import model.classes.Skill;
import model.enemies.*;
import model.journal.PartSevenStoryPart;
import model.quests.scenes.*;
import model.states.DailyEventState;
import model.states.QuestState;
import sound.BackgroundMusic;
import util.MyPair;
import view.MyColors;
import view.sprites.Sprite;
import view.sprites.Sprite32x32;
import view.subviews.PortraitSubView;
import view.subviews.SubView;
import view.widget.QuestBackground;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HostageNegotiationQuest extends PastMainQuest {
    public static final String QUEST_NAME = "Hostage Negotiation";
    private static final String INITIAL_TEXT = "You approach the central building of the ancient city. " +
            "The prefect and the remaining Quad goons are holed up inside with a bunch of hostages. You must " +
            "either negotiate their release, or covertly enter the premises and neutralize the enemy.";
    private static final String ENDING_TEXT = "The hostages are safe and the you've sent the prefect packing. " +
            "Now the resistance can take up residence in the central building.";
    private static List<QuestBackground> backgroundSprites = makeBackgroundSprites();

    public HostageNegotiationQuest() {
        super(QUEST_NAME, "", QuestDifficulty.VERY_HARD, new Reward(500, 0),
                0, INITIAL_TEXT, ENDING_TEXT);
    }

    @Override
    protected void resetQuest() {
        super.resetQuest();
    }

    @Override
    public MainQuest copy() {
        return new HostageNegotiationQuest();
    }

    @Override
    protected List<QuestScene> buildScenes() {
        return List.of(
                new QuestScene("Persuading the Prefect", List.of(
                        new PersuadePrefectSubScene(0, 1, 12, 0),
                        new PersuadePrefectSubScene(0, 3, 13, 1),
                        new PersuadePrefectSubScene(0, 4, 14, 2),
                        new PersuadePrefectSubScene(0, 6, 16, 3),
                        new PersuadePrefectSubScene(1, 7, 18, 4)
                )),
                new QuestScene("Break into Building", List.of(
                    new SoloLockpickingSubScene(3, 2, 16,
                            "Can somebody pick that lock?"),
                    new CollaborativeSkillCheckSubScene(3, 1, Skill.Labor, 20,
                            "No time for lock picking, let's just break down the door!")
                )),
                new QuestScene("Is Alarmed Raised?", List.of(
                        new CheckIfAlarmRaisedSubSection(4, 2),
                        new CombatQuadGoonsSubScene(7, 3, makeFirstQuadGoonGroup()),
                        new CombatQuadGoonsSubScene(6, 4, makeSecondQuadGoonGroup()),
                        new CombatQuadGoonsSubScene(6, 5, makeThirdQuadGoonGroup()),
                        new CombatPrefectSubScene(4, 6)
                        )));
    }

    private List<Enemy> makeFirstQuadGoonGroup() {
        return List.of(
                new QuadGoonBrawler('B'), new QuadGoonBrawler('B'),
                new QuadGoonFencer('C'), new QuadGoonFencer('C'),
                new QuadGoonHunter('A'), new QuadGoonHunter('A'));
    }

    private List<Enemy> makeSecondQuadGoonGroup() {
        return List.of(
                new QuadGoonImolator('A'), new QuadGoonImolator('A'),
                new QuadGoonImolator('A'), new QuadGoonImolator('A'),
                new QuadGoonMesmer('B'), new QuadGoonMesmer('B'),
                new QuadGoonMesmer('B'), new QuadGoonMesmer('B'));
    }

    private List<Enemy> makeThirdQuadGoonGroup() {
        return List.of(
                new QuadGoonJuggernaught('A'), new QuadGoonJuggernaught('A'),
                new QuadGoonNecromancer('B'), new QuadGoonNecromancer('B'),
                new QuadGoonNecromancer('B'), new QuadGoonNecromancer('B'));
    }

    @Override
    public List<QuestBackground> getBackgroundSprites() {
        return backgroundSprites;
    }

    @Override
    protected List<QuestJunction> buildJunctions(List<QuestScene> scenes) {
        QuestDecisionPoint lockpickOrBreakdownQdp = new QuestDecisionPoint(2, 1, List.of(
                new QuestEdge(scenes.get(1).get(0), QuestEdge.VERTICAL),
                new QuestEdge(scenes.get(1).get(1))),
                "We've got to get inside that building, quick!"
        );
        SimpleJunction persuadeFail = new RaiseAlarmJunction(1, 1, new QuestEdge(lockpickOrBreakdownQdp));
        QuestStartPoint start = new QuestStartPoint(List.of(
                new QuestEdge(scenes.get(0).get(0)),
                new QuestEdge(lockpickOrBreakdownQdp)),
                "Will it be diplomacy, or brute force while we have the element of surprise?");

        SimpleJunction raiseAlarm = new RaiseAlarmJunction(4, 1,
                new QuestEdge(scenes.get(2).get(0), QuestEdge.VERTICAL));
        SimpleJunction failCollect = new SimpleJunction(3, 8, new QuestEdge(getFailEndingNode()));

        AdvancedAppearance app = PortraitSubView.makeRandomPortrait(Classes.None);
        DecorativeJunction hostage1 = new SpriteDecorativeJunction(7, 5,
                Classes.None.getAvatar(app.getRace(), app), "Hostage");

        app = PortraitSubView.makeRandomPortrait(Classes.None);
        DecorativeJunction hostage2 = new SpriteDecorativeJunction(7, 6,
                Classes.None.getAvatar(app.getRace(), app), "Hostage");

        app = PortraitSubView.makeRandomPortrait(Classes.None);
        DecorativeJunction hostage3 = new SpriteDecorativeJunction(3, 4,
                Classes.None.getAvatar(app.getRace(), app), "Hostage");

        app = PortraitSubView.makeRandomPortrait(Classes.None);
        DecorativeJunction hostage4 = new SpriteDecorativeJunction(3, 5,
                Classes.None.getAvatar(app.getRace(), app), "Hostage");

        return List.of(start, persuadeFail, lockpickOrBreakdownQdp, raiseAlarm, failCollect,
                hostage1, hostage2, hostage3, hostage4);
    }

    @Override
    protected void connectScenesToJunctions(List<QuestScene> scenes, List<QuestJunction> junctions) {
        for (int i = 0; i < 5; ++i) {
            QuestSubScene ss = scenes.get(0).get(i);
            if (i == 4) {
                ss.connectSuccess(getSuccessEndingNode());
            } else {
                ss.connectSuccess(scenes.get(0).get(i + 1), QuestEdge.VERTICAL);
            }
            ss.connectFail(junctions.get(1));
        }

        scenes.get(1).get(0).connectSuccess(scenes.get(2).get(0));
        scenes.get(1).get(0).connectFail(getFailEndingNode(), QuestEdge.VERTICAL);
        scenes.get(1).get(1).connectSuccess(junctions.get(3));
        scenes.get(1).get(1).connectFail(getFailEndingNode(), QuestEdge.VERTICAL);

        scenes.get(2).get(0).connectSuccess(scenes.get(2).get(4));
        scenes.get(2).get(0).connectFail(scenes.get(2).get(1));

        for (int i = 1; i < 5; ++i) {
            QuestSubScene ss = scenes.get(2).get(i);
            if (i < 4) {
                ss.connectSuccess(scenes.get(2).get(i + 1), QuestEdge.VERTICAL);
            } else {
                ss.connectSuccess(getSuccessEndingNode(), QuestEdge.VERTICAL);
            }
            ss.connectFail(junctions.get(4));
        }
    }

    @Override
    public MyColors getBackgroundColor() {
        return MyColors.GRAY;
    }

    @Override
    public BackgroundMusic getMusic() {
        return BackgroundMusic.darkQuestSong;
    }

    @Override
    public MyPair<CharacterAppearance, String> getQuestGiver(Model model, PartSevenStoryPart partSevenStoryPart) {
        return new MyPair<>(new SilhouetteAppearance(), "Resistance Leader");
    }

    private static class CheckIfAlarmRaisedSubSection extends ConditionSubScene {

        private final CollectiveSkillCheckSubScene inner;

        public CheckIfAlarmRaisedSubSection(int col, int row) {
            super(col, row);
            this.inner = new CollectiveSkillCheckSubScene(0, 0, Skill.Sneak, 8,
                    "Now we just have to sneak past the goons.");
        }

        @Override
        public String getDescription(Model model) {
            return "Has alarmed been raised?";
        }

        @Override
        public String getDetailedDescription() {
            return inner.getDetailedDescription();
        }

        @Override
        public QuestEdge run(Model model, QuestState state) {
            if (state.getCounter() > 0) {
                state.leaderSay("Looks like we rocked the bees' nest. " +
                        "We'd better vanquish these goons fast before they hurt those hostages.");
                return getFailEdge();
            }
            SimpleJunction dummyFail = new SimpleJunction(0, 0, null);
            inner.connectFail(dummyFail);
            SimpleJunction dummySuccess = new SimpleJunction(0, 0, null);
            inner.connectSuccess(dummySuccess);
            QuestEdge result = inner.run(model, state);
            if (result == inner.getSuccessEdge()) {
                return getSuccessEdge();
            }
            return getFailEdge();
        }

    }
    private static class RaiseAlarmJunction extends CountingJunction {

        public RaiseAlarmJunction(int col, int row, QuestEdge questEdge) {
            super(col, row, questEdge);
        }
        @Override
        public String getDescription(Model model) {
            return "Alarm is raised.";
        }

    }
    private static class CombatQuadGoonsSubScene extends CombatSubScene {

        public CombatQuadGoonsSubScene(int col, int row, List<Enemy> enemies) {
            super(col, row, enemies);
            setTimeLimit(2);
        }
        @Override
        protected String getCombatDetails() {
            return "Quad Goons";
        }

        @Override
        public QuestEdge run(Model model, QuestState state) {
            QuestEdge edge = super.run(model, state);
            if (!hasBeenDefeated()) { // Timed out
                return getFailEdge();
            }
            return edge;
        }

    }
    private static class CombatPrefectSubScene extends CombatSubScene {

        public CombatPrefectSubScene(int col, int row) {
            super(col, row, List.of(new PrefectEnemy('B'),
                    new QuadGoonAssassin('A'), new QuadGoonAssassin('A')));
        }
        @Override
        protected String getCombatDetails() {
            return "Prefect";
        }

    }
    private static class PersuadePrefectSubScene extends SoloSkillCheckSubScene {

        private final int number;
        public PersuadePrefectSubScene(int col, int row, int difficulty, int number) {
            super(col, row, Skill.Persuade, difficulty, number == 0 ?
                    "One of us will have to sweet talk this guy. Who's up for the task?" : "");
            this.number = number;
        }

        @Override
        protected void subSceneOutro(Model model, QuestState state, boolean skillSuccess) {
            GameCharacter performer = getPerformer();
            if (!skillSuccess) {
                state.partyMemberSay(performer, "Hey, you guys in there! You suck! Just give up already!");
                new SilhouetteSayEvent(model, "Not a chance.").doEvent(model);
                return;
            }

            // Was success
            SubView old = model.getSubView();
            if (number == 0) {
                state.partyMemberSay(performer, "Hello in there! We're a third party to this conflict. " +
                        "We've been authorized to broker a deal to the benefit of both sides involved!");
                new SilhouetteSayEvent(model, "It makes no difference! We've got plenty of hostages. Unless our " +
                        "demands are met, well... let's just say we'll have fewer hostages!").doEvent(model);
                state.partyMemberSay(performer, "This will not be easy.");
            } else if (number == 1) {
                state.partyMemberSay(performer, "You must not have heard, but the Resistance has basically " +
                        "taken over the whole city. This building is the only one left. " +
                        "There's no way you're getting out of this alive.");
                state.println("There is no reply for some time.");
                state.partyMemberSay(performer, "Unless... you make a deal!");
                state.println("Again, just silence.");
                new SilhouetteSayEvent(model, "You're bluffing!").doEvent(model);
                state.partyMemberSay(performer, "What a stubborn...");
            } else if (number == 2) {
                state.partyMemberSay(performer, "If you think we're bluffing, send out a messenger. " +
                        "See for yourselves. The city belongs to the Resistance.");
                state.println("After a little while a person emerges from the building, but upon seeing " +
                        "the entrenched Resistance forces they quickly scurry back inside.");
                new SilhouetteSayEvent(model, "Let's say I believe you... But our demands...").doEvent(model);
                state.partyMemberSay(performer, "Will have to be revised, don't you think?");
            } else if (number == 3) {
                state.partyMemberSay(performer, "The only reason you are still alive right now are those " +
                        "hostages. But if you harm them, the game is over. Do you understand?");
                new SilhouetteSayEvent(model, "Uh... what do you mean?").doEvent(model);
                state.partyMemberSay(performer, "I'm going to give you one chance...");
            } else if (number == 4) {
                state.partyMemberSay(performer, "You lay down your arms, and let the hostages go free, " +
                        "and you'll be allowed to leave the city.");
                new SilhouetteSayEvent(model, "How do we know you won't just kill us after we surrender?").doEvent(model);
                state.partyMemberSay(performer, "You don't, but as I said, this is your only chance. " +
                        "I suggest you take it.");
                model.getLog().waitForAnimationToFinish();
                model.setSubView(old);
                new SilhouetteSayEvent(model, "Fine. We're coming out!").doEvent(model);
                state.leaderSay("Phew. What a nail-biter...");
            }
            model.getLog().waitForAnimationToFinish();
            model.setSubView(old);
        }

        private static class SilhouetteSayEvent extends DailyEventState {
            private final String line;
            public SilhouetteSayEvent(Model model, String s) {
                super(model);
                this.line = s;
            }

            @Override
            protected void doEvent(Model model) {
                showSilhouettePortrait(model, "Prefect");
                portraitSay(line);
            }

        }
    }

    private static List<QuestBackground> makeBackgroundSprites() {
        List<QuestBackground> result = new ArrayList<>();
        Sprite bldgLower = new Sprite32x32("bldglower", "past_foreground.png", 0x13,
                MyColors.BLACK, MyColors.BEIGE, MyColors.DARK_GRAY, MyColors.GRAY);

        for (int i = 0; i < 8; ++i) {
            result.add(new QuestBackground(new Point(i, 0), bldgLower));
        }

        Sprite door = new Sprite32x32("bldgdoor", "dungeon.png", 0x10,
                MyColors.DARK_RED, MyColors.PEACH, MyColors.RED, MyColors.BLACK);
        Sprite upperWall = new Sprite32x32("upperwall", "dungeon.png", 0x07,
                MyColors.DARK_RED, MyColors.PEACH, MyColors.RED, MyColors.BLACK);
        Sprite upperLeftCorner = new Sprite32x32("ulcorner", "dungeon.png", 0x06,
                MyColors.DARK_RED, MyColors.PEACH, MyColors.GRAY, MyColors.BLACK);
        for (int i = 2; i < 8; ++i) {
            if (i == 5) {
                result.add(new QuestBackground(new Point(i, 2), door));
            } else if (i == 2) {
                result.add(new QuestBackground(new Point(i, 2), upperLeftCorner));
            } else {
                result.add(new QuestBackground(new Point(i, 2), upperWall));
            }
        }
        Sprite leftWall = new Sprite32x32("leftwall", "dungeon.png", 0x05,
                MyColors.DARK_RED, MyColors.GRAY, MyColors.GRAY_RED, MyColors.BLACK);
        Sprite floor = new  Sprite32x32("floor", "dungeon.png", 0x00,
                MyColors.BLACK, MyColors.GRAY, MyColors.GRAY_RED, MyColors.GRAY_RED);
        for (int y = 3; y < 8; ++y) {
            result.add(new QuestBackground(new Point(2, y), leftWall));
            for (int x = 3; x < 8; ++x) {
                result.add(new QuestBackground(new Point(x, y), floor));
            }
        }

        Sprite archway = new  Sprite32x32("floor", "dungeon.png", 0x12,
                MyColors.DARK_RED, MyColors.PEACH, MyColors.GRAY_RED, MyColors.BLACK);
        Sprite innerUlCorner = new Sprite32x32("ulcornerinner", "dungeon.png", 0x06,
                MyColors.DARK_RED, MyColors.PEACH, MyColors.GRAY_RED, MyColors.BLACK);
        Sprite leftWallInner = new Sprite32x32("leftwallInner", "dungeon.png", 0x05,
                MyColors.DARK_RED, MyColors.GRAY_RED, MyColors.GRAY_RED, MyColors.BLACK);
        result.add(new QuestBackground(new Point(7, 3), archway, false));
        result.add(new QuestBackground(new Point(6, 3), upperWall, false));
        result.add(new QuestBackground(new Point(5, 3), innerUlCorner, false));
        result.add(new QuestBackground(new Point(5, 4), leftWallInner, false));
        result.add(new QuestBackground(new Point(5, 5), leftWallInner, false));
        result.add(new QuestBackground(new Point(6, 4), floor, false));
        result.add(new QuestBackground(new Point(7, 4), floor, false));
        result.add(new QuestBackground(new Point(6, 5), floor, false));
        result.add(new QuestBackground(new Point(7, 5), floor, false));
        for (int x = 4; x < 8; ++x) {
            result.add(new QuestBackground(new Point(x, 6), floor, false));
        }


        Sprite llCorner =  new Sprite32x32("llcorner", "dungeon.png", 0x15,
                MyColors.DARK_RED, MyColors.PEACH, MyColors.GRAY, MyColors.BLACK);
        result.add(new QuestBackground(new Point(2, 7), llCorner, false));
        for (int x = 3; x < 8; ++x) {
            result.add(new QuestBackground(new Point(x, 7), upperWall, false));
        }
        return result;
    }
}
