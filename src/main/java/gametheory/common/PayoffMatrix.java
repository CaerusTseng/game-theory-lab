package gametheory.common;

public class PayoffMatrix {
    // 報酬矩陣（R=3, T=5, P=1, S=0）
    public static final int S = 0; // 當冤大頭 Sucker
    public static final int P = 1; // 雙方背叛 Punishment
    public static final int R = 3; // 雙方合作 Reward
    public static final int T = 5; // 背叛誘惑 Temptation

    public static Payoff evaluate(Action a, Action b) {
        if (a == Action.COOPERATE && b == Action.COOPERATE) return new Payoff(R, R);
        if (a == Action.COOPERATE && b == Action.DEFECT) return new Payoff(S, T);
        if (a == Action.DEFECT && b == Action.COOPERATE) return new Payoff(T, S);
        return new Payoff(P, P);
    }
}
