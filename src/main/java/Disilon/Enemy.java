package Disilon;

import java.util.ArrayList;

import static Disilon.Main.game_version;
import static Disilon.Main.random;

public class Enemy extends Actor {
    double strength = 1;
    double lvl = 1;
    double base_lvl;
    double e_ailment_res = 1;
    boolean active = false;
    String previous_spell = null;

    public Enemy() {
        super();
        poison_mult = 13.0 / 15.0;
    }

    public void resetStats() {
        skills.disableAll();
        counter_dodge = false;
        counter_heal = false;
        base_lvl = 0;
        fire_res = 0;
        water_res = 0;
        wind_res = 0;
        earth_res = 0;
        light_res = 0;
        dark_res = 0;
        phys_res = 0;
        magic_res = 0;
        base_hp_max = 0;
        base_exp = 0;
        base_atk = 0;
        base_def = 0;
        base_int = 0;
        base_res = 0;
        base_hit = 0;
        base_speed = 0;
        base_fire = 0;
        base_water = 0;
        base_wind = 0;
        base_earth = 0;
        base_light = 0;
        base_dark = 0;
        base_fire_res = 0;
        base_water_res = 0;
        base_wind_res = 0;
        base_earth_res = 0;
        base_light_res = 0;
        base_dark_res = 0;
        base_phys_res = 0;
        e_ailment_res = 1;
    }

    public void makeSquirrel(int lvl) {
        name = "Squirrel Mage";
        resetStats();
        base_lvl = lvl;
        base_hp_max = lvl * 500 / base_lvl;
        base_exp = lvl * 4000 / base_lvl * 1.06167;
        base_atk = Math.pow(lvl, 0.9) * 5 / base_lvl;
        base_def = Math.pow(lvl, 0.9) * 10 / base_lvl;
        base_int = Math.pow(lvl, 0.95) * 10 / base_lvl;
        base_res = Math.pow(lvl, 0.9) * 10 / base_lvl;
        base_hit = Math.pow(lvl, 0.95) * 10 / base_lvl;
        base_speed = Math.pow(lvl, 0.95) * 25 / base_lvl;
        skills.enableActive("Elemental Blast",10, SkillMod.Basic);
        skills.enableActive("Flee");
        passives.get("Dodge").enabled = true;
        active = true;
    }

    public void setEnemy(String name) {
        this.name = name;
        resetStats();
        switch (name) {
            case "Slime" -> {
                base_lvl = 10;
                base_hp_max = 250 / base_lvl;
                base_exp = 30 / base_lvl;
                base_atk = 15 / base_lvl;
                base_def = 10 / base_lvl;
                base_int = 15 / base_lvl;
                base_res = 35 / base_lvl;
                base_hit = 25 / base_lvl;
                base_speed = 10 / base_lvl;
                base_water = 10;
                skills.enableActive("Water Punch");
            }
            case "Imp" -> {
                base_lvl = 10;
                base_hp_max = 300 / base_lvl;
                base_exp = 25 / base_lvl;
                base_atk = 10 / base_lvl;
                base_def = 35 / base_lvl;
                base_int = 25 / base_lvl;
                base_res = 15 / base_lvl;
                base_hit = 20 / base_lvl;
                base_speed = 15 / base_lvl;
                base_fire = 10 / base_lvl;
                skills.enableActive("Fire Ball");
            }
            case "Goblin" -> {
                base_lvl = 10;
                base_hp_max = 350 / base_lvl;
                base_exp = 30 / base_lvl;
                base_atk = 25 / base_lvl;
                base_def = 20 / base_lvl;
                base_int = 10 / base_lvl;
                base_res = 15 / base_lvl;
                base_hit = 20 / base_lvl;
                base_speed = 25 / base_lvl;
                skills.enableActive("Poison Attack");
                skills.enableActive("Quick Hit");
            }
            case "Ghoul" -> {
                base_lvl = 20;
                base_hp_max = 1300 / base_lvl;
                base_exp = 80 / base_lvl;
                base_atk = 70 / base_lvl;
                base_def = 50 / base_lvl;
                base_int = 20 / base_lvl;
                base_res = 20 / base_lvl;
                base_hit = 40 / base_lvl;
                base_speed = 30 / base_lvl;
                base_light_res = -0.5;
                skills.enableActive("Charge Attack");
            }
            case "Wraith" -> {
                base_lvl = 30;
                base_hp_max = 1500 / base_lvl;
                base_exp = 120 / base_lvl;
                base_atk = 105 / base_lvl;
                base_def = 90 / base_lvl;
                base_int = 45 / base_lvl;
                base_res = 5 / base_lvl;
                base_hit = 90 / base_lvl;
                base_speed = 75 / base_lvl;
                base_wind = 45 / base_lvl;
                base_wind_res = 0.6;
                base_light_res = -0.5;
                skills.enableActive("Attack");
                skills.enableActive("Mark Target");
            }
            case "Astaroth" -> {
                base_lvl = 40;
                base_hp_max = 1800 / base_lvl;
                base_exp = 180 / base_lvl;
                base_atk = 120 / base_lvl;
                base_def = 60 / base_lvl;
                base_int = 60 / base_lvl;
                base_res = 100 / base_lvl;
                base_hit = 120 / base_lvl;
                base_speed = 100 / base_lvl;
                base_fire = 60 / base_lvl;
                base_fire_res = 0.6;
                skills.enableActive("Tsunami");
                skills.enableActive("Blind Enemy");
                skills.enableActive("Poison Attack");
            }
            case "Shinigami" -> {
                base_lvl = 40;
                base_hp_max = 2000 / base_lvl;
                base_exp = 180 / base_lvl;
                base_atk = 140 / base_lvl;
                base_def = 60 / base_lvl;
                base_int = 40 / base_lvl;
                base_res = 120 / base_lvl;
                base_hit = 120 / base_lvl;
                base_speed = 60 / base_lvl;
                base_dark = 60 / base_lvl;
                base_dark_res = 0.6;
                skills.enableActive("Killing Strike");
                skills.enableActive("Back Stab");
            }
            case "Tengu" -> {
                base_lvl = 50;
                base_hp_max = 3750 / base_lvl;
                base_exp = 450 / base_lvl;
                base_atk = 275 / base_lvl;
                base_def = 75 / base_lvl;
                base_int = 50 / base_lvl;
                base_res = 75 / base_lvl;
                base_hit = 250 / base_lvl;
                base_speed = 325 / base_lvl;
                base_wind = 100 / base_lvl;
                base_wind_res = 0.75;
                skills.enableActive("Bash");
                skills.enableActive("Double Attack");
                skills.enablePassive("Dodge");
            }
            case "Amon" -> {
                base_lvl = 50;
                base_hp_max = 2750 / base_lvl;
                base_exp = 450 / base_lvl;
                base_atk = 50 / base_lvl;
                base_def = 300 / base_lvl;
                base_int = 250 / base_lvl;
                base_res = 300 / base_lvl;
                base_hit = 250 / base_lvl;
                base_speed = 100 / base_lvl;
                base_water = 100 / base_lvl;
                base_water_res = 0.75;
                skills.enableActive("Magic Missile");
                skills.enableActive("Elemental Blast");
            }
            case "Akuma" -> {
                base_lvl = 50;
                base_hp_max = 4000 / base_lvl;
                base_exp = 750 / base_lvl;
                base_atk = 450 / base_lvl;
                base_def = 175 / base_lvl;
                base_int = 450 / base_lvl;
                base_res = 175 / base_lvl;
                base_hit = 350 / base_lvl;
                base_speed = 200 / base_lvl;
                base_fire = 100 / base_lvl;
                base_fire_res = 0.5;
                skills.enableActive("Dragon Punch");
                skills.enableActive("Aura Shot");
            }
            case "Devil" -> {
                base_lvl = 90;
                base_hp_max = 10350 / base_lvl;
                base_exp = 2430 / base_lvl;
                base_atk = 900 / base_lvl;
                base_def = 495 / base_lvl;
                base_int = 630 / base_lvl;
                base_res = 270 / base_lvl;
                base_hit = 1080 / base_lvl;
                base_speed = 225 / base_lvl;
                base_dark = 180 / base_lvl;
                base_dark_res = 0.5;
                base_light_res = -0.5;
                skills.enableActive("Poison Attack");
                skills.enableActive("Dark Slash");
            }
            case "Shax" -> {
                base_lvl = 100;
                base_hp_max = 19200 / base_lvl;
                if (Main.game_version < 1541) {
                    base_exp = 9200 / base_lvl;
                } else {
                    if (Main.game_version < 1566) {
                        base_exp = 10500 / base_lvl;
                    } else {
                        base_exp = 11500 / base_lvl;
                    }
                }
                base_atk = 1100 / base_lvl;
                base_def = 600 / base_lvl;
                base_int = 1000 / base_lvl;
                base_res = 1100 / base_lvl;
                base_hit = 1200 / base_lvl;
                base_speed = 3500 / base_lvl;
                base_wind = 100 / base_lvl;
                base_earth_res = 0.5;
                if (game_version >= 1678) {
                    base_wind_res = -0.4;
                } else {
                    base_wind_res = -0.5;
                }
                skills.enableActive("Gust");
                skills.enableActive("Air Compression");
                counter_dodge = true;
                counter_heal = true;
            }
            case "Dagon" -> {
                base_lvl = 100;
                if (Main.game_version < 1541) {
                    base_hp_max = 16000 / base_lvl;
                } else {
                    base_hp_max = 22000 / base_lvl;
                }
                base_exp = 13200 / base_lvl;
                base_atk = 1100 / base_lvl;
                base_def = 2000 / base_lvl;
                base_int = 1000 / base_lvl;
                base_res = 2000 / base_lvl;
                if (Main.game_version < 1541) {
                    base_hit = 400 / base_lvl;
                } else {
                    base_hit = 350 / base_lvl;
                }
                base_speed = 600 / base_lvl;
                base_water = 400 / base_lvl;
                base_fire_res = 0.5;
                base_wind_res = 0.5;
                skills.enableActive("Water Punch");
                skills.enableActive("Killing Strike");
                skills.enableActive("Tsunami");
            }
            case "Lamia" -> {
                base_lvl = 100;
                if (Main.game_version < 1670) {
                    base_hp_max = 48000 / base_lvl;
                } else {
                    base_hp_max = 42000 / base_lvl;
                }
                base_exp = 14400 / base_lvl;
                base_atk = 500 / base_lvl;
                base_def = 1200 / base_lvl;
                base_int = 1100 / base_lvl;
                base_res = 1100 / base_lvl;
                base_hit = 1200 / base_lvl;
                base_speed = 500 / base_lvl;
                base_fire = 400 / base_lvl;
                base_water_res = 0.5;
                base_earth_res = 0.5;
                base_wind_res = 0.5;
                skills.enableActive("Fire Ball");
                skills.enableActive("Fire Pillar");
                skills.enableActive("Explosion");
            }
            case "Tyrant" -> {
                base_lvl = 125;
                base_hp_max = 26000 / base_lvl;
                base_exp = 20000 / base_lvl;
                base_atk = 1000 / base_lvl;
                base_def = 5000 / base_lvl;
                if (Main.game_version < 1566) {
                    base_int = 300 / base_lvl;
                } else {
                    base_int = 375 / base_lvl;
                }
                if (Main.game_version < 1620) {
                    base_res = 5000 / base_lvl;
                } else {
                    base_res = 2500 / base_lvl;
                }
                base_hit = 1500 / base_lvl;
                base_speed = 625 / base_lvl;
                base_magic_res = 0.5;
                skills.enableActive("Soul Slash");
            }
            case "Fairy" -> {
                base_lvl = 150;
                if (Main.game_version < 1568) {
                    base_hp_max = 57000 / base_lvl;
                    base_exp = 45000 / base_lvl;
                } else {
                    base_hp_max = 120000 / base_lvl;
                    base_exp = 70500 / base_lvl;
                }
                if (Main.game_version < 1649) {
                    base_light_res = 0;
                } else {
                    base_light_res = -0.3;
                }
                base_atk = 2250 / base_lvl;
                base_def = 4500 / base_lvl;
                base_int = 2250 / base_lvl;
                base_res = 2250 / base_lvl;
                base_hit = 11250 / base_lvl;
                base_speed = 750 / base_lvl;
                skills.enableActive("Charge Up",10, SkillMod.Basic);
                skills.enableActive("Arrow Of Light");
            }
            case "Fire Lizard" -> {
                base_lvl = 150;
                base_hp_max = 82500 / base_lvl;
                base_exp = 49500 / base_lvl;
                base_atk = 2100 / base_lvl;
                base_def = 1050 / base_lvl;
                base_int = 1500 / base_lvl;
                base_res = 1200 / base_lvl;
                base_hit = 1950 / base_lvl;
                base_speed = 900 / base_lvl;
                base_fire = 300 / base_lvl;
                base_fire_res = 0.5;
                base_water_res = -0.5;
                skills.enableActive("Fire Slash");
                passives.get("Survival Instinct").enabled = true;
            }
            case "Blood Lizard" -> {
                base_lvl = 150;
                base_hp_max = 67500 / base_lvl;
                base_exp = 42000 / base_lvl;
                base_atk = 1800 / base_lvl;
                base_def = 1200 / base_lvl;
                base_int = 1500 / base_lvl;
                base_res = 1500 / base_lvl;
                base_hit = 2250 / base_lvl;
                base_speed = 900 / base_lvl;
                base_water = 300 / base_lvl;
                base_fire_res = -0.5;
                base_water_res = 0.5;
                skills.enableActive("Bloody Slash");
                passives.get("Blood Drain").enabled = true;
            }
            case "Raum" -> {
                base_lvl = 175;
                if (Main.game_version < 1568) {
                    base_hp_max = 87500 / base_lvl;
                } else {
                    base_hp_max = 100625 / base_lvl;
                }
                base_exp = 38850 / base_lvl;
                base_atk = 5600 / base_lvl;
                base_def = 700 / base_lvl;
                base_int = 700 / base_lvl;
                base_res = 2100 / base_lvl;
                base_hit = 3500 / base_lvl;
                base_speed = 1225 / base_lvl;
                if (Main.game_version < 1573) {
                    dark_res = 0.5;
                }
                skills.enableActive("Rapid Stabs",13, SkillMod.Damage);
                counter_dodge = true;
                passives.get("Counter Strike").enabled = true;
            }
            case "Asura" -> {
                base_lvl = 200;
                base_hp_max = 150000 / base_lvl;
                if (Main.game_version >= 1587) {
                    base_exp = 50500 / base_lvl;
                } else {
                    base_exp = 42000 / base_lvl;
                }
                base_def = 1000 / base_lvl;
                base_int = 1600 / base_lvl;
                base_res = 1000 / base_lvl;
                base_hit = 1800 / base_lvl;
                if (Main.game_version >= 1566) {
                    base_atk = 1560 / base_lvl;
                    base_speed = 1700 / base_lvl;
                    base_phys_res = -0.2;
                    if (Main.game_version >= 1591) {
                        base_fire_res = 0.25;
                    } else {
                        base_fire_res = 0.1;
                    }
                } else {
                    base_atk = 1700 / base_lvl;
                    base_speed = 1600 / base_lvl;
                    base_fire_res = 0.25;
                    base_phys_res = -0.3;
                }
                skills.enableActive("Holy Slash");
                skills.enableActive("Holy Power Slash");
                skills.enableActive("Sense");
            }
            case "Empress" -> {
                base_lvl = 225;
                base_hp_max = 213750 / base_lvl;
                if (Main.game_version >= 1676) {
                    base_exp = 90000 / base_lvl;
                } else {
                    base_exp = 85500 / base_lvl;
                }
                base_atk = 1125 / base_lvl;
                base_def = 1350 / base_lvl;
                base_int = 3375 / base_lvl;
                base_res = 1350 / base_lvl;
                base_hit = 2700 / base_lvl;
                base_speed = 1912 / base_lvl;
                if (Main.game_version >= 1676) {
                    base_earth_res = -0.2;
                }
                skills.enableActive("Electric Beam", 5, SkillMod.Basic);
                skills.enableActive("Magic Blast", 10, SkillMod.Damage);
            }
            case "Tree Golem" -> {
                base_lvl = 250;
                base_hp_max = 300000 / base_lvl;
                base_exp = 125000 / base_lvl;
                base_atk = 3250 / base_lvl;
                base_def = 2500 / base_lvl;
                base_int = 1250 / base_lvl;
                base_res = 2500 / base_lvl;
                base_hit = 3000 / base_lvl;
                base_speed = 1750 / base_lvl;
                if (Main.game_version >= 1660) {
                    base_water_res = 0.2;
                } else {
                    base_phys_res = 0.2;
                }
                base_earth_res = 0.5;
                skills.enableActive("Stone Barrier",10, SkillMod.Basic);
                skills.enableActive("Earth Blast",10, SkillMod.Damage);
            }
            case "Gloom Flower" -> {
                base_lvl = 300;
                base_hp_max = 495000 / base_lvl;
                base_exp = 225000 / base_lvl;
                base_atk = 1800 / base_lvl;
                base_def = 3600 / base_lvl;
                base_int = 5400 / base_lvl;
                base_res = 3600 / base_lvl;
                base_hit = 3600 / base_lvl;
                base_speed = 3600 / base_lvl;
                base_water_res = 0.4;
                base_fire_res = -0.2;
                base_dark_res = 0.2;
                base_light_res = -0.2;
                skills.enableActive("Poison Cloud",10, SkillMod.Basic);
                skills.enableActive("Dark Blast",10, SkillMod.Damage);
            }
            case "Mammon" -> {
                base_lvl = 400;
                base_hp_max = 3000000 / base_lvl;
                base_exp = 1600000 / base_lvl;
                if (game_version >= 1695) base_exp /= 1.5;
                if (game_version >= 1698) base_exp = 1200000 / base_lvl;
                base_atk = 6000 / base_lvl;
                base_def = 10000 / base_lvl;
                base_int = 4000 / base_lvl;
                base_res = 10000 / base_lvl;
                base_hit = 8000 / base_lvl;
                base_speed = 4800 / base_lvl;
                base_dark_res = -0.2;
                base_light_res = 0.2;
                skills.enableActive("Greedy Slash",10, SkillMod.Damage);
                skills.enableActive("Absolute Greed",10, SkillMod.Damage);
            }
            case "Gargoyle" -> {
                base_lvl = 450;
                base_hp_max = 4500000 / base_lvl;
                base_exp = 2475000 / base_lvl;
                if (game_version >= 1695) base_exp /= 1.5;
                if (game_version >= 1698) base_exp = 1620000 / base_lvl;
                base_atk = 6750 / base_lvl;
                base_def = 4500 / base_lvl;
                base_int = 3600 / base_lvl;
                base_res = 4500 / base_lvl;
                base_hit = 6750 / base_lvl;
                base_speed = 17100 / base_lvl;
                if (game_version >= 1719) {
                    base_wind_res = -0.1;
                } else {
                    base_wind_res = 0;
                }
                skills.enableActive("Stunning Blow",10, SkillMod.Damage);
            }
            case "Red Killer" -> {
                base_lvl = 500;
                base_hp_max = 5500000 / base_lvl;
                base_exp = 3250000 / base_lvl;
                if (game_version >= 1695) base_exp /= 1.5;
                if (game_version >= 1698) base_exp = 1975000 / base_lvl;
                if (game_version >= 1719) base_exp = 2000000 / base_lvl;
                base_atk = 7500 / base_lvl;
                base_def = 5000 / base_lvl;
                base_int = 5000 / base_lvl;
                base_res = 5000 / base_lvl;
                base_hit = 9000 / base_lvl;
                base_speed = 7500 / base_lvl;
                base_light_res = 0.2;
                if (game_version >= 1719) {
                    base_water_res = -0.1;
                } else {
                    base_water_res = 0;
                }
                skills.enableActive("Extreme Assault",10, SkillMod.Damage);
                skills.enableActive("Evil Assault",10, SkillMod.Damage);
            }

            case "Dummy" -> {
                base_lvl = 100;
                base_hp_max = 100000000 / base_lvl;
                base_exp = 100000 / base_lvl;
                base_atk = 600 / base_lvl;
                base_def = 600 / base_lvl;
                base_int = 600 / base_lvl;
                base_res = 600 / base_lvl;
                base_hit = 600 / base_lvl;
                base_speed = 600 / base_lvl;
                skills.enableActive("Cupid Hard Love Shot");
            }
            case "Dark Reaper" -> {
                base_lvl = 750;
                base_hp_max = 4999500 / base_lvl;
                base_exp = 15000000 / base_lvl;
                base_atk = 3750 / base_lvl;
                base_def = 3750 / base_lvl;
                base_int = 3000 / base_lvl;
                base_res = 5250 / base_lvl;
                base_hit = 7500 / base_lvl;
                base_speed = 7500 / base_lvl;
                base_fire = 3750 / base_lvl;
                base_dark = 3750 / base_lvl;
                skills.enableActive("Fire Slash");
                skills.enableActive("Dark Blast");
                skills.enableActive("Dark Revenge");
            }
        }
        active = true;
    }

    public void reroll(int level, int min_lvl_incr, double hp_mult, double stats_mult) {
        lvl = Main.banking_round(level * strength);
        double min_lvl = level == 1 ? 1 : level * 0.9;
        double max_lvl = level == 1 ? 1 : level * 1.1;
        min_lvl = Math.min(max_lvl, min_lvl + min_lvl_incr);
        lvl = Math.min(max_lvl, Math.max(min_lvl, lvl));
        refreshStats();
//        System.out.println(lvl);
        if (name.equals("Dark Reaper")) {
            lvl = level;
        }
        this.exp = base_exp * lvl;
        double stat_lvl = Math.max(2, lvl);
        this.atk = base_atk * stat_lvl * stats_mult;
        this.def = base_def * stat_lvl * stats_mult;
        this.intel = base_int * stat_lvl * stats_mult;
        this.resist = base_res * stat_lvl * stats_mult;
        this.hit = base_hit * stat_lvl * stats_mult;
        this.speed = base_speed * stat_lvl * stats_mult;

        this.fire = base_fire * stat_lvl * stats_mult;
        this.water = base_water * stat_lvl * stats_mult;
        this.wind = base_wind * stat_lvl * stats_mult;
        this.earth = base_earth * stat_lvl * stats_mult;
        this.light = base_light * stat_lvl * stats_mult;
        this.dark = base_dark * stat_lvl * stats_mult;

        ailment_res = e_ailment_res;

        this.buffs.clear();
        this.debuffs.clear();
        this.casting = null;
        this.remove_charge = false;
        stun_time = 0;
        check_buffs();
        check_debuffs();
        previous_spell = null;
        this.hp_mult *= hp_mult;
        this.hp_max = getHp_max();
        this.hp = this.hp_max;
        this.mp = this.getMp_max();
    }

    public ActiveSkill rollAttack(Player player) {
        double roll = random.nextDouble() * 100;
        switch (name) {
            case "Dagon" -> {
                return roll < 50 ? active_skills.get("Water Punch") : roll >= 50 && roll < 80 ? active_skills.get("Killing Strike") : active_skills.get("Tsunami");
            }
            case "Lamia" -> {
                return roll < 50 ? active_skills.get("Fire Ball") : roll >= 50 && roll < 85 ? active_skills.get("Fire Pillar") : active_skills.get("Explosion");
            }
            case "Shax" -> {
                return roll < 30 ? active_skills.get("Air Compression") : active_skills.get("Gust"); //Hadn't measured chances, I don't think it matters
            }
            case "Devil" -> {
                return roll < 70 ? active_skills.get("Dark Slash") : active_skills.get("Poison Attack"); //Chances to select skills were calculated empirically
            }
            case "Tengu" -> {
                return roll < 50 ? active_skills.get("Bash") : active_skills.get("Double Attack");
            }
            case "Amon" -> {
                return roll < 50 ? active_skills.get("Magic Missile") : active_skills.get("Elemental Blast");
            }
            case "Akuma" -> {
                return roll < 50 ? active_skills.get("Dragon Punch") : active_skills.get("Aura Shot");
            }
            case "Tree Golem" -> {
                return (!hasBuff("Stone Barrier") && roll < 50) ? active_skills.get("Stone Barrier") :
                        active_skills.get("Earth Blast");
            }
            case "Fairy" -> {
                return (charge == 1 && roll < 60) ? active_skills.get("Charge Up") : active_skills.get("Arrow Of " +
                        "Light");
            }
            case "Asura" -> {
                if (player.hide_bonus > 0) {
                    return active_skills.get("Sense");
                } else {
                    return roll < 30 ? active_skills.get("Holy Power Slash") : active_skills.get("Holy Slash");
                }
            }
            case "Empress" -> {
                return roll < 70 ? active_skills.get("Electric Beam") : active_skills.get("Magic Blast");
            }
            case "Gloom Flower" -> {
                return roll < 70 ? active_skills.get("Poison Cloud") : active_skills.get("Dark Blast");
            }
            case "Mammon" -> {
                return roll < 70 ? active_skills.get("Greedy Slash") : active_skills.get("Absolute Greed");
            }
            case "Red Killer" -> {
                if (active_skills.get("Extreme Assault").used == 0 && (game_version < 1719 || hp == hp_max)) {
                    active_skills.get("Extreme Assault").used++;
                    return active_skills.get("Extreme Assault");
                } else {
                    return active_skills.get("Evil Assault");
                }
            }
            case "Dummy" -> {
                return active_skills.get("Cupid Hard Love Shot");
            }
            case "Squirrel Mage" -> {
                if (game_version >= 1627) {
                    return roll < 30 ? active_skills.get("Flee") : active_skills.get(
                            "Elemental Blast");
//                    return (roll < 30 && previous_spell != null) ? active_skills.get("Flee") : active_skills.get(
//                            "Elemental Blast");
                } else {
                    return roll < 50 ? active_skills.get("Flee") : active_skills.get("Elemental Blast");
                }
            }
            case "Dark Reaper" -> {
                if (this.hasDebuff("Sand")) return active_skills.get("Dark Revenge");
                return roll < 50 ? active_skills.get("Dark Slash") : active_skills.get("Fire Slash");
            }
            default -> {
                return getRandomSkill();
            }
        }
    }

    public ActiveSkill getRandomSkill() {
        ArrayList<ActiveSkill> enemy_skills = new ArrayList<>();
        for (String n : active_skills.keySet()) {
            if (active_skills.get(n).available) enemy_skills.add(active_skills.get(n));
        }
        if (enemy_skills.isEmpty()) return getWeakSkill();
        return enemy_skills.get(random.nextInt(enemy_skills.size()));
    }

    public ActiveSkill getCasting(Player player) {
        if (casting == null) {
            casting = rollAttack(player);
            if (!casting.canCast(this)) {
                casting = getWeakSkill();
            }
            previous_spell = casting.name;
        }
        return casting;
    }

    @Override
    public double getHp_max() {
        if (lvl == 1 && name.equals("Slime")) return 18 * hp_mult;
        return base_hp_max * lvl * hp_mult;
    }
}
