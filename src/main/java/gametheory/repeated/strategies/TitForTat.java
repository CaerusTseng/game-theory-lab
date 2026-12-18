package gametheory.repeated.strategies;

import gametheory.common.Action;
import gametheory.common.RoundResult;
import gametheory.repeated.Strategy;

import java.util.List;
import java.util.Random;

/**
 * 以牙還牙（Tit for Tat）
 * 第一回合先合作，之後每一回合都完全複製對手上一回合的動作。
 */
public class TitForTat implements Strategy {
    @Override
    public String name() {
        return "TitForTat";
    }

    @Override
    public Action nextMove(List<RoundResult> h, Random rng) {
        if (h.isEmpty()) return Action.COOPERATE;
        return h.getLast().opponentMove();
    }
}
