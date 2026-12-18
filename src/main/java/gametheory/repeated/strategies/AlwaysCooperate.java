package gametheory.repeated.strategies;

import gametheory.common.Action;
import gametheory.common.RoundResult;
import gametheory.repeated.Strategy;

import java.util.List;
import java.util.Random;

/**
 * 永遠合作（Always Cooperate）
 * 不管對手怎麼出牌，永遠都選擇合作。
 */
public class AlwaysCooperate implements Strategy {
    @Override
    public String name() {
        return "AlwaysCooperate";
    }

    @Override
    public Action nextMove(List<RoundResult> h, Random rng) {
        return Action.COOPERATE;
    }
}
