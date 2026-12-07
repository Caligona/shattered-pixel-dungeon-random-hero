/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.druid.RatKingsSolstice;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;
import java.util.Collections;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Badges.Badge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.AscendedForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.Trinity;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.druid.ArticBlast;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.druid.AutumnalBlight;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.druid.RatKingsSolstice;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.druid.SpringBlossom;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.NaturesPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpectralBlades;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.ElementalBlast;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WarpBeacon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WildMagic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.random.Unknown;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.HeroicLeap;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Shockwave;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DruidAcorn;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Cudgel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WalkingStick;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingSpike;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Random;

public enum HeroClass {


	WARRIOR( HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR ),
	MAGE( HeroSubClass.BATTLEMAGE, HeroSubClass.WARLOCK ),
	ROGUE( HeroSubClass.ASSASSIN, HeroSubClass.FREERUNNER ),
	HUNTRESS( HeroSubClass.SNIPER, HeroSubClass.WARDEN ),
	DUELIST( HeroSubClass.CHAMPION, HeroSubClass.MONK ),
	CLERIC( HeroSubClass.PRIEST, HeroSubClass.PALADIN ),
	DRUID( HeroSubClass.SHAMAN, HeroSubClass.SYLVAN ),
	RANDOM( HeroSubClass.RANDOMSUB1, HeroSubClass.RANDOMSUB1 );

	private HeroSubClass[] subClasses;
	

	HeroClass( HeroSubClass...subClasses ) {
		this.subClasses = subClasses;
	}

	public void initHero( Hero hero ) {

		InterlevelScene.rand_message = null;
		hero.heroClass = this;

		Item i = new ClothArmor().identify();
		if (!Challenges.isItemBlocked(i)) hero.belongings.armor = (ClothArmor)i;

		i = new Food();
		if (!Challenges.isItemBlocked(i)) i.collect();

		new VelvetPouch().collect();
		Dungeon.LimitedDrops.VELVET_POUCH.drop();

		Waterskin waterskin = new Waterskin();
		waterskin.collect();

		hero.FirstTalkRatKing = true;

		new TengusMask().collect();
		new PotionOfExperience().quantity(12).collect();
		new ScrollOfIdentify().identify();

		switch (this) {
			case WARRIOR:
				initWarrior( hero );
				break;

			case MAGE:
				initMage( hero );
				break;

			case ROGUE:
				initRogue( hero );
				break;

			case HUNTRESS:
				initHuntress( hero );
				break;

			case DUELIST:
				initDuelist( hero );
				break;

			case CLERIC:
				initCleric( hero );
				break;

			case DRUID:
				initDruid( hero );
				break;
			
			case RANDOM:
				initRandom( hero );
				break;
		}

		if (SPDSettings.quickslotWaterskin()) {
			for (int s = 0; s < QuickSlot.SIZE; s++) {
				if (Dungeon.quickslot.getItem(s) == null) {
					Dungeon.quickslot.setSlot(s, waterskin);
					break;
				}
			}
		}

	}

	public Badges.Badge masteryBadge() {
		switch (this) {
			case WARRIOR:
				return Badges.Badge.MASTERY_WARRIOR;
			case MAGE:
				return Badges.Badge.MASTERY_MAGE;
			case ROGUE:
				return Badges.Badge.MASTERY_ROGUE;
			case HUNTRESS:
				return Badges.Badge.MASTERY_HUNTRESS;
			case DUELIST:
				return Badges.Badge.MASTERY_DUELIST;
			case CLERIC:
				return Badges.Badge.MASTERY_CLERIC;
			case DRUID:
				return Badges.Badge.MASTERY_DRUID;
			case RANDOM:
				return Badges.Badge.MASTERY_RANDOM;
		}
		return null;
	}

	private static void initWarrior( Hero hero ) {
		
		Talent.initClassTalents(hero);
		(hero.belongings.weapon = new WornShortsword()).identify();
		ThrowingStone stones = new ThrowingStone();
		stones.identify().collect();

		Dungeon.quickslot.setSlot(0, stones);

		if (hero.belongings.armor != null){
			hero.belongings.armor.affixSeal(new BrokenSeal());
			Catalog.setSeen(BrokenSeal.class); //as it's not added to the inventory
		}

		new PotionOfHealing().identify();
		new ScrollOfRage().identify();
	}

	private static void initMage( Hero hero ) {
		
		Talent.initClassTalents(hero);
		MagesStaff staff;

		staff = new MagesStaff(new WandOfMagicMissile());

		(hero.belongings.weapon = staff).identify();
		hero.belongings.weapon.activate(hero);

		Dungeon.quickslot.setSlot(0, staff);

		new ScrollOfUpgrade().identify();
		new PotionOfLiquidFlame().identify();
	}

	private static void initRogue( Hero hero ) {
		
		Talent.initClassTalents(hero);
		(hero.belongings.weapon = new Dagger()).identify();

		CloakOfShadows cloak = new CloakOfShadows();
		(hero.belongings.artifact = cloak).identify();
		hero.belongings.artifact.activate( hero );

		ThrowingKnife knives = new ThrowingKnife();
		knives.identify().collect();

		Dungeon.quickslot.setSlot(0, cloak);
		Dungeon.quickslot.setSlot(1, knives);

		new ScrollOfMagicMapping().identify();
		new PotionOfInvisibility().identify();
	}

	private static void initHuntress( Hero hero ) {
		
		Talent.initClassTalents(hero);

		(hero.belongings.weapon = new Gloves()).identify();
		SpiritBow bow = new SpiritBow();
		bow.identify().collect();

		Dungeon.quickslot.setSlot(0, bow);

		new PotionOfMindVision().identify();
		new ScrollOfLullaby().identify();
	}

	private static void initDuelist( Hero hero ) {
		
		Talent.initClassTalents(hero);

		(hero.belongings.weapon = new Rapier()).identify();
		hero.belongings.weapon.activate(hero);

		ThrowingSpike spikes = new ThrowingSpike();
		spikes.quantity(2).identify().collect(); //set quantity is 3, but Duelist starts with 2

		Dungeon.quickslot.setSlot(0, hero.belongings.weapon);
		Dungeon.quickslot.setSlot(1, spikes);

		new PotionOfStrength().identify();
		new ScrollOfMirrorImage().identify();
	}

	private static void initCleric( Hero hero ) {
		
		Talent.initClassTalents(hero);

		(hero.belongings.weapon = new Cudgel()).identify();
		hero.belongings.weapon.activate(hero);

		HolyTome tome = new HolyTome();
		(hero.belongings.artifact = tome).identify();
		hero.belongings.artifact.activate( hero );

		Dungeon.quickslot.setSlot(0, tome);

		new PotionOfPurity().identify();
		new ScrollOfRemoveCurse().identify();
	}

	private static void initDruid( Hero hero ) {

		Talent.initClassTalents(hero);
		(hero.belongings.weapon = new WalkingStick()).identify();
		ThrowingStone stones = new ThrowingStone();
		stones.identify().collect();

		DruidAcorn acorn = new DruidAcorn();
		(hero.belongings.artifact = acorn).identify();
		hero.belongings.artifact.activate( hero );

		Dungeon.quickslot.setSlot(0, acorn);
		Dungeon.quickslot.setSlot(1, stones);

		new PotionOfFrost().identify();
		new ScrollOfRetribution().identify();
	}

	private static void initRandom( Hero hero ) {
		Random.pushGenerator(Dungeon.seed);
		try {
			initRandomSeeded(hero);
		} finally {
			Random.popGenerator();
		}
	}

	private static void initRandomSeeded( Hero hero ) {
		int talent1 = Random.Int(28);
		int talent2 = Random.Int(27);
		int talent3 = Random.Int(26);
		int talent4 = Random.Int(25);
		
		ArrayList<Talent> talents = new ArrayList<>();
		
		Collections.addAll(talents, Talent.HEARTY_MEAL, Talent.VETERANS_INTUITION, Talent.PROVOKED_ANGER, Talent.IRON_WILL, 
						   Talent.EMPOWERING_MEAL, Talent.SCHOLARS_INTUITION, Talent.LINGERING_MAGIC, Talent.BACKUP_BARRIER, 
						   Talent.CACHED_RATIONS, Talent.THIEFS_INTUITION, Talent.SUCKER_PUNCH, Talent.PROTECTIVE_SHADOWS, 
						   Talent.NATURES_BOUNTY, Talent.SURVIVALISTS_INTUITION, Talent.FOLLOWUP_STRIKE, Talent.NATURES_AID, 
						   Talent.STRENGTHENING_MEAL, Talent.ADVENTURERS_INTUITION, Talent.PATIENT_STRIKE, Talent.AGGRESSIVE_BARRIER, 
						   Talent.SATIATED_SPELLS, Talent.HOLY_INTUITION, Talent.SEARING_LIGHT, Talent.SHIELD_OF_LIGHT,
						   Talent.SUNLIT_MEAL, Talent.BOTANIST_INTUITION, Talent.MARKED_PREY, Talent.NATURES_EMBRACE);
		Dungeon.talentT1_1 = talents.remove(talent1);
		Dungeon.talentT1_2 = talents.remove(talent2);
		Dungeon.talentT1_3 = talents.remove(talent3);
		Dungeon.talentT1_4 = talents.remove(talent4);

		talent1 = Random.Int(35);
		talent2 = Random.Int(34);
		talent3 = Random.Int(33);
		talent4 = Random.Int(32);
		int talent5 = Random.Int(31);

		talents.clear();
		Collections.addAll(talents, Talent.IRON_STOMACH, Talent.LIQUID_WILLPOWER, Talent.RUNIC_TRANSFERENCE, Talent.LETHAL_MOMENTUM, Talent.IMPROVISED_PROJECTILES, 
						   Talent.ENERGIZING_MEAL, Talent.INSCRIBED_POWER, Talent.WAND_PRESERVATION, Talent.ARCANE_VISION, Talent.SHIELD_BATTERY, 
						   Talent.MYSTICAL_MEAL, Talent.INSCRIBED_STEALTH, Talent.WIDE_SEARCH, Talent.SILENT_STEPS, Talent.ROGUES_FORESIGHT,
						   Talent.INVIGORATING_MEAL, Talent.LIQUID_NATURE, Talent.REJUVENATING_STEPS, Talent.HEIGHTENED_SENSES, Talent.DURABLE_PROJECTILES,
						   Talent.FOCUSED_MEAL, Talent.LIQUID_AGILITY, Talent.WEAPON_RECHARGING, Talent.LETHAL_HASTE, Talent.SWIFT_EQUIP,
						   Talent.ENLIGHTENING_MEAL, Talent.RECALL_INSCRIPTION, Talent.SUNRAY, Talent.DIVINE_SENSE, Talent.BLESS,
						   Talent.SPIRITUAL_MEAL, Talent.LIQUID_FEROCITY, Talent.BOUNTYFULL_STEPS, Talent.SWIFT_REBIRTH, Talent.NATURES_PASSAGE);

		Dungeon.talentT2_1 = talents.remove(talent1);
		Dungeon.talentT2_2 = talents.remove(talent2);
		Dungeon.talentT2_3 = talents.remove(talent3);
		Dungeon.talentT2_4 = talents.remove(talent4);
		Dungeon.talentT2_5 = talents.remove(talent5);
		
		talent1 = Random.Int(14);
		talent2 = Random.Int(13);
		
		talents.clear();
		Collections.addAll(talents, Talent.HOLD_FAST, Talent.STRONGMAN, Talent.DESPERATE_POWER, Talent.ALLY_WARP, 
						   Talent.ENHANCED_RINGS, Talent.LIGHT_CLOAK, Talent.POINT_BLANK, Talent.SEER_SHOT, 
						   Talent.PRECISE_ASSAULT, Talent.DEADLY_FOLLOWUP, Talent.CLEANSE, Talent.LIGHT_READING, 
						   Talent.ENDURING_BOND, Talent.LIGHT_GROWING);

		Dungeon.talentT3_1 = talents.remove(talent1);
		Dungeon.talentT3_2 = talents.remove(talent2);

		Talent.initClassTalents(hero);

		int AvailableSubclasses = 7; //number of subclasses that can be chosen from
		int AvailableAbilities = 16; //number of armor abilities that can be chosen from

		//randomly choose a weapon for the random class
		int weaponChoice = Random.Int(7);
		if (weaponChoice == 0) {
			(hero.belongings.weapon = new WornShortsword()).identify();
		} else if (weaponChoice == 1) {
			(hero.belongings.weapon = new MagesStaff()).identify();
			hero.hasMagesWand = true;
			AvailableSubclasses = AvailableSubclasses + 1;
			AvailableAbilities = AvailableAbilities + 1;
		} else if (weaponChoice == 2) {
			(hero.belongings.weapon = new Dagger()).identify();
		} else if (weaponChoice == 3) {
			(hero.belongings.weapon = new Gloves()).identify();
		} else if (weaponChoice == 4) {
			(hero.belongings.weapon = new Rapier()).identify();
		} else if (weaponChoice == 5) {
			(hero.belongings.weapon = new Cudgel()).identify();
		} else if (weaponChoice == 6) {
			(hero.belongings.weapon = new WalkingStick()).identify();
		}
		hero.belongings.weapon.activate(hero);

		//if the hero doesn't have a MagesStaff, randomly choose a special item or ability for the random class
		if (!hero.hasMagesWand){
			int specialChoice = Random.Int(6);
			if (specialChoice == 0) {
				if (hero.belongings.armor != null){
				hero.belongings.armor.affixSeal(new BrokenSeal());
				Catalog.setSeen(BrokenSeal.class); //as it's not added to the inventory
				hero.hasBrokenSeal = true;
				AvailableSubclasses = AvailableSubclasses + 1;
				}
			} else if (specialChoice == 1) {
				CloakOfShadows cloak = new CloakOfShadows();
				(hero.belongings.artifact = cloak).identify();
				hero.belongings.artifact.activate( hero );
				Dungeon.quickslot.setSlot(1, cloak);
				hero.hasShadowCloak = true;
			} else if (specialChoice == 2) {
				SpiritBow bow = new SpiritBow();
				bow.identify().collect();
				Dungeon.quickslot.setSlot(1, bow);
				hero.hasSpiritBow = true;
				AvailableSubclasses = AvailableSubclasses + 1;
				AvailableAbilities = AvailableAbilities + 1;
			} else if (specialChoice == 3) {
				hero.canUseWeaponAbility = true;
				hero.belongings.weapon.activate(hero);
				Dungeon.quickslot.setSlot(1, hero.belongings.weapon);
				
			} else if (specialChoice == 4) {
				HolyTome tome = new HolyTome();
				(hero.belongings.artifact = tome).identify();
				hero.belongings.artifact.activate( hero );
				Dungeon.quickslot.setSlot(1, tome);
				hero.hasSacredBook = true;
				AvailableSubclasses = AvailableSubclasses + 2;
				AvailableAbilities = AvailableAbilities + 3;
			} else if (specialChoice == 5) {
				DruidAcorn acorn = new DruidAcorn();
				(hero.belongings.artifact = acorn).identify();
				hero.belongings.artifact.activate( hero );
				Dungeon.quickslot.setSlot(1, acorn);
				hero.hasDruidAcorn = true;
				AvailableSubclasses = AvailableSubclasses + 2;
			}
		}

		//randomly choose a throwing weapon for the random class
		if (!hero.hasSpiritBow && !hero.hasSacredBook) {
			int throwingChoice = Random.Int(5);
			if (throwingChoice <= 1) {
				ThrowingStone stones = new ThrowingStone();
				stones.identify().collect();
				Dungeon.quickslot.setSlot(0, stones);
			} else if (throwingChoice == 2) {
				WandOfMagicMissile wand = new WandOfMagicMissile();
				wand.identify().collect();
				Dungeon.quickslot.setSlot(0, wand);
			} else if (throwingChoice == 3) {
				ThrowingKnife knives = new ThrowingKnife();
				knives.identify().collect();
				Dungeon.quickslot.setSlot(0, knives);
			} else if (throwingChoice == 4) {
				ThrowingSpike spikes = new ThrowingSpike();
				spikes.quantity(2).identify().collect();
				Dungeon.quickslot.setSlot(0, spikes);
			}
		}

		//have a chance to search on a wider area or not trample grass
		int secondspetial = Random.Int(7);
		if (secondspetial == 0) {
			hero.canWideSearch = true;
			InterlevelScene.rand_message = Messages.get(HeroClass.class, RANDOM.name() + "_wide_search");
		} else if (secondspetial <= 2) {
			hero.doNotTrampleGrass = true;
			InterlevelScene.rand_message = Messages.get(HeroClass.class, RANDOM.name() + "_trample_grass");
		}

		//randomly choose a potion to identify for the random class
		int randomPotionChoice = Random.Int(12);
		if (randomPotionChoice == 0) {
			new PotionOfExperience().identify();
		} else if (randomPotionChoice == 1) {
			new PotionOfFrost().identify();
		} else if (randomPotionChoice == 2) {
			new PotionOfHaste().identify();
		} else if (randomPotionChoice == 3) {
			new PotionOfHealing().identify();
		} else if (randomPotionChoice == 4) {
			new PotionOfInvisibility().identify();
		} else if (randomPotionChoice == 5) {
			new PotionOfLevitation().identify();
		} else if (randomPotionChoice == 6) {
			new PotionOfLiquidFlame().identify();
		} else if (randomPotionChoice == 7) {
			new PotionOfMindVision().identify();
		} else if (randomPotionChoice == 8) {
			new PotionOfParalyticGas().identify();
		} else if (randomPotionChoice == 9) {
			new PotionOfPurity().identify();
		} else if (randomPotionChoice == 10) {
			new PotionOfStrength().identify();
		} else if (randomPotionChoice == 11) {
			new PotionOfToxicGas().identify();
		}
		
		//randomly choose a scroll to identify for the random class
		int randomScrollChoice = Random.Int(11);
		if (randomScrollChoice == 0) {
			new ScrollOfLullaby().identify();
		} else if (randomScrollChoice == 1) {
			new ScrollOfMagicMapping().identify();
		} else if (randomScrollChoice == 2) {
			new ScrollOfMirrorImage().identify();
		} else if (randomScrollChoice == 3) {
			new ScrollOfRage().identify();
		} else if (randomScrollChoice == 4) {
			new ScrollOfRecharging().identify();
		} else if (randomScrollChoice == 5) {
			new ScrollOfRemoveCurse().identify();
		} else if (randomScrollChoice == 6) {
			new ScrollOfRetribution().identify();
		} else if (randomScrollChoice == 7) {
			new ScrollOfTeleportation().identify();
		} else if (randomScrollChoice == 8) {
			new ScrollOfTerror().identify();
		} else if (randomScrollChoice == 9) {
			new ScrollOfTransmutation().identify();
		} else if (randomScrollChoice == 10) {
			new ScrollOfUpgrade().identify();
		}
		

		//randomly choose two subclasses for the random class
		int randomSubClassChoice = Random.Int(AvailableSubclasses);
		int randomSubClassChoice2 = Random.Int(AvailableSubclasses);
		while (randomSubClassChoice2 == randomSubClassChoice) {
			randomSubClassChoice2 = Random.Int(AvailableSubclasses);
		}
		ArrayList<HeroSubClass> subclass = new ArrayList<>();
		Collections.addAll(subclass, HeroSubClass.GLADIATOR, HeroSubClass.WARLOCK, HeroSubClass.ASSASSIN, 
						   HeroSubClass.FREERUNNER, HeroSubClass.WARDEN, HeroSubClass.CHAMPION, HeroSubClass.MONK
		);
		if (randomSubClassChoice < 7) {
			Dungeon.OptionSubClass1 = subclass.get(randomSubClassChoice);
		} else if (randomSubClassChoice == 7) {
			if (hero.hasBrokenSeal) {
				Dungeon.OptionSubClass1 = HeroSubClass.BERSERKER;
			} else if (hero.hasMagesWand) {
				Dungeon.OptionSubClass1 = HeroSubClass.BATTLEMAGE;
			} else if (hero.hasSpiritBow) {
				Dungeon.OptionSubClass1 = HeroSubClass.SNIPER;
			} else if (hero.hasSacredBook) {
				Dungeon.OptionSubClass1 = HeroSubClass.PRIEST;
			} else if (hero.hasDruidAcorn) {
				Dungeon.OptionSubClass1 = HeroSubClass.SHAMAN;
			}
		} else if (randomSubClassChoice == 8) {
			if (hero.hasSacredBook) {
				Dungeon.OptionSubClass1 = HeroSubClass.PALADIN;
			} else if (hero.hasDruidAcorn) {
				Dungeon.OptionSubClass1 = HeroSubClass.SYLVAN;
			}
		}
		
		if (randomSubClassChoice2 < 7) {
			Dungeon.OptionSubClass2 = subclass.get(randomSubClassChoice2);
		} else if (randomSubClassChoice2 == 7) {
			if (hero.hasBrokenSeal) {
				Dungeon.OptionSubClass2 = HeroSubClass.BERSERKER;
			} else if (hero.hasMagesWand) {
				Dungeon.OptionSubClass2 = HeroSubClass.BATTLEMAGE;
			} else if (hero.hasSpiritBow) {
				Dungeon.OptionSubClass2 = HeroSubClass.SNIPER;
			} else if (hero.hasSacredBook) {
				Dungeon.OptionSubClass2 = HeroSubClass.PRIEST;
			} else if (hero.hasDruidAcorn) {
				Dungeon.OptionSubClass2 = HeroSubClass.SHAMAN;
			}
		} else if (randomSubClassChoice2 == 8) {
			if (hero.hasSacredBook) {
				Dungeon.OptionSubClass2 = HeroSubClass.PALADIN;
			} else if (hero.hasDruidAcorn) {
				Dungeon.OptionSubClass2 = HeroSubClass.SYLVAN;
			}
		}

		//randomly choose 3 armor ability for the random class
		int randomAbilityChoice = Random.Int(AvailableAbilities);
		int randomAbilityChoice2 = Random.Int(AvailableAbilities);
		while (randomAbilityChoice2 == randomAbilityChoice) {
			randomAbilityChoice2 = Random.Int(AvailableAbilities);
		}
		int randomAbilityChoice3 = Random.Int(AvailableAbilities);
		while (randomAbilityChoice3 == randomAbilityChoice || randomAbilityChoice3 == randomAbilityChoice2) {
			randomAbilityChoice3 = Random.Int(AvailableAbilities);
		}
		if (randomAbilityChoice == 0) {
			hero.ability1 = new HeroicLeap();
		} else if (randomAbilityChoice == 1) {
			hero.ability1 = new Shockwave();
		} else if (randomAbilityChoice == 2) {
			hero.ability1 = new Endure();
		} else if (randomAbilityChoice == 3) {
			hero.ability1 = new WildMagic();
		} else if (randomAbilityChoice == 4) {
			hero.ability1 = new WarpBeacon();
		} else if (randomAbilityChoice == 5) {
			hero.ability1 = new SmokeBomb();
		} else if (randomAbilityChoice == 6) {
			hero.ability1 = new DeathMark();
		} else if (randomAbilityChoice == 7) {
			hero.ability1 = new ShadowClone();
		} else if (randomAbilityChoice == 8) {
			hero.ability1 = new SpectralBlades();
		} else if (randomAbilityChoice == 9) {
			hero.ability1 = new SpiritHawk();
		} else if (randomAbilityChoice == 10) {
			hero.ability1 = new Challenge();
		} else if (randomAbilityChoice == 11) {
			hero.ability1 = new ElementalStrike();
		} else if (randomAbilityChoice == 12) {
			hero.ability1 = new Feint();
		} else if (randomAbilityChoice == 13) {
			hero.ability1 = new ArticBlast();
		} else if (randomAbilityChoice == 14) {
			hero.ability1 = new AutumnalBlight();
		} else if (randomAbilityChoice == 15) {
			hero.ability1 = new SpringBlossom();
		} else if (randomAbilityChoice == 16) {
			if (hero.hasSacredBook) {
				hero.ability1 = new AscendedForm();
			} else if (hero.hasSpiritBow) {
				hero.ability1 = new NaturesPower();
			} else if (hero.hasMagesWand) {
				hero.ability1 = new ElementalBlast();
			}
		} else if (randomAbilityChoice == 17) {
			hero.ability1 = new Trinity();
		} else if (randomAbilityChoice == 18) {
			hero.ability1 = new PowerOfMany();
		}

		if (randomAbilityChoice2 == 0) {
			hero.ability2 = new HeroicLeap();
		} else if (randomAbilityChoice2 == 1) {
			hero.ability2 = new Shockwave();
		} else if (randomAbilityChoice2 == 2) {
			hero.ability2 = new Endure();
		} else if (randomAbilityChoice2 == 3) {
			hero.ability2 = new WildMagic();
		} else if (randomAbilityChoice2 == 4) {
			hero.ability2 = new WarpBeacon();
		} else if (randomAbilityChoice2 == 5) {
			hero.ability2 = new SmokeBomb();
		} else if (randomAbilityChoice2 == 6) {
			hero.ability2 = new DeathMark();
		} else if (randomAbilityChoice2 == 7) {
			hero.ability2 = new ShadowClone();
		} else if (randomAbilityChoice2 == 8) {
			hero.ability2 = new SpectralBlades();
		} else if (randomAbilityChoice2 == 9) {
			hero.ability2 = new SpiritHawk();
		} else if (randomAbilityChoice2 == 10) {
			hero.ability2 = new Challenge();
		} else if (randomAbilityChoice2 == 11) {
			hero.ability2 = new ElementalStrike();
		} else if (randomAbilityChoice2 == 12) {
			hero.ability2 = new Feint();
		} else if (randomAbilityChoice2 == 13) {
			hero.ability2 = new ArticBlast();
		} else if (randomAbilityChoice2 == 14) {
			hero.ability2 = new AutumnalBlight();
		} else if (randomAbilityChoice2 == 15) {
			hero.ability2 = new SpringBlossom();
		} else if (randomAbilityChoice2 == 16) {
			if (hero.hasSacredBook) {
				hero.ability2 = new AscendedForm();
			} else if (hero.hasSpiritBow) {
				hero.ability2 = new NaturesPower();
			} else if (hero.hasMagesWand) {
				hero.ability2 = new ElementalBlast();
			}
		} else if (randomAbilityChoice2 == 17) {
			hero.ability2 = new Trinity();
		} else if (randomAbilityChoice2 == 18) {
			hero.ability2 = new PowerOfMany();
		}
		
		if (randomAbilityChoice3 == 0) {
			hero.ability3 = new HeroicLeap();
		} else if (randomAbilityChoice3 == 1) {
			hero.ability3 = new Shockwave();
		} else if (randomAbilityChoice3 == 2) {
			hero.ability3 = new Endure();
		} else if (randomAbilityChoice3 == 3) {
			hero.ability3 = new WildMagic();
		} else if (randomAbilityChoice3 == 4) {
			hero.ability3 = new WarpBeacon();
		} else if (randomAbilityChoice3 == 5) {
			hero.ability3 = new SmokeBomb();
		} else if (randomAbilityChoice3 == 6) {
			hero.ability3 = new DeathMark();
		} else if (randomAbilityChoice3 == 7) {
			hero.ability3 = new ShadowClone();
		} else if (randomAbilityChoice3 == 8) {
			hero.ability3 = new SpectralBlades();
		} else if (randomAbilityChoice3 == 9) {
			hero.ability3 = new SpiritHawk();
		} else if (randomAbilityChoice3 == 10) {
			hero.ability3 = new Challenge();
		} else if (randomAbilityChoice3 == 11) {
			hero.ability3 = new ElementalStrike();
		} else if (randomAbilityChoice3 == 12) {
			hero.ability3 = new Feint();
		} else if (randomAbilityChoice3 == 13) {
			hero.ability3 = new ArticBlast();
		} else if (randomAbilityChoice3 == 14) {
			hero.ability3 = new AutumnalBlight();
		} else if (randomAbilityChoice3 == 15) {
			hero.ability3 = new SpringBlossom();
		} else if (randomAbilityChoice3 == 16) {
			if (hero.hasSacredBook) {
				hero.ability3 = new AscendedForm();
			} else if (hero.hasSpiritBow) {
				hero.ability3 = new NaturesPower();
			} else if (hero.hasMagesWand) {
				hero.ability3 = new ElementalBlast();
			}
		} else if (randomAbilityChoice3 == 17) {
			hero.ability3 = new Trinity();
		} else if (randomAbilityChoice3 == 18) {
			hero.ability3 = new PowerOfMany();
		}
		
	}

	public String title() {
		return Messages.get(HeroClass.class, name());
	}

	public String desc(){
		return Messages.get(HeroClass.class, name()+"_desc");
	}

	public String shortDesc(){
		return Messages.get(HeroClass.class, name()+"_desc_short");
	}

	public HeroSubClass[] subClasses() {
		return subClasses;
	}

	public ArmorAbility[] armorAbilities(boolean from_crown){
		switch (this) {
			case WARRIOR: default:
				return new ArmorAbility[]{new HeroicLeap(), new Shockwave(), new Endure()};
			case MAGE:
				return new ArmorAbility[]{new ElementalBlast(), new WildMagic(), new WarpBeacon()};
			case ROGUE:
				return new ArmorAbility[]{new SmokeBomb(), new DeathMark(), new ShadowClone()};
			case HUNTRESS:
				return new ArmorAbility[]{new SpectralBlades(), new NaturesPower(), new SpiritHawk()};
			case DUELIST:
				return new ArmorAbility[]{new Challenge(), new ElementalStrike(), new Feint()};
			case CLERIC:
				return new ArmorAbility[]{new AscendedForm(), new Trinity(), new PowerOfMany()};
			case DRUID:
				return new ArmorAbility[]{new ArticBlast(), new AutumnalBlight(), new SpringBlossom()};
			case RANDOM:
				if (from_crown || (Dungeon.hero != null && Dungeon.hero.armorAbility != null)) {
					return new ArmorAbility[]{Dungeon.hero.ability1, Dungeon.hero.ability2, Dungeon.hero.ability3};
				} else {
					return new ArmorAbility[]{new Unknown(), new Unknown(), new Unknown()};
				}
			}
	}

	public String spritesheet() {
		switch (this) {
			case WARRIOR: default:
				return Assets.Sprites.WARRIOR;
			case MAGE:
				return Assets.Sprites.MAGE;
			case ROGUE:
				return Assets.Sprites.ROGUE;
			case HUNTRESS:
				return Assets.Sprites.HUNTRESS;
			case DUELIST:
				return Assets.Sprites.DUELIST;
			case CLERIC:
				return Assets.Sprites.CLERIC;
			case DRUID:
				return Assets.Sprites.DRUID;
			case RANDOM:
				return Assets.Sprites.RANDOM;
		}
	}

	public String splashArt(){
		switch (this) {
			case WARRIOR: default:
				return Assets.Splashes.WARRIOR;
			case MAGE:
				return Assets.Splashes.MAGE;
			case ROGUE:
				return Assets.Splashes.ROGUE;
			case HUNTRESS:
				return Assets.Splashes.HUNTRESS;
			case DUELIST:
				return Assets.Splashes.DUELIST;
			case CLERIC:
				return Assets.Splashes.CLERIC;
			case DRUID:
				return Assets.Splashes.DRUID;
			case RANDOM:
				return Assets.Splashes.RANDOM;
		}
	}
	
	public boolean isUnlocked(){
		//always unlock on debug builds
		if (DeviceCompat.isDebug()) return true;

		switch (this){
			case WARRIOR: default:
				return true;
			case MAGE:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_MAGE);
			case ROGUE:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_ROGUE);
			case HUNTRESS:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_HUNTRESS);
			case DUELIST:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_DUELIST);
			case CLERIC:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_CLERIC);
			case DRUID:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_DRUID);
			case RANDOM:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_RANDOM);
		}
	}
	
	public String unlockMsg() {
		return shortDesc() + "\n\n" + Messages.get(HeroClass.class, name()+"_unlock");
	}

}
