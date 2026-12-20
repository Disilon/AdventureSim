package Disilon;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import static Disilon.Main.df2;
import static Disilon.Main.df2p;
import static Disilon.Main.df4;
import static Disilon.Main.dfe;
import static Disilon.Main.game_version;
import static Disilon.Main.minIfNotZero;
import static Disilon.Main.minTickTime;
import static Disilon.Main.shorthand;
import static Disilon.Main.log;

public class Simulation {
    enum StatusType {death, respawn, combat, prepare, rerolling, delay}

    int sim_limit;
    double time_limit;
    int cl_limit;
    boolean offline;
    double time_mult = 1;
    Player player;
    StatusType status = StatusType.respawn;
    String title = "Default simulation.";
    int crafting_lvl = 20;
    int alchemy_lvl = 20;
    int sim_type = 1;
    double time_to_respawn = 1;
    String skills_info = "";
    String result_info = "";
    String lvling_info = "";
    String short_info = "";

    public Simulation() {
    }

    public Player setupAndRun(Setup setup) {
        sim_type = setup.sim_type;
        if (sim_type == 3) setup.leveling = true;
        sim_limit = setup.simulations;
        cl_limit = setup.sim_cl;
        time_limit = setup.sim_hours;
        player = new Player(setup);
        crafting_lvl = setup.crafting_lvl;
        alchemy_lvl = setup.alchemy_lvl;
        offline = setup.offline;
        Main.balance1 = setup.extra_atk_overkill;
        Main.balance2 = setup.extra_atk_backstab_mult;
        Main.balance3 = setup.crit_overkill_reduced;
        return run();
    }

    public Player runTestResearch(Setup setup, double hours) {
        player = new Player(setup);
        player.test_research(hours * 3600);
        return player;
    }

    public Player run() {
        long startTime = System.nanoTime();
        ActiveSkill skill1 = player.skill1;
        ActiveSkill skill2 = player.skill2;
        ActiveSkill skill3 = player.skill3;
        ActiveSkill skill4 = player.skill4;
        double exp = 0;
        double base_exp = 0;
        double total_time = 0;
        double squirrel_time = 0;
        double death_time = 0;
        double prepare_time = 0;
        double min_time = 9999;
        double max_time = 0;
        double squirrel_min_time = 9999;
        double squirrel_max_time = 0;
        int total_casts = 0;
        int min_casts = 999;
        int max_casts = 0;
        double overkill = 0;
        double dot_overkill = 0;
        double ignore_deaths = 0;
        double healed = 0;
        int kills = 0;
        double kills_drop = 0;
        int cleared = 0;
        int failed = 0;
        double steal_count = 0;
        double extra_sum = 0;
        double delta;
        double delta_sum = 0;
        int delta_count = 0;
        double oom_time = 0;
        double weapon_switch = 0;
        player.damage_taken = 0;
        player.dot_tracking = 0;
        player.overkill = 0;
        player.berserk_damage_taken = 0;
        player.research_slots_stat = 0;
        player.rp_drain = 0;
        player.maincrafting_time = 0;
        player.potion_sidecraft_time = 0;
        player.pill_sidecraft_time = 0;
        player.combat_potion_sidecraft_time = 0;
        title = player.zone.toString();
        time_to_respawn = player.zone.getTime_to_respawn();
        time_mult = offline ? player.zone.getZoneOfflineMult() : 1;
        time_limit = time_limit * time_mult;
        StringBuilder result = new StringBuilder();
        StringBuilder skills_log = new StringBuilder();
        StringBuilder lvling_log = new StringBuilder();
        StringBuilder short_result = new StringBuilder();
        player.setHp(player.getHp_max());
        player.setMp(player.getMp_max());
        player.debuffs.clear();
        player.buffs.clear();
        player.check_buffs();
        player.check_debuffs();
        player.zone.disable_squirrel_passive = player.set_squirrel_drop > 1;
        player.zone.rerollSeed();
        player.zone.squirrel_counter = 0;
        player.sortResearchWeights();
        double item_drop = 1 + 0.01 * player.research_lvls.getOrDefault("Drop rate", 0.0).intValue();
        item_drop *= player.drop_mult;
        item_drop *= 1 + 0.01 * player.getBestiaryMedals(10000);
        item_drop *= 1 + player.zone.getRoughItemDropBonus(player);
        item_drop *= player.core_item_drop;
        boolean end = false;
        if (offline && player.zone.getZoneTimeCap() > 0) {
            time_limit /= (120*60 + player.zone.getZoneTimeCap()) / (120*60);
        }
        delta = offline ? 0.060 : 0.030;
        while (!end) {
            player.target = null;
            double time = 0;
            double cap_time = 0;
            int casts = 0;
            double first_kill = 0;
            double delay_left = 0;
            int skill_cycle = 1;
            ActiveSkill previous_cast = null;
            status = StatusType.respawn;
            player.zone.respawn(Math.round(player.set_squirrel_rate), player);
            player.refreshStats();
            player.checkAmbush();
            player.remove_charge = false;
            player.combo = 0;
            player.shield = player.shield_max;
            player.surv_instinct = player.passives.get("Survival Instinct").enabled;
            if (skill1 != null) skill1.used_in_rotation = 0;
            if (skill2 != null) skill2.used_in_rotation = 0;
            if (skill3 != null) skill3.used_in_rotation = 0;
            if (skill4 != null) skill4.used_in_rotation = 0;
            checkLvlup();
            while (time < time_to_respawn) {
                player.checkPotion(0); //just in case
                delta = minIfNotZero(time_to_respawn - time, player.getNextPotionTime());
                delta = minTickTime(delta, offline);
                time += delta;
                total_time += delta;
                delta_sum += delta;
                delta_count++;
                player.setMp(player.mp + player.getMp_regen() * delta);
                player.checkPotion(delta);
            }
            if (time >= time_to_respawn) {
                status = StatusType.combat;
            }
            if ((System.nanoTime() - startTime) / 1000000 > Main.time_limit) {
                end = true;
            }
            while (status == StatusType.combat) {
                int cycled = 0;
                if (time > 36000 || total_time > 1e11) {
                    end = true; //stop simulations so that we don't freeze
                }
                while (player.casting == null) {
                    if (player.active_skills.get("Bless").enabled && !player.hasBuff("Bless")) {
                        player.casting = player.active_skills.get("Bless");
                    } else {
                        switch (skill_cycle) {
                            case 1 -> {
                                if (skill1 != null && skill1.shouldUse(player, player.skill_setting[0])) {
                                    if (skill1.canCast(player)) {
                                        player.casting = skill1;
                                    } else {
                                        player.casting = player.getWeakSkill();
                                    }
                                    skill1.used_in_rotation++;
                                    cycled = 0;
                                } else {
                                    if (skill1 != null) skill1.used_in_rotation = 0;
                                    if (log.contains("skill_rotation")) System.out.println("Skill 1 skipped");
                                    skill_cycle++;
                                    cycled++;
                                }
                            }
                            case 2 -> {
                                if (skill2 != null && skill2.shouldUse(player, player.skill_setting[1])) {
                                    if (skill2.canCast(player)) {
                                        player.casting = skill2;
                                    } else {
                                        player.casting = player.getWeakSkill();
                                    }
                                    skill2.used_in_rotation++;
                                    cycled = 0;
                                } else {
                                    if (skill2 != null) skill2.used_in_rotation = 0;
                                    if (log.contains("skill_rotation")) System.out.println("Skill 2 skipped");
                                    skill_cycle++;
                                    cycled++;
                                }
                            }
                            case 3 -> {
                                if (skill3 != null && skill3.shouldUse(player, player.skill_setting[2])) {
                                    if (skill3.canCast(player)) {
                                        player.casting = skill3;
                                    } else {
                                        player.casting = player.getWeakSkill();
                                    }
                                    skill3.used_in_rotation++;
                                    cycled = 0;
                                } else {
                                    if (skill3 != null) skill3.used_in_rotation = 0;
                                    if (log.contains("skill_rotation")) System.out.println("Skill 3 skipped");
                                    skill_cycle++;
                                    cycled++;
                                }
                            }
                            case 4 -> {
                                if (skill4 != null && skill4.shouldUse(player, player.skill_setting[3])) {
                                    if (skill4.canCast(player)) {
                                        player.casting = skill4;
                                    } else {
                                        player.casting = player.getWeakSkill();
                                    }
                                    skill4.used_in_rotation++;
                                    cycled = 0;
                                } else {
                                    if (skill4 != null) skill4.used_in_rotation = 0;
                                    if (log.contains("skill_rotation")) System.out.println("Skill 4 skipped");
                                    skill_cycle = 1;
                                    cycled++;
                                }
                            }
                        }
                        if (player.passives.get("Patient Counter").enabled) {
                            if (player.hasBuff("Tea")) {
                                player.casting = player.active_skills.get("Wait Patiently");
                                cycled = 0;
                                skill_cycle = 1;
                            }
                        }
                        if (cycled >= 5) {
                            player.casting = player.getWeakSkill();
                            cycled = 0;
                            skill_cycle = 1;
                        }
                        if (skill1 != null && skill1.canCast(player)) {
                            if (skill1.name.equals("Dispel") && player.zone.getEnemyBuffCount() > 0) {
                                player.casting = skill1;
                                switch (skill_cycle) {
                                    case 1 -> {
                                        if (skill1 != null) skill1.used_in_rotation++;
                                    }
                                    case 2 -> {
                                        if (skill2 != null) skill2.used_in_rotation++;
                                    }
                                    case 3 -> {
                                        if (skill3 != null) skill3.used_in_rotation++;
                                    }
                                    case 4 -> {
                                        if (skill4 != null) skill4.used_in_rotation++;
                                    }
                                }
                            }
                            if ((skill1.name.equals("Careful Shot") && player.zone.getMaxEnemyHp() < skill1.use_setting) ||
                                    (skill1.name.equals("Throw Sand") && skill1.use_setting == 2 && Arrays.stream(player.zone.enemies).noneMatch(e -> e.active && (e.smoked > 0 || e.bound > 0)))) {
                                player.casting = skill1;
                                skill_cycle = 1; //resets rotation, should be fine for CS
                                if (skill1 != null) skill1.used_in_rotation = 0;
                                if (skill2 != null) skill2.used_in_rotation = 0;
                                if (skill3 != null) skill3.used_in_rotation = 0;
                                if (skill4 != null) skill4.used_in_rotation = 0;
                            }
                        }

                    }
                    if (player.casting != null) {
                        player.casting.startCastPlayer(player, offline, time, total_time);
                    }
                }
                for (int i = 0; i < 9; i++) {
                    Enemy enemy = player.zone.enemies[i];
                    if (enemy.active) {
                        if (enemy.casting == null) {
                            ActiveSkill enemyCast = enemy.getCasting(player);
                            enemyCast.startCast(enemy, player, offline, time, total_time);
                        }
                    }
                }
                if (player.zone == Zone.Boss) {
//                    player.gear_potion = 0.25;
//                    if (time - weapon_switch >= 1) {
//                        player.weapon_type = "bow";
//                        player.gear_potion = 0;
//                    }
//                    if (player.hp < player.getHp_max() * 0.6 && player.potions[0].cooldown <= 1.0) {
//                        weapon_switch = time;
//                        player.weapon_type = "cauldron";
//                        player.gear_potion = 0.25;
//                    }
                }
                if (player.casting != null) delta = Math.min(delta, player.casting.calculate_delta(player));
                delta = Math.min(delta, player.zone.calculateDelta());
                delta = minIfNotZero(delta, player.getNextPotionTime());
                delta = minTickTime(delta, offline);
                time += delta;
                total_time += delta;
                delta_sum += delta;
                delta_count++;
                player.setMp(player.mp + player.getMp_regen() * delta);
                player.checkPotion(delta);
                if (player.casting != null) {
                    if (player.casting.cast > 0) {
                        if (player.casting.progressCast(player, delta)) {
                            player.casting.used++;
                            player.current_skill_hit = false;
                            player.check_debuffs();
                            player.check_buffs();
                            if (player.casting.hit > 0) {
                                casts++;
                                total_casts++;
                                if (player.casting.name.equals("Steal")) {
                                    steal_count += 1 + 0.05 * player.casting.lvl;
                                }
                                if (player.target == null) {
                                    player.target = player.zone.getRandomEnemy(player.casting.name);
                                }
                                if (player.casting.aoe || player.isMulti_hit_override(player.casting.name)) {
                                    for (Enemy enemy : player.zone.enemies) {
                                        if (enemy.active) {
                                            double dmg = player.casting.attack(player, enemy, 0, time);
                                            if (dmg > 0) {
                                                enemy.doDamage(dmg);
                                                if (player.casting.name.equals("Careful Shot") && enemy.hp <= 0) {
                                                    kills_drop += 0.5;
                                                }
                                                if (player.charge > 1) player.remove_charge = true;
                                            }
                                        }
                                    }
                                } else {
                                    if (player.target != null) {
                                        if (player.casting.random_targets) {
                                            LinkedHashMap<Actor, Integer> targets =
                                                    player.zone.getRandomTargets_chance(player.casting.hits,
                                                            player.target);
                                            targets.forEach((key, value) -> {
                                                double dmg = player.casting.attack(player, key, value, 0);
                                                if (dmg > 0) {
                                                    key.doDamage(dmg);
                                                    if (player.charge > 1) player.remove_charge = true;
                                                }
                                            });
                                        } else {
                                            double dmg = player.casting.attack(player, player.target, 0, time);
                                            if (dmg > 0) {
                                                player.target.doDamage(dmg);
                                                if (player.casting.name.equals("Careful Shot") && player.target.hp <= 0) {
                                                    kills_drop += 0.5;
                                                }
                                                if (player.charge > 1) player.remove_charge = true;
                                            }
                                        }
                                        player.target = null;
                                    }
                                }
                                player.tick_buffs(true);
                            } else {
                                double previous_hp = player.hp;
                                player.casting.use(player, time);
                                if (player.casting.heal) {
                                    healed += player.hp - previous_hp;
                                }
                                if (player.casting.name.contains("Analyze")) {
                                    player.zone.stats.recordAnalyze(player.zone.enemies[0], player);
                                    player.tick_buffs(true);
                                    player.zone.enemies[0].setHp(0);
                                    for (int i = 1; i < player.zone.enemies.length; i++) {
                                        player.zone.enemies[i].active = false;
                                    }
                                } else {
                                    player.tick_buffs(false);
                                }
                            }
                            player.casting.finish_cast(player, false);
                        }
                    } else if (player.casting.delay >= 0) {
                        if (player.casting.progressDelay(player, delta)) {
                            player.casting = null;
                        }
                    }
                } else {
                    oom_time += delta;
                }
                player.applyPendingEffects();
                for (int i = 0; i < 9; i++) {
                    Enemy enemy = player.zone.enemies[i];
                    if (enemy.active) {
                        enemy.setMp(enemy.mp + enemy.getMp_regen() * delta);
                        if (enemy.hp <= 0) {
                            if (first_kill == 0) first_kill = time;
                            double extra_reward = player.zone.getExtraReward(time);
                            extra_sum += extra_reward;
                            double base_overkill = enemy.hp;
                            if (player.last_skill.isSingleTarget() && !player.isMulti_hit_override(player.last_skill.name) && player.set_core > 0 && player.set_core > Math.random()) {
                                enemy.setHp(0.0);
                            }
                            player.overkill -= enemy.hp;
//                        for (Debuff d : enemy.debuffs) {
//                            if (d.dmg > 0) dot_overkill += d.getMaxTotalDmg();
//                        }
                            double exp_gain = enemy.exp * player.getExpMult(extra_reward) * player.hard_reward;
                            exp_gain *= 1 + player.getBestiaryBonus(enemy.name);
                            base_exp += enemy.exp * player.hard_reward * (1 + player.getBestiaryBonus(enemy.name));
                            if (enemy.name.equals("Squirrel Mage")) {
                                exp_gain *= player.getSquirrelMult(player.zone.level);
                                double nuts = player.zone.level * 0.005;
                                nuts *= player.getSquirrelMult(player.zone.level);
                                nuts *= item_drop;
                                if (player.checkLastSkill("Careful Shot")) nuts *= 1.5;
                                player.zone.stats.nuts += nuts;
                            }
                            if (player.enemy_min_lvl_enabled && (game_version == 1638 || game_version >= 1658 || !enemy.name.equals("Squirrel Mage"))) {
                                exp_gain *= 1 + 0.005 * player.enemy_min_lvl;
                            }
                            if (player.lvling) player.increment_exp(exp_gain);
                            exp += exp_gain;
                            kills++;
                            if (!enemy.name.equals("Squirrel Mage") && game_version < 1621 && player.zone.allowsSquirrel()) {
                                player.zone.squirrel_counter++;
                            }
                            player.zone.stats.recordKill(enemy);
                            if (!player.last_skill.name.contains("Analyze") || game_version >= 1648) {
                                if (player.lvling) {
                                    player.levelActives();
                                    player.levelTF(enemy);
                                }
                            }
                            if (!player.last_skill.name.contains("Analyze")) {
                                player.zone.stats.recordOverkill(enemy, player, base_overkill, extra_reward);
                            }
                            if (player.last_skill.name.equals("Analyze2")) {
                                player.zone.stats.recordOverkill(enemy, player, enemy.getHp_max()/10, extra_reward);
                            }
                            if (log.contains("enemy_death_stat") && enemy.casting != null) {
                                System.out.println(enemy.name + " died while " + "casting " + enemy.casting.name + " cast time left: " +
                                        df4.format(enemy.casting.cast) + " delay left: " + df4.format(enemy.casting.delay) + " at " + df2.format(time) + "s");
                                System.out.println(player.name + " alive with " + (int) player.hp + " hp(" + df2.format(player.hp/player.getHp_max()*100) +
                                        "%) " + (int) player.mp + " mp(" + df2.format(player.mp/player.getMp_max()*100) + "%)");
                            }
                            if (player.target == enemy) player.target = null;
                            enemy.active = false;
                            enemy.casting = null;
                        }
                        if (enemy.active && enemy.casting != null) {
                            if (enemy.casting.cast > 0) {
                                if (enemy.casting.progressCast(enemy, delta)) {
                                    enemy.check_debuffs();
                                    enemy.check_buffs();
                                    if (enemy.casting.hit > 0) {
                                        double dmg = 0;
                                        if (previous_cast != null && (time - previous_cast.last_casted_at) < 0.5) {
                                            dmg = previous_cast.attack(enemy, player, enemy.casting.hits, time);
                                        } else {
                                            dmg = enemy.casting.attack(enemy, player, 0, time);
                                            previous_cast = enemy.casting;
                                            previous_cast.last_casted_at = time;
                                        }
                                        if (player.passives.get("Patient Counter").enabled && player.hasBuff("Tea")) {
                                            double mp = player.active_skills.get("Drink Tea").calculate_manacost(player);
                                            mp += player.active_skills.get("Tea Do Ken").calculate_manacost(player); //bugged atm
                                            if (player.mp >= mp) {
                                                player.check_debuffs();
                                                player.check_buffs();
                                                player.active_skills.get("Drink Tea").used++;
                                                player.active_skills.get("Drink Tea").use(player, time);
                                                player.active_skills.get("Drink Tea").finish_cast(player, false);
                                                player.active_skills.get("Tea Do Ken").used++;
                                                double c_dmg = player.active_skills.get("Tea Do Ken").attack(player,
                                                        enemy, 0, time);
                                                if (c_dmg > 0) {
                                                    enemy.doDamage(c_dmg);
                                                    if (player.charge > 1) player.remove_charge = true;
                                                }
                                                player.active_skills.get("Tea Do Ken").finish_cast(player, false);
                                                player.tick_buffs(true);
                                            } else {
                                                if (log.contains("skill_enough_mp")) System.out.println("Patient Counter skipped, not enough mp, cost: " + (int) mp);
                                            }
                                        }
                                        if (dmg > 0) {
                                            player.doDamage(dmg);
                                            player.damage_taken += dmg;
                                            if (enemy.charge > 1) enemy.remove_charge = true;
                                        }
                                        enemy.tick_buffs(true);
//                                System.out.println("Player: " + (int) player.hp + "/" + (int) player.getHp_max() + " " + (int) player.getMp() + "/" + (int) player.getMp_max() + "; Enemy: " + (int) enemy.hp + "/" + (int) enemy.getHp_max());
                                    } else {
                                        enemy.casting.use(enemy, time);
                                        enemy.tick_buffs(false);
                                        player.zone.stats.incrementStats(enemy.name, enemy.casting.name, 0,
                                                0, 0, 1, 0,0);
                                    }
                                    enemy.casting.finish_cast(enemy, false);
                                }
                            } else if (enemy.casting.delay > 0) {
                                if (enemy.casting.progressDelay(enemy, delta)) {
                                    enemy.casting = null;
                                }
                            }
                        }
                        enemy.applyPendingEffects();
                    }
                }
                if (player.hp <= 0 || time >= 36000) {
                    status = StatusType.death;
                    death_time += 15 * 60;
                    player.debuffs.clear();
                    player.buffs.clear();
                    player.pending_debuffs.clear();
                    player.pending_buffs.clear();
                    player.setHp(player.getHp_max());
                    player.setMp(player.getMp_max());
                    player.tick_research(15 * 60);
                    player.resetPotionCd();
                    ignore_deaths += time;
                    failed++;
                    if (log.contains("death") || log.contains("player_death_stat")) {
                        if (player.casting != null && log.contains("player_death_stat")) {
                            System.out.println("Player died while casting " +
                                    player.casting.name + " time left: " + df4.format(player.casting.cast) + " delay left: " + df4.format(player.casting.delay) +
                                    " at " + df2.format(time) + "s");
                            for (int i = 0; i < 9; i++) {
                                Enemy enemy = player.zone.enemies[i];
                                if (enemy.active) {
                                    System.out.println(enemy.name + " alive with " + (int) enemy.hp + " hp(" + df2.format(enemy.hp/enemy.hp_max*100) + "%)");
                                }
                            }
                        } else {
                            System.out.println("Player died at " + df2.format(time));
                            for (int i = 0; i < 9; i++) {
                                Enemy enemy = player.zone.enemies[i];
                                if (enemy.active) {
                                    System.out.println(enemy.name + " alive with " + (int) enemy.hp + " hp(" + df2.format(enemy.hp/enemy.hp_max*100) + "%)");
                                }
                            }
                        }
                    }
                }
                if (player.zone.cleared()) {
                    status = StatusType.delay;
                    cleared++;
                    if (!player.zone.enemies[0].name.equals("Squirrel Mage") && game_version >= 1621 && player.zone.allowsSquirrel()) {
                        player.zone.squirrel_counter++;
                    }
                    if (player.casting != null) {
                        delay_left = player.casting.delay;
                        player.casting = null;
                    }
                    if (player.zone == Zone.Boss) {
                        player.debuffs.clear();
                        player.buffs.clear();
                        player.pending_debuffs.clear();
                        player.pending_buffs.clear();
                        player.setHp(player.getHp_max());
                        player.setMp(player.getMp_max());
                        player.resetPotionCd();
                    } else {
                        player.remove_buff("Charge Up");
                    }
                }
            }

            if (game_version >= 1573 && player.zone.getZoneTimeCap() > 0) {
                if ((time + delay_left + cap_time) < player.zone.getZoneTimeCap())
                    cap_time += player.zone.getZoneTimeCap() - time - delay_left;
            }
            if (cap_time > 0 && player.active_skills.get("Onion Wave").enabled) {
                cap_time = Math.min(cap_time, 10 - time_to_respawn);
            }
            if (cap_time > 0 && !player.checkLastSkill("Analyze")) {
                if (!player.zone.enemies[0].name.equals("Squirrel Mage")) {
                    delay_left += cap_time;
//                    System.out.println("cap_time: " + cap_time + "; delay_left: " + delay_left + "; time:" + (time+delay_left));
                } else {
                    delay_left += time_to_respawn;
                }
            }
//            System.out.println(df2.format(delay_left + time_to_respawn));
            if (player.prepare != null && (status == StatusType.respawn || status == StatusType.rerolling || status == StatusType.delay)) {
                while (player.getPredictedPrepareTime() > 0) {
                    delta = minIfNotZero(player.getPredictedPrepareTime(), player.getNextPotionTime());
                    delta = minTickTime(delta, offline);
                    total_time += delta;
                    time += delta;
                    delta_sum += delta;
                    delta_count++;
                    prepare_time += delta;
//                    delay_left = Math.max(delay_left - delta, 0);
                    if (player.lvling) player.prepare.gainExp(delta * player.skill_exp_mult);
                    player.setHp(player.hp + player.getPrepare_hps() * delta);
                    player.setMp(player.mp + player.getPrepare_mps() * delta);
                    player.tickPotion(delta);
                }
            }
            while (delay_left > 0) {
                delta = minIfNotZero(delay_left, player.getNextPotionTime());
                delta = minTickTime(delta, offline);
                time += delta;
                total_time += delta;
                delay_left -= delta;
                delta_sum += delta;
                delta_count++;
                player.setMp(player.mp + player.getMp_regen() * delta);
                player.checkPotion(delta);
            }
            if (delay_left <= 0 && status == StatusType.delay) status = StatusType.respawn;
            if (status == StatusType.respawn) {
                if (player.zone.enemies[0].name.equals("Squirrel Mage")) {
                    squirrel_time += time;
                    squirrel_min_time = Math.min(squirrel_min_time, time);
                    squirrel_max_time = Math.max(squirrel_max_time, time);
//                    min_casts = Math.min(min_casts, casts);
//                    max_casts = Math.max(max_casts, casts);
                } else {
                    min_time = Math.min(min_time, time);
                    max_time = Math.max(max_time, time);
                    min_casts = Math.min(min_casts, casts);
                    max_casts = Math.max(max_casts, casts);
                }
            }
            //if (status == StatusType.death) status = StatusType.respawn;
            if (player.lvling) {
                player.levelPassives(time);
                player.tick_research(time);
                player.pill.usePill(player, time);
                if (!player.alchemy_consumption_based) {
                    PassiveSkill p = player.getLowestCrafting();
                    if (p != null) {
                        p.gainCraftingExp(time);
                    }
                }
            }

            player.calcConsumables(time);

            if ((cleared + failed) >= 10000000) end = true;
            switch (sim_type) {
                default -> {
                    if ((cleared + failed) >= sim_limit) end = true;
                }
                case 2 -> {
                    if ((total_time + death_time + player.maincrafting_time) >= time_limit * 3600) end = true;
                }
                case 3 -> {
                    if (player.cl >= cl_limit) end = true;
                }
            }
            if (log.contains("fight_end")) System.out.println("Fight ended\n");
        }
        if (offline && player.zone.getZoneTimeCap() > 0) {
            total_time *= (120*60 + player.zone.getZoneTimeCap()) / (120*60);
        }

        total_time /= time_mult;
        min_time /= time_mult;
        max_time /= time_mult;
        double exph = (exp / (total_time + death_time) * 3600);
        double exp_total_bonus = player.getExpMult(1) * (1 + 0.005 * player.getEnemyMinLvl());
        short_result.append(player.zone.name()).append(" Exp/h ").append(dfe.format(exph));
        short_result.append("; RP/h ").append(dfe.format((player.zone.stats.gained_rp / total_time * 3600)));
        result.append("Exp/h: ").append(shorthand(exph)).append(" (");
        result.append(df2.format(exp_total_bonus * 100)).append("%; ");
        result.append(shorthand(base_exp / (total_time + death_time) * 3600)).append(" at 100%)\n");
        double total_potions_per_h = 0;
        for (int i = 0; i < 3; i++) {
            if (player.potions[i] != null) {
                result.append(player.potions[i].getRecordedData(total_time + death_time));
                total_potions_per_h += player.potions[i].used / (total_time + death_time) * 3600;
            }
        }
        if (player.total_potions_thrown > 0) {
            result.append("Combat p. used: ").append(player.total_potions_thrown).append(", per hour: ");
            result.append((int) (player.total_potions_thrown / (total_time + death_time) * 3600));
            total_potions_per_h += player.total_potions_thrown / (total_time + death_time) * 3600;
            result.append(", flask return: ").append((int) (100 - player.total_flask_used * 100.0 / player.total_potions_thrown));
            result.append("%\n");
        }
        if (player.maincrafting_time > 0) {
            result.append("Effective exp/h: ").append(shorthand((exp / (total_time + player.maincrafting_time + death_time) * 3600))).append("\n");
        }
        if (player.prepare != null) {
            result.append("Time preparing: ").append(df2.format(prepare_time / total_time * 100)).append("% " +
                    "\n");
        }
        short_result.append("; potions ").append((int) total_potions_per_h).append(" per hour");
        if (death_time > 0) {
            result.append("Time dead %: ").append(df2.format(death_time / (total_time + death_time) * 100)).append("% \n");
            short_result.append("; potions ").append((int) total_potions_per_h).append(" per hour");
            //result.append("Spawning time: ").append(df2.format(respawning_time)).append("s \n");
            result.append("Exp/h without deaths: ").append(shorthand((exp / (total_time - ignore_deaths) * 3600))).append(
                    "\n");
        }
        if (oom_time > 0) {
            result.append("Time oom %: ").append(df2.format(oom_time / total_time * 100)).append("% " +
                    "\n");
        }
        result.append("Kills/h without deaths: ").append(df2.format(kills / (total_time - ignore_deaths) * 3600)).append(
                "\n");
        result.append("Time to clear: ").append(df2.format(min_time)).append("s - ").append(df2.format(max_time));
        result.append("s; avg: ").append(df2.format((total_time - ignore_deaths - squirrel_time) / (cleared - player.zone.stats.squirrel_spawns))).append("s \n");
        if (player.zone.stats.squirrel_spawns > 0) {
            result.append("Squirrel fight time: ").append(df2.format(squirrel_min_time)).append("s - ").append(df2.format(squirrel_max_time));
            result.append("s; avg: ").append(df2.format(squirrel_time / player.zone.stats.squirrel_spawns)).append("s \n");
        }
        result.append("\nSimulations: ").append(cleared).append("\n");
        result.append("Kills: ").append(player.zone.stats.getKillCount()).append("\n");
        if (extra_sum > kills) {
            result.append("Slow reward mult: ").append(df2.format(extra_sum/kills*100)).append("%\n");
        }
        result.append("Total sim time: ").append(Main.secToTime(total_time + player.maincrafting_time + death_time)).append("\n");
        result.append("Time in combat: ").append(Main.secToTime(total_time));
        result.append(" (").append(df2.format(total_time / 3600)).append(" h)\n");
        if (death_time > 0) {
            result.append("Time dead: ").append(Main.secToTime(death_time)).append("\n");
        }
        if (player.maincrafting_time > 0) {
            result.append("Crafting time: ").append(Main.secToTime(player.maincrafting_time)).append("\n");
        }
        double sidecraft_time = player.potion_sidecraft_time + player.combat_potion_sidecraft_time + player.pill_sidecraft_time;
        if (sidecraft_time > 0) {
            if (player.potion_sidecraft_time > 0) {
                result.append("Potion sidecrafting time: ").append(Main.secToTime(player.potion_sidecraft_time));
                result.append(" (").append(df2.format(player.potion_sidecraft_time / (total_time + player.maincrafting_time + death_time) * 100));
                result.append("%)\n");
            }
            if (player.combat_potion_sidecraft_time > 0) {
                result.append("Combat p. sidecrafting time: ").append(Main.secToTime(player.combat_potion_sidecraft_time));
                result.append(" (").append(df2.format(player.combat_potion_sidecraft_time / (total_time + player.maincrafting_time + death_time) * 100));
                result.append("%)\n");
            }
            if (player.pill_sidecraft_time > 0) {
                result.append("Pill sidecrafting time: ").append(Main.secToTime(player.pill_sidecraft_time));
                result.append(" (").append(df2.format(player.pill_sidecraft_time / (total_time + player.maincrafting_time + death_time) * 100));
                result.append("%)\n");
            }
            double diff = (total_time + player.maincrafting_time + death_time) - sidecraft_time;
            if (diff > 0) {
                if (player.alchemy_consumption_based) {
                    for (int i = 0; i < 1000; i++) {
                        PassiveSkill p = player.getLowestCrafting();
                        if (p != null) {
                            p.gainCraftingExp(diff / 1000);
                        }
                    }
                }
                result.append("Free sidecrafting time: ").append(df2.format(diff / 3600)).append(" hours");
                result.append(" (").append(df2.format(100 - (sidecraft_time / (total_time + player.maincrafting_time + death_time) * 100)));
                result.append("%)\n");
            } else {
                result.append("Deficient sidecrafting time: ").append(df2.format(-diff / 3600)).append(" hours\n");
            }
        }
        result.append("\n");
        if (kills_drop > 0 || item_drop > 1) {
            result.append("Item drop mult: ").append(df2.format((kills + kills_drop) / kills * item_drop)).append(
                    "\n");
        }
        if (steal_count > 0) {
            result.append("Effective steal count: ").append((int) steal_count).append("\n");
        }
        result.append(player.zone.stats.getCoreData(player, total_time, extra_sum/kills));
        result.append(player.zone.stats.getBaseOverkill(player, total_time, offline));

        long executionTime = (System.nanoTime() - startTime) / 1000000;
        result.append("\nSim run time: ").append(executionTime).append("\n");

        skills_log.append("Damage skill casts: ").append(min_casts).append(" - ").append(max_casts);
        skills_log.append("; avg: ").append(df2.format((double) total_casts / (cleared + failed))).append("\n");
        skills_log.append(player.zone.stats.getSpeedData(player));
        skills_log.append("Average Overkill: ").append((int) (player.overkill / kills)).append("(");
        skills_log.append(df2.format(player.zone.stats.overkill_sum / player.zone.stats.kills)).append("%; base: ");
        skills_log.append(df2.format(player.zone.stats.base_overkill_sum / player.zone.stats.kills)).append("%)");
        if (dot_overkill > 0) skills_log.append("; DoT: ").append((int) (dot_overkill / kills));
        skills_log.append("\n");
        skills_log.append(player.getWeakAttackData(cleared + failed));
        if (skill1 != null && !skill1.name.equals("Prepare"))
            skills_log.append(skill1.getRecordedData(cleared + failed));
        if (skill2 != null && !skill2.name.equals("Prepare"))
            skills_log.append(skill2.getRecordedData(cleared + failed));
        if (skill3 != null && !skill3.name.equals("Prepare"))
            skills_log.append(skill3.getRecordedData(cleared + failed));
        if (skill4 != null && !skill4.name.equals("Prepare"))
            skills_log.append(skill4.getRecordedData(cleared + failed));
        if (player.passives.get("Patient Counter").enabled)
            skills_log.append(player.active_skills.get("Wait Patiently").getRecordedData(cleared + failed));
        if (player.counter_strike_log.used > 0)
            skills_log.append(player.counter_strike_log.getRecordedData(cleared + failed));
        if (player.counter_dodge_log.used > 0)
            skills_log.append(player.counter_dodge_log.getRecordedData(cleared + failed));
        if (player.active_skills.get("Execute").hits_total > 0)
            skills_log.append(player.active_skills.get("Execute").getRecordedData(cleared + failed));
        skills_log.append("\n");
        if (player.damage_taken > 0 && cleared > 0) {
            skills_log.append("Average enemy dmg per fight: ").append((int) player.damage_taken / (cleared + failed));
            if (player.dot_tracking > 0) skills_log.append("; DoT: ").append((int) (player.dot_tracking / (cleared + failed)));
            skills_log.append("\n");
        }
        if (player.berserk_damage_taken > 0 && cleared > 0) {
            skills_log.append("Average berserk pill dmg taken per fight: ").append((int) player.berserk_damage_taken / (cleared + failed));
            skills_log.append("\n");
        }
        if (healed > 0 && cleared > 0) {
            skills_log.append("Average heal per fight: ").append((int) healed / (cleared + failed)).append(" \n");
        }
        skills_log.append("\n");
        if (player.zone.max_enemies > 1) {
            skills_log.append("Initial number of enemies seed: ").append(player.zone.initial_seed).append("\n");
//            System.out.println("seed = " + player.zone.initial_seed + " exph = " + shorthand(exph));
        }
        skills_log.append(player.zone.stats.getSkillData(cleared + failed));
        skills_log.append("\n");
        skills_log.append(player.getEquipData());

        if (player.lvling) {
            if (player.milestone_exp_mult != player.old_milestone_exp_mult) {
                lvling_log.append("Milestone exp: ").append(df2.format(player.old_milestone_exp_mult * 100));
                lvling_log.append("% -> ").append(df2.format(player.milestone_exp_mult * 100)).append("%\n");
            }
            if ((int) player.old_cl <= player.getMaxCl()) {
                lvling_log.append("CL: ").append((int) player.old_cl).append(" -> ").append(player.cl).append(" (");
                lvling_log.append(df2.format(player.getCLpercent())).append("%)\n");
            }
            lvling_log.append("ML: ").append((int) player.old_ml).append(" -> ").append(player.ml).append(" (");
            lvling_log.append(df2.format(player.getMLpercent())).append("%)\n");
            for (ActiveSkill a : player.active_skills.values()) {
                if (a.checkEnabled() && a.old_lvl < player.max_skill_lvl) {
                    lvling_log.append(a.name).append(": ").append((int) a.old_lvl).append(" -> ").append(a.lvl).append(" (");
                    lvling_log.append(df2.format(a.getLpercent())).append("%)\n");
                }
            }
            for (PassiveSkill p : player.passives.values()) {
                if ((p.enabled && p.old_lvl < player.max_skill_lvl) || (p.available && p.name.equals("Tsury Finke")) ||
                        p.name.equals("Crafting") || p.name.equals("Smithing") || p.name.equals("Alchemy")) {
                    lvling_log.append(p.name).append(": ").append((int) p.old_lvl).append(" -> ").append(p.lvl).append(" (");
                    lvling_log.append(df2.format(p.getLpercent())).append("%)\n");
                }
            }
            lvling_log.append("RP: ").append((int) player.rp_balance).append("\n");
            lvling_log.append("Research slots used: ").append(df2.format(player.research_slots_stat / (total_time + death_time))).append("\n");
            lvling_log.append("Cost per hour: ").append(df2.format(player.rp_drain / (total_time + death_time) * 3600)).append("\n");
            for (Map.Entry<String, Double> entry : player.research_lvls.entrySet()) {
                double change = entry.getValue() - player.research_old_lvls.getOrDefault(entry.getKey(), 0.0);
                if (change > 0.01) {
                    lvling_log.append(entry.getKey()).append(" +").append(df2.format(change)).append("\n");
                }
            }
            double eqm1 = 1 + 0.01 * Math.floor(player.research_lvls.get("E. Quality mult"));
            double eqm2 = eqm1;
            eqm1 *= 1 + 0.01 * player.passives.get("Crafting").lvl;
            eqm2 *= 1 + 0.01 * player.passives.get("Smithing").lvl;
            lvling_log.append("EQM: ").append(df4.format(eqm1));
            lvling_log.append("/").append(df4.format(eqm2)).append("\n");
//            StringBuilder research = new StringBuilder();
//            research.append(df2.format(player.research_lvls.get("Research slot"))).append("\t");
//            research.append(df2.format(player.research_lvls.get("Research spd"))).append("\t");
//            research.append(df2.format(player.research_lvls.get("Max CL"))).append("\t");
//            research.append(df2.format(player.research_lvls.get("Exp gain"))).append("\t");
//            research.append(df2.format(player.research_lvls.get("Core drop"))).append("\t");
//            research.append(df2.format(player.research_lvls.get("Core quality"))).append("\t");
//            research.append(df2.format(player.research_lvls.get("Sidecraft spd"))).append("\t");
//            research.append(df2.format(player.research_lvls.get("E. Quality mult"))).append("\t");
//            System.out.println(research);
        }
        lvling_info = "";
        if (!lvling_log.isEmpty()) {
            lvling_info = "Gained during simulation: \n" + lvling_log;
        }
        result_info = result.toString();
        skills_info = player.getAllStats() + "\n" + skills_log.toString();
        short_info = short_result.toString();
        return player;
    }

    public void checkLvlup() {
        if (player.name.equals("Alchemist")) {
            player.alchemist_lvl = player.cl;
        }
    }
}
