import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.stream.Stream;

/** Tinatawag ng laro para magpatugtog ng sound effect. Ang bawat pangalan ay may sariling tunog. */
final class SoundManager {
    static void play(String name) {
        AudioEngine.play(name);
    }

    private SoundManager() {}
}

/** Sinisimulan ang audio engine (musika at sound effects). */
final class MusicPlayer {
    static void refreshAsync() {
        AudioEngine.start();
    }

    private MusicPlayer() {}
}

/**
 * Sariling audio mixer: isang SourceDataLine lang ang ginagamit at pinaghahalo rito ang background
 * song (paulit-ulit) at ang mga sound effect na sabay-sabay. Binabasa agad ang Settings kaya
 * puwedeng patayin o buksan ang musika at SFX kahit anong oras.
 */
final class AudioEngine {
    static final float RATE = 22050f;
    private static final int CHUNK = 512;
    private static final double MUSIC_GAIN = 0.42;
    private static final String MUSIC_FILE = "background_song.wav";

    private static final HashMap<String, short[]> BANK = new HashMap<>();
    private static final HashMap<String, Long> LAST = new HashMap<>();
    private static final ArrayList<Voice> VOICES = new ArrayList<>();
    private static short[] music;
    private static int musicPos;
    private static boolean started;
    /** Mensaheng ipinapakita sa Settings para malaman kung nahanap ang music file. */
    static volatile String musicStatus = "Music: loading...";

    private static final class Voice {
        final short[] data;
        final double gain;
        int pos;

        Voice(short[] data, double gain) {
            this.data = data;
            this.gain = gain;
        }
    }

    /** Sinisimulan ang audio thread nang isang beses lang. */
    static synchronized void start() {
        if (started) return;
        started = true;
        Thread t = new Thread(AudioEngine::run, "gem-audio");
        t.setDaemon(true);
        t.start();
    }

    /** Nagpapatugtog ng sound effect. May maikling cooldown kada pangalan para hindi magkasabay-sabay ang pareho. */
    static void play(String name) {
        if (Settings.sfxVolume <= 0.005) return;
        short[] data = BANK.get(name);
        if (data == null) return;
        long now = System.currentTimeMillis();
        synchronized (VOICES) {
            Long last = LAST.get(name);
            if (last != null && now - last < 45) return;
            LAST.put(name, now);
            if (VOICES.size() >= 14) VOICES.remove(0);
            VOICES.add(new Voice(data, (name.startsWith("ui_") ? 0.75 : 0.95) * Settings.sfxVolume));
        }
    }

    private static void run() {
        buildBank();
        loadMusic();
        SourceDataLine line;
        try {
            AudioFormat fmt = new AudioFormat(RATE, 16, 1, true, false);
            line = AudioSystem.getSourceDataLine(fmt);
            line.open(fmt, 4096);
            line.start();
        } catch (Throwable ex) {
            musicStatus = "No audio device found. The game will be silent.";
            return;
        }
        byte[] out = new byte[CHUNK * 2];
        while (true) {
            boolean any;
            synchronized (VOICES) {
                any = !VOICES.isEmpty();
            }
            if (!(music != null && Settings.musicVolume > 0.005) && !any) {
                try {
                    Thread.sleep(12); // walang tutugtugin
                } catch (InterruptedException e) {
                    return;
                }
                continue;
            }
            mix(out, CHUNK);
            line.write(out, 0, out.length);
        }
    }

    /** Pinaghahalo ang musika at lahat ng aktibong sound effect sa isang buffer (16-bit mono). */
    static void mix(byte[] out, int n) {
        Voice[] local;
        synchronized (VOICES) {
            local = VOICES.toArray(new Voice[0]);
        }
        boolean musicOn = music != null && Settings.musicVolume > 0.005;
        double mg = MUSIC_GAIN * Settings.musicVolume;
        for (int i = 0; i < n; i++) {
            double s = 0;
            if (musicOn) {
                s += music[musicPos] * mg;
                if (++musicPos >= music.length) musicPos = 0;
            }
            for (Voice v : local) {
                if (v.pos < v.data.length) s += v.data[v.pos++] * v.gain;
            }
            int val = (int) (32767.0 * Math.tanh(s / 32767.0)); // malambot na limiter para walang pumuputok
            out[2 * i] = (byte) val;
            out[2 * i + 1] = (byte) (val >> 8);
        }
        synchronized (VOICES) {
            VOICES.removeIf(v -> v.pos >= v.data.length);
        }
    }

    // ===================== pagkarga ng musika =====================

    private static void loadMusic() {
        try {
            AudioInputStream in = openMusic();
            if (in == null) {
                musicStatus = "Music file not found. Put " + MUSIC_FILE + " next to the game files.";
                System.out.println(musicStatus);
                return;
            }
            music = toMono22k(in);
            in.close();
            musicStatus = "Music: " + MUSIC_FILE + " loaded";
        } catch (Throwable ex) {
            music = null;
            musicStatus = "Music file could not be read (use a 16-bit PCM WAV).";
            System.out.println(musicStatus + " " + ex);
        }
    }

    /** Hinahanap ang WAV sa project folder, src, kasama ng mga class, at sa mga subfolder (hanggang 3 antas). */
    private static AudioInputStream openMusic() throws Exception {
        ArrayList<File> places = new ArrayList<>();
        places.add(new File(MUSIC_FILE));
        places.add(new File("src", MUSIC_FILE));
        try {
            File dir = new File(AudioEngine.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (dir.isFile()) dir = dir.getParentFile();
            places.add(new File(dir, MUSIC_FILE));
            if (dir.getParentFile() != null) places.add(new File(dir.getParentFile(), MUSIC_FILE));
        } catch (Throwable ignored) {
            // hindi mahanap ang lokasyon ng class, laktawan
        }
        for (File f : places) {
            if (f.isFile()) return AudioSystem.getAudioInputStream(f);
        }
        Path root = Paths.get(System.getProperty("user.dir", "."));
        try (Stream<Path> walk = Files.walk(root, 3)) {
            Path found = walk.filter(p -> p.getFileName() != null && p.getFileName().toString().equalsIgnoreCase(MUSIC_FILE)).findFirst().orElse(null);
            if (found != null) return AudioSystem.getAudioInputStream(found.toFile());
        } catch (Throwable ignored) {
            // hindi mabasa ang folder, laktawan
        }
        InputStream res = AudioEngine.class.getResourceAsStream("/" + MUSIC_FILE); // kung kasama sa resources ng IDE
        if (res != null) return AudioSystem.getAudioInputStream(new BufferedInputStream(res));
        return null;
    }

    /** Kino-convert ang kahit anong 16-bit PCM WAV sa mono na 22050 Hz (para tumugma sa mixer). */
    static short[] toMono22k(AudioInputStream in) throws Exception {
        AudioFormat f = in.getFormat();
        if (f.getEncoding() != AudioFormat.Encoding.PCM_SIGNED || f.getSampleSizeInBits() != 16) {
            AudioFormat target = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, f.getSampleRate(), 16, f.getChannels(), f.getChannels() * 2, f.getSampleRate(), false);
            in = AudioSystem.getAudioInputStream(target, in);
            f = in.getFormat();
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream(1 << 20);
        byte[] buf = new byte[1 << 16];
        int r;
        while ((r = in.read(buf)) > 0) bos.write(buf, 0, r);
        byte[] raw = bos.toByteArray();
        int ch = f.getChannels();
        boolean big = f.isBigEndian();
        int frames = raw.length / (2 * ch);
        double[] mono = new double[frames];
        for (int i = 0; i < frames; i++) {
            double sum = 0;
            for (int c = 0; c < ch; c++) {
                int idx = (i * ch + c) * 2;
                int lo = raw[big ? idx + 1 : idx] & 0xFF, hi = raw[big ? idx : idx + 1];
                sum += (short) ((hi << 8) | lo);
            }
            mono[i] = sum / ch;
        }
        double ratio = f.getSampleRate() / RATE;
        int outLen = (int) (frames / ratio);
        short[] res = new short[outLen];
        for (int i = 0; i < outLen; i++) {
            double pos = i * ratio;
            int i0 = (int) pos;
            int i1 = Math.min(frames - 1, i0 + 1);
            double fr = pos - i0;
            res[i] = (short) (mono[i0] * (1 - fr) + mono[i1] * fr);
        }
        return res;
    }

    // ===================== mga sound effect (gawa sa code) =====================

    private interface Fn {
        double at(double t);
    }

    private static double sine(double f, double t) {
        return Math.sin(2 * Math.PI * f * t);
    }

    /** Sine na tuloy-tuloy ang pag-akyat o pagbaba ng pitch (f0 -> f1 sa loob ng T segundo). */
    private static double glide(double f0, double f1, double len, double t) {
        return Math.sin(2 * Math.PI * (f0 * t + (f1 - f0) * t * t / (2 * len)));
    }

    private static double square(double f, double t) {
        return Math.sin(2 * Math.PI * f * t) >= 0 ? 1 : -1;
    }

    /** Mabilis tumaas at unti-unting humina (parang kalabog o kalansing). */
    private static double env(double t, double attack, double decay) {
        if (t < 0) return 0;
        return t < attack ? t / attack : Math.exp(-(t - attack) / decay);
    }

    private static short[] make(double seconds, double vol, Fn f) {
        int n = (int) (RATE * seconds);
        short[] d = new short[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            double v = f.at(t);
            double fadeOut = Math.min(1.0, (n - i) / 60.0); // iwas "pop" sa dulo
            d[i] = (short) (Math.max(-1, Math.min(1, v * vol)) * 32767 * 0.7 * fadeOut);
        }
        return d;
    }

    /** Ingay na may lowpass filter (a maliit = mas malalim at malambot). */
    private static Fn noise(long seed, double a) {
        Random r = new Random(seed);
        double[] y = {0};
        return t -> {
            y[0] += a * ((r.nextDouble() * 2 - 1) - y[0]);
            return y[0] / Math.max(0.15, Math.sqrt(a)) * 0.6;
        };
    }

    private static void buildBank() {
        if (!BANK.isEmpty()) return;
        // ----- UI -----
        BANK.put("ui_tick", make(0.04, 0.5, t -> glide(1800, 1500, 0.04, t) * env(t, 0.002, 0.01)));
        BANK.put("ui_click", make(0.12, 0.8, t -> (glide(700, 1100, 0.1, t) * 0.7 + glide(1400, 2200, 0.1, t) * 0.3) * env(t, 0.004, 0.035)));
        BANK.put("ui_back", make(0.13, 0.8, t -> glide(620, 380, 0.1, t) * env(t, 0.004, 0.04)));
        BANK.put("ui_error", make(0.24, 0.6, t -> square(150, t) * (t < 0.09 || (t > 0.12 && t < 0.21) ? 1 : 0) * 0.5));
        BANK.put("ui_buy", make(0.4, 0.8, t -> sine(1318.5, t) * env(t, 0.002, 0.07) + sine(1760, t - 0.07) * env(t - 0.07, 0.002, 0.14)));
        Fn pg = noise(3, 0.25);
        BANK.put("ui_page", make(0.08, 0.7, t -> pg.at(t) * env(t, 0.005, 0.022)));
        // ----- paghampas ng bola -----
        Fn wn = noise(4, 0.5);
        BANK.put("wall", make(0.09, 0.8, t -> glide(520, 340, 0.06, t) * env(t, 0.002, 0.022) + wn.at(t) * 0.15 * env(t, 0, 0.004)));
        Fn pn = noise(5, 0.2);
        BANK.put("paddle", make(0.16, 0.9, t -> glide(230, 110, 0.12, t) * env(t, 0.003, 0.05) + pn.at(t) * 0.35 * env(t, 0, 0.012)));
        BANK.put("clank", make(0.28, 0.7, t -> (sine(740, t) + 0.7 * sine(1190, t) + 0.5 * sine(1710, t)) * 0.45 * env(t, 0.001, 0.075)));
        Fn sn = noise(6, 0.18);
        BANK.put("stone", make(0.18, 0.9, t -> glide(160, 80, 0.14, t) * env(t, 0.002, 0.06) + sn.at(t) * 0.5 * env(t, 0, 0.03)));
        // ----- pagsira ng brick ayon sa elemento -----
        Fn en = noise(7, 0.12);
        BANK.put("earth", make(0.45, 1.0, t -> glide(120, 45, 0.35, t) * env(t, 0.003, 0.13) + en.at(t) * 0.9 * env(t, 0.01, 0.12)));
        Random fr = new Random(11);
        double[] pops = new double[9];
        for (int i = 0; i < pops.length; i++) pops[i] = fr.nextDouble() * 0.3;
        Fn fn = noise(8, 0.65);
        BANK.put("fire", make(0.5, 0.9, t -> {
            double v = glide(190, 70, 0.4, t) * env(t, 0.01, 0.15) * 0.5 + fn.at(t) * 0.12 * env(t, 0.02, 0.2);
            for (double p : pops) v += fn.at(t) * 0.9 * env(t - p, 0.001, 0.012);
            return v;
        }));
        Fn wd = noise(9, 0.3);
        BANK.put("wind", make(0.55, 0.9, t -> {
            double bell = Math.pow(Math.sin(Math.PI * Math.min(1, t / 0.5)), 1.5);
            return wd.at(t) * bell * 0.9 + glide(900, 1500, 0.5, t) * bell * 0.08;
        }));
        BANK.put("water", make(0.34, 0.9, t -> glide(280, 640, 0.12, t) * env(t, 0.005, 0.07)
                + 0.7 * glide(420, 900, 0.1, t - 0.09) * env(t - 0.09, 0.003, 0.06) * (t > 0.09 ? 1 : 0)));
        // ----- power-up at epekto -----
        BANK.put("power", make(0.55, 0.8, t -> {
            double[] n = {523.25, 659.25, 783.99, 1046.5};
            double v = 0;
            for (int i = 0; i < 4; i++) v += sine(n[i], t - i * 0.06) * env(t - i * 0.06, 0.003, 0.12) * (t >= i * 0.06 ? 1 : 0);
            return v * 0.7;
        }));
        BANK.put("shield", make(0.6, 0.8, t -> (sine(880, t) + sine(1320, t) * 0.7 + sine(1760, t) * 0.5) * (0.6 + 0.4 * sine(18, t)) * env(t, 0.01, 0.22) * 0.5));
        BANK.put("multi", make(0.4, 0.8, t -> {
            double v = sine(660, t) * env(t, 0.002, 0.05);
            if (t > 0.07) v += sine(880, t - 0.07) * env(t - 0.07, 0.002, 0.05);
            if (t > 0.14) v += sine(1100, t - 0.14) * env(t - 0.14, 0.002, 0.07);
            return v * 0.8;
        }));
        BANK.put("combo", make(0.25, 0.8, t -> (glide(600, 1200, 0.18, t) + 0.4 * glide(900, 1800, 0.18, t)) * env(t, 0.003, 0.08)));
        Fn zn = noise(12, 0.9);
        BANK.put("strike", make(0.22, 0.85, t -> (glide(2400, 200, 0.16, t) + 0.5 * glide(4800, 400, 0.16, t)) * env(t, 0.001, 0.05) * 0.7 + zn.at(t) * 0.2 * env(t, 0, 0.04)));
        BANK.put("zap", make(0.32, 0.8, t -> square(glide(900, 90, 0.3, t) > 0 ? 160 : 120, t) * (0.6 + 0.4 * sine(40, t)) * env(t, 0.002, 0.1) * 0.6));
        // ----- boss at buhay -----
        Fn bn = noise(13, 0.35);
        BANK.put("bosshit", make(0.26, 1.0, t -> square(110, t) * env(t, 0.002, 0.07) * 0.6 + bn.at(t) * 0.6 * env(t, 0, 0.04)));
        Fn dn = noise(14, 0.1);
        BANK.put("bossdie", make(1.0, 1.0, t -> glide(300, 40, 1.0, t) * env(t, 0.01, 0.5) + dn.at(t) * 0.9 * env(t, 0.02, 0.4)
                + (t > 0.35 ? dn.at(t) * 0.7 * env(t - 0.35, 0.002, 0.1) : 0)));
        BANK.put("lose", make(0.65, 0.8, t -> {
            double[] n = {392, 330, 262};
            double v = 0;
            for (int i = 0; i < 3; i++) v += (sine(n[i], t - i * 0.14) + 0.3 * sine(n[i] * 2, t - i * 0.14)) * env(t - i * 0.14, 0.004, 0.12) * (t >= i * 0.14 ? 1 : 0);
            return v * 0.7;
        }));
        BANK.put("over", make(1.2, 0.8, t -> {
            double[] n = {262, 220, 185, 147};
            double v = 0;
            for (int i = 0; i < 4; i++) v += (sine(n[i], t - i * 0.26) + 0.3 * sine(n[i] * 2, t - i * 0.26)) * env(t - i * 0.26, 0.006, 0.25) * (t >= i * 0.26 ? 1 : 0);
            return v * 0.7;
        }));
        BANK.put("win", make(1.6, 0.8, t -> {
            double[] n = {523.25, 659.25, 783.99, 1046.5};
            double v = 0;
            for (int i = 0; i < 4; i++) v += sine(n[i], t - i * 0.13) * env(t - i * 0.13, 0.004, 0.1) * (t >= i * 0.13 ? 1 : 0);
            if (t > 0.55) for (double f : n) v += 0.55 * sine(f, t) * env(t - 0.55, 0.01, 0.4);
            return v * 0.6;
        }));
    }

    /** Para sa pagsubok: gumagawa ng mga tunog nang walang audio device. */
    static short[] bankSound(String name) {
        buildBank();
        return BANK.get(name);
    }

    static java.util.Set<String> bankNames() {
        buildBank();
        return BANK.keySet();
    }

    private AudioEngine() {}
}
