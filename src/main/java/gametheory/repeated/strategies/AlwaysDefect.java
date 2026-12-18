package gametheory.repeated.strategies;

import gametheory.common.Action;
import gametheory.common.RoundResult;
import gametheory.repeated.Strategy;

import java.util.List;
import java.util.Random;

/**
 * 永遠背叛（Always Defect）
 * 不管對手怎麼出牌，永遠都選擇背叛。
 */
public class AlwaysDefect implements Strategy {
    @Override
    public String name() {
        return "AlwaysDefect";
    }

    @Override
    public Action nextMove(List<RoundResult> h, Random rng) {
        return Action.DEFECT;
    }
}
