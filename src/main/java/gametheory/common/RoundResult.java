package gametheory.common;

// 單回合紀錄(從「自己」的視角)
public record RoundResult(Action myMove, Action opponentMove, int myScore, int opponentScore) {}