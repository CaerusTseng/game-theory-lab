package gametheory.common;

//  報酬矩陣（R=3, T=5, P=1, S=0）
public record Payoff(int myScore, int opponentScore) {}