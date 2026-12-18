# 賽局理論 Java 實驗室（Game Theory Lab）

本專案使用純 Java（JDK 21，無需 Spring Boot 或外部相依套件）實作與模擬賽局理論中的經典模型。

---

## 一、專案目錄結構（Package 分類）

```text
src/main/java/
└── gametheory/
    ├── common/                 # 共用工具（之後可抽離 Action、PayoffMatrix 等）
    ├── repeated/               # 1. 重複賽局（目前實作所在）
    ├── staticgames/            # 2. 單次同時賽局（基礎矩陣類）
    ├── evolutionary/           # 3. 演化與空間賽局（生態與網格）
    ├── sequential/             # 4. 動態 / 序列賽局（賽局樹、輪流出牌）
    ├── cooperative/            # 5. 合作賽局（組隊與公平分贓）
    └── mechanism/              # 6. 機制設計與拍賣（反向設計規則）
```

### 各 Package 說明

1. **`gametheory.repeated`（重複賽局）**
   * **定位**：沒有明確終點、彼此未來還要見面的長期互動。
   * **放置內容**：`PrisonersDilemmaSimulator.java`（檔案最上方加上 `package gametheory.repeated;`）。
   * **未來可玩**：折現因子驗證、雜訊壓力測試、`TitForTwoTats` 或自訂策略錦標賽。

2. **`gametheory.staticgames`（單次同時賽局）**
   * **定位**：大家同時亮牌、只玩一次的報酬矩陣模型。
   * **未來可玩**：獵鹿博弈（Stag Hunt）、膽小鬼博弈（Chicken Game）、配對硬幣（Matching Pennies）。

3. **`gametheory.evolutionary`（演化與空間賽局）**
   * **定位**：模擬整個族群的優勝劣敗與地理擴散。
   * **未來可玩**：空間囚徒困境（Spatial PD，N x N 二維網格）、基因演算法演化策略。

4. **`gametheory.sequential`（動態 / 序列賽局）**
   * **定位**：像下棋一樣有先後順序，用「賽局樹」與逆向歸納法求解。
   * **未來可玩**：最後通牒賽局（Ultimatum Game）、海盜分金（Pirate Game）。

5. **`gametheory.cooperative`（合作賽局）**
   * **定位**：研究大家組隊賺到錢之後，怎麼「分贓」才不會有人退隊。
   * **未來可玩**：夏普利值（Shapley Value）計算機。

6. **`gametheory.mechanism`（機制設計、拍賣與網路悖論）**
   * **定位**：反向設計規則，逼大家說真話或避免系統塞車。
   * **未來可玩**：維克里拍賣（Vickrey Auction）、布雷斯悖論（Braess's Paradox）。

7. **`gametheory.common`（共用模組）**
   * 目前可先空著，等不同套件都出現重複的 `Action`、`PayoffMatrix` 或排行榜列印工具時再抽出來共用。

---

## 二、賽局理論分類地圖

| 分類維度 | 兩大分支 | 簡單差別 | 目前實驗位置 |
| :--- | :--- | :--- | :--- |
| **能不能結盟** | 非合作賽局 vs. 合作賽局 | 能不能簽具約束力的合約 | 囚徒困境屬於**非合作** |
| **出牌順序** | 同時賽局 vs. 動態（序列）賽局 | 一起亮牌（矩陣）vs. 輪流出手（賽局樹） | **同時出牌** |
| **資訊透明嗎** | 完全資訊 vs. 不完全資訊 | 知不知道對手的底牌與分數表 | **完全資訊** |
| **總分固不固定** | 零和賽局 vs. 非零和賽局 | 你贏我輸 vs. 可雙贏或雙輸 | 囚徒困境屬於**非零和** |
| **玩幾次** | 單次賽局 vs. 重複賽局 | 一鎚子買賣 vs. 未來還要見面 | **重複賽局** |

---

## 三、核心模型：囚徒困境與納許均衡

### 1. 標準報酬矩陣

| A \ B | **B 合作** | **B 背叛** |
| :--- | :--- | :--- |
| **A 合作** | (R=3, R=3) | (S=0, T=5) |
| **A 背叛** | (T=5, S=0) | **(P=1, P=1)** |

* **納許均衡（Nash Equilibrium）**：在對手策略不變的前提下，任何一方單方面改變選擇都只會讓自己更糟。在單次賽局中，無論對方怎麼選，「背叛」都是優勢策略，因此 `(背叛, 背叛)` 是最穩定的結果。

### 2. 重複囚徒困境與折現因子（$\delta$）

引入折現因子 $\delta \in (0, 1)$ 代表對未來利益的重視程度。當對手採用「冷酷觸發（Grim Trigger）」策略時，合作成為納許均衡的門檻為：

$$\delta \ge \frac{T - R}{T - P}$$

代入標準分數（$R=3, T=5, P=1, S=0$）：

$$\delta \ge \frac{5 - 3}{5 - 1} = 0.5$$

* 當 $\delta < 0.5$：短期背叛較划算。
* 當 $\delta = 0.5$：合作與偷背叛一次的折現總分打平（交叉點）。
* 當 $\delta > 0.5$：長期維持合作才是最佳解。

---

## 四、`PrisonersDilemmaSimulator` 內建實驗說明

1. **實驗 1：驗證折現因子 $\delta$ 門檻**
   * 掃描 $\delta = 0.1 \sim 0.9$，驗證在 `GrimTrigger` 對決下，`0.5` 正好是合作與背叛總分的交叉點。
2. **實驗 2：循環錦標賽（無雜訊 vs. 5% 雜訊）**
   * 比較 `AlwaysCooperate`、`AlwaysDefect`、`TitForTat`、`GenerousTitForTat`、`GrimTrigger`、`WinStayLoseShift` 的表現，觀察誤會/雜訊如何讓純報復型策略陷入死結。
3. **實驗 3：演化模擬（Replicator Dynamics）**
   * 模擬 50 代族群適應度消長，觀察哪些策略能在長期競爭中存活下來。

---