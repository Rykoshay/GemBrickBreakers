import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/** Account ng manlalaro. Nakapribado ang mga datos at may getters/setters (encapsulation). */
class Account {
    private final String username;
    private String passwordHash;
    private String displayName;
    private int highScore, bestLevel, gamesPlayed, bricksBroken;
    // ekonomiya ng laro: barya, hiyas, antas ng mga upgrade, at mga paddle na pag-aari
    private int coins, gems, owned = 1, equipped;
    private final int[] upgrades = new int[Upgrades.COUNT];
    private int endlessScore, endlessWave;   // pinakamataas na resulta sa Endless Mode
    private int hero;                        // napiling champion (0 Amihan, 1 Pirena, 2 Alena, 3 Danaya)

    Account(String username, String passwordHash, String displayName, int highScore, int bestLevel, int gamesPlayed, int bricksBroken) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.highScore = highScore;
        this.bestLevel = Math.max(1, bestLevel);
        this.gamesPlayed = gamesPlayed;
        this.bricksBroken = bricksBroken;
    }

    String getUsername() { return username; }
    String getPasswordHash() { return passwordHash; }
    String getDisplayName() { return displayName; }
    int getHighScore() { return highScore; }
    int getBestLevel() { return bestLevel; }
    int getGamesPlayed() { return gamesPlayed; }
    int getBricksBroken() { return bricksBroken; }

    int getHero() { return hero; }
    void setHero(int h) { hero = Math.max(0, Math.min(3, h)); }
    int getEndlessScore() { return endlessScore; }
    int getEndlessWave() { return endlessWave; }

    /** Itinatala ang pinakamataas na score at wave sa Endless Mode. */
    void recordEndless(int score, int wave) {
        endlessScore = Math.max(endlessScore, score);
        endlessWave = Math.max(endlessWave, wave);
    }

    int getCoins() { return coins; }
    int getGems() { return gems; }
    void addCoins(int n) { coins = Math.max(0, coins + n); }
    void addGems(int n) { gems = Math.max(0, gems + n); }
    int getUpgrade(int i) { return upgrades[i]; }
    void setUpgrade(int i, int level) { upgrades[i] = level; }
    boolean owns(int bit) { return (owned & (1 << bit)) != 0; }
    /** Si Amihan (0) ay libre; ang iba ay kailangang i-unlock gamit ang hiyas. */
    boolean ownsHero(int hero) { return hero == 0 || owns(hero); }
    void own(int paddle) { owned |= 1 << paddle; }
    int getEquipped() { return equipped; }
    void setEquipped(int p) { equipped = p; }

    void setPasswordHash(String h) { this.passwordHash = h; }
    void setDisplayName(String n) { this.displayName = n; }
    void setHighScore(int s) { this.highScore = Math.max(this.highScore, s); }
    void setBestLevel(int l) { this.bestLevel = Math.max(this.bestLevel, Math.min(Config.TOTAL_LEVELS, l)); }
    void addGame() { gamesPlayed++; }
    void addBricks(int n) { bricksBroken += Math.max(0, n); }

    /** Isang linya sa file: username;hash;display;high;best;games;bricks */
    String toLine() {
        StringBuilder up = new StringBuilder();
        for (int i = 0; i < upgrades.length; i++) up.append(i == 0 ? "" : ",").append(upgrades[i]);
        return username + ";" + passwordHash + ";" + displayName + ";" + highScore + ";" + bestLevel + ";" + gamesPlayed + ";" + bricksBroken
                + ";" + coins + ";" + gems + ";" + up + ";" + owned + ";" + equipped + ";" + endlessScore + ";" + endlessWave + ";" + hero;
    }

    static Account fromLine(String line) {
        try {
            String[] p = line.split(";", -1);
            if (p.length < 7) return null;
            Account acc = new Account(p[0], p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5]), Integer.parseInt(p[6]));
            if (p.length >= 12) { // mga bagong datos (shop at upgrade); ang lumang file ay may 7 field lang
                acc.coins = Integer.parseInt(p[7]);
                acc.gems = Integer.parseInt(p[8]);
                String[] up = p[9].split(",");
                for (int i = 0; i < up.length && i < acc.upgrades.length; i++) acc.upgrades[i] = Integer.parseInt(up[i]);
                acc.owned = Integer.parseInt(p[10]) | 1;
                acc.equipped = Integer.parseInt(p[11]);
            }
            if (p.length >= 14) { // Endless Mode (mga lumang file ay wala nito)
                acc.endlessScore = Integer.parseInt(p[12]);
                acc.endlessWave = Integer.parseInt(p[13]);
            }
            if (p.length >= 15) acc.setHero(Integer.parseInt(p[14]));
            return acc;
        } catch (NumberFormatException ex) {
            return null; // sirang linya, laktawan
        }
    }
}

/**
 * Nagpapatakbo ng CRUD ng account: Create (register), Read (profile), Update (edit), Delete,
 * at Login/Logout. Naka-save sa text file kaya nananatili kahit isara ang laro.
 * Ang mga method ay nagbabalik ng error message (String) o null kapag matagumpay.
 */
class AccountManager {
    private final ArrayList<Account> accounts = new ArrayList<>();
    private final Path file;
    private Account current;
    private boolean guest;      // True kung naglalaro bilang bisita (hindi sine-save)

    AccountManager(String fileName) {
        this.file = Paths.get(fileName);
        load();
    }

    Account getCurrent() { return current; }

    boolean isGuest() { return guest && current != null; }

    /** GUEST: pansamantalang account na nasa memory lang; hindi isinusulat sa file. */
    void loginGuest() {
        current = new Account("guest", "", "Guest", 0, 1, 0, 0);
        guest = true;
    }

    /** CREATE: gumawa ng bagong account. */
    String register(String username, String password, String confirm, String displayName) {
        String err = validateUsername(username);
        if (err != null) return err;
        if (find(username) != null) return "That username is already taken.";
        err = validatePassword(password);
        if (err != null) return err;
        if (!password.equals(confirm)) return "The passwords do not match.";
        err = validateDisplayName(displayName);
        if (err != null) return err;
        accounts.add(new Account(username, hash(password), displayName, 0, 1, 0, 0));
        return save() ? null : "Account created, but it could not be saved to disk.";
    }

    /** LOGIN */
    String login(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) return "Please enter your username and password.";
        Account a = find(username);
        if (a == null || !a.getPasswordHash().equals(hash(password))) return "Wrong username or password.";
        current = a;
        guest = false;
        return null;
    }

    /** LOGOUT */
    void logout() {
        current = null;
        guest = false;
    }

    /** UPDATE: baguhin ang pangalan at (opsyonal) ang password. */
    String update(String newDisplayName, String newPassword) {
        if (current == null) return "You are not logged in.";
        if (guest) return "Guest accounts cannot be edited. Create an account to save your progress.";
        String err = validateDisplayName(newDisplayName);
        if (err != null) return err;
        if (!newPassword.isEmpty()) {
            err = validatePassword(newPassword);
            if (err != null) return err;
            current.setPasswordHash(hash(newPassword));
        }
        current.setDisplayName(newDisplayName);
        return save() ? null : "Changes made, but they could not be saved to disk.";
    }

    /** DELETE: burahin ang kasalukuyang account (kailangan ang password). */
    String deleteCurrent(String password) {
        if (current == null) return "You are not logged in.";
        if (guest) return "Guest accounts cannot be deleted.";
        if (!current.getPasswordHash().equals(hash(password))) return "Wrong password. The account was not deleted.";
        accounts.remove(current);
        current = null;
        return save() ? null : "Account removed, but the file could not be updated.";
    }

    /** Nag-iipon ng pinakamataas na score ng lahat ng account (hindi kasama ang bisita). */
    ArrayList<Account> leaderboard(int limit) {
        return leaderboard(limit, false);
    }

    /** Kung endless=true, ayon sa score sa Endless Mode (mga may nalaro lang); kung hindi, ayon sa Story Mode. */
    ArrayList<Account> leaderboard(int limit, boolean endless) {
        ArrayList<Account> list = new ArrayList<>();
        for (Account acc : accounts) if (!endless || acc.getEndlessScore() > 0) list.add(acc);
        if (endless) list.sort((x, y) -> Integer.compare(y.getEndlessScore(), x.getEndlessScore()));
        else list.sort((x, y) -> Integer.compare(y.getHighScore(), x.getHighScore()));
        return new ArrayList<>(list.subList(0, Math.min(limit, list.size())));
    }

    /** Sine-save ang resulta ng Endless Mode (hindi ginagalaw ang progreso ng Story Mode). */
    void saveEndless(int score, int wave, int bricksDelta) {
        if (current == null) return;
        current.recordEndless(score, wave);
        current.addBricks(bricksDelta);
        if (!guest) save();
    }

    /** Sine-save ang mga pagbabago sa barya, hiyas, upgrade, at paddle (hindi kasama ang bisita). */
    void saveCurrent() {
        if (current != null && !guest) save();
    }

    void recordGameStart() {
        if (current != null) {
            current.addGame();
            if (!guest) save();
        }
    }

    /** Sine-save ang progreso: pinakamataas na score, pinakamataas na level, at bilang ng nasirang brick. */
    void saveProgress(int score, int levelReached, int bricksDelta) {
        if (current == null) return;
        current.setHighScore(score);
        current.setBestLevel(levelReached);
        current.addBricks(bricksDelta);
        if (!guest) save(); // ang bisita ay hindi sine-save sa file
    }

    private Account find(String username) {
        for (Account a : accounts) if (a.getUsername().equalsIgnoreCase(username)) return a;
        return null;
    }

    // ----- pag-validate ng input -----
    static String validateUsername(String u) {
        if (u == null || !u.matches("[A-Za-z0-9_]{3,12}")) return "Username must be 3-12 letters, numbers or underscores.";
        if (u.equalsIgnoreCase("guest")) return "That username is reserved.";
        return null;
    }

    static String validatePassword(String p) {
        if (p == null || p.length() < 4 || p.length() > 20) return "Password must be 4-20 characters long.";
        return null;
    }

    static String validateDisplayName(String n) {
        if (n == null || !n.matches("[A-Za-z0-9 _'-]{1,14}")) return "Sang'gre name must be 1-14 letters, numbers or spaces.";
        if (n.trim().isEmpty()) return "Sang'gre name cannot be empty.";
        return null;
    }

    static String hash(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(("gem-breakers:" + s).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception ex) {
            return Integer.toHexString(s.hashCode());
        }
    }

    // ----- file handling -----
    private void load() {
        try {
            if (!Files.exists(file)) return;
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String line : lines) {
                Account a = Account.fromLine(line);
                if (a != null) accounts.add(a);
            }
        } catch (Exception ex) {
            System.err.println("Could not read player file: " + ex.getMessage());
        }
    }

    private boolean save() {
        try {
            ArrayList<String> lines = new ArrayList<>();
            for (Account a : accounts) lines.add(a.toLine());
            Files.write(file, lines, StandardCharsets.UTF_8);
            return true;
        } catch (Exception ex) {
            System.err.println("Could not save player file: " + ex.getMessage());
            return false;
        }
    }
}
