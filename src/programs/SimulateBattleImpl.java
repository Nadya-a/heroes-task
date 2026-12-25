package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (isArmyAlive(playerArmy) && isArmyAlive(computerArmy)) {
            //сбор живых юнитов
            List<Unit> playerUnits = aliveArmyUnits(playerArmy);
            List<Unit> computerUnits = aliveArmyUnits(computerArmy);
            //сортировка живых юнитов по значению атаки
            playerUnits = sortUnits(playerUnits);
            computerUnits = sortUnits(computerUnits);

            boolean playerMoves = true;
            //определение, кто первый ходит. если значения атак одинаковые, рандомно генерируется 0 или 1
            if (computerUnits.get(0).getBaseAttack() > playerUnits.get(0).getBaseAttack()) {
                playerMoves = false;
            } else if (computerUnits.get(0).getBaseAttack() == playerUnits.get(0).getBaseAttack()) {
                int random = (int) (Math.random() * 2); // 0 или 1
                if (random == 1) {
                    playerMoves = true;
                } else {
                    playerMoves = false;
                }
            }

            // индексы показывают, кто из очереди ходит следующим
            int playerIndex = 0;
            int computerIndex = 0;

            // поочерёдные ходы, пока есть юниты, которые ещё не ходили
            while (playerIndex < playerUnits.size() || computerIndex < computerUnits.size()) {
                boolean playerCanMove = playerIndex < playerUnits.size();
                boolean computerCanMove = computerIndex < computerUnits.size();

                boolean movePlayer;
                if (playerCanMove && computerCanMove) {
                    movePlayer = playerMoves;
                } else {
                    // если у одной армии юниты закончились, вторая дохаживает ходы
                    movePlayer = playerCanMove;
                }

                if (movePlayer) {
                    Unit unit = playerUnits.get(playerIndex);
                    playerIndex++;
                    Unit target = unit.getProgram().attack();
                    printBattleLog.printBattleLog(unit, target);
                    // если цель погибла и ещё не ходила, убираем её из очереди
                    if (target != null && !target.isAlive()) {
                        removeWaitingUnit(computerUnits, computerIndex, target);
                    }
                    playerMoves = false;
                } else {
                    Unit unit = computerUnits.get(computerIndex);
                    computerIndex++;
                    Unit target = unit.getProgram().attack();
                    printBattleLog.printBattleLog(unit, target);
                    if (target != null && !target.isAlive()) {
                        removeWaitingUnit(playerUnits, playerIndex, target);
                    }
                    playerMoves = true;
                }
            }
        }
    }

    // сортировка юнитов выбором
    public List<Unit> sortUnits (List<Unit> units) {
        for (int i = 0; i < units.size() - 1; i++) {
            int best = i;
            for (int j = i + 1; j < units.size(); j++) {
                if (units.get(j).getBaseAttack() > units.get(best).getBaseAttack())
                    best = j;
            }
            Unit tmp = units.get(i);
            units.set(i, units.get(best));
            units.set(best, tmp);
        }
        return units;
    }

    //если в армии есть хотя бы один живой юнит, возвращает новый список с живым юнитом
    public List<Unit> aliveArmyUnits (Army army) {
        boolean isAlive = false;
        List<Unit> aliveUnits = new ArrayList<>();

        List<Unit> armyUnits = army.getUnits();
        for (int i = 0; i < armyUnits.size(); i++) {
            if (armyUnits.get(i).isAlive())
                aliveUnits.add(armyUnits.get(i));
        }
        return aliveUnits;
    }

    // убирает из очереди юнита, который погиб и ещё не ходил
    public void removeWaitingUnit(List<Unit> units, int fromIndex, Unit target) {
        for (int i = fromIndex; i < units.size(); i++) {
            if (units.get(i) == target) {
                units.remove(i);
                return;
            }
        }
    }

    //если в армии есть хотя бы один живой юнит, возвращает true
    public boolean isArmyAlive (Army army) {
        boolean isAlive = false;

        List<Unit> armyUnits = army.getUnits();
        for (int i = 0; i < armyUnits.size(); i++) {
            if (armyUnits.get(i).isAlive())
                isAlive = true;
        }
        return isAlive;
    }
}