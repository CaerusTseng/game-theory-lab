package gametheory.repeated.strategies;

import gametheory.common.Action;
import gametheory.common.PayoffMatrix;
import gametheory.common.RoundResult;
import gametheory.repeated.Strategy;

import java.util.List;
import java.util.Random;

/**
 * 贏留輸變(Win Stay, Lose Shift)
 * 第一回合合作；
 * 之後只要上一回合拿到好分數（贏，如 $R=3$ 或 $T=5$）就維持原來的選擇，
 * 拿到爛分數（輸，如 $P=1$ 或 $S=0$）就換另一種選擇。
 */
public class WinStayLoseShift implements Strategy {
    @Override
    public String name() {
        return "WinStayLoseShift";
    }

    @Override
    public Action nextMove(List<RoundResult> h, Random rng) {
        if (h.isEmpty()) return Action.COOPERATE;
        RoundResult last = h.getLast();
        if (last.myScore() >= PayoffMatrix.R) {
            return last.myMove();
        }
        return last.myMove() == Action.COOPERATE ? Action.DEFECT : Action.COOPERATE;
    }
}
