package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {

        float[][] matrix = sortMatrix(calculateRelations(unitList));

        float[][] units = new float [unitList.size()][2];
        int remainPoints = maxPoints;

        for (int i = 0; i < matrix.length; i++)
        {
            Unit unit = unitList.get((int) matrix[i][2]);
            int cost = unit.getCost();
            int count = 0;

            for (int j = 0; j < 11; j++) {
                if (remainPoints >= cost && count < 11) {
                    count++;
                    remainPoints -= cost;
                }
                if (remainPoints < cost || count >= 11) {
                    break;
                }
            }

            units[i][0] = matrix[i][2]; // номер типа
            units[i][1] = count;       // сколько юнитов этого типа
        }

        // сборка армии: новые юниты по шаблонам, слева на поле
        List<Unit> armyUnits = new ArrayList<>();
        int x = 0;
        int y = 0;

        for (int i = 0; i < units.length; i++) {
            int unitIndex = (int) units[i][0];
            int count = (int) units[i][1];
            Unit template = unitList.get(unitIndex);

            for (int j = 1; j <= count; j++) {
                Unit newUnit = new Unit(
                        template.getUnitType() + " " + j,
                        template.getUnitType(),
                        template.getHealth(),
                        template.getBaseAttack(),
                        template.getCost(),
                        template.getAttackType(),
                        new HashMap<>(template.getAttackBonuses()),
                        new HashMap<>(template.getDefenceBonuses()),
                        x,
                        y
                );
                armyUnits.add(newUnit);

                y++;
                if (y > 20) {
                    y = 0;
                    x++;
                }
            }
        }

        Army army = new Army(armyUnits);
        army.setPoints(maxPoints - remainPoints);
        return army;
    }

    public float[][] calculateRelations (List<Unit> unitList) {
        float[][] matrix = new float [unitList.size()][3];

        // вычисление соотношений атаки к стоимости и здоровья к стоимости. запись в матрицу
        for (int i = 0; i < unitList.size(); i++) {
            Unit unit = unitList.get(i);
            int attac = unit.getBaseAttack();
            int health = unit.getHealth();
            int cost = unit.getCost();
            matrix[i][0] = (float) attac /cost;
            matrix[i][1] = (float) health / cost;
            matrix[i][2] = i; // изначальный номер юнита в unitList
        }

        return matrix;
    }

    // сортировка матрицы выбором, сначала атака/стоимость, затем здоровье/стоимость
    public float[][] sortMatrix (float[][] matrix) {
        for (int i = 0; i < matrix.length - 1; i++) {
            int best = i;
            for (int j = i + 1; j < matrix.length; j++) {
                if (matrix[j][0] > matrix[best][0]
                        || (matrix[j][0] == matrix[best][0] && matrix[j][1] > matrix[best][1])) {
                    best = j;
                }
            }
            float[] tmp = matrix[i];
            matrix[i] = matrix[best];
            matrix[best] = tmp;
        }

        return matrix;
    }
}