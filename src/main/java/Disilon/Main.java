package Disilon;

import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DecimalStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Vector;

import static Disilon.UserForm.migrateSetup;

public class Main {
    public static Vector<Integer> availableVersions = new Vector<>(List.of(1705, 1707, 1715, 1719, 1724, 1725));
    public static boolean balance1 = true;
    public static boolean balance2 = true;
    public static boolean balance3 = false;
    public static long time_limit = 60000; // will be overwritten by Settings.ini
    public static int game_version = availableVersions.getLast();
    public static DecimalFormatSymbols dfs;
    public static DecimalFormat df2;
    public static DecimalFormat df4;
    public static DecimalFormat df2p;
    public static DecimalFormat dfm;
    public static DecimalFormat dfe;
    public static final Random random = new Random();
    public static EquipmentData equipmentData = new EquipmentData();
    public static final HashSet<String> log = new HashSet<>();

    public static void main(String[] args) {
        dfs = DecimalFormatSymbols.getInstance(Locale.UK);
        dfs.setDecimalSeparator(DecimalStyle.STANDARD.getDecimalSeparator());
        df2 = new DecimalFormat("#.##", Main.dfs);
        df4 = new DecimalFormat("#.####", Main.dfs);
        dfm = new DecimalFormat("#.0", Main.dfs);
        df2p = new DecimalFormat("#00.00", Main.dfs);
        dfe = new DecimalFormat("0.00E0", Main.dfs);
        df2p.setMinimumIntegerDigits(2);
        df2p.setMaximumFractionDigits(2);
        df2p.setMinimumFractionDigits(2);

//        log.add("skill_rotation");
//        log.add("fight_end");
//        log.add("death");
//        log.add("skill_attack");
//        log.add("skill_enough_mp");
//        log.add("skill_cast_start");
//        log.add("enemy_skill_cast_start");
//        log.add("skill_use");
//        log.add("potions");
//        log.add("enemy_death_stat");
//        log.add("player_death_stat");
//        log.add("debuff_applied");
//        log.add("debuff_removed");
//        log.add("buff_duration");
//        log.add("buff_applied");
//        log.add("buff_removed");
//        log.add("dot_dmg");

//        log.add("research");
        if (args.length > 0) {
            //CLI
            ArgParser p = new ArgParser();
            p.parse(args);
            if (p.getPositional().size() == 1) {
                equipmentData.loadEquipment();
                Setup file;
                Gson gson = new Gson();
                try {
                    File def = new File(p.getPositional().getFirst());
                    JsonReader reader = new JsonReader(new FileReader(def));
                    file = gson.fromJson(reader, Setup.class);
                    migrateSetup(file);
                    game_version = (int) Double.parseDouble(file.gameversion);
                    Simulation simulation = new Simulation();
                    simulation.setupAndRun(file);
                    if (p.hasFlag("short")) {
                        System.out.println(simulation.short_info);
                    } else {
                        System.out.println(simulation.result_info);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                System.out.println("CLI supports only 1 setup json!");
            }
        } else {
            try {
                UserForm uf = new UserForm("Adventure sim " + getVersionFromManifest());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static String getVersionFromManifest() {
        Package pkg = Main.class.getPackage();
        String version = pkg.getImplementationVersion();
        return version != null ? "v" + version : "development";
    }

    public static class EquipmentData {
        public LinkedHashMap<String, Equipment> items = new LinkedHashMap<>();
        public ArrayList<String> twohanded = new ArrayList<>();
        public ArrayList<String> less_slots = new ArrayList<>();
        private final Gson gson = new Gson();

        public void loadEquipment() {
            try {
                JsonReader weaponReader = new JsonReader(new FileReader("data/Weapons.json"));
                Map<String, Map> weaponDataMap = gson.fromJson(weaponReader, Map.class);
                JsonReader armorReader = new JsonReader(new FileReader("data/Armor.json"));
                Map<String, Map> armorDataMap = gson.fromJson(armorReader, Map.class);
                JsonReader accessoryReader = new JsonReader(new FileReader("data/Accessories.json"));
                Map<String, Map> accessoryDataMap = gson.fromJson(accessoryReader, Map.class);
                twohanded.clear();
                items.clear();
                weaponDataMap.forEach((slot, value) -> {
                    for (Object item : value.entrySet()) {
                        String name = ((Map.Entry<String, Map>) item).getKey();
                        Map weapon_data = ((Map.Entry<String, Map>) item).getValue();
                        Equipment e = new Equipment(name, slot, weapon_data);
                        items.put(name, e);
                        if (slot.equals("2H")) {
                            twohanded.add(name);
                        }
                        if (e.hasSpecial()) {
                            less_slots.add(name);
                        }
                    }
                });
                armorDataMap.forEach((slot, value) -> {
                    for (Object item : value.entrySet()) {
                        String name = ((Map.Entry<String, Map>) item).getKey();
                        Equipment e = new Equipment(name, slot,
                                ((Map.Entry<String, Map>) item).getValue());
                        items.put(name, e);
                        if (e.displayName.equals("Training") || e.displayName.equals("Hunter")) {
                            less_slots.add(name);
                        }
                    }
                });
                accessoryDataMap.forEach((slot, value) -> {
                    for (Object item : value.entrySet()) {
                        String name = ((Map.Entry<String, Map>) item).getKey();
                        items.put(name, new Equipment(name, slot,
                                ((Map.Entry<String, Map>) item).getValue()));
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static String getJarPath() {
        try {
            return new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParent();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String secToTime(double time) {
        int sec = (int) time;
        int seconds = sec % 60;
        int minutes = sec / 60;
        if (minutes >= 60) {
            int hours = minutes / 60;
            minutes %= 60;
            if (hours >= 24) {
                int days = hours / 24;
                return String.format("%d days %02d:%02d:%02d", days, hours % 24, minutes, seconds);
            }
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("00:%02d:%02d", minutes, seconds);
    }

    public static String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }

    public static String padLeft(String s, int n) {
        return String.format("%" + n + "s", s);
    }

    public static String shorthand(double number) {
        if (number < 1e6) {
            return String.valueOf((int) number);
        }
        if (number < 1e9) {
            return String.valueOf((int) (number / 1000)) + "k";
        }
        if (number < 1e12) {
            return String.valueOf((int) (number / 1e6)) + "m";
        }
        return String.valueOf((int) (number / 1e9)) + "b";
    }

    public static double minIfNotZero(double a, double b) {
        if (a == 0) return b;
        if (b == 0) return a;
        return Math.min(a, b);
    }

    public static double minTickTime(double time, boolean offline) {
        double tick = offline ? 0.06 : 0.03;
        int n = (int) Math.ceil(time / tick);
        if (n == 0) n = 1;
        return n * tick;
    }

    public static double banking_round(double num) {
        double floor = Math.floor(num);
        double diff = num - floor;
        double result;
        if (diff > 0.5) {
            result = floor + 1.0;
        } else if (diff < 0.5) {
            result = floor;
        } else {
            // exactly halfway: round to even
            if (((long) floor) % 2 == 0) {
                result = floor;
            } else {
                result = floor + 1.0;
            }
        }
        return result;
    }

    public static String capitalizeFirst(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        if (input.equals("hp")) return "HP";
        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }

    public static void addToMap(HashMap<String, HashMap<String, Double>> map, String key1, String key2, double value) {
        map.putIfAbsent(key1, new HashMap<>());
        HashMap<String, Double> innerMap = map.get(key1);
        innerMap.put(key2, innerMap.getOrDefault(key2, 0.0) + value);
    }

    public static class TeeOutputStream extends OutputStream {
        private final OutputStream a;
        private final OutputStream b;

        public TeeOutputStream(OutputStream a, OutputStream b) {
            this.a = a;
            this.b = b;
        }

        @Override public void write(int c) throws IOException {
            a.write(c);
            b.write(c);
        }
        @Override public void write(byte[] buf, int off, int len) throws IOException {
            a.write(buf, off, len);
            b.write(buf, off, len);
        }
        @Override public void flush() throws IOException {
            a.flush();
            b.flush();
        }
    }
}