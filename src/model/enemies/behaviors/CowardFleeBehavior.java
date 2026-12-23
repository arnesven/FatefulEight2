package model.enemies.behaviors;

import model.Model;
import model.characters.GameCharacter;
import model.enemies.Enemy;
import model.states.CombatEvent;
import model.states.GameState;
import util.MyLists;

import java.util.List;
import java.util.function.Predicate;

public class CowardFleeBehavior extends EnemyFleeBehavior {

    private final List<Enemy> team;

    public CowardFleeBehavior(List<Enemy> enemies) {
        this.team = enemies;
    }

    @Override
    public boolean doesRetreatFromCombat(Model model, CombatEvent combatEvent, Enemy enemy) {
        if (goodGuysHasTheAdvantage(model, combatEvent, team, combatEvent.getAllies())) {
            combatEvent.println(enemy.getName() + " flees from combat!");
            return true;
        }
        return false;
    }


    public static boolean goodGuysHasTheAdvantage(Model model, GameState state, List<Enemy> enemyTeam, List<GameCharacter> allies) {
        return calculatePartyCombatStrength(model, allies) > calculateBadGuyCombatStrength(state, enemyTeam);
    }

    private static int calculateBadGuyCombatStrength(GameState state, List<Enemy> team) {
        int badGuyCombatPower = 0;
        for (Enemy e : team) {
            if (!(state instanceof CombatEvent) ||
                    (((CombatEvent)state).getEnemies().contains(e) && !e.isDead())) {
                badGuyCombatPower += e.getThreat();
            }
        }
        System.out.println("Bad guys power : " + badGuyCombatPower);
        return badGuyCombatPower;
    }

    private static int calculatePartyCombatStrength(Model model, List<GameCharacter> allies) {
        int goodGuyCombatPower = MyLists.intAccumulate(
                MyLists.filter(allies, Predicate.not(GameCharacter::isDead)),
                GameCharacter::getCharacterStrength);
        System.out.println("Combat power from allies: " + allies);
        goodGuyCombatPower += MyLists.intAccumulate(
                MyLists.filter(model.getParty().getPartyMembers(), (GameCharacter gc) ->
                        (!model.getParty().getBench().contains(gc) && !gc.isDead())),
                GameCharacter::getCharacterStrength);
        System.out.println("Total combat power: " + goodGuyCombatPower);
        return goodGuyCombatPower;
    }

}
