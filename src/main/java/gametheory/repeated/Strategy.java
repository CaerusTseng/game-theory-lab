package gametheory.repeated;

import gametheory.common.Action;
import gametheory.common.RoundResult;

import java.util.List;
import java.util.Random;

public interface Strategy {
    String name();
    Action nextMove(List<RoundResult> myHistory, Random rng);
}