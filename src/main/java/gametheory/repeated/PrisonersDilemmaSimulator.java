package gametheory.repeated;

import gametheory.common.Action;
import gametheory.common.Payoff;
import gametheory.common.PayoffMatrix;
import gametheory.common.RoundResult;
import gametheory.repeated.strategies.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * 重複囚徒困境（Iterated Prisoner's Dilemma）模擬器
 * 包含三個核心實驗：折現因子 δ 門檻驗證、循環錦標賽、以及族群演化模擬。
 */
public class PrisonersDilemmaSimulator {

    /** 單場對戰的最終結果（A 的總分與 B 的總分） */
    public record MatchResult(double scoreA, double scoreB) {}

    /**
     * 執行單場「策略 A vs 策略 B」的重複對戰
     *
     * @param a         策略 A
     * @param b         策略 B
     * @param rounds    對戰總回合數
     * @param delta     折現因子 (0 < delta <= 1)；設為 1.0 代表未來與現在一樣重要（直接加總原始分數）
     * @param noiseRate 雜訊/誤會機率 (0.0 ~ 1.0)，模擬「想合作卻不小心手滑變背叛」的溝通失誤
     * @param rng       亂數產生器（固定 seed 可讓實驗結果重現）
     * @return          A 與 B 各自累計的（折現後）總分
     */
    public static MatchResult playMatch(Strategy a, Strategy b, int rounds, double delta, double noiseRate, Random rng) {
        // 分別記錄「A 視角」與「B 視角」的歷史對戰紀錄
        List<RoundResult> histA = new ArrayList<>(rounds);
        List<RoundResult> histB = new ArrayList<>(rounds);

        double totalA = 0.0, totalB = 0.0;
        // 當前這一回合的分數權重（第 0 回合 = 1.0，第 1 回合 = delta，第 2 回合 = delta^2 ...）
        double weight = 1.0;

        for (int t = 0; t < rounds; t++) {
            // 1. 讓雙方根據各自的歷史紀錄決定這一回合要出什麼牌，並套用雜訊
            Action moveA = applyNoise(a.nextMove(histA, rng), noiseRate, rng);
            Action moveB = applyNoise(b.nextMove(histB, rng), noiseRate, rng);

            // 2. 查報酬矩陣，算出這回合雙方各得幾分
            Payoff p = PayoffMatrix.evaluate(moveA, moveB);

            // 3. 把分數乘上折現權重後累加進總分
            totalA += p.myScore() * weight;
            totalB += p.opponentScore() * weight;

            // 4. 寫入雙方的歷史紀錄（注意 B 視角要把「自己」跟「對手」對調）
            histA.add(new RoundResult(moveA, moveB, p.myScore(), p.opponentScore()));
            histB.add(new RoundResult(moveB, moveA, p.opponentScore(), p.myScore()));

            // 5. 下一回合的權重再乘上一次 delta（模擬越遠的未來，價值越低）
            weight *= delta;
        }
        return new MatchResult(totalA, totalB);
    }

    /**
     * 雜訊模擬：如果隨機數小於 noiseRate，就把原本的動作反轉（合作 ↔ 背叛）
     */
    private static Action applyNoise(Action intended, double noiseRate, Random rng) {
        if (noiseRate > 0 && rng.nextDouble() < noiseRate) {
            return intended == Action.COOPERATE ? Action.DEFECT : Action.COOPERATE;
        }
        return intended;
    }

    // --- 實驗 1：驗證折現因子 δ 門檻 ---
    static void runDiscountFactorExperiment() {
        System.out.println("=== 實驗 1：驗證折現因子 δ 門檻（對手：GrimTrigger）===");
        System.out.printf("%-8s | %-12s | %-12s | %s%n", "delta", "永遠合作總分", "偷背叛總分", "哪個划算？");
        System.out.println("----------------------------------------------------------");

        Strategy coop = new AlwaysCooperate(); // 對照組 A：從頭到尾老實合作
        Strategy defect = new AlwaysDefect();  // 對照組 B：一開始就偷背叛
        Strategy grim = new GrimTrigger();     // 對手：只要被背叛一次就永遠報復
        Random rng = new Random(42);
        int rounds = 200; // 跑 200 回合，數值上已非常逼近無窮等比級數

        // 讓 delta 從 0.1 一路掃描到 0.9（每次 +0.1）
        for (double delta = 0.1; delta <= 0.91; delta += 0.1) {
            // 計算在這個 delta 下，「永遠合作」與「偷背叛」對上 GrimTrigger 的折現總分
            double coopScore = playMatch(coop, grim, rounds, delta, 0.0, rng).scoreA();
            double defectScore = playMatch(defect, grim, rounds, delta, 0.0, rng).scoreA();

            // 判斷誰划算（浮點數誤差 < 0.01 就視為打平交叉點）
            String winner = Math.abs(coopScore - defectScore) < 0.01 ? "剛好平手 (交叉點!)"
                    : (coopScore > defectScore ? "合作划算 ✓" : "背叛划算 ✗");
            System.out.printf("%-8.1f | %-12.2f | %-12.2f | %s%n", delta, coopScore, defectScore, winner);
        }
        System.out.println();
    }

    // --- 實驗 2：循環錦標賽（Round-Robin Tournament） ---
    static void runTournament(List<Strategy> strategies, int rounds, double noiseRate, String title) {
        System.out.printf("=== %s（雜訊率: %.0f%%）===%n", title, noiseRate * 100);
        Random rng = new Random(123);
        int n = strategies.size();
        double[] scores = new double[n]; // 記錄每個策略的累計總分

        // 雙層迴圈讓所有策略「兩兩對戰」（包含自己跟自己打）
        for (int i = 0; i < n; i++) {
            for (int j = i; j < n; j++) {
                // delta 設 1.0（不折現，直接比總分）
                MatchResult res = playMatch(strategies.get(i), strategies.get(j), rounds, 1.0, noiseRate, rng);
                scores[i] += res.scoreA();
                if (i != j) scores[j] += res.scoreB(); // 避免自己打自己時分數算兩次
            }
        }

        // 建立索引清單 [0, 1, 2, ...]，並依照總分「由高到低」排序
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < n; i++) order.add(i);
        order.sort((i, j) -> Double.compare(scores[j], scores[i]));

        // 印出排行榜
        int rank = 1;
        for (int idx : order) {
            System.out.printf("%d. %-22s 總分: %.0f%n", rank++, strategies.get(idx).name(), scores[idx]);
        }
        System.out.println();
    }

    // --- 實驗 3：演化模擬（Replicator Dynamics / 適者生存） ---
    static void runEvolutionSimulation(List<Strategy> strategies, int generations, int roundsPerMatch, double noiseRate) {
        System.out.printf("=== 實驗 3：演化模擬（%d 代，雜訊率: %.0f%%）===%n", generations, noiseRate * 100);
        Random rng = new Random(999);
        int n = strategies.size();

        // shares[i] 代表第 i 個策略目前在族群裡佔的比例，初始設定大家均等（例如 6 種策略各 16.7%）
        double[] shares = new double[n];
        Arrays.fill(shares, 1.0 / n);

        // 先預算好「策略 i 對戰策略 j 的每回合平均得分」矩陣，避免每一代重跑對戰
        double[][] avgPayoff = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                avgPayoff[i][j] = playMatch(strategies.get(i), strategies.get(j), roundsPerMatch, 1.0, noiseRate, rng).scoreA() / roundsPerMatch;
            }
        }

        // 開始演化世代迴圈
        for (int gen = 0; gen <= generations; gen++) {
            // 每 10 代（以及最後一代）印出一次各策略的族群佔比
            if (gen % 10 == 0 || gen == generations) {
                System.out.printf("Gen %2d | ", gen);
                for (int i = 0; i < n; i++) {
                    System.out.printf("%s: %5.1f%%  ", strategies.get(i).name(), shares[i] * 100);
                }
                System.out.println();
            }

            // 1. 計算每個策略在「當前族群組成」下的期望得分（適應度 Fitness）
            //    例如：族群裡老實人多，大壞蛋的 fitness 就會變很高；老實人死光後，大壞蛋就只能互咬
            double[] fitness = new double[n];
            double totalWeightedFitness = 0.0;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    fitness[i] += avgPayoff[i][j] * shares[j];
                }
                totalWeightedFitness += shares[i] * fitness[i];
            }

            // 2. 根據適應度更新下一代的族群比例（複製者方程式 Replicator Equation）
            //    得分高於平均的策略比例會增加，低於平均的會萎縮淘汰
            if (totalWeightedFitness > 0) {
                for (int i = 0; i < n; i++) {
                    shares[i] = (shares[i] * fitness[i]) / totalWeightedFitness;
                }
            }
        }
        System.out.println();
    }

    public static void main(String[] args) {
        // 實驗 1：驗證 δ = 0.5 交叉點
        runDiscountFactorExperiment();

        // 準備參賽策略名單
        List<Strategy> roster = List.of(
                new AlwaysCooperate(),
                new AlwaysDefect(),
                new TitForTat(),
                new GenerousTitForTat(0.10), // 10% 寬容率
                new GrimTrigger(),
                new WinStayLoseShift()
        );

        // 實驗 2：對照組（無雜訊 vs 5% 雜訊）
        runTournament(roster, 200, 0.00, "實驗 2A：循環錦標賽（無雜訊）");
        runTournament(roster, 200, 0.05, "實驗 2B：循環錦標賽（5% 雜訊）");

        // 實驗 3：跑 50 代演化模擬（每場 100 回合，2% 雜訊）
        runEvolutionSimulation(roster, 50, 100, 0.02);
    }
}