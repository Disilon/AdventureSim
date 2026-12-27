package Disilon;

import static Disilon.Main.df2;
import static Disilon.Main.df4;
import static Disilon.Main.game_version;
import static Disilon.Main.log;
import static Disilon.Main.shorthand;
import static Disilon.SkillData.potion_skills;
import static java.lang.Math.max;

public class ActiveSkill {
    public String name;
    public ActorStats owner;
    public int lvl;
    public double min;
    public double max;
    public double hit;
    public double mp_mult;
    public double mp;
    public int hits;
    public double cast_mult;
    public double delay_mult;
    public double dmg_mult = 1;
    private double base_min;
    private double base_max;
    private double base_hit;
    public double base_mp;
    public double mp_additive;
    private double base_cast;
    private double base_delay;
    public SkillMod skillMod = SkillMod.Enemy;
    public Scaling scaling;
    public Element element;
    public boolean aoe;
    public boolean heal;
    public String debuff_name;
    public double debuff_duration;
    public double debuff_dmg;
    public double debuff_effect;
    public double base_debuff_duration;
    public double base_debuff_dmg;
    public String buff_name;
    public double buff_duration;
    public double buff_bonus;
    public double base_buff_duration;
    public double base_buff_bonus;
    public double cast;
    public double full_cast;
    public double delay;
    public int used_in_rotation;
    public int used_debuffed;
    public double exp;
    public double hit_chance_sum;
    public double dmg_min_nc;
    public double dmg_max_nc;
    public double dmg_min_c;
    public double dmg_max_c;
    public double dmg_sum_nc;
    public double dmg_sum_c;
    public double extra_dmg_sum;
    public double debuff_chance_sum;
    public double dot_dmg_sum;
    public double mana_used;
    public int used;
    public int attacks_total;
    public int hits_total;
    public int crits_total;
    public double old_lvl;
    public double last_casted_at = 0;
    public boolean random_targets = false;
    public boolean enabled = false;
    public int use_setting;
    public boolean available = true;
    public boolean visible;
    public boolean triggers_counter = true;
    public String weapon_required;
    public boolean attack;
    public double enrage_mult = 1;
    public boolean changes_mod = false;

    public ActiveSkill(ActorStats owner, String name) {
        this.owner = owner;
        this.name = name;
        this.lvl = 0;
        this.attack = false;
    }

    public ActiveSkill(ActorStats owner, String name, double mp, double cast_mult, double delay_mult) {
        this.owner = owner;
        this.name = name;
        this.base_mp = mp;
        this.base_cast = cast_mult;
        this.base_delay = delay_mult;
        this.lvl = 0;
        this.mp_mult = 1;
        this.attack = false;
        setSkill(lvl, SkillMod.Enemy);
    }

    public ActiveSkill(ActorStats owner, String name, int hits, double min, double max, double hit, double mp,
                       double cast_mult, double delay_mult,
                       Scaling scaling, Element element, boolean aoe, boolean heal) {
        this.owner = owner;
        this.name = name;
        this.base_min = min;
        this.base_max = max;
        this.base_hit = hit;
        this.base_mp = mp;
        this.base_cast = cast_mult;
        this.base_delay = delay_mult;
        this.lvl = 0;
        this.hits = hits;
        this.mp_mult = 1;
        this.scaling = scaling;
        this.element = element;
        this.aoe = aoe;
        this.heal = heal;
        this.attack = max > 0;
        setSkill(lvl, SkillMod.Enemy);
    }

    public ActiveSkill(ActorStats owner, String name, int hits, double min, double max, double hit, double mp,
                       double cast_mult, double delay_mult,
                       Scaling scaling, Element element, boolean aoe, boolean heal, String weapon_required) {
        this.owner = owner;
        this.name = name;
        this.base_min = min;
        this.base_max = max;
        this.base_hit = hit;
        this.base_mp = mp;
        this.base_cast = cast_mult;
        this.base_delay = delay_mult;
        this.lvl = 0;
        this.hits = hits;
        this.mp_mult = 1;
        this.scaling = scaling;
        this.element = element;
        this.aoe = aoe;
        this.heal = heal;
        this.weapon_required = weapon_required;
        this.attack = max > 0;
        setSkill(lvl, SkillMod.Enemy);
    }

    public void applyVersion() {
        switch (name) {
            case "Binding Shot" -> {
                if (game_version >= 1621) {
                    base_cast = 0.2;
                    base_delay = 2.5;
                } else {
                    base_cast = 0.7;
                    base_delay = 1;
                }
            }
            case "Throw Sand" -> {
                if (game_version >= 1621) {
                    triggers_counter = false;
                } else {
                    triggers_counter = true;
                }
            }
            case "Analyze" -> {
                if (game_version >= 1649) {
                    base_cast = 2.8;
                    base_delay = 0.6;
                } else {
                    base_cast = 3;
                    base_delay = 0;
                }
            }
            case "Aimed Shot" -> {
                if (game_version >= 1649) {
                    base_min = 315;
                    base_max = 385;
                } else {
                    base_min = 270;
                    base_max = 330;
                }
            }
            case "Back Stab" -> {
                if (game_version >= 1670) {
                    base_hit = 1;
                } else {
                    base_hit = 2;
                }
                if (game_version >= 1679) {
                    base_min = 225 * 0.8;
                    base_max = 275 * 0.8;
                } else {
                    base_min = 225;
                    base_max = 275;
                }
            }
            case "Sharp Shooting" -> {
                if (game_version >= 1679) {
                    base_min = 250 * 0.9;
                    base_max = 250 * 1.1;
                    base_delay = 2;
                } else {
                    base_min = 207;
                    base_max = 253;
                    base_delay = 3;
                }
            }
            case "Mark Target" -> {
                if (game_version >= 1679) {
                    base_debuff_dmg = 0.25;
                    base_hit = 3;
                } else {
                    base_debuff_dmg = 0.2;
                    base_hit = 1.5;
                }
            }
            case "Empower HP" -> {
                if (game_version >= 1679) {
                    base_buff_duration = 4;
                    base_cast = 1;
                    base_delay = 1;
                } else {
                    base_buff_duration = 7;
                    base_cast = 2;
                    base_delay = 2;
                }
            }
            case "Killing Strike" -> {
                if (game_version >= 1670) {
                    base_hit = 0.9;
                } else {
                    base_hit = 0.7;
                }
            }
            case "Smoke Screen" -> {
                if (game_version >= 1697) {
                    base_debuff_duration = 5;
                } else {
                    base_debuff_duration = 3;
                }
            }
            case "Poisoned Kunai" -> {
                if (game_version >= 1704) {
                    base_min = 585;
                    base_max = 715;
                    base_cast = 1.5;
                } else {
                    base_min = 468;
                    base_max = 572;
                    base_cast = 1.2;
                }
            }
            case "Kyrie Eleyson" -> {
                if (game_version >= 1704) {
                    base_cast = 0.5;
                } else {
                    base_cast = 0.8;
                }
                if (game_version >= 1719) {
                    base_buff_bonus = 0.45;
                } else {
                    base_buff_bonus = 0.35;
                }
            }
            case "Celestial Arrow" -> {
                if (game_version >= 1719) {
                    base_hit = 1.2;
                } else {
                    base_hit = 1;
                }
            }
            case "Celestial Ray" -> {
                if (game_version >= 1719) {
                    base_min = 920*0.9;
                    base_max = 920*1.1;
                } else {
                    base_min = 999*0.9;
                    base_max = 999*1.1;
                }
            }
            case "Tea Do Ken" -> {
                if (game_version >= 1719) {
                    base_min = 725*0.9;
                    base_max = 725*1.1;
                } else {
                    base_min = 750*0.9;
                    base_max = 750*1.1;
                }
            }
            case "Extreme Assault" -> {
                if (game_version >= 1719) {
                    base_cast = 0.1;
                    base_delay = 3;
                } else {
                    base_cast = 1;
                    base_delay = 6;
                }
            }
            case "Wait Patiently" -> {
                if (game_version >= 1719) {
                    base_cast = 0.4;
                } else {
                    base_cast = 0.5;
                }
            }
        }
    }

    public boolean shouldUse(Actor actor, int skill_setting) {
        if (name.equals("Prepare")) return false;
        if (actor.passives.get("Patient Counter").enabled) {
            if(name.equals("Brew Tea")) {
                return !actor.hasBuff("Tea"); //!actor.hasBuff("Tea")
            } else {
                return false;
            }
        }
        if (actor.hasBuff("Tea") && name.equals("Drink Tea")) return true;
        if (heal) {
            used_in_rotation++;
            return actor.hp / actor.getHp_max() * 100.0 < skill_setting;
        } else {
            if (name.equals("Bless") && actor.blessed > 0) {
                return false;
            }
            if (name.equals("Charge Up") && (game_version >= 1705 && actor.charge >= 2.5)) {
                return false;
            }
            if (name.equals("Empower HP") && actor.empower_hp > 0) {
                return false;
            }
            if (name.equals("Careful Shot") || name.equals("Dispel")) {
                return false;
            }
            if (name.equals("Stone Barrier") && (actor.hasBuff(name) || actor.checkLastSkill(name))) {
                return false;
            }
            if (name.equals("Throw Sand") && skill_setting == 2) {
                return false;
            }
            if (name.equals("Chain Combo") && (actor.last_skill == null || actor.last_skill.name.equals("Chain Combo"))) {
                return false;
            }
            if (name.equals("Asura Strike") && actor.combo < Math.max(0.12, 0.01 * skill_setting)) {
                return false;
            }
            if (log.contains("skill_use")) System.out.println(name + " used: " + used_in_rotation + " setting: " + skill_setting);
            return used_in_rotation < skill_setting;
        }
    }

    public boolean canCast(Actor actor) {
        double cost = calculate_manacost(actor);
        boolean enough_mp = actor.mp >= cost;
        if (!enough_mp && log.contains("skill_enough_mp")) System.out.println(name + " skipped, not enough mp, cost: " + (int) cost);
        return enough_mp;
    }

    public void startCast(Actor attacker, Actor target, boolean offline, double time, double total_time) {
        double speed_mult = Actor.getSpeedMult(target.getSpeed(), attacker.getSpeed());
        if (target.zone != null) {
            if (attacker.name.equals("Squirrel Mage")) {
                target.zone.stats.squirrel_speed_mult_sum += speed_mult;
                target.zone.stats.squirrel_speed_mult_count += 1;
            } else {
                target.zone.stats.speed_mult_sum += speed_mult;
                target.zone.stats.speed_mult_count += 1;
            }
//            if (target.passives.get("Patient Counter").enabled) {
//                speed_mult = 0.75;
//            }
        }
        cast = 3 * speed_mult * attacker.cast_speed_mult * cast_mult + target.stealthDelay() + attacker.freezeDelay();
        if (attacker.ambushing) cast = max(0.0, cast - 5);
        cast = max(0.01, cast);
        delay = 1 * speed_mult * attacker.delay_speed_mult * delay_mult;
        if (name.equals("Flee") && cast > 0.5) {
            cast -= 0.5;
            delay += 0.5;
        }
        delay = max(0.5, delay);
        if (log.contains("enemy_skill_cast_start")) System.out.println("\n" + attacker.name + " started casting " + name +
                " at " + df2.format(time) + ", cast_time = " + df2.format(cast) + ", delay_time = " + df2.format(delay));
    }

    public void startCastPlayer(Actor attacker, boolean offline, double time, double total_time) {
        double speed_mult = Actor.getSpeedMult(attacker.zone.getAvgSpeed(), attacker.getSpeed());
        if (game_version >= 1681) {
            speed_mult = 0.75;
        } else {
            attacker.speed_mult_sum += speed_mult;
            attacker.speed_mult_count += 1;
        }
        if (name.contains("Analyze")) {
            cast = 3 * speed_mult * attacker.cast_speed_mult * cast_mult * attacker.analyze_speed;
            cast *= attacker.pill_cast_speed_mult;
            cast += attacker.zone.stealthDelay() + attacker.freezeDelay();
            double factor =
                    attacker.zone.enemies[0].hp / (this.min / 100 * attacker.getIntel()) / (1 + attacker.gear_analyze);
            cast *= max(factor, 1);
//            System.out.println("Factor: " + df4.format(factor) + " ; cast: " + df2p.format(cast));
            delay = 1 * speed_mult * attacker.delay_speed_mult * delay_mult;
        } else {
            cast = 3 * speed_mult * attacker.cast_speed_mult * cast_mult;
            if (!name.equals("Alchemic Reaction") || game_version >= 1676) {
                cast *= attacker.pill_cast_speed_mult;
            }
            double b = attacker.passives.get("Speed Aura").getBonus();
            if (b > 0 && (name.equals("Aura Shot") || name.equals("Chain Combo"))) {
                cast *= 1 - b;
            }
            cast += attacker.zone.stealthDelay() + attacker.freezeDelay();
            if (attacker.ambushing) cast = max(0.0, cast - 5);
            if (name.equals("Wait Patiently")) cast = 3 * speed_mult * cast_mult;
            delay = 1 * speed_mult * attacker.delay_speed_mult * delay_mult;
        }
        cast = max(0.01, cast);
        delay = max(0.5, delay);
        if (log.contains("skill_cast_start")) System.out.println("\n" + attacker.name + " started casting " + name +
                " at " + df2.format(time) + ", cast_time = " + df2.format(cast) + ", delay_time = " + df2.format(delay));
    }

    public void pushCast(Actor attacker, Actor defender, double effect) {
        double time = 0;
        if (defender.casting.cast > 0) {
            time = 1;
        }
        defender.casting.cast += time;
        if (log.contains("debuff_applied") && defender.casting != null) {
            String str =
                    name + " have pushed cast " + defender.casting.name + " of " + defender.name + " by " + time;
            System.out.println(str);
        }
    }

    public boolean progressCast(Actor actor, double delta) {
        if (actor.stun_time > 0) {
            if (actor.stun_time > delta) {
                actor.stun_time -= delta;
                delta = 0;
            } else {
                delta -= actor.stun_time;
                actor.stun_time = 0;
            }
        }
        cast -= delta;
        if (cast <= 0) {
            cast = 0;
            return true;
        }
        return false;
    }

    public boolean progressDelay(Actor actor, double delta) {
        if (actor.stun_time > 0) {
            if (actor.stun_time > delta) {
                actor.stun_time -= delta;
                delta = 0;
            } else {
                delta -= actor.stun_time;
                actor.stun_time = 0;
            }
        }
        delay -= delta;
        if (delay <= 0) {
            delay = 0;
            return true;
        }
        return false;
    }

    public double calculate_delta(Actor actor) {
        if (actor.stun_time > 0) {
            return actor.stun_time;
        }
        if (cast > 0) {
            return cast;
        }
        if (delay >= 0) {
            return delay;
        }
        return 999;
    }

    public double calculate_manacost(Actor actor) {
        if (name.equals("Wait Patiently")) return 0;
        double cost = (mp * mp_mult + mp_additive) * actor.p_mp_cost_mult + actor.p_mp_cost_add;
        cost *= actor.mp_cost_mult * Math.max(0.2, actor.core_manacost);
        if (element == Element.water) {
            if (game_version >= 1715) {
                cost *= Math.max(0.2, 1 - actor.finke_bonus);
            } else {
                cost *= Math.pow(Math.max(0.2, 1 - actor.finke_bonus), 2);
            }
        }
        if (name.equals("Weak Attack") || name.equals("Mana Arrow")) cost = mp;
        return cost;
    }

    public void pay_manacost(Actor actor) {
        double cost = this.calculate_manacost(actor);
        mana_used += cost;
        actor.setMp(actor.mp - cost);
    }

    public void finish_cast(Actor actor, boolean free) {
        if (actor.lvling) {
            ActiveSkill s = this;
            if (potion_skills.contains(name)) {
                s = owner.active_skills.get("Throw Potion");
            }
            s.gainExp(actor.skill_exp_mult);
        }
        if (actor.current_skill_hit) actor.ambush_bonus = 0;
        if (actor.ambushing) actor.ambushing = false;
        if (actor.berserk_dmg > 0) {
            if (game_version < 1676 || max > 0) {
                actor.doDamage(actor.berserk_dmg);
                actor.berserk_damage_taken += actor.berserk_dmg;
            }
        }
        double b = actor.passives.get("Might Aura").getBonus();
        if (b > 0) {
            double b_a = b;
            if (actor.passives.get("Speed Aura").enabled) {
                b_a *= 1 + 0.025 * actor.passives.get("Speed Aura").lvl;
            }
            actor.combo = Math.min(b * 25, actor.combo + b_a);
        }
        Enemy enemy = null;
        if (actor.getClass().equals(Enemy.class)) enemy = (Enemy) actor;
        if (enemy != null && enemy.casting.name.equals("Flee") && enemy.bound == 0) {
            enemy.active = false;
            if (log.contains("fight_end"))
                System.out.println("Squirrel fled");
        }
        if (buff_name != null) {
            applyBuff(actor);
        }
        if (name.equals("Charge Up")) {
            actor.remove_buff("Kyrie Eleyson");
            if (game_version < 1705) actor.remove_buff("Charge Up");
            actor.check_buffs();
        }
        actor.tick_debuffs();
        if (!free) pay_manacost(actor);
    }

    public void addDebuff(String name, double duration, double dmg) {
        this.debuff_name = name;
        this.base_debuff_duration = duration;
        this.base_debuff_dmg = dmg;
        setSkill(lvl, SkillMod.Enemy);
    }

    public void addBuff(String name, double duration, double bonus) {
        this.buff_name = name;
        this.base_buff_duration = duration;
        this.base_buff_bonus = bonus;
        setSkill(lvl, SkillMod.Enemy);
    }

    public double getLvl() {
        double fraction = exp / need_for_lvl(lvl);
        return lvl + fraction;
    }

    public double getLpercent() {
        return exp / need_for_lvl(lvl) * 100;
    }

    public void setLvl(double lvl) {
        setLvl((int) lvl);
        double next_lvl_exp = need_for_lvl((int) lvl);
        exp = next_lvl_exp * (lvl - (int) lvl);
    }

    public void setLvl(int lvl) {
        this.lvl = lvl;
        if (owner != null && name.equals("Throw Potion")) {
            for (String link : potion_skills){
                owner.active_skills.get(link).setLvl(lvl);
            }
        }
    }

    public void setSkill(double lvl, SkillMod type) {
        setLvl(lvl);
        setSkill(type);
    }

    public void setSkill(int lvl, SkillMod type) {
        setLvl(lvl);
        setSkill(type);
    }

    public void setSkill(SkillMod type) {
        if (name.equals("Prepare")) {
            return;
        }
        applyVersion();
        this.min = this.base_min;
        this.max = this.base_max;
        this.hit = this.base_hit;
        this.cast_mult = this.base_cast;
        this.delay_mult = this.base_delay;
        this.mp = this.base_mp;
        this.dmg_mult = 1;
        this.mp_additive = 0;
        this.mp_mult = 1;
        this.enrage_mult = 1;
        this.skillMod = type;
        switch (type) {
            case Basic:
                if (game_version >= 1563) {
                    this.min = this.base_min * (1 + 0.025 * lvl);
                    this.max = this.base_max * (1 + 0.025 * lvl);
                } else {
                    this.min = this.base_min * (1 + 0.02 * lvl);
                    this.max = this.base_max * (1 + 0.02 * lvl);
                }
                this.hit = this.base_hit * (1 + 0.01 * lvl);
                this.mp_mult = (1 + 0.01 * lvl);
                this.cast_mult = this.base_cast * (1 + 0.01 * lvl);
                this.delay_mult = this.base_delay * (1 + 0.01 * lvl);
                break;
            case Pow:
                if (game_version >= 1563) {
                    this.min = this.base_min * (1 + 0.015 * lvl);
                    this.max = this.base_max * (1 + 0.015 * lvl);
                } else {
                    this.min = this.base_min * (1 + 0.01 * lvl);
                    this.max = this.base_max * (1 + 0.01 * lvl);
                }
                break;
            case Hit:
                if (game_version >= 1563) {
                    this.hit = this.base_hit * (1 + 0.025 * lvl);
                } else {
                    this.hit = this.base_hit * (1 + 0.01 * lvl);
                }
                break;
            case Cheap:
                this.min = this.base_min * (1 - 0.01 * lvl);
                this.max = this.base_max * (1 - 0.01 * lvl);
                this.mp_mult = (1 - 0.02 * lvl);
                break;
            case Fast:
                this.mp_mult = (1 + 0.02 * lvl);
                this.cast_mult = this.base_cast * (1 - 0.01 * lvl);
                this.delay_mult = this.base_delay * (1 - 0.01 * lvl);
                break;
            case Damage:
                this.dmg_mult = (1 + 0.05 * lvl);
                this.mp_mult = (1 + 0.05 * lvl);
                this.mp_additive = lvl;
                break;
            case SlowHit:
                if (game_version >= 1563) {
                    this.hit = this.base_hit * (1 + 0.06 * lvl);
                    this.cast_mult = this.base_cast * (1 + 0.01 * lvl);
                    this.delay_mult = this.base_delay * (1 + 0.01 * lvl);
                } else {
                    this.hit = this.base_hit * (1 + 0.05 * lvl);
                    this.cast_mult = this.base_cast * (1 + 0.02 * lvl);
                    this.delay_mult = this.base_delay * (1 + 0.02 * lvl);
                }
                break;
            default:
                break;
        }
        if (buff_name != null) {
            this.buff_bonus = switch (this.skillMod) {
                case SkillMod.Basic -> base_buff_bonus * (1 + (game_version >= 1563 ? 0.025 : 0.02) * lvl);
                case SkillMod.Pow -> base_buff_bonus * (1 + (game_version >= 1563 ? 0.015 : 0.01) * lvl);
                case SkillMod.Cheap -> base_buff_bonus * (1 - 0.01 * lvl);
                default -> base_buff_bonus;
            };
            this.buff_duration = base_buff_duration;
        }
    }

    public void use(Actor attacker, double time) {
        if (attacker.hide_bonus > 0) attacker.hide_bonus = 0;
        double gain = 0;
        attacker.current_skill_hit = true;
        switch (name) {
            case "Hide":
                if (Math.random() < 0.05 && attacker.hasBuff("Charge Up")) {
                    attacker.remove_buff("Charge Up");
                    attacker.hide_bonus = this.min;
                } else {
                    if (game_version == 1705) {
                        attacker.applyBuff("Charge Up", 1, this.min);
                    }
                    attacker.hide_bonus = this.min;
                }
                break;
            case "First Aid", "Heal":
                gain = min + max / 100.0 * (attacker.getIntel() / 2 + attacker.getResist() / 2);
                break;
            case "Prayer":
                double rng = Math.random() * 100;
                double power = this.min / 100;
                int rolls = 4;
                enum Roll{execute, heal, buff, mana, nothing};
                Roll roll = Roll.nothing;
                double chance = 100.0 / rolls;
                attacks_total += 1;
//                System.out.println("Enemy hp = " + df2.format(attacker.zone.getMaxEnemyHpPercent())
//                        + " Prayer execute = " + df2.format(power));
                if (rng < chance) {
                    if (game_version >= 1574 && attacker.zone.getMaxEnemyHpPercent() > power){
                        roll = Roll.heal;
                    } else {
                        roll = Roll.execute;
                    }
                }
                if (rng >= chance && rng < chance * 2) {
                    roll = Roll.heal;
                }
                if (rng >= chance * 2 && rng < chance * 3) {
                    roll = Roll.buff;
                }
                if (roll == Roll.heal && attacker.hp > attacker.getHp_max()) roll = Roll.buff;
                switch (roll) {
                    case execute -> {
                        hits_total += 1;
                        if (attacker.zone != Zone.Boss) {
                            for (Enemy e : attacker.zone.enemies) {
                                if (e.active && e.hp < power * e.getHp_max()) {
                                    hit_chance_sum += 1;
                                    dmg_sum_nc += e.hp;
                                    e.setHp(0);
                                }
                            }
                        }
                    }
                    case heal -> {
                        attacker.setHp(attacker.hp + attacker.getHp_max() * power, power);
                    }
                    case buff -> {
                        if (game_version == 1705) {
                            attacker.applyBuff("Prayer", 1, power);
                            attacker.applyBuff("Charge Up", 1, power * (1 + power));
                        } else {
                            attacker.applyBuff("Charge Up", 1, power);
                        }
                    }
                    default -> {}
                }
                break;
            case "Stone Barrier":
                double absorb = min * (attacker.getDef() + attacker.getResist()) * (1 + attacker.getEarth_res());
                attacker.remove_buff(name);
                attacker.buffs.add(new Buff(name, 1, absorb));
                break;
            case "Drink Tea":
                double eff = min / 100;
                eff *= 1 + attacker.passives.get("Tea Boost").getBonus();
                if (game_version < 1715) {
                    attacker.setHp(attacker.hp + attacker.getHp_max() * eff);
                    attacker.setMp(attacker.mp + attacker.getMp_max() * eff); //bugged for now
                    if (log.contains("skill_attack")) {
                        System.out.println("Drank tea for " + df2.format(eff * 100) + "% hp/mp");
                    }
                    eff *= attacker.passives.get("Patient Counter").getBonus(1.0);
                } else {
                    attacker.setHp(attacker.hp + attacker.getHp_max() * 0.05); //isn't affected by scaling
                    attacker.setMp(attacker.mp + attacker.getMp_max() * eff);
//                    eff *= attacker.passives.get("Patient Counter").getBonus(1.0); //todo: check this
                    if (log.contains("skill_attack")) {
                        System.out.println("Drank tea for " + df2.format(eff * 100) + "% mp and " + df2.format(eff * 400) + "% damage buff");
                    }
                }
                attacker.buffs.add(new Buff("Charge Up", 1, eff * 4));
                attacker.check_buffs();
                attacker.remove_buff("Tea");
                break;
            default:
                break;
        }
        gain += attacker.getHp_max() * attacker.hp_regen;
        if (log.contains("skill_attack")) {
            System.out.println(attacker.name + " used " + name + " at " + df2.format(time) + "s");
        }
        if (gain > 0) {
            attacker.setHp(attacker.hp + gain);
            if (log.contains("skill_attack")) {
                System.out.println(attacker.name + " healed for " + (int) gain);
            }
        }
        Zone zone = attacker.zone;
        if (zone != null) {
            for (Enemy enemy : zone.enemies) {
                if (heal && enemy.counter_heal && triggers_counter) {
                    counter_attack(attacker, enemy, true); //Counter heal will log as Counter Strike
                }
            }
        }
        attacker.last_skill = this;
    }

    public double attack(Actor attacker, Actor defender, int overwrite_hits, double time) {
        String debuff_to_apply = debuff_name;
        double debuff_to_apply_duration = base_debuff_duration;
        double debuff_to_apply_effect = base_debuff_dmg;
        Element element_to_apply = element;
        double min_power = min;
        double max_power = max;
        double dmg_mult = attacker.getDmg_mult();
        double dmg_mult3 = 1;
        if (potion_skills.contains(name)) {
            ActiveSkill tp = owner.active_skills.get("Throw Potion");
            min_power = (tp.min * base_min / 100) * attacker.getPotion_effect(false);
            max_power = (tp.max * base_max / 100) * attacker.getPotion_effect(false);
            attacker.flask_used += 1;
            attacker.potions_thrown += 1;
            attacker.total_flask_used += 1;
            attacker.total_potions_thrown += 1;
        }
        if (name.equals("Alchemic Reaction")) {
            ActiveSkill ls = owner.last_skill;
            if (ls != null && potion_skills.contains(ls.name)) {
                debuff_to_apply = ls.debuff_name;
                debuff_to_apply_duration = ls.base_debuff_duration;
                debuff_to_apply_effect = ls.base_debuff_dmg;
                element_to_apply = ls.element;
                min_power = (min * ls.base_min / 100) * attacker.getPotion_effect(false);
                max_power = (max * ls.base_max / 100) * attacker.getPotion_effect(false);
                attacker.flask_used -= 1;
                attacker.total_flask_used -= 1;
            }
        }
        double gain = attacker.getHp_max() * attacker.hp_regen;
        attacks_total++;
        if (gain > 0) {
            //System.out.println(gain);
            attacker.setHp(attacker.hp + gain);
        }
//        if (Objects.equals(weapon_required, "dagger") && attacker.passives.get("Killing Intent").enabled) {
//        if ((defender.hp < defender.hp_max * 0.3) && defender.hasDebuff("Poison")) {
        if (attacker.passives.get("Killing Intent").enabled) {
            if ((defender.hp < defender.hp_max * 0.3)) {
                ActiveSkill execute = owner.active_skills.get("Execute");
                double chance = attacker.passives.get("Killing Intent").bonus;
                execute.hit_chance_sum += chance;
                execute.attacks_total++;
                execute.used++;
                if (Math.random() < chance) {
                    execute.dmg_sum_nc += defender.hp;
                    execute.hits_total++;
                    this.hit_chance_sum++;
                    return defender.hp;
                }
            }
        }
        if (!this.aoe && defender.hide_bonus > 0) {
            if (log.contains("skill_attack")) {
                System.out.println(attacker.name + " missed(hide) with " + this.name +
                        " at " + defender.name + " at " + df2.format(time) + "s");
            }
            return 0;
        }
        if (defender.casting != null && defender.casting.name.equals("Charge Up") && defender.kyrie > 0) return 0.01;
        if (defender.casting != null && defender.casting.name.equals("Brew Tea") && defender.casting.cast > 0) return 0.01;
        double total = 0;
        double true_sight = attacker.passives.get("True Sight").getBonus();
        double hit_chance = (1 - attacker.smoked) * attacker.getHit() * this.hit / defender.getSpeed() / 1.2;
        if (game_version >= 1627 && attacker.set_squirrel_rate == 1) hit_chance /= 1.25;
        if (game_version >= 1670 && defender.name.equals("Squirrel Mage") && name.equals("Back Stab")) {
            hit_chance *= 2;
        }
        if (game_version >= 1679 && defender.name.equals("Squirrel Mage") && name.equals("Back Stab")) {
            dmg_mult3 *= 1.25;
        }
        if (defender.hide_bonus > 0 && name.equals("Bloody Slash")) {
            dmg_mult3 *= 2;
        }
        hit_chance = max(0.05, hit_chance / defender.getDodge_mult());
        hit_chance = Math.min(hit_chance, 1);
        if (defender.dodge > 0 && (Math.random() < defender.dodge)) {
            return 0;
        }
        if (this.hit >= 99) hit_chance = 1;
        if (name.equals("Back Stab") && !(defender.smoked > 0 || defender.bound > 0)) {
            hit_chance *= 0.5;
        }
        hit_chance_sum += hit_chance;
        if (defender.zone != null) {
            defender.zone.stats.incrementHit(attacker.name, name, hit_chance);
            if (!attacker.debuffs.isEmpty()) defender.zone.stats.incrementUsedDebuffed(attacker.name, name, 1);
        }
        if (!attacker.debuffs.isEmpty()) used_debuffed++;
        if ((hit_chance >= 1) || (Math.random() < hit_chance) || (Math.random() < true_sight)) {
            attacker.current_skill_hit = true;
            boolean stun = false;
            attacker.remove_buff("Prayer");
            if (debuff_to_apply != null && (!name.equals("Binding Shot") || weapon_required == null || weapon_required.equals(attacker.weapon_type))) {
                stun = applyDebuff(debuff_to_apply, debuff_to_apply_duration, debuff_to_apply_effect, attacker,
                        defender);
            }
            if (defender.freeze > 0) {
                dmg_mult *= 1 + (stun ? 2 : 1) * defender.freeze;
            }
            if (defender.counter_strike > 0 && triggers_counter && defender.counter_strike > Math.random()) {
                counter_attack(attacker, defender, false);
            }
            if (max_power > 0) {
                double enemy_resist;
                double atk = 0;
                double def = 0;
                double dmg_mult1 = 1;
                double dmg_mult2 = 1;
                dmg_mult *= 1.0 + attacker.hide_bonus;
                if (game_version == 1705) {
                    dmg_mult *= 1.0 + attacker.hide_bonus;
                }
                dmg_mult *= 1.0 + attacker.ambush_bonus;
                dmg_mult *= this.dmg_mult;
                dmg_mult *= 1 + attacker.combo;
                if (name.equals("Back Stab") && (defender.smoked > 0 || defender.bound > 0)) {
                    dmg_mult1 *= 2;
                }
                enemy_resist = switch (element_to_apply) {
                    case Element.dark -> {
                        atk = attacker.getDark();
                        dmg_mult *= attacker.set_dark;
                        dmg_mult2 *= 1 + attacker.elemental_buff;
                        yield defender.getDark_res();
                    }
                    case Element.fire -> {
                        atk = attacker.getFire();
                        dmg_mult *= attacker.set_fire;
                        dmg_mult2 *= 1 + attacker.elemental_buff;
                        yield defender.getFire_res();
                    }
                    case Element.light -> {
                        atk = attacker.getLight();
                        dmg_mult *= attacker.set_holy;
                        dmg_mult *= attacker.holy_dmg_mult;
                        dmg_mult2 *= 1 + attacker.elemental_buff;
                        yield defender.getLight_res();
                    }
                    case Element.water -> {
                        atk = attacker.getWater();
                        dmg_mult *= 1 + attacker.finke_bonus;
                        dmg_mult *= attacker.set_water;
                        dmg_mult2 *= 1 + attacker.elemental_buff;
                        yield defender.getWater_res();
                    }
                    case Element.wind -> {
                        atk = attacker.getWind();
                        dmg_mult *= attacker.set_wind;
                        dmg_mult *= attacker.wind_dmg_mult;
                        dmg_mult2 *= 1 + attacker.elemental_buff;
                        yield defender.getWind_res();
                    }
                    case Element.earth -> {
                        atk = attacker.getEarth();
                        dmg_mult *= attacker.set_earth;
                        dmg_mult2 *= 1 + attacker.elemental_buff;
                        yield defender.getEarth_res();
                    }
                    case Element.phys -> {
                        atk = attacker.gear_no_elem;
                        yield defender.getPhys_res();
                    }
                    case Element.magic -> {
                        atk = attacker.gear_no_elem;
                        yield defender.getMagic_res();
                    }
                    case Element.eleblast -> {
                        atk += attacker.getFire() * (1 - defender.getFire_res());
                        atk += attacker.getWind() * (1 - defender.getWind_res());
                        atk += attacker.getWater() * (1 - defender.getWater_res());
                        atk += attacker.getEarth() * (1 - defender.getEarth_res());
                        yield defender.getMagic_res(); //Not sure if it's right formula
                    }
                    case Element.physmagic -> {
                        yield defender.getPhys_res() / 2 + defender.getMagic_res() / 2 * game_version < 1532 ? -1 : 1;
                    }
                    default -> 0;
                };
                def = switch (this.scaling) {
                    case atk -> {
                        atk += attacker.getAtk();
                        dmg_mult *= attacker.set_physdmg;
                        dmg_mult *= attacker.core_atkdam;
                        yield defender.getDef();
                    }
                    case atkspd -> {
                        atk += attacker.getAtk() / 2 + attacker.getSpeed() / 2;
                        dmg_mult *= attacker.set_physdmg;
                        dmg_mult *= attacker.core_atkdam;
                        yield defender.getDef();
                    }
                    case atkint -> {
                        atk += attacker.getAtk() / 2 + attacker.getIntel() / 2;
                        dmg_mult *= attacker.set_magicdmg;
                        dmg_mult *= attacker.core_intdam;
                        yield defender.getDef() / 2 + defender.getResist() / 2;
                    }
                    case atkhit -> {
                        atk += attacker.getAtk() / 2 + attacker.getHit() / 2;
                        dmg_mult *= attacker.set_physdmg;
                        dmg_mult *= attacker.core_atkdam;
                        yield defender.getDef();
                    }
                    case intel -> {
                        atk += attacker.getIntel();
                        dmg_mult *= attacker.set_magicdmg;
                        dmg_mult *= attacker.core_intdam;
                        yield defender.getResist();
                    }
                    case resint -> {
                        atk += attacker.getResist() / 2 + attacker.getIntel() / 2;
                        dmg_mult *= attacker.set_magicdmg;
                        dmg_mult *= attacker.core_intdam;
                        yield defender.getResist();
                    }
                    case res -> {
                        atk += attacker.getResist();
//                        dmg_mult *= attacker.core_intdam;
                        yield defender.getResist();
                    }
                };
                if (name.equals("Pierce")) {
                    def = 0;
                }
                if (attacker.multi_arrows > 0) dmg_mult *= attacker.multi_arrows;
                dmg_mult *= (1 - attacker.set_training);
                atk *= enrage_mult;
                dmg_mult *= attacker.passives.get("Patient Counter").getBonus(1.0);
                if (attacker.checkLastSkill("Drink Tea") && name.equals("Tea Do Ken")) {
                    dmg_mult3 *= 1.2;
                }
                int calc_hits = overwrite_hits > 0 ? overwrite_hits : hits;
                if (this.name.equals("Dispel")) {
                    calc_hits = defender.buff_count();
                    defender.buffs.clear();
                    defender.check_buffs();
                }
                if (attacker.gear_stun > 0 && Math.random() < attacker.gear_stun) {
                    defender.stun_time += 2.0;
                }
                int extra = (attacker.passives.get("Extra Attack").enabled && !name.equals("Extra Attack")) ? 1 : 0;
                for (int i = 0; i < calc_hits; i++) {
                    hits_total++;
                    double atk_c = applyCrit(attacker, defender, atk, false);
                    if (attacker.gear_stun > 0 && game_version < 1566 && Math.random() < attacker.gear_stun) {
                        defender.stun_time += 2.0;
                    }
                    double dmg = max_power - Math.random() * (max_power - min_power) * (1 - attacker.dmg_range);
                    if (weapon_required != null && !weapon_required.equals(attacker.weapon_type)) {
                        dmg *= 0.7;
                    }
//                    double armor_factor = Math.pow(Math.min(1, dmg * atk_c / def / 1000), 0.8);
//                    dmg =
//                            ((dmg * atk_c) / (Math.pow(def, 0.7) + 100) * armor_factor * 0.95) * Math.pow(1.1,
//                                    calc_hits) * dmg_mult * dmg_mult1 * dmg_mult2 * dmg_mult3;
                    dmg =
                            ((dmg * atk_c) / (Math.pow(def, 0.7) + 100) - Math.pow(def, 0.85)) * Math.pow(1.1,
                                    calc_hits) * dmg_mult * dmg_mult1 * dmg_mult2 * dmg_mult3;
                    dmg = dmg * (1 - enemy_resist);
                    dmg = max(1, dmg);
//                    if (!attacker.active_skills.get("Charge Up").enabled || attacker.charge > 2) {
                    if (attacker.last_crit) {
                        dmg_sum_c += dmg;
                        if (dmg < dmg_min_c) dmg_min_c = dmg;
                        if (dmg > dmg_max_c) dmg_max_c = dmg;
                    } else {
                        dmg_sum_nc += dmg;
                        if (dmg < dmg_min_nc) dmg_min_nc = dmg;
                        if (dmg > dmg_max_nc) dmg_max_nc = dmg;
                    }
                    dmg = max(0, dmg - defender.getBarrier());
                    if (name.equals("Evil Assault")) {
                        dmg = 666;
                    }
                    if (log.contains("skill_attack")) {
                        System.out.println(attacker.name + " dealt " + (int) dmg + " damage with " + this.name +
                                " to " + defender.name + " at " + df2.format(time) + "s hit chance " + df2.format(hit_chance*100) + "%");
                    }
                    if (name.equals("Careful Shot")) {
                        dmg = Math.min(dmg, defender.hp);
                    }
                    if (name.equals("Aimed Shot")) {
                        dmg = Math.min(dmg, defender.hp - 1);
                    }
                    total += dmg;
                    if (total - dmg > defender.hp && i == calc_hits - 1) {
                        total = defender.hp + dmg;
                    }
                }
                if (defender.zone != null) {
                    defender.zone.stats.incrementDmg(attacker.name, name, total);
                }
                if (extra == 1 && defender == attacker.target) {
                    if (game_version < 1685 && total > defender.hp) {
                        total = defender.hp;
                    }
                    double ea_mult = dmg_mult * dmg_mult2 * dmg_mult3 * Math.pow(1.1,calc_hits);
                    ea_mult *= dmg_mult1;
                    if (game_version >= 1674) {
                        total += extra_attack(attacker, defender, def, ea_mult * (1 - enemy_resist));
                    } else {
                        total += extra_attack_bugged(attacker, defender, ea_mult * (1 - enemy_resist));
                    }
                }
                if (game_version >= 1678 && attacker.last_crit && attacker.no_overkill_crit > Math.random()) {
                    total = Math.min(total, defender.hp);
                }
            }
            attacker.last_skill = this;
        } else {
            if (defender.counter_dodge && triggers_counter) {
                counter_attack(attacker, defender, true);
            }
            if (log.contains("skill_attack")) {
                System.out.println(attacker.name + " missed with " + this.name +
                        " at " + defender.name + " at " + df2.format(time) + "s hit chance " + df2.format(hit_chance*100) + "%");
            }
        }
        if (total > 0 && !name.equals("Mark Target")) defender.remove_mark();
        if (total == 0 && log.contains("skill_attack")) {
            System.out.println(attacker.name + " used " + this.name +
                    " at " + defender.name + " at " + df2.format(time) + "s");
        }
        if (name.equals("Push Blast")) {
            pushCast(attacker, defender, 0.2);
        }
        if (name.equals("Throw Sand")) {
            defender.getBarrier();
        }
        if (name.equals("Asura Strike")) {
            attacker.combo = 0;
        }
        if (total > 0 && attacker.vampiric > 0) {
            attacker.setHp(attacker.hp + total * attacker.vampiric, 1);
        }
        if (attacker.hide_bonus > 0) attacker.hide_bonus = 0;
        if (this.name.contains("Analyze")) attacker.last_skill = this;
        if (name.equals("Dark Blast") || (game_version >= 1725 && name.equals("Fire Slash"))) {
            enrage_mult += 0.01;
        }
        return total;
    }

    public double extra_attack_bugged(Actor attacker, Actor defender, double dmg_mult) {
        double def = defender.getDef();
        double dmg = attacker.passives.get("Extra Attack").getBonus() * 100;
        double atk = attacker.getAtk() + attacker.getWater();

        atk = atk * (1 - defender.getWater_res());
        dmg = (dmg * atk / (Math.pow(def, 0.7) + 100) - Math.pow(def, 0.85)) * dmg_mult;
//        dmg = dmg * (1 - defender.getWater_res());

        double crit_chance = getCritChance(attacker, defender, true);
        double crit_dmg =
                1.5 + (attacker.research_lvls.getOrDefault("Crit damage", 0.0).intValue()/100.0) * (1 - defender.getWater_res());
        if (crit_chance > 0 && Math.random() < crit_chance) {
            dmg *= crit_dmg;
            attacker.last_crit = true;
            if (log.contains("skill_attack")) {
                System.out.println(attacker.name + " dealt crit with " + this.name);
            }
        } else {
            attacker.last_crit = false;
        }

        dmg = max(1, dmg);
        extra_dmg_sum += dmg;
        dmg = max(0, dmg - defender.getBarrier());
        if (log.contains("skill_attack")) {
            System.out.println(attacker.name + " dealt " + (int) dmg + " extra damage with " + this.name +
                    " to " + defender.name);
        }
        if (attacker.last_crit && attacker.no_overkill_crit > Math.random()) {
            dmg = Math.min(dmg, defender.hp);
        }
        return dmg;
    }

    public double extra_attack(Actor attacker, Actor defender, double def, double dmg_mult) {
        double dmg = attacker.passives.get("Extra Attack").getBonus() * 100;
        double atk = attacker.getAtk() + attacker.getWater();
        atk = applyCrit(attacker, defender, atk, true);
        dmg = (dmg * atk / (Math.pow(def, 0.7) + 100) - Math.pow(def, 0.85)) * dmg_mult;
//        dmg = dmg * (1 - defender.getWater_res());
        dmg = max(1, dmg);
        extra_dmg_sum += dmg;
        dmg = max(0, dmg - defender.getBarrier());
        if (log.contains("skill_attack")) {
            System.out.println(attacker.name + " dealt " + (int) dmg + " extra damage with " + this.name +
                    " to " + defender.name);
        }
        if (attacker.last_crit && attacker.no_overkill_crit > Math.random()) {
            dmg = Math.min(dmg, defender.hp);
        }
        return dmg;
    }

    public void counter_attack(Actor attacker, Actor defender, boolean counter_dodge) {
        double atk = defender.getAtk();
        double def = attacker.getDef();
        atk = applyCrit(defender, attacker, atk, false);
        double enemy_mult = 2;
        double dmg = (atk * 100 / (Math.pow(def, 0.7) + 100) - Math.pow(def, 0.85)) * Math.pow(1.1, 1);
        if (game_version >= 1568) {
            dmg *= (1 - attacker.getPhys_res());
            enemy_mult = 4;
        }
        if (attacker.zone != null) {
            dmg *= enemy_mult;
        }
        dmg = max(1, dmg);
        ActiveSkill skill = counter_dodge ? defender.counter_dodge_log : defender.counter_strike_log;
        if (attacker.zone != null) {
            attacker.zone.stats.incrementStats(defender.name, skill.name, dmg, 1, 0, 1, 1, 0);
            attacker.damage_taken += dmg;
        } else {
            skill.used += 1;
            skill.hits_total += 1;
            skill.dmg_sum_nc += dmg;
        }
        if (log.contains("skill_attack")) {
            System.out.println(defender.name + " dealt " + (int) dmg + " damage with counterattack" +
                    " to " + attacker.name + " triggered by " + this.name);
        }
        dmg = max(0, dmg - attacker.getBarrier());
        attacker.doDamage(dmg);
    }

    public void applyBuff(Actor attacker) {
        double bonus = buff_bonus;
        int duration = (int) this.buff_duration;
        double fractional = this.buff_duration - duration;
        if (Math.random() < fractional) {
            duration += 1;
        }
        if (buff_name.equals("Bless")) {
            duration += (int) attacker.bless_duration;
            bonus *= attacker.bless_boost;
        }
        if (buff_name.equals("Charge Up") && attacker.hasBuff("Kyrie Eleyson")) {
            bonus *= 1 + attacker.kyrie;
        }
        attacker.applyBuff(buff_name, duration, bonus);
    }

    public double calcDebuffDuration(String debuff, double base_value) {
        double value = 0;
        value = switch (this.skillMod) {
            case SkillMod.Basic -> base_value * (1 + 0.025 * lvl);
            case SkillMod.Pow -> base_value * (1 + 0.015 * lvl);
            case SkillMod.Cheap -> base_value * (1 - 0.01 * lvl);
            default -> base_value;
        };
        return value;
    }

    public double calcDebuffDmg(String debuff, double base_value) {
        double value = 0;
        switch (debuff) {
            case "Burn":
            case "Poison":
                value = base_value * (1 + 0.02 * lvl);
        }
        return value;
    }

    public double calcDebuffEffect(String debuff, double base_value) {
        double value = 0;
        switch (debuff) {
            case "Mark":
            case "Stun":
            case "Defense Break":
            case "Resist Break":
            case "Weaken":
            case "Bound":
            case "Freeze":
            case "Smoke":
            case "Poison Trigger":
                value = switch (this.skillMod) {
                    case SkillMod.Basic -> base_value * (1 + 0.025 * lvl);
                    case SkillMod.Pow -> base_value * (1 + 0.015 * lvl);
                    case SkillMod.Cheap -> base_value * (1 - 0.01 * lvl);
                    default -> base_value;
                };
                break;
            default:
                value = base_value * (1 + 0.02 * lvl);
                break;
        }
        return value;
    }

    public boolean applyDebuff(String debuff, double base_duration, double base_effect, Actor attacker,
                               Actor defender) {
        boolean stun = false;
        double effect = calcDebuffEffect(debuff, base_effect);
        double skill_hit = attacker.zone != null ? hit : 1;
        double hit_chance =
                (attacker.getHit() * hit + attacker.getIntel()) / (defender.getDef() + defender.getResist()) / 1.2;
        if (debuff.equals("Poison")) {
            hit_chance =
                    (attacker.getHit() * skill_hit + attacker.getSpeed()) / (defender.getDef() + defender.getResist()) / 1.2;
        }
        if (name.equals("Throw Sand")) {
            hit_chance = (attacker.getHit() * skill_hit + attacker.getSpeed()) / (defender.getDef() + defender.getResist()) / 1.2;
        }
        if (attacker.passives.get("Poison Boost").enabled) hit_chance *= 2;
        hit_chance /= defender.ailment_res;
        if (name.equals("Smoke Screen")) {
            hit_chance = 1;
        }
        if (name.equals("Poison Trigger")) {
            hit_chance = 1;
            effect *= 1.1 - Math.random() * 0.2 * (1 - attacker.dmg_range);
        }
        if (debuff.equals("Mark")) {
            hit_chance = 1;
        }
        if (hit_chance < 0.2) {
            hit_chance = game_version >= 1705 ? 0 : 0.05;
        } else {
//            System.out.println(attacker.name + ": " + name + " debuff chance: " + hit_chance);
        }
        debuff_chance_sum += hit_chance;
        if (defender.zone != null) {
            defender.zone.stats.incrementDebuff(attacker.name, name, hit_chance);
        }
        if ((hit_chance >= 1) || (Math.random() < hit_chance)) {
            int duration = (int) calcDebuffDuration(debuff, base_duration);
            double fractional = calcDebuffDuration(debuff, base_duration) - duration;
            if (Math.random() < fractional) {
                duration += 1;
            }
            double dmg = switch (debuff) {
                case "Poison" -> calcDebuffDmg(debuff, base_effect) * (attacker.getIntel() + attacker.getAtk())
                        * attacker.poison_mult * attacker.core_poison * (1 - defender.poison_res) * attacker.set_poison;
                case "Burn" ->
                        calcDebuffDmg(debuff, base_effect) * (attacker.getIntel() / 10 + attacker.getFire() / 5) *
                                (1 - defender.fire_res) * (attacker.burn_mult + attacker.gear_burn);
                default -> 0;
            };
            if (debuff.equals("Poison") && attacker.critical_poison) {
                double crit_chance = getCritChance(attacker, defender, true);
                double crit_dmg = attacker.getCrit_damage();
                if (crit_chance > 0 && Math.random() < crit_chance) {
                    dmg *= crit_dmg;
                }
            }
//            dmg *= (1 - attacker.set_training);
            if (defender.zone != null) {
                defender.zone.stats.incrementDot(attacker.name, name, duration * dmg);
            }
            dot_dmg_sum += dmg * duration;
            defender.applyDebuff(debuff, duration, dmg, effect);
            if (debuff.equals("Stun")) stun = true;
            if (log.contains("debuff_applied")) {
                String str = debuff + " was applied to " + defender.name + " duration = " + duration;
                if (dmg > 0) str += " dmg = " + (int) dmg;
                if (effect > 0) str += " effect = " + df2.format(effect);
                System.out.println(str + " chance = " + df2.format(hit_chance * 100) + "%");
            }

        } else {
            if (log.contains("debuff_applied")) {
                String str = debuff + " was resisted by " + defender.name;
                System.out.println(str + " chance = " + df2.format(hit_chance * 100) + "%");
            }
        }
        return stun;
    }

    public void gainExp(double value) {
        if (enabled || name.equals("Throw Potion")) {
            exp += value;
            double need = need_for_lvl(lvl);
            if (exp >= need && lvl < owner.max_skill_lvl) {
                lvl++;
                exp -= need;
                setSkill(lvl, skillMod);
            }
        }
    }

    public double need_for_lvl(int lvl) {
        return ((Math.pow(max(lvl, 1), 2)) * 1000);
    }

    public double average_hit_chance() {
        return attacks_total > 0 ? hit_chance_sum / attacks_total : 0;
    }

    public double average_dmg() {
        return hits_total > 0 ? dmg_sum_nc / hits_total * hits : 0;
    }

    public double average_extra_dmg() {
        return hits_total > 0 ? extra_dmg_sum / hits_total * hits : 0;
    }

    public double average_dot_dmg() {
        return attacks_total > 0 ? dot_dmg_sum / attacks_total : 0;
    }

    public double average_debuff_chance() {
        return hits_total > 0 ? debuff_chance_sum / hits_total * hits : 0;
    }

    public double average_stat(double sum, double divisor) {
        return divisor > 0 ? sum / divisor : 0;
    }

    public void clear_recorded_data() {
        used = 0;
        mana_used = 0;
        hits_total = 0;
        crits_total = 0;
        attacks_total = 0;
        hit_chance_sum = 0;
        dmg_min_nc = 1e32;
        dmg_max_nc = 0;
        dmg_min_c = 1e32;
        dmg_max_c = 0;
        dmg_sum_nc = 0;
        dmg_sum_c = 0;
        extra_dmg_sum = 0;
        debuff_chance_sum = 0;
        dot_dmg_sum = 0;
        used_debuffed = 0;
    }

    public String getRecordedData(int simulations) {
        StringBuilder sb = new StringBuilder();
        sb.append(name).append(" used: ").append(df4.format((double) used / simulations));
        if (hit == 0 && !name.equals("Prayer")) {
            switch (name) {
                case "Counter Strike", "Counter Dodge" -> {
                    sb.append("; dmg: ").append((int) average_dmg());
                    sb.append("; mana used: ").append((int) mana_used / simulations);
                    sb.append("\n");
                }
                default -> {
                    sb.append("; mana used: ").append((int) mana_used / simulations);
                    sb.append("\n");
                }
            }
        } else {
            sb.append("; hit: ").append(df2.format(average_hit_chance() * 100)).append("%");
            if (dmg_max_nc > 0) {
                sb.append("; dmg: ").append(shorthand(dmg_min_nc));
                sb.append(" - ").append(shorthand(dmg_max_nc));
                sb.append(" (").append(shorthand(average_stat(dmg_sum_nc, hits_total-crits_total)*hits)).append(")");
            }
            if (dmg_max_c > 0) {
                sb.append("; crit: ").append(shorthand(dmg_min_c));
                sb.append(" - ").append(shorthand(dmg_max_c));
                sb.append(" (").append(shorthand(average_stat(dmg_sum_c, crits_total)*hits)).append(")");
            }
            if (extra_dmg_sum > 0) {
                sb.append("; extra: ").append((int) average_extra_dmg());
            }
            if (dot_dmg_sum > 0) {
                sb.append("; dot: ").append((int) average_dot_dmg());
            }
            sb.append("; mana used: ").append((int) mana_used / simulations);
            if (debuff_name != null && hits_total > 0) {
                sb.append("; debuff chance: ").append((int) (average_debuff_chance() * 100)).append("%");
            }
            if (used_debuffed != 0) {
                sb.append("; used debuffed: ").append(df2.format((double) used_debuffed / attacks_total));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public String getWeakRecordedData(int simulations) {
        return name + " used: " + df4.format((double) used / simulations) + "; hit: " + df2.format(average_hit_chance() * 100) + "%" +
                "; dmg: " + (int) average_dmg() + "\n";
    }

    public boolean isSingleTarget() {
        return (!aoe && !random_targets);
    }

    private double applyCrit(Actor attacker, Actor defender, double atk, boolean extra) {
        double crit_chance = getCritChance(attacker, defender, true);
        double crit_dmg = attacker.getCrit_damage();
        if (crit_chance > 0 && Math.random() < crit_chance) {
            atk *= crit_dmg;
            attacker.last_crit = true;
            if (!extra) {
                crits_total++;
            }
            if (log.contains("skill_attack")) {
                if (extra) {
                    System.out.println(attacker.name + " dealt crit with " + this.name + " extra attack");
                } else {
                    System.out.println(attacker.name + " dealt crit with " + this.name);
                }
            }
        } else {
            attacker.last_crit = false;
        }
        return atk;
    }

    public double getCritChance(Actor attacker, Actor defender, boolean additive) {
        if (additive) {
            return defender.bound + attacker.getCrit_chance();
        } else {
            return 1 - (1 - defender.bound) * (1 - attacker.getCrit_chance());
        }
    }

    public boolean checkEnabled() {
        if (owner != null && owner.name.equals("Alchemist") && name.equals("Throw Potion")) {
            return true;
        } else {
            if (potion_skills.contains(name)) {
                return false;
            } else {
                return enabled;
            }
        }
    }
}
