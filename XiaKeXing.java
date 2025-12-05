
import java.io.*;
import java.util.*;

// 玩家类（添加序列化支持）
class Player implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private int health;
    private int maxHealth;
    private int experience;
    private int level;
    private Map<String, Integer> skills; // 技能名称 -> 等级

    public Player(String name) {
        this.name = name;
        this.health = 100;
        this.maxHealth = 100;
        this.experience = 0;
        this.level = 1;
        this.skills = new HashMap<>();
        // 初始技能
        skills.put("基础剑法", 1);
        skills.put("内功心法", 1);
    }

    // 练习技能
    public void practiceSkill(String skillName) {
        if (skills.containsKey(skillName)) {
            int currentLevel = skills.get(skillName);
            // 练习有50%几率提升技能
            Random rand = new Random();
            if (rand.nextInt(100) < 50) {
                skills.put(skillName, currentLevel + 1);
                System.out.println("恭喜！你的" + skillName + "提升到了" + (currentLevel + 1) + "级！");
            } else {
                System.out.println("练习" + skillName + "但未获得明显提升，继续努力！");
            }
        } else {
            // 学习新技能
            skills.put(skillName, 1);
            System.out.println("恭喜！你学会了新技能：" + skillName + "！");
        }
    }

    // 攻击NPC
    public int attack(NPC npc, String skillName) {
        if (!skills.containsKey(skillName)) {
            System.out.println("你尚未掌握" + skillName + "！");
            return 0;
        }

        Random rand = new Random();
        int skillLevel = skills.get(skillName);

        // 基础伤害 + 技能等级加成 + 随机波动
        int baseDamage = 10 + level * 2;
        int skillBonus = skillLevel * 3;
        int randomFactor = rand.nextInt(10) - 3; // -3到+6的随机波动
        int totalDamage = baseDamage + skillBonus + randomFactor;

        // 确保伤害至少为1
        totalDamage = Math.max(1, totalDamage);

        System.out.println(name + "使用" + skillName + "(" + skillLevel + "级)对" +
                npc.getName() + "造成" + totalDamage + "点伤害！");

        return totalDamage;
    }

    // 被攻击
    public void takeDamage(int damage) {
        this.health -= damage;
        if (this.health < 0) {
            this.health = 0;
        }
        System.out.println(name + "受到" + damage + "点伤害，剩余生命值：" + health + "/" + maxHealth);
    }

    // 检查是否升级
    public void checkLevelUp() {
        int requiredExp = level * 100;
        if (experience >= requiredExp) {
            level++;
            maxHealth += 20;
            health = maxHealth; // 升级后恢复全部生命值
            experience -= requiredExp;
            System.out.println("恭喜！你升到了" + level + "级！生命值上限增加到" + maxHealth + "！");
        }
    }

    // 获取技能列表
    public List<String> getSkills() {
        return new ArrayList<>(skills.keySet());
    }

    // 获取技能等级
    public int getSkillLevel(String skillName) {
        return skills.getOrDefault(skillName, 0);
    }

    // 添加经验值
    public void addExperience(int exp) {
        this.experience += exp;
        System.out.println("获得" + exp + "点经验值！");
        checkLevelUp();
    }

    // 恢复生命值
    public void heal(int amount) {
        this.health = Math.min(this.health + amount, this.maxHealth);
        System.out.println("恢复" + amount + "点生命值，当前生命值：" + health + "/" + maxHealth);
    }

    // 完全恢复
    public void fullHeal() {
        this.health = this.maxHealth;
        System.out.println("生命值已完全恢复！");
    }

    // Getters
    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public int getExperience() { return experience; }
    public int getLevel() { return level; }
    public boolean isAlive() { return health > 0; }

    // 显示状态信息
    public void displayStatus() {
        System.out.println("\n========== 侠客状态 ==========");
        System.out.println("姓名：" + name);
        System.out.println("等级：" + level);
        System.out.println("生命值：" + health + "/" + maxHealth);
        System.out.println("经验值：" + experience + "/" + (level * 100));

        System.out.println("\n技能：");
        List<String> skillsList = getSkills();
        for (String skill : skillsList) {
            System.out.println("- " + skill + ": 等级 " + getSkillLevel(skill));
        }
    }
}

// NPC类（不需要序列化，因为每次重新生成）
class NPC {
    private String name;
    private int health;
    private int maxHealth;
    private int minDamage;
    private int maxDamage;
    private int experienceReward;

    public NPC(String name, int health, int minDamage, int maxDamage, int experienceReward) {
        this.name = name;
        this.health = health;
        this.maxHealth = health;
        this.minDamage = minDamage;
        this.maxDamage = maxDamage;
        this.experienceReward = experienceReward;
    }

    // 攻击玩家
    public int attack(Player player) {
        Random rand = new Random();
        int damage = minDamage + rand.nextInt(maxDamage - minDamage + 1);
        System.out.println(name + "对" + player.getName() + "造成" + damage + "点伤害！");
        return damage;
    }

    // 被攻击
    public void takeDamage(int damage) {
        this.health -= damage;
        if (this.health < 0) {
            this.health = 0;
        }
        System.out.println(name + "受到" + damage + "点伤害，剩余生命值：" + health + "/" + maxHealth);
    }

    // Getters
    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public int getExperienceReward() { return experienceReward; }
    public boolean isAlive() { return health > 0; }
}

// 游戏存档管理类
class GameSaveManager {
    private static final String SAVE_FILE = "xiakexing_save.dat";

    // 保存游戏
    public static boolean saveGame(Player player) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(player);
            System.out.println("游戏已保存！");
            return true;
        } catch (IOException e) {
            System.out.println("保存游戏失败: " + e.getMessage());
            return false;
        }
    }

    // 加载游戏
    public static Player loadGame() {
        File saveFile = new File(SAVE_FILE);
        if (!saveFile.exists()) {
            System.out.println("未找到存档文件，开始新游戏。");
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
            Player player = (Player) ois.readObject();
            System.out.println("游戏存档已加载！");
            return player;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("加载存档失败: " + e.getMessage());
            System.out.println("将开始新游戏。");
            return null;
        }
    }

    // 检查存档是否存在
    public static boolean saveExists() {
        return new File(SAVE_FILE).exists();
    }

    // 删除存档
    public static boolean deleteSave() {
        File saveFile = new File(SAVE_FILE);
        if (saveFile.exists()) {
            boolean deleted = saveFile.delete();
            if (deleted) {
                System.out.println("存档已删除！");
            }
            return deleted;
        }
        return false;
    }
}

// 游戏主类
public class XiaKeXing {
    private Player player;
    private Scanner scanner;
    private Random random;

    // 可学习的技能列表
    private List<String> availableSkills = Arrays.asList(
            "基础剑法", "内功心法", "轻功身法", "点穴手法",
            "暗器技巧", "拳法", "刀法", "剑法高级招式"
    );

    // NPC列表
    private List<NPC> npcList;

    public XiaKeXing() {
        scanner = new Scanner(System.in);
        random = new Random();

        // 初始化NPC
        npcList = new ArrayList<>();
        npcList.add(new NPC("山贼", 50, 5, 10, 30));
        npcList.add(new NPC("强盗头目", 80, 10, 15, 60));
        npcList.add(new NPC("武林高手", 120, 15, 25, 100));
        npcList.add(new NPC("魔教弟子", 100, 12, 20, 80));
        npcList.add(new NPC("武林盟主", 200, 20, 35, 200));
    }

    // 开始游戏
    public void start() {
        System.out.println("========== 侠客行 ==========");
        System.out.println("欢迎来到武侠世界！");

        // 尝试加载存档
        if (GameSaveManager.saveExists()) {
            System.out.println("检测到存档文件！");
            System.out.println("1. 加载存档");
            System.out.println("2. 新游戏");
            System.out.println("3. 删除存档");
            System.out.print("请选择：");

            int choice = getPlayerChoice(1, 3);

            switch (choice) {
                case 1:
                    player = GameSaveManager.loadGame();
                    if (player == null) {
                        createNewPlayer();
                    } else {
                        System.out.println("欢迎回来，" + player.getName() + "！");
                    }
                    break;
                case 2:
                    createNewPlayer();
                    break;
                case 3:
                    GameSaveManager.deleteSave();
                    createNewPlayer();
                    break;
            }
        } else {
            createNewPlayer();
        }

        // 主游戏循环
        boolean playing = true;
        while (playing && player.isAlive()) {
            displayMainMenu();
            int choice = getPlayerChoice(1, 5);

            switch (choice) {
                case 1:
                    practiceSkills();
                    GameSaveManager.saveGame(player); // 自动保存
                    break;
                case 2:
                    battleNPC();
                    GameSaveManager.saveGame(player); // 自动保存
                    break;
                case 3:
                    player.fullHeal();
                    GameSaveManager.saveGame(player); // 自动保存
                    break;
                case 4:
                    checkStatus();
                    break;
                case 5:
                    System.out.println("感谢游玩侠客行，后会有期！");
                    GameSaveManager.saveGame(player); // 退出前自动保存
                    playing = false;
                    break;
            }
        }

        if (!player.isAlive()) {
            System.out.println("很遗憾，你已战败。江湖险恶，请重新开始！");
            System.out.println("是否删除存档？(1.是 2.否)");
            int deleteChoice = getPlayerChoice(1, 2);
            if (deleteChoice == 1) {
                GameSaveManager.deleteSave();
            }
        }
    }

    // 创建新玩家
    private void createNewPlayer() {
        System.out.print("请输入你的侠客名称：");
        String playerName = scanner.nextLine();

        player = new Player(playerName);
        System.out.println("侠客" + playerName + "已创建，开始你的江湖之旅吧！");

        // 初始保存
        GameSaveManager.saveGame(player);
    }

    // 显示主菜单
    private void displayMainMenu() {
        System.out.println("\n========== 主菜单 ==========");
        System.out.println("1. 练习技能");
        System.out.println("2. 与NPC过招");
        System.out.println("3. 恢复生命值");
        System.out.println("4. 查看状态");
        System.out.println("5. 保存并退出游戏");
        System.out.print("请选择：");
    }

    // 练习技能
    private void practiceSkills() {
        System.out.println("\n========== 练习技能 ==========");
        System.out.println("当前技能：");
        List<String> playerSkills = player.getSkills();
        for (int i = 0; i < playerSkills.size(); i++) {
            String skill = playerSkills.get(i);
            System.out.println((i+1) + ". " + skill + " (等级：" + player.getSkillLevel(skill) + ")");
        }

        System.out.println("\n可学习的新技能：");
        List<String> learnableSkills = new ArrayList<>();
        for (String skill : availableSkills) {
            if (!playerSkills.contains(skill)) {
                learnableSkills.add(skill);
            }
        }

        for (int i = 0; i < learnableSkills.size(); i++) {
            System.out.println((i+1+playerSkills.size()) + ". " + learnableSkills.get(i) + " (未学习)");
        }

        System.out.println((playerSkills.size() + learnableSkills.size() + 1) + ". 返回主菜单");
        System.out.print("请选择要练习的技能：");

        int choice = getPlayerChoice(1, playerSkills.size() + learnableSkills.size() + 1);

        if (choice <= playerSkills.size()) {
            // 练习已有技能
            String skillToPractice = playerSkills.get(choice - 1);
            player.practiceSkill(skillToPractice);
        } else if (choice <= playerSkills.size() + learnableSkills.size()) {
            // 学习新技能
            int skillIndex = choice - playerSkills.size() - 1;
            String skillToLearn = learnableSkills.get(skillIndex);
            player.practiceSkill(skillToLearn);
        }
        // 否则返回主菜单
    }

    // 与NPC战斗
    private void battleNPC() {
        System.out.println("\n========== 选择对手 ==========");
        for (int i = 0; i < npcList.size(); i++) {
            NPC npc = npcList.get(i);
            System.out.println((i+1) + ". " + npc.getName() +
                    " (生命值：" + npc.getMaxHealth() +
                    "，经验奖励：" + npc.getExperienceReward() + ")");
        }
        System.out.println((npcList.size() + 1) + ". 返回主菜单");
        System.out.print("请选择对手：");

        int choice = getPlayerChoice(1, npcList.size() + 1);

        if (choice <= npcList.size()) {
            NPC selectedNPC = npcList.get(choice - 1);
            startBattle(selectedNPC);
        }
    }

    // 开始战斗
    private void startBattle(NPC npc) {
        System.out.println("\n========== 战斗开始 ==========");
        System.out.println(player.getName() + " vs " + npc.getName());

        // 创建NPC副本（确保每次战斗NPC都是满血）
        NPC battleNPC = new NPC(npc.getName(), npc.getMaxHealth(),
                npc.getMaxHealth()/10, npc.getMaxHealth()/5,
                npc.getExperienceReward());

        // 战斗循环
        while (player.isAlive() && battleNPC.isAlive()) {
            displayBattleStatus(player, battleNPC);

            // 玩家回合
            System.out.println("\n--- 你的回合 ---");
            List<String> playerSkills = player.getSkills();
            System.out.println("可使用的技能：");
            for (int i = 0; i < playerSkills.size(); i++) {
                System.out.println((i+1) + ". " + playerSkills.get(i) +
                        " (等级：" + player.getSkillLevel(playerSkills.get(i)) + ")");
            }
            System.out.print("选择技能：");

            int skillChoice = getPlayerChoice(1, playerSkills.size());
            String selectedSkill = playerSkills.get(skillChoice - 1);

            int playerDamage = player.attack(battleNPC, selectedSkill);
            battleNPC.takeDamage(playerDamage);

            if (!battleNPC.isAlive()) {
                System.out.println("\n胜利！你击败了" + battleNPC.getName() + "！");
                player.addExperience(battleNPC.getExperienceReward());

                // 战斗结束后有30%几率恢复生命值
                if (random.nextInt(100) < 30) {
                    int healAmount = 10 + player.getLevel() * 2;
                    player.heal(healAmount);
                }
                break;
            }

            // NPC回合
            System.out.println("\n--- " + battleNPC.getName() + "的回合 ---");
            int npcDamage = battleNPC.attack(player);
            player.takeDamage(npcDamage);

            if (!player.isAlive()) {
                System.out.println("\n你被" + battleNPC.getName() + "击败了！");
                break;
            }
        }

        System.out.println("战斗结束！");
    }

    // 显示战斗状态
    private void displayBattleStatus(Player player, NPC npc) {
        System.out.println("\n====================");
        System.out.println(player.getName() + ": " + player.getHealth() + "/" + player.getMaxHealth() + " HP");
        System.out.println(npc.getName() + ": " + npc.getHealth() + "/" + npc.getMaxHealth() + " HP");
        System.out.println("====================");
    }

    // 查看状态
    private void checkStatus() {
        player.displayStatus();
    }

    // 获取玩家选择（带验证）
    private int getPlayerChoice(int min, int max) {
        int choice = -1;
        while (choice < min || choice > max) {
            try {
                String input = scanner.nextLine();
                choice = Integer.parseInt(input);
                if (choice < min || choice > max) {
                    System.out.print("请输入" + min + "到" + max + "之间的数字：");
                }
            } catch (NumberFormatException e) {
                System.out.print("请输入有效的数字：");
            }
        }
        return choice;
    }

    // 主方法
    public static void main(String[] args) {
        XiaKeXing game = new XiaKeXing();
        game.start();
    }
}