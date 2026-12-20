package Disilon;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

public class SkillData {
    private LinkedHashMap<String, PassiveSkill> passives;
    private LinkedHashMap<String, ActiveSkill> active_skills;
    private ActorStats owner;
    public static HashSet<String> potion_skills;

    public SkillData(ActorStats owner, LinkedHashMap<String, ActiveSkill> active_skills, LinkedHashMap<String, PassiveSkill> passives) {
        this.owner = owner;
        this.active_skills = active_skills;
        this.passives = passives;
    }

    public void addActive(String name, double mp, double cast_mult, double delay_mult) {
        active_skills.put(name, new ActiveSkill(owner, name, mp, cast_mult, delay_mult));
    }

    public void addActive(String name, int hits, double min, double max, double hit, double mp, double cast_mult, double delay_mult,
                          Scaling scaling, Element element, boolean aoe, boolean heal) {
        active_skills.put(name, new ActiveSkill(owner, name, hits, min, max, hit, mp, cast_mult, delay_mult, scaling, element, aoe, heal));
    }

    public void addActive(String name, int hits, double min, double max, double hit, double mp, double cast_mult, double delay_mult,
                          Scaling scaling, Element element, boolean aoe, boolean heal, String weapon_required) {
        active_skills.put(name, new ActiveSkill(owner, name, hits, min, max, hit, mp, cast_mult, delay_mult, scaling,
                element, aoe, heal, weapon_required));
    }

    public void addActiveHidden(String name, double mp, double cast_mult, double delay_mult, String link_name) {
        active_skills.put(link_name, new ActiveSkill(owner, name, mp, cast_mult, delay_mult));
    }

    public void addPassive(String name, double base_bonus, double base_mp_add, double base_mp_mult) {
        passives.put(name, new PassiveSkill(owner, name, base_bonus, base_mp_add, base_mp_mult));
    }

    public void disableAll() {
        for (PassiveSkill p : passives.values()) {
            p.available = false;
            p.visible = false;
            p.enabled = false;
            p.setLvl(0);
        }
        for (ActiveSkill a : active_skills.values()) {
            a.available = false;
            a.visible = false;
            a.setSkill(0, SkillMod.Basic);
            a.clear_recorded_data();
        }
    }

    public void enableActive(String name) {
        active_skills.get(name).available = true;
        active_skills.get(name).visible = true;
    }

    public void enableActive(String name, int lvl, SkillMod mod) {
        active_skills.get(name).available = true;
        active_skills.get(name).visible = true;
        active_skills.get(name).setSkill(lvl, mod);
    }

    public void enablePassive(String name) {
        passives.get(name).available = true;
        passives.get(name).visible = true;
    }

    public void disablePassive(String name) {
        passives.get(name).available = false;
        passives.get(name).visible = false;
    }

    public void enablePassive(String name, int lvl) {
        passives.get(name).available = true;
        passives.get(name).visible = true;
        passives.get(name).setLvl(lvl);
    }

    public void makeUnavailable(String name) {
        active_skills.get(name).available = false;
    }
    public void makeInvisible(String name) {
        active_skills.get(name).visible = false;
    }

    public void makeVisible(String name) {
        passives.get(name).visible = true;
    }

    public void makeClass(String name) {
        passives.get(name).visible = true;
        passives.get(name).class_type = true;
    }

    public void passiveSkillData() {
        addPassive("Attack Boost", 0.2, 10, 0.1);
        addPassive("Drop Boost", 0.3, 10, 0.1);
        addPassive("Dagger Mastery", 0.2, 0, 0);
        addPassive("Stealth", 0.2, 15, 0.15);
        addPassive("Speed Boost", 0.2, 5, 0.2);
        addPassive("Poison Boost", 0.5, 10, 0.1);
        addPassive("Defense Boost", 0.2, 5, 0.2);
        addPassive("Dodge", 0.25, 10, 0.1);
        addPassive("Fist Mastery", 0.2, 0, 0);
        addPassive("Counter Strike", 0.25, 15, 0.25);
        addPassive("Bow Mastery", 0.2, 0, 0);
        addPassive("Ambush", 0.2, 15, 0.25);
        addPassive("HP Regen", 0.02, 5, 0.2);
        addPassive("Concentration", 0.3, 15, 0.15);
        addPassive("Hit Boost", 0.2, 10, 0.1);
        addPassive("Sword Mastery", 0.2, 0, 0);
        addPassive("Spear Mastery", 0.2, 0, 0);
        addPassive("HP Boost", 0.25, 5, 0.2);
        addPassive("Int Boost", 0.2, 5, 0.3);
        addPassive("Res Boost", 0.2, 5, 0.3);
        addPassive("Wand Mastery", 0.2, 0, 0.0);
        addPassive("Casting Boost", 0.15, 10, 0.2);
        addPassive("Speedy Analyze", 0.3, 10, 0.15);
        addPassive("Smart Analyze", 0.45, 10, 0.15);
        addPassive("Safe Distance", 3, 10, 0.15);
        addPassive("Fire Boost", 0.3, 10, 0.3);
        addPassive("Fire Resistance", 0.5, 10, 0.3);
        addPassive("Earth Boost", 0.3, 10, 0.3);
        addPassive("Earth Resistance", 0.5, 10, 0.3);
        addPassive("Book Mastery", 0.2, 0, 0.0);
        addPassive("Ailment Res", 0.75, 10, 0.2);
        addPassive("Multi Arrows", 0.4, 10, 0.15);
        addPassive("Core Boost", 0.5, 10, 0.1);
        addPassive("Light Boost", 0.3, 10, 0.3);
        addPassive("Bless Mastery", 0.3, 10, 0.3);
        addPassive("Water Boost", 0.3, 10, 0.3);
        addPassive("Weapon Mastery", 0.2, 0, 0);
        addPassive("Tsury Finke", 0.0, 0, 0);
        addPassive("Extra Attack", 0.8, 15, 0.1);
        addPassive("Dual Wield", 0.25, 0, 0);
        addPassive("Might Aura", 0.02, 10, 0.2);
        addPassive("Speed Aura", 0.25, 5, 0.2);
        addPassive("Fiery Aura", 0.5, 10, 0.2);
        addPassive("Exp Boost", 0.15, 10, 0.1);
        addPassive("Potion Inventor", 0.0, 15, 0.15);
        addPassive("Potion Slots", 0.2, 10, 0.15);
        addPassive("Pill Inventor", 0.0, 10, 0.15);
        addPassive("Blood Drain", 10, 5, 0.1);
        addPassive("Survival Instinct", 0, 5, 0.1);
        addPassive("True Sight", 0.25, 25, 0.3);
        addPassive("Divine Boost", 0.25, 25, 0.4);
        addPassive("Critical Poison", 0.20, 25, 0.4);
        addPassive("Killing Intent", 0.20, 25, 0.4);
        addPassive("Tea Boost", 0.5, 25, 0.4);
        addPassive("Patient Counter", 0.65, 25, 0.4);

        addPassive("Toughness pill", 0.0, 0, 0);
        addPassive("Speedy pill", 0.0, 0, 0);
        addPassive("Berserk pill", 0.0, 0, 0);
        addPassive("Wise pill", 0.0, 0, 0);
        addPassive("Critical pill", 0.0, 0, 0);
        addPassive("Ultimate pill", 0.0, 0, 0);
        addPassive("Crafting", 0.0, 0, 0);
        addPassive("Smithing", 0.0, 0, 0);
        addPassive("Alchemy", 0.0, 0, 0);
        addPassive("Holy Archer", 0.0, 0, 0);
        addPassive("Ninja", 0.0, 0, 0);
        addPassive("Tea Rogue", 0.0, 0, 0);
    }

    public void activeSkillData() {
        addActive("Hide", 1, 0.3, 0, 0, 5, 0.5, 0.5, Scaling.atk, Element.none, false, false);
        addActive("Flee", 1, 0, 0, 0, 25, 0.5, 0.1, Scaling.atk, Element.none, false, false);
        addActive("Killing Strike", 1, 297, 363, 0.7, 80, 2, 2, Scaling.atk, Element.dark,
                false, false, "dagger");
        addActive("Dragon Punch", 3, 76.5, 93.5, 0.8, 20, 1, 3, Scaling.atk, Element.phys,
                false, false, "knuckles");
        addActive("Whirling Foot", 3, 49.5, 60.5, 0.8, 30, 1.2, 2, Scaling.atk, Element.phys,
                true, false, "knuckles");
        addActive("Poison Attack", 1, 36, 44, 1, 4, 0.4, 0.9, Scaling.atk, Element.phys, false
                , false);
        active_skills.get("Poison Attack").addDebuff("Poison", 3, 0.13);
        addActive("Smoke Screen", 1, 0, 0, 0.85, 25, 0.8, 1, Scaling.atk, Element.none, true, false);
        active_skills.get("Smoke Screen").addDebuff("Smoke", 3, 0);
        addActive("Sharp Shooting", 1, 207, 253, 1.5, 80, 2, 3, Scaling.atkhit, Element.wind,
                false, false, "bow");
        addActive("Double Shot", 2, 76.5, 93.5, 1, 12, 1.1, 1.1, Scaling.atkhit, Element.phys,
                false, false, "bow");
        addActive("Double Attack", 2, 64.8, 79.2, 1, 7, 1, 1, Scaling.atk,
                Element.phys, false, false);
        addActive("Arrow Rain", 5, 49.5, 60.5, 0.7, 25, 1.5,
                1.5, Scaling.atkhit, Element.phys, false, false, "bow");
        active_skills.get("Arrow Rain").random_targets = true;
        addActive("Bash", 1, 103.5, 126.5, 1, 10, 1.2, 1.1, Scaling.atk, Element.phys, false,
                false);
        active_skills.get("Bash").addDebuff("Defense Break", 3, 0.2);
        addActive("Stun Shot", 1, 90, 110, 1.0, 0, 1,1.0, Scaling.intel, Element.magic, false, false);
        active_skills.get("Stun Shot").addDebuff("Stun", 0, 2.5);
        addActive("Steal", 1, 81, 99, 1, 12, 1, 1, Scaling.atk,
                Element.phys, false, false);
        addActive("Attack", 1, 90, 110, 1, 0, 1, 1, Scaling.atk, Element.phys, false,
                false);
        addActive("Aura Shot", 1, 112.5, 137.5, 1, 15, 0.9, 0.9, Scaling.atkint, Element.fire,
                false,false);
        addActive("Chain Combo", 1, 130*0.9, 130*1.1, 1.2, 30, 2.0/3, 0.5, Scaling.atkint, Element.fire,
                false,false, "knuckles");
        addActive("Asura Strike", 1, 1300*0.9, 1300*1.1, 1.2, 220, 0.5, 10/0.75, Scaling.atkint, Element.fire,
                true,false, "knuckles");
        addActive("Defense Break", 1, 90, 110, 1, 10, 1, 1, Scaling.atk, Element.phys, false,
                false);
        active_skills.get("Defense Break").addDebuff("Defense Break", 3, 0.25);
        addActive("Quick Hit", 1, 76.5, 93.5, 1, 10, 0.7, 0.7, Scaling.atk, Element.phys, false,
                false);
        addActive("Aura Blade", 1, 121.5, 148.5, 1, 15, 1.3, 1.3, Scaling.atk, Element.light,
                false, false, "sword");
        addActive("Sword Rush", 3, 67.5, 82.5, 1, 15, 1.5, 1.5, Scaling.atk, Element.phys,
                false, false, "sword");
        addActive("Mark Target", 1, 0, 0, 1.5, 10, 0.5, 0.5, Scaling.atk, Element.none,
                false, false);
        active_skills.get("Mark Target").addDebuff("Mark", 1, 0.2);
        addActive("Charge Up", 1, 0, 0, 0, 50, 2, 2, Scaling.atk, Element.none, false,
                false);
        active_skills.get("Charge Up").addBuff("Charge Up", 1, 1.5);
        addActive("Fire Ball", 1, 99, 121, 1.35, 20, 1.15, 1, Scaling.intel, Element.fire,
                false, false, "wand");
        active_skills.get("Fire Ball").addDebuff("Burn", 3, 1);
        addActive("Fire Pillar", 1, 180, 220, 1.0, 50, 1.5,1.5, Scaling.intel, Element.fire, false, false, "wand");
        active_skills.get("Fire Pillar").addDebuff("Burn", 3, 1);
        addActive("Explosion", 1, 1350, 1650, 1.15, 500, 8, 30, Scaling.intel,
                Element.fire, true, false, "wand");
        active_skills.get("Explosion").addDebuff("Burn", 3, 1);
        addActive("Rock Shot", 1, 198, 242, 1.0, 55, 1.8,1.0, Scaling.intel, Element.earth, false, false, "wand");
        active_skills.get("Rock Shot").addDebuff("Stun", 0, 3);
        addActive("Earth Quake", 1, 315, 385, 1.2, 350, 3,6, Scaling.intel, Element.earth, true, false, "wand");
        active_skills.get("Earth Quake").addDebuff("Stun", 0, 2.5);
        addActive("Stone Barrier", 1, 0.8, 0, 0, 0, 1, 1, Scaling.atk, Element.none, false, false);
        addActive("Earth Blast", 1, 315, 385, 1.0, 150, 2,1.0, Scaling.atk, Element.earth, false, false);
        active_skills.get("Earth Blast").addDebuff("Stun", 0, 3);
        addActive("Elemental Blast", 1, 117, 143, 1.0, 20, 1.2, 1.2, Scaling.intel,
                Element.eleblast, false, false, "wand");
        addActive("Magic Missile", 1, 148.5, 181.5, 1.5, 25, 1.5, 1.5, Scaling.intel,
                Element.magic, false, false, "wand");
        active_skills.get("Magic Missile").addDebuff("Resist Break", 3, 0.25);
        addActive("Magic Arrow", 1, 90, 110, 1, 15, 1, 1, Scaling.intel,
                Element.magic, false, false);
        addActive("Analyze", 1, 250, 250, 0, 50, 2.8, 0.6, Scaling.intel,
                Element.magic, false, false);
        addActive("Analyze2", 1, 125, 125, 0, 50, 2.8, 0.6, Scaling.intel,
                Element.magic, false, false);
        addActive("Taking Notes", 1, 0, 0, 0, 99, 2, 2, Scaling.atk,
                Element.none, false, false);
        active_skills.get("Taking Notes").addBuff("Taking Notes", 1, 1.4);
        addActive("Holy Light", 1, 112.5, 137.5, 1.0, 25, 1, 1.1, Scaling.resint,
                Element.light, false, false, "book");
        addActive("Heal", 1, 250, 45, 0, 30, 0.8, 1.5, Scaling.atk, Element.none, false,
                true);
        addActive("Bless", 1, 0, 0, 0, 40, 0.5, 0.5, Scaling.atk, Element.none, false,
                false);
        active_skills.get("Bless").addBuff("Bless", 2, 0.3);
        addActive("Push Blast", 1, 99, 121, 0.9, 30, 1.3, 1.3, Scaling.intel,
                Element.magic, true, false, "wand");
        addActive("Empower HP", 1, 0, 0, 0, 60, 2, 2, Scaling.atk, Element.none, false,
                false);
        active_skills.get("Empower HP").addBuff("Empower HP", 7, 0.05);
        addActive("Rapid Stabs", 5, 67.5, 82.5, 1.1, 90, 1.7, 1,
                Scaling.atk, Element.phys, false, false, "spear");
        addActive("Pierce", 1, 67.5, 82.5, 1, 40, 1.2, 1.2,
                Scaling.atk, Element.phys, false, false, "spear");
        addActive("Careful Shot", 1, 58.5, 71.5, 1.5, 15, 0.6, 0.6, Scaling.atkhit,
                Element.phys, false, false, "bow");
        addActive("Weakening Shot", 1, 144, 176, 1, 50, 1.3, 1.3, Scaling.atkhit,
                Element.phys, false, false, "bow");
        active_skills.get("Weakening Shot").addDebuff("Weaken", 4, 0.25);
        addActive("Aimed Shot", 1, 270, 330, 1.5, 60, 1.5, 1.5, Scaling.atkhit,
                Element.phys, false, false, "bow");
        addActive("Prayer", 1, 30, 0, 0, 99, 1.5, 1.5, Scaling.atk, Element.none, false,
                false);
        addActive("Holy Ray", 1, 198, 242, 1.0, 66, 1.8, 1.8, Scaling.res,
                Element.light, false, false, "book");
        addActive("Dispel", 1, 90, 110, 1, 50, 1, 1, Scaling.resint, Element.light, false,
                false);
        addActive("Onion Slash", 1, 252, 308, 1.25, 99, 1.4, 1.4, Scaling.atk,
                Element.water, false, false);
        addActive("Onion Wave", 1, 299.7, 366.3, 0.99, 333, 2.9, 5, Scaling.atk,
                Element.water, true, false);
        addActive("Throw Sand", 1, 0, 0, 1, 20, 0.8, 0.5, Scaling.atk, Element.phys,
                false, false);
        active_skills.get("Throw Sand").addDebuff("Sand", 3, 0);
        active_skills.get("Throw Sand").addBuff("Elemental Buff", 1, 0.25);
        addActive("Back Stab", 1, 225, 275, 2, 80, 2, 2, Scaling.atk, Element.water,
                false, false);
        addActive("Binding Shot", 1, 45, 55, 1.5, 40, 0.2, 2.5, Scaling.atk,
                Element.phys, false, false, "bow");
        active_skills.get("Binding Shot").addDebuff("Bound", 3, 0.25);
        addActive("Water Punch", 1, 99, 121, 1, 10, 0.9, 0.9, Scaling.atkint, Element.water,
                false, false);
        addActive("Tsunami", 1, 252/0.7, 308/0.7, 1, 150, 4, 6, Scaling.intel, Element.water, true, false, "wand");
        active_skills.get("Tsunami").addDebuff("Poison", 3, 0.15);
        addActive("Gust", 1, 56.7/0.7, 69.3/0.7, 1, 38, 0.8, 0.8, Scaling.intel, Element.wind,
                false, false, "wand");
        addActive("Air Compression", 1, 91.35/0.7, 111.65/0.7, 1, 90, 1.2, 1.2, Scaling.intel,
                Element.wind,false, false, "wand");
        active_skills.get("Air Compression").addDebuff("Slow", 3, 0.25);
        addActive("Soul Slash", 1, 2250, 2750, 2, 1000, 0.3, 75, Scaling.atk,
                Element.phys, true, false);
        addActive("Dark Slash", 1, 135, 165, 1, 35, 0.9, 0.9, Scaling.atk, Element.dark,
                false, false);
        addActive("Cupid Hard Love Shot", 1, 189/0.7, 231/0.7, 1.75, 0, 1.4, 1.4, Scaling.atkint, Element.physmagic,
                false, false);
        addActive("Blind Enemy", 1, 76.5, 93.5, 1, 15, 1, 1, Scaling.atk, Element.phys,
                false, false);
        active_skills.get("Blind Enemy").addDebuff("Smoke", 3, 0);
        addActive("Charge Attack", 1, 270, 330, 1, 20, 2.5, 2, Scaling.atk, Element.phys,
                false, false);
        addActive("Arrow Of Light", 1, 220.5/0.7, 269.5/0.7, 1, 88, 2.7, 2.7, Scaling.atkhit,
                Element.light,false, false, "bow");
        addActive("Holy Slash", 1, 141.75/0.7, 173.25/0.7, 1, 50, 1.8, 1.8, Scaling.atk,
                Element.light,false, false, "sword");
        addActive("Holy Power Slash", 1, 252/0.7, 308/0.7, 1, 150, 3.4, 3.4, Scaling.atk,
                Element.light,false, false, "sword");
        addActive("Sense", 1, 90, 110, 2.5, 30, 0.5, 0.5, Scaling.atk,
                Element.magic,false, false);
        active_skills.get("Sense").addDebuff("Mark", 1, 0.2);
        addActive("Hurricane", 1, 250/0.7, 300/0.7, 1, 150, 3, 3, Scaling.atk,
                Element.wind,true, false);
        active_skills.get("Hurricane").addDebuff("Poison", 1, 0.15);
        addActive("Basic Attack", 1, 81, 99, 1, 0, 1, 1, Scaling.atk,
                Element.phys, false, false);
        addActive("First Aid", 1, 15, 15, 0, 5, 0.9, 1.1, Scaling.atk, Element.none, false,
                true);
        addActive("Prepare", 0, 1, 1);
        addActive("Execute", 1, 100, 100, 100, 0, 0, 0, Scaling.atk,
                Element.phys,false, false);
        potion_skills = new HashSet<>(List.of("Throw Burning","Throw Freezing","Throw Geo","Throw Acid","Throw Black","Throw Luminary"));
        addActive("Throw Burning", 1, 666, 666, 1, 50, 3, 3, Scaling.atk, Element.fire,false, false);
        active_skills.get("Throw Burning").addDebuff("Burn", 3, 2.5);
        addActive("Throw Freezing", 1, 580, 580, 1, 50, 3, 3, Scaling.atk, Element.water,false, false);
        active_skills.get("Throw Freezing").addDebuff("Freeze", 3, 0.20);
        addActive("Throw Geo", 1, 650, 650, 1, 50, 3, 3, Scaling.atk, Element.earth,false, false);
        active_skills.get("Throw Geo").addDebuff("Stun", 0, 3);
        addActive("Throw Acid", 1, 550, 550, 1, 50, 3, 3, Scaling.atk, Element.wind,false, false);
        active_skills.get("Throw Acid").addDebuff("Poison", 3, 0.13*2.5);
        addActive("Throw Black", 1, 700, 700, 1, 50, 3, 3, Scaling.atk, Element.dark,false, false);
        active_skills.get("Throw Black").addDebuff("Defense Break", 3, 0.25);
        addActive("Throw Luminary", 1, 700, 700, 1, 50, 3, 3, Scaling.atk, Element.light,false, false);
        active_skills.get("Throw Luminary").addDebuff("Resist Break", 3, 0.25);
        addActive("Throw Potion", 1, 90, 110, 1, 50, 3, 3, Scaling.atk, Element.phys,false, false);
        addActive("Alchemic Reaction", 1, 108, 132, 1, 150, 2, 2, Scaling.intel, Element.magic,false, false);
        addActive("Electric Beam", 1, 135, 165, 1.5, 50, 0.5, 0.5, Scaling.intel,
                Element.light,false, false);
        active_skills.get("Electric Beam").addDebuff("Resist Break", 3, 0.25);
        addActive("Magic Blast", 1, 270, 330, 1.8, 100, 1.5, 1.5, Scaling.intel,
                Element.light,false, false);
        addActive("Fire Slash", 1, 199.8, 244.2, 1, 60, 0.9, 0.9, Scaling.atk,
                Element.fire,false, false);
        addActive("Bloody Slash", 1, 199.8, 244.2, 1.5, 71, 1.2, 1, Scaling.atk,
                Element.water,true, false);
        addActive("Dark Blast", 1, 315, 385, 1, 90, 1.7, 1.7, Scaling.intel,
                Element.dark,false, false);
        addActive("Dark Revenge", 1, 599.4, 732.6, 99, 0, 2.5, 2.5, Scaling.intel,
                Element.dark,true, false);
        addActive("Poison Cloud", 1, 36, 44, 9.99, 20, 1.0, 1.0, Scaling.atk, Element.phys, true, false);
        active_skills.get("Poison Cloud").addDebuff("Poison", 4, 0.13);
        addActive("Greedy Slash", 1, 235*0.9, 235*1.1, 1, 150, 0.7, 0.7, Scaling.atk,
                Element.dark,false, false);
        addActive("Absolute Greed", 1, 666*0.9, 666*1.1, 1, 450, 2.2, 1.5, Scaling.atk,
                Element.dark,false, false);
        addActive("Stunning Blow", 1, 567*0.9, 567*1.1, 1, 200, 1.6, 0.8, Scaling.atk,
                Element.light,false, false);
        active_skills.get("Stunning Blow").addDebuff("Stun", 0, 2);
        addActive("Extreme Assault", 1, 3500*0.9, 3500*1.1, 1.5, 1000, 1, 6, Scaling.atk,
                Element.phys,true, false);
        addActive("Evil Assault", 6, 666, 666, 1.45, 200, 0.8, 1, Scaling.atk,
                Element.phys,false, false);
        addActive("Celestial Arrow", 1, 850*0.9, 850*1.1, 1, 555, 2.2, 2.2, Scaling.atkhit, Element.wind,
                false, false, "bow");
        addActive("Celestial Ray", 1, 999*0.9, 999*1.1, 1.2, 666, 2.5, 2.5, Scaling.resint, Element.light,
                false, false, "book");
        addActive("Kyrie Eleyson", 1, 0, 0, 0, 180, 0.8, 1, Scaling.atk, Element.none, false,
                false);
        active_skills.get("Kyrie Eleyson").addBuff("Kyrie Eleyson", 1, 0.35);
        addActive("Poisoned Kunai", 1, 520*0.9, 520*1.1, 1.35, 350, 1.2, 1.5, Scaling.atkspd, Element.dark, false,
                false, "dagger");
        active_skills.get("Poisoned Kunai").addDebuff("Poison", 3, 0.13);
        addActive("Poisoned Dagger", 1, 54, 66, 1, 30, 0.35, 0.6, Scaling.atkspd, Element.dark, false,
                false, "dagger");
        active_skills.get("Poisoned Dagger").addDebuff("Poison", 3, 0.13);
        addActive("Poison Trigger", 1, 0, 0, 1, 200, 0.6, 0.5, Scaling.atk, Element.dark,
                false, false);
        active_skills.get("Poison Trigger").addDebuff("Poison Trigger", 0, 0.65);
        addActive("Brew Tea", 1, 0, 0, 0, 99, 1.8, 0.9, Scaling.atk, Element.none, false,
                false);
        active_skills.get("Brew Tea").addBuff("Tea", 1, 0);
        addActive("Drink Tea", 1, 4, 0, 0, 0, 1, 2, Scaling.atk, Element.none, false,
                false);
        addActive("Tea Do Ken", 1, 750*0.9, 750*1.1, 1.25, 2500, 1.8, 1.8, Scaling.atk, Element.water, false,
                false);
        addActive("Wait Patiently", 1, 0, 0, 0, 0, 0.5, 0.5, Scaling.atk, Element.none, false,
                false);
    }
}
