package gametheory.repeated.strategies;

import gametheory.common.Action;
import gametheory.common.RoundResult;
import gametheory.repeated.Strategy;

import java.util.List;
import java.util.Random;

/**
 * 以牙還牙 - 寬容版（Tit for Tat - Generous）
 * 跟「以牙還牙」一樣，但當對手背叛時，不 100% 報復，而是留一點機率原諒對方、繼續合作，避免因誤會（雜訊）陷入無止境互咬。
 */
public class GenerousTitForTat implements Strategy {

    private final double forgiveChance;

    public GenerousTitForTat(double forgiveChance) {
        this.forgiveChance = forgiveChance;
    }

    @Override
    public String name() {
        return String.format("GenerousTFT(%.0f%%)", forgiveChance * 100);
    }

    @Override
    public Action nextMove(List<RoundResult> h, Random rng) {
        if (h.isEmpty()) return Action.COOPERATE;
        Action lastOpp = h.getLast().opponentMove();
        if (lastOpp == Action.DEFECT && rng.nextDouble() < forgiveChance) {
            return Action.COOPERATE;
        }
        return lastOpp;
    }
}
