package gametheory.repeated.strategies;

import gametheory.common.Action;
import gametheory.common.RoundResult;
import gametheory.repeated.Strategy;

import java.util.List;
import java.util.Random;

/**
 * 冷酷觸發(Grim Trigger)
 * 一開始合作，但只要對手背叛過一次，之後就永遠背叛，絕不原諒。
 */
public class GrimTrigger implements Strategy {
    @Override
    public String name() {
        return "GrimTrigger";
    }

    @Override
    public Action nextMove(List<RoundResult> h, Random rng) {
        boolean betrayed = h.stream().anyMatch(r -> r.opponentMove() == Action.DEFECT);
        return  betrayed ? Action.DEFECT : Action.COOPERATE;
    }
}
