package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        // Ваше решение
        Unit[][] matrix = new Unit[3][21];

        //i - номер столбца
        for (int i = 0; i < unitsByRow.size(); i++) {
            for (Unit unit : unitsByRow.get(i)) {
                if (!unit.isAlive()) {
                    continue;
                }
                int y = unit.getyCoordinate();
                matrix[i][y] = unit;
            }
        }

        List<Unit> targets = new ArrayList<>();

        //для определения, с какой стороны матрицы проверять, открыт ли юнит
        int[] order;
        if (isLeftArmyTarget) {
            order = new int[]{2, 1, 0};
        } else {
            order = new int[]{0, 1, 2};
        }

        for (int y = 0; y < matrix[0].length; y++) {
            for (int k = 0; k < order.length; k++) {
                int column = order[k];
                if (matrix[column][y] != null) {
                    targets.add(matrix[column][y]);
                    break;
                }
            }
        }

        return targets;
    }
}
