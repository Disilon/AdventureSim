package Disilon;

import Disilon.Equipment.Quality;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static Disilon.Main.df2;
import static Disilon.Main.dfm;
import static Disilon.Main.game_version;
import static Disilon.Main.log;

public class Actor extends ActorStats {
    ActiveSkill weak_a = new ActiveSkill(this, "Weak Attack", 1, 54, 66, 1, 0, 1, 1, Scaling.atk, Element.phys,
            false, false);
    ActiveSkill weak_i = new ActiveSkill(this, "Mana Arrow", 1, 55.8, 68.2, 1, 1, 1, 1, Scaling.intel, Element.magic,
            false, false);
    ActiveSkill counter_strike_log = new ActiveSkill(this, "Counter Strike");
    ActiveSkill counter_dodge_log = new ActiveSkill(this, "Counter Dodge");

    public Actor() {
        skills.passiveSkillData();
        skills.activeSkillData();
    }

    public void check_debuffs() {
        smoked = 0;
        def_break = 0;
        res_break = 0;
        mark = 0;
        weaken = 0;
        slow = 1;
        bound = 0;
        freeze = 0;
        for (Debuff d : debuffs) {
            if (d.name.equals("Smoke")) smoked = 0.5;
            if (d.name.equals("Sand")) smoked = game_version >= 1701 ? 0.25 : 0.5;
            if (d.name.equals("Defense Break")) def_break = d.effect;
            if (d.name.equals("Resist Break")) res_break = d.effect;
            if (d.name.equals("Weaken")) weaken = d.effect;
            if (d.name.equals("Mark")) mark = d.effect;
            if (d.name.equals("Bound")) bound = d.effect;
            if (d.name.equals("Freeze")) freeze = d.effect;
            if (d.name.equals("Slow")) slow *= 1 - d.effect;
        }
    }

    public void tick_debuffs() {
        Iterator<Debuff> debuff_iterator = debuffs.iterator();
        while (debuff_iterator.hasNext()) {
            Debuff d = debuff_iterator.next();
            if (!d.name.equals("Mark")) d.duration--;
            doDamage(d.dmg);
            dot_tracking += d.dmg;
            if (d.dmg > 0 && log.contains("dot_dmg")) System.out.println(name + " taken dot dmg: " + (int) d.dmg);
            if (d.duration <= 0) {
                if (log.contains("debuff_removed")) {
                    System.out.println("Debuff " + d.name + " was removed from " + name);
                }
                debuff_iterator.remove();
            }
        }
        check_debuffs();
        if (hp < 0) hp *= 0.5; //dots give 50% overkill
    }

    public void trigger_poison(double power) {
        double total = 0;
        Iterator<Debuff> debuff_iterator = debuffs.iterator();
        while (debuff_iterator.hasNext()) {
            Debuff d = debuff_iterator.next();
            if (d.name.equals("Poison")) {
                if (game_version < 1676) {
                    total += d.dmg;
                } else {
                    total += d.dmg * d.duration;
                }
                debuff_iterator.remove();
            }
        }
        total *= power;
        dot_tracking += total;
        if (total > 0) {
            if (log.contains("skill_attack")) {
                System.out.println("Poison Trigger dealt " + (int) total + " damage to " + name);
            }
            doDamage(total);
        }
        check_debuffs();
        if (hp < 0) hp = 0; //zero overkill
    }

    public void check_buffs() {
        charge = 1;
        blessed = 0;
        empower_hp = 0;
        elemental_buff = 0;
        analyze_buff = 0;
        kyrie = 0;
        for (Buff b : buffs) {
            if (b.name.equals("Kyrie Eleyson")) kyrie = b.effect;
            if (b.name.equals("Charge Up")) charge *= 1 + b.effect;
            if (b.name.equals("Bless")) blessed = b.effect;
            if (b.name.equals("Empower HP")) empower_hp = b.effect;
            if (b.name.equals("Elemental Buff")) elemental_buff = b.effect;
            if (b.name.equals("Taking Notes")) analyze_buff = b.effect;
        }
        setMp(mp);
    }

    public void tick_buffs(boolean attack) {
        Iterator<Buff> buff_iterator = buffs.iterator();
        while (buff_iterator.hasNext()) {
            Buff b = buff_iterator.next();
            if (log.contains("buff_duration")) System.out.println(b.name + " duration = " + b.duration);
            switch (b.name) {
                case "Charge Up" -> {
                    if (remove_charge) b.duration -= attack ? 1 : 0;
                    double pray_b = 1;
                    for (Buff a : buffs) {
                        if (a.name.equals("Prayer")) pray_b = 1 + a.effect;
                    }
                    b.effect = (1 + b.effect) * pray_b - 1;
                }
                case "Prayer" -> {

                }
                case "Elemental Buff", "Taking Notes" -> b.duration -= attack ? 1 : 0;
                case "Stone Barrier","Kyrie Eleyson", "Tea" -> {}
                default -> b.duration--;
            }
            if (b.duration <= 0) {
                if (log.contains("buff_removed")) {
                    System.out.println(b.name + " was removed from " + name);
                }
                buff_iterator.remove();
            }
        }
        check_buffs();
    }

    public void applyPendingEffects() {
        if (!pending_buffs.isEmpty()) {
            buffs.addAll(pending_buffs);
            pending_buffs.clear();
            check_buffs();
        }
        if (!pending_debuffs.isEmpty()) {
            debuffs.addAll(pending_debuffs);
            pending_debuffs.clear();
            check_debuffs();
        }
    }

    public void applyBuff(String buff_name, int duration, double effect) {
        if (buff_name != null) {
            pending_buffs.add(new Buff(buff_name, duration, effect));
            if (log.contains("buff_applied")) {
                String str = buff_name + " was applied to " + name + " duration = " + duration;
                if (effect > 0) str += " effect = " + df2.format(effect);
                System.out.println(str);
            }
        }
    }

    public void applyDebuff(String debuff_name, int duration, double dmg, double effect) {
        switch (debuff_name) {
            case "Stun" -> {
                stun_time += effect;
            }
            case "Poison Trigger" -> {
                trigger_poison(effect);
            }
            default -> pending_debuffs.add(new Debuff(debuff_name, duration, dmg, effect));
        }
        check_debuffs();
    }

    public void remove_buff(String name) {
        buffs.removeIf(b -> b.name.equals(name));
    }

    public boolean hasBuff(String name) {
        for (Buff b : buffs) {
            if (b.name.equals(name)) return true;
        }
        return false;
    }

    public boolean hasDebuff(String name) {
        for (Debuff d : debuffs) {
            if (d.name.equals(name)) return true;
        }
        return false;
    }

    public double getBarrier() {
        double barrier = 0;
        boolean elem_buff = false;
        Iterator<Buff> buff_iterator = buffs.iterator();
        while (buff_iterator.hasNext()) {
            Buff b = buff_iterator.next();
            if (b.name.contains("Barrier")) {
                barrier = b.effect;
                buff_iterator.remove();
                if (b.name.equals("Stone Barrier")) {
                    elem_buff = true;
                }
            }
        }
        if (elem_buff) {
            applyBuff("Elemental Buff", 1, 0.3 * (1 + gear_barrier));
        }
//        if (barrier > 0 ) System.out.println(name + " was defended by barrier " + (int) barrier);
        return barrier;
    }

    public int buff_count() {
        return buffs.size();
    }

    public void remove_mark() {
        Iterator<Debuff> debuff_iterator = debuffs.iterator();
        while (debuff_iterator.hasNext()) {
            Debuff d = debuff_iterator.next();
            if (Objects.equals(d.name, "Mark")) d.duration--;
            if (d.duration <= 0) {
                debuff_iterator.remove();
                mark = 0; //just in case
            }
        }
    }

    public void setEquip(String slot, String name, Quality quality, int lvl) {
        if (name.equals("None")) return;
        Equipment e = Main.equipmentData.items.get(name).clone();
        e.setQualityLvl(quality, lvl);
        equipment.put(slot, e);
    }

    public void initializeSets() {
        sets.put("Cloth", new EquipmentSet("magicdmg", 5));
        sets.put("Blazing", new EquipmentSet("fire", 5));
        sets.put("Earthen", new EquipmentSet("earth", 5));
        sets.put("Aero", new EquipmentSet("wind", 5));
        sets.put("Leather", new EquipmentSet("hit", 5));
        sets.put("Dark", new EquipmentSet("physdmg", 5));
        sets.put("Metal", new EquipmentSet("mit1", 5));
        sets.put("Iron", new EquipmentSet("mit2", 5));
        sets.put("Holy", new EquipmentSet("res", 5));
        sets.put("Hunter", new EquipmentSet("core", 5));
        sets.put("Training", new EquipmentSet("training", 5));
        sets.put("Aquatic", new EquipmentSet("water", 5));
        sets.put("Poison", new EquipmentSet("poison", 5));
        sets.put("Ninja", new EquipmentSet("ninja", 5));
        sets.put("HolyDmg", new EquipmentSet("holydmg", 5));
        sets.put("BronzeAcc", new EquipmentSet("mit1", 3));
        sets.put("CobaltAcc", new EquipmentSet("mana", 3));
        sets.put("Squirrel", new EquipmentSet("squirrel", 3));
    }

    public void enableSet(String bonus, Quality quality, int upgrade) {
        double tier = 0.5 + quality.getMult() / 2;
        double stat_scaling;
        double dmg_scaling;
        if (Main.game_version < 1574) {
            stat_scaling = Math.clamp((5 + 0.5 * upgrade) * tier, 5, 100) / 100.0;
        } else {
            stat_scaling = Math.clamp((10 + 0.5 * upgrade) * tier, 10, 100) / 100.0;
        }
        dmg_scaling = Math.clamp((5 + 0.5 * upgrade) * tier, 5, 30) / 100.0;
        switch (bonus.toLowerCase()) {
            case "hit" -> set_hit = 1 + stat_scaling;
            case "res" -> set_res = 1 + stat_scaling;
            case "magicdmg" -> set_magicdmg = 1 + dmg_scaling;
            case "physdmg" -> set_physdmg = 1 + dmg_scaling;
            case "mit1" -> {
                if (Main.game_version < 1566) {
                    set_mit1 = Math.clamp((5 + upgrade / 6.0) * tier, 5, 50) / 100.0;
                } else {
                    set_mit1 = Math.clamp((8 + 0.2 * upgrade) * tier, 8, 60) / 100.0;
                }
            }
            case "mit2" -> {
                if (Main.game_version < 1566) {
                    set_mit2 = Math.clamp((10 + upgrade / 5.0) * tier, 10, 55) / 100.0;
                } else {
                    set_mit2 = Math.clamp((13 + 0.25 * upgrade) * tier, 13, 70) / 100.0;
                }
            }
            case "core" -> set_core = Math.clamp((10 + 0.4 * upgrade) * tier, 10, 100) / 100.0;
            case "water" -> set_water = 1 + stat_scaling;
            case "wind" -> set_wind = 1 + stat_scaling;
            case "fire" -> set_fire = 1 + stat_scaling;
            case "earth" -> set_earth = 1 + stat_scaling;
            case "poison" -> {
                set_poison = ((zone != null && game_version >= 1694 && game_version <= 1695) ? 2 : 1) +
                        stat_scaling * (game_version >= 1676 ? 1.5 : 1);
            }
            case "ninja" -> {
                set_poison = ((zone != null && game_version >= 1694 && game_version <= 1695) ? 2 : 1) + stat_scaling;
                set_dark = 1 + stat_scaling;
            }
            case "holydmg" -> set_holy = 1 + stat_scaling;
            case "training" -> {
                set_exp = Math.clamp((15 + 0.5 * upgrade) * tier, 15, 150) / 100.0;
                set_training = Math.clamp((5 + 0.1 * upgrade) * tier, 5, 25) / 100.0;
            }
            case "mana" -> {
                set_mana = Math.clamp((10 + 0.25 * upgrade) * tier, 10, 75) / 100.0;
            }
            case "squirrel" -> {
                set_squirrel_drop = 1 + Math.clamp((5 + 0.45 * upgrade) * tier, 5, 100) / 100.0;
                set_squirrel_rate = Math.clamp(95 - (0.25 * upgrade) * tier, 50, 95);
            }
        }
    }

    public void disableSet() {
        set_hit = 1;
        set_res = 1;
        set_magicdmg = 1;
        set_physdmg = 1;
        set_mit1 = 0;
        set_mit2 = 0;
        set_core = 0;
        set_water = 1;
        set_fire = 1;
        set_wind = 1;
        set_earth = 1;
        set_dark = 1;
        set_holy = 1;
        set_poison = (zone != null && game_version >= 1694 && game_version <= 1695) ? 2 : 1;
        set_exp = 0;
        set_training = 0;
        set_mana = 0;
        set_squirrel_drop = 1;
        set_squirrel_rate = 100;
        for (EquipmentSet set : sets.values()) {
            set.current_items = 0;
            set.min_quality = null;
            set.min_upgrade = -1;
        }
    }

    public void checkAmbush() {
        if (passives.get("Ambush").enabled) {
            ambushing = true;
            ambush_bonus = passives.get("Ambush").getBonus();
        }
    }

    public void enablePassives(String[] names) {
        Set<String> keys = passives.keySet();
        for (String key : keys) {
            passives.get(key).enabled = false;
        }
        for (String name : names) {
            if (passives.containsKey(name)) {
                passives.get(name).enabled = true;
            }
        }
        refreshStats();
    }

    public void applyGear() {
        clear_gear_stats();
        if (equipment.get("MH") != null) {
            String mh = equipment.get("MH").name.toLowerCase();
            if(mh.equals("tsury finke")) {
                if (passives.get("Tsury Finke").available) {
                    equipment.get("MH").upgrade = passives.get("Tsury Finke").lvl;
                }
                equipment.get("MH").quality = switch (equipment.get("MH").upgrade / 10) {
                    default -> Quality.Poor;
                    case 1 -> Quality.Flawed;
                    case 2 -> Quality.Normal;
                    case 3 -> Quality.Good;
                    case 4 -> Quality.Superior;
                    case 5 -> Quality.Exceptional;
                    case 6 -> Quality.Divine;
                    case 7 -> Quality.Legendary;
                    case 8 -> Quality.Mythic;
                    case 9, 10 -> Quality.Godly;
                };
                equipment.get("MH").calcStats();
                weapon_type = "dagger";
            } else {
                if (mh.contains("dagger")) weapon_type = "dagger";
                if (mh.contains("bow")) weapon_type = "bow";
                if (mh.contains("book")) weapon_type = "book";
                if (mh.contains("sword")) weapon_type = "sword";
                if (mh.contains("wand")) weapon_type = "wand";
                if (mh.contains("spear")) weapon_type = "spear";
                if (mh.contains("knuckles")) weapon_type = "knuckles";
            }
        }
        for (Map.Entry<String, Equipment> slot : equipment.entrySet()) {
            Equipment item = slot.getValue();
            if (item.name != null && !item.name.equals("None")) {
                gear_atk += item.atk;
                gear_def += item.def;
                gear_hit += item.hit;
                gear_speed += item.speed;
                gear_int += item.intel;
                gear_res += item.resist;
                gear_hp += item.hp;
                gear_water += item.water;
                gear_fire += item.fire;
                gear_earth += item.earth;
                gear_wind += item.wind;
                gear_light += item.light;
                gear_dark += item.dark;
                gear_crit += item.crit;
                gear_burn += item.burn;
                gear_stun += item.stun;
                finke_bonus += item.TF;
                gear_analyze += item.analyze;
                gear_barrier += item.barrier;
                gear_potion += item.potion;
                dodge += item.dodge;
                add_resist("Fire", item.fire_res * 0.01);
                add_resist("Water", item.water_res * 0.01);
                add_resist("Wind", item.wind_res * 0.01);
                add_resist("Earth", item.earth_res * 0.01);
                add_resist("Light", item.light_res * 0.01);
                add_resist("Dark", item.dark_res * 0.01);
                add_resist("Magic", item.magic_res * 0.01);
                add_resist("Physical", item.phys_res * 0.01);
                String set_type = item.displayName;
                if (set_type.equals("Windy")) set_type = "Leather";
                if (set_type.equals("Bronze")) set_type = "Iron";
                if (set_type.equals("Squirrel_2")) set_type = "Squirrel";
                if (sets.containsKey(set_type)) {
                    sets.get(set_type).addItem(item.quality, item.upgrade);
                }
            }
        }
        for (EquipmentSet set : sets.values()) {
            if (set.completed()) {
                enableSet(set.bonus, set.min_quality, set.min_upgrade);
            }
        }
        mp_cost_mult *= 1 + set_core;
        mp_cost_mult *= 1 - set_mana;
        if (set_mit1 > 0) add_resist("All", set_mit1);
        if (set_mit2 > 0) add_resist("All", set_mit2);
    }

    public void refreshStats() {
        shield_max = 0;
        hp_mult = 1;
        mp_mult = 1;
        atk_mult = 1;
        int_mult = 1;
        def_mult = 1;
        res_mult = 1;
        hit_mult = 1;
        speed_mult = 1;
        dodge_mult = 1;
        dodge = 0;
        dmg_mult = 1;
        dmg_taken_mult = 1;
        wind_dmg_mult = 1;
        holy_dmg_mult = 1;
        ult_pill = 1;
        poison_mult = 1;
        ailment_res = 1;
        poison_res = 0;
        exp_mult = 1;
        gear_exp_mult = 1;
        cast_speed_mult = 1;
        pill_cast_speed_mult = 1;
        delay_speed_mult = 1;
        mana_regen_mult = 1;
        core_mult = 0;
        core_cdr_add = 0;
        core_mult_mult = 1;
        core_quality = 0;
        counter_strike = 0;
        multi_arrows = 0;
        bless_boost = 1;
        bless_duration = 0;
        analyze_mult = 0;
        analyze_speed = 1;
        potion_effect = 1;
        hp_potion_effect = 1;
        pill_effect = 1;
        berserk_dmg = 0;
        vampiric = 0;
        surv_instinct = false;
        critical_poison = false;
        mp_cost_mult = 1;
        combo = 0;

        core_atkdam = 1;
        core_intdam = 1;
        core_poison = 1;
        core_critdmg = 1;
        core_manacost = 1;
        core_item_drop = 1;
        core_exp = 1;

        potion_effect *= 1 + 0.02 * Math.max(passives.get("Potion Inventor").lvl - 10, 0);
        if (name.equals("Alchemist")) potion_effect *= 1 + passives.get("Potion Slots").getBonus();
        pill_effect *= 1 + (name.equals("Alchemist") ? 0.03 : 0.01) * passives.get("Pill Inventor").lvl;
        atk_mult *= 1.0 + passives.get("Attack Boost").getBonus();
        speed_mult *= 1.0 + passives.get("Speed Boost").getBonus();
        gear_exp_mult *= 1.0 + passives.get("Exp Boost").getBonus();
        def_mult *= 1.0 + passives.get("Defense Boost").getBonus();
        dodge_mult *= 1.0 + passives.get("Dodge").getBonus();
        counter_strike = passives.get("Counter Strike").getBonus();
        hit_mult *= 1.0 + passives.get("Hit Boost").getBonus();
        hit_mult *= 1.0 + passives.get("Concentration").getBonus();
        int_mult *= 1.0 + passives.get("Int Boost").getBonus();
        res_mult *= 1.0 + passives.get("Res Boost").getBonus();
        ailment_res *= 1.0 + passives.get("Ailment Res").getBonus();
        analyze_mult += passives.get("Smart Analyze").getBonus();
        analyze_speed *= 1.0 - passives.get("Speedy Analyze").getBonus();
        cast_speed_mult *= 1.0 - passives.get("Casting Boost").getBonus();
        cast_speed_mult *= 1.0 + (passives.get("Concentration").getBonus() > 0 ? 0.25 : 0);
        delay_speed_mult *= 1.0 + (passives.get("Concentration").getBonus() > 0 ? 0.25 : 0);
        bless_boost *= 1.0 + passives.get("Bless Mastery").getBonus();
        bless_duration = passives.get("Bless Mastery").getBonus2();
        if (game_version >= 1681) {
            hp_potion_effect *= 1.0 + passives.get("HP Boost").getBonus();
        }
        hp_mult *= 1.0 + passives.get("HP Boost").getBonus();
        hp_regen = passives.get("HP Regen").getBonus();
        drop_mult = 1 + passives.get("Drop Boost").getBonus();
        core_mult = passives.get("Drop Boost").getBonus();
        if (passives.get("Multi Arrows").enabled) {
            multi_arrows = passives.get("Multi Arrows").getBonus();
        }
        if (passives.get("Core Boost").enabled) {
            core_mult = passives.get("Core Boost").getBonus();
        }
        vampiric += passives.get("Blood Drain").getBonus();
        surv_instinct = passives.get("Survival Instinct").enabled;
        p_mp_cost_add = 0;
        p_mp_cost_mult = 1;
        applyGear();

        dmg_mult *= 1.0 + passives.get("Dagger Mastery").getBonus("dagger");
        dmg_mult *= 1.0 + passives.get("Fist Mastery").getBonus("knuckles");
        dmg_mult *= 1.0 + passives.get("Sword Mastery").getBonus("sword");
        dmg_mult *= 1.0 + passives.get("Spear Mastery").getBonus("spear");
        dmg_mult *= 1.0 + passives.get("Bow Mastery").getBonus("bow");
        dmg_mult *= 1.0 + passives.get("Wand Mastery").getBonus("wand");
        dmg_mult *= 1.0 + passives.get("Book Mastery").getBonus("book");
        dmg_mult *= 1.0 + passives.get("Weapon Mastery").getBonus();
        dmg_mult *= 1.0 + passives.get("Dual Wield").getBonus();
        dmg_mult *= 1.0 + passives.get("Concentration").getBonus();
        dmg_mult *= 1.0 + passives.get("True Sight").getBonus();
        dmg_mult *= 1.0 + passives.get("Stealth").getBonus();
        poison_mult *= 1.0 + passives.get("Stealth").getBonus();
        poison_mult *= 1.0 + passives.get("Poison Boost").getBonus();
        wind_dmg_mult *= 1.0 + passives.get("Divine Boost").getBonus();
        holy_dmg_mult *= 1.0 + passives.get("Divine Boost").getBonus();
        critical_poison = passives.get("Critical Poison").enabled;
        gear_crit += passives.get("Critical Poison").getBonus();

        stat_milestone = 0;
        for (PassiveSkill p : passives.values()) {
            if (p.class_type && p.lvl >= 120) stat_milestone += 0.04 + 0.002 * (p.lvl - 120);
        }
        if (cores != null) {
            for (int id : cores.keySet()) {
                cores.get(id).applyStats(this, id);
            }
        }
        if (pill != null) pill.applyEffects(this);
        for (Map.Entry<String, PassiveSkill> passive : passives.entrySet()) {
            if (passive.getValue().enabled) {
                p_mp_cost_add += passive.getValue().mp_add;
                p_mp_cost_mult *= 1 + passive.getValue().mp_mult;
//                mana_regen_mult /= 1 + passive.getValue().mp_mult;
            }
        }
        for (Map.Entry<String, ActiveSkill> active : active_skills.entrySet()) {
            if (active.getValue().enabled) {
                if (active.getValue().name.equals("Elemental Blast")) eblast_enabled = true;
                if (active.getValue().name.equals("Holy Light"))
                    holylight_enabled = true;
                if (active.getValue().name.equals("Prayer") && Main.game_version >= 1568)
                    prayer_enabled = true;
                if (active.getValue().name.equals("Aura Blade")) aurablade_enabled = true;
            }
        }
        atk = base_atk * ult_pill + gear_atk * (1 + 0.01 * getResearchLvl("Equip Atk")) ;
        def = base_def * ult_pill + gear_def * (1 + 0.01 * getResearchLvl("Equip Def"));
        intel = base_int * ult_pill + gear_int * (1 + 0.01 * getResearchLvl("Equip Int"));
        resist = (base_res * ult_pill + gear_res * (1 + 0.01 * getResearchLvl("Equip Res"))) * set_res;
        hit = (base_hit * ult_pill + gear_hit * (1 + 0.01 * getResearchLvl("Equip Hit"))) * set_hit;
        speed = base_speed * ult_pill + gear_speed * (1 + 0.01 * getResearchLvl("Equip Spd"));
        hp_max = base_hp_max + gear_hp * (1 + 0.01 * getResearchLvl("Equip HP"));
        mp_max = (resist * 3 + intel) * mp_mult;

        gear_exp_mult *= 1.0 + set_exp * (1 + 0.01 * Math.max(0, getHighestCL() - cl));

        if (passives.get("Fire Resistance").enabled) {
            add_resist("Fire", passives.get("Fire Resistance").getBonus());
        }
        if (passives.get("Earth Resistance").enabled) {
            add_resist("Earth", passives.get("Earth Resistance").getBonus());
        }
        if (passives.get("Divine Boost").enabled) {
            add_resist("All", passives.get("Divine Boost").getBonus());
        }
        if (passives.get("Fiery Aura").enabled) {
            add_resist("Poison", passives.get("Fiery Aura").getBonus());
        }
    }

    public void add_resist(String type, double value) {
        switch (type) {
            case "Physical" -> phys_res = 1.0 - (1.0 - phys_res) * (1.0 - value);
            case "Magic" -> magic_res = 1.0 - (1.0 - magic_res) * (1.0 - value);
            case "Fire" -> fire_res = 1.0 - (1.0 - fire_res) * (1.0 - value);
            case "Water" -> water_res = 1.0 - (1.0 - water_res) * (1.0 - value);
            case "Earth" -> earth_res = 1.0 - (1.0 - earth_res) * (1.0 - value);
            case "Wind" -> wind_res = 1.0 - (1.0 - wind_res) * (1.0 - value);
            case "Light" -> light_res = 1.0 - (1.0 - light_res) * (1.0 - value);
            case "Dark" -> dark_res = 1.0 - (1.0 - dark_res) * (1.0 - value);
            case "Poison" -> poison_res = 1.0 - (1.0 - poison_res) * (1.0 - value);
            case "All" -> {
                phys_res = 1.0 - (1.0 - phys_res) * (1.0 - value);
                magic_res = 1.0 - (1.0 - magic_res) * (1.0 - value);
                fire_res = 1.0 - (1.0 - fire_res) * (1.0 - value);
                water_res = 1.0 - (1.0 - water_res) * (1.0 - value);
                earth_res = 1.0 - (1.0 - earth_res) * (1.0 - value);
                wind_res = 1.0 - (1.0 - wind_res) * (1.0 - value);
                light_res = 1.0 - (1.0 - light_res) * (1.0 - value);
                dark_res = 1.0 - (1.0 - dark_res) * (1.0 - value);
            }
        }
    }

    public void clear_gear_stats() {
        weapon_type = null;
        gear_atk = 0;
        gear_def = 0;
        gear_hit = 0;
        gear_speed = 0;
        gear_int = 0;
        gear_res = 0;
        gear_hp = 0;
        gear_water = 0;
        gear_fire = 0;
        gear_earth = 0;
        gear_wind = 0;
        gear_light = 0;
        gear_dark = 0;
        gear_no_elem = 0;
        gear_crit = 0;
        gear_crit_dmg = 0;
        gear_burn = 0;
        gear_stun = 0;
        finke_bonus = 0;
        gear_analyze = 0;
        gear_barrier = 0;
        gear_potion = 0;
        phys_res = base_phys_res;
        magic_res = base_magic_res;
        water_res = base_water_res;
        fire_res = base_fire_res;
        earth_res = base_earth_res;
        wind_res = base_wind_res;
        light_res = base_light_res;
        dark_res = base_dark_res;
        poison_res = 0;
        disableSet();
    }

    public void clear_skills_recorded_data() {
        for (ActiveSkill skill : active_skills.values()) {
            if (skill != null) {
                skill.clear_recorded_data();
            }
        }
        weak_a.clear_recorded_data();
        weak_i.clear_recorded_data();
        counter_dodge_log.clear_recorded_data();
        counter_strike_log.clear_recorded_data();
    }

    public void setCLML(int cl, int ml) {
    }

    public ActiveSkill getWeakSkill() {
        if (atk > intel) {
            return weak_a;
        } else {
            return weak_i;
        }
    }

    public double getPrepare_hps() {
        return getHp_max() * (0.011 + 0.000225 * prepare.lvl);
    }

    public double getPrepare_mps() {
        return getMp_regen() + getMp_max() * (0.0056 + 0.00011 * prepare.lvl);
    }

    public double getMp_regen() {
        if (tier >= 4) {
            return getMp_max() / 360.0 * mana_regen_mult * 0.5;
        } else {
            return getMp_max() / 360.0 * mana_regen_mult;
        }
    }

    public double getHp_max() {
        return hp_max * hp_mult;
    }

    public String getHp_max_string() {
        double num = getHp_max();
        String pretty;
        if (num > 15000) {
            pretty = dfm.format(num / 1000) + "k";
        } else {
            pretty = String.valueOf((int) num);
        }
        return pretty;
    }

    public void setHp(double hp) {
//        double old = this.hp;
        this.hp = Math.min(getHp_max(), hp);
//        System.out.println(old + " -> " + this.hp);
    }

    public void setHp(double hp, double overheal) {

        this.hp = Math.min(getHp_max() * (1 + overheal), hp);

    }

    public void doDamage(double dmg) {
        dmg *= dmg_taken_mult;
        dmg = dmg < 1 ? 1 : dmg;
        if (shield > dmg) {
            shield -= dmg;
        } else {
            hp -= dmg - shield;
            shield = 0;
        }
        if (hp < 1 && surv_instinct) {
            hp = 1;
            surv_instinct = false;
        }
    }

    public double getMp_max() {
        return getResist() * 3 + getIntel();
    }

    public double getMp_max_no_buffs() {
        return getResist_no_buffs() * 3 + getIntel_no_buffs();
    }

    public void setMp(double mp) {
        this.mp = Math.min(getMp_max(), mp);
    }

    public double getAtk() {
        return atk * atk_mult * (1 + blessed) + empower_hp * getHp_max();
    }

    public double getAtk_no_buffs() {
        return atk * (atk_mult);
    }

    public double getDef() {
        return def * def_mult * (1 + blessed - def_break - mark);
    }

    public double getDef_no_buffs() {
        return def * (def_mult);
    }

    public double getIntel() {
        return intel * int_mult * (1 + blessed);
    }

    public double getIntel_no_buffs() {
        return intel * (int_mult);
    }

    public double getResist() {
        if (game_version >= 1705) {
            return resist * res_mult * (1 - res_break + blessed - mark);
        } else {
            return resist * res_mult * (1 - res_break + blessed);
        }
    }

    public double getResist_no_buffs() {
        return resist * (res_mult);
    }

    public double getGear_res() {
        if (game_version >= 1705) {
            return getResist() - base_res * res_mult * (1 - res_break + blessed - mark);
        } else {
            return getResist() - base_res * res_mult * (1 - res_break + blessed);
        }
    }

    public double getHit() {
        return hit * hit_mult;
    }

    public double getHit_no_buffs() {
        return hit * hit_mult;
    }

    public double getSpeed() {
        return speed * speed_mult * slow;
    }

    public double getSpeed_no_buffs() {
        return speed * speed_mult;
    }

    public double getDark() {
        return dark;
    }

    public double getWater() {
        return water;
    }

    public double getFire() {
        return fire;
    }

    public double getWind() {
        return wind;
    }

    public double getEarth() {
        return earth;
    }

    public double getLight() {
        return light;
    }

    public void setLight(double light) {
        this.light = light;
    }

    public double getWater_res() {
        return water_res;
    }

    public double getFire_res() {
        return fire_res;
    }

    public double getWind_res() {
        return wind_res;
    }

    public double getEarth_res() {
        return earth_res;
    }

    public double getLight_res() {
        return light_res;
    }

    public double getDark_res() {
        return dark_res;
    }

    public double getPhys_res() {
        return phys_res;
    }

    public double getMagic_res() {
        return magic_res;
    }

    public double getDmg_mult() {
        double mult = 1.0;
        mult *= charge;
        //if (charge > 1) System.out.println(charge);
        mult *= 1.0 - weaken;
        return dmg_mult * mult;
    }

    public double getPotion_effect(boolean health) {
        return potion_effect * (1 + gear_potion) * (health ? hp_potion_effect : 1);
    }

    public double getCrit_chance() {
        return base_crit_chance + gear_crit;
    }

    public double getCrit_damage() {
        if (game_version < 1681) {
            return base_crit_damage + gear_crit_dmg + (core_critdmg - 1);
        } else {
            return (base_crit_damage + gear_crit_dmg) * core_critdmg;
        }
    }

    public double stealthDelay() {
        double delay = passives.get("Stealth").enabled ? 1.2 * (1 + 0.02 * passives.get("Stealth").lvl) : 0;
        delay += passives.get("Safe Distance").enabled ? passives.get("Safe Distance").getBonus() : 0;
        return delay;
    }

    public double freezeDelay() {
        if (freeze > 0) {
            return 1.5;
        } else {
            return 0;
        }
    }

    public double getDodge_mult() {

        return dodge_mult * (1.0 - mark) * (1.0 - bound);
    }

    public boolean isMulti_hit_override(String skill_name) {
        if (Main.game_version < 1566) return (multi_arrows > 0);
        switch (skill_name) {
            case "Arrow Rain":
            case "Double Shot":
            case "Careful Shot":
            case "Aimed Shot":
            case "Weakening Shot":
                return (multi_arrows > 0);
            default:
                return false;
        }
    }

    public double getAvgStats() {
        if (game_version < 1724 && checkLastSkill("Bless")) {
            return getAvgStats_no_buffs();
        }
        return (getAtk() + getDef() + getIntel() + getResist() + getSpeed() + getHit()) / 6;
    }

    public double getAvgAtkInt() {
        if (game_version < 1724 && checkLastSkill("Bless")) {
            return getAvgAtkInt_no_buffs();
        }
        return (getAtk() + getIntel()) / 2;
    }

    public double getAvgStats_no_buffs() {
        return (getAtk_no_buffs() + getDef_no_buffs() + getIntel_no_buffs() + getResist_no_buffs() + getSpeed_no_buffs() + getHit_no_buffs()) / 6;
    }

    public double getAvgAtkInt_no_buffs() {
        return (getAtk_no_buffs() + getIntel_no_buffs()) / 2;
    }

    public boolean checkLastSkill(String name) {
        if (last_skill == null) return false;
        return last_skill.name.equals(name);
    }

    public int getResearchLvl(String name) {
        if (research_lvls == null) return 0;
        return research_lvls.getOrDefault(name, 0.0).intValue();
    }

    public static double getSpeedMult(double spd1, double spd2) {
        if (game_version >= 1682) {
            return Math.clamp(Math.pow(spd1 / spd2, 0.5), 0.75, 1.5);
        } else {
            return Math.clamp((spd1 + 1000) / (spd2 + 1000), 0.75, 1.5);
        }
    }

    public int getHighestCL() {
        if (tier < 4) {
            return highest_cl;
        } else {
            int highest = 0;
            for (PassiveSkill p : passives.values()) {
                if (p.class_type && p.lvl > highest) highest = p.lvl;
            }
            return highest;
        }
    }
}
