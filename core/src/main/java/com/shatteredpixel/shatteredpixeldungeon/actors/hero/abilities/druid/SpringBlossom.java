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
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.druid;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.plants.BlandfruitBush;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Fadeleaf;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;

public class SpringBlossom extends ArmorAbility {

	private static final ArrayList<Class<? extends Buff>> positive_effects = new ArrayList<>();
	static {
		Collections.addAll(positive_effects,
			Earthroot.Armor.class,
						BlobImmunity.class, // Mageroyal's Potion of Purity effect
						Bless.class,
						Sungrass.Health.class,
						Swiftthistle.TimeBubble.class);
	}
	private static final ArrayList<Class<? extends Buff>> negative_effects = new ArrayList<>();
	static {
		Collections.addAll(negative_effects,
				Blindness.class,// aplly Cripple too
				Burning.class,
				Frost.class,
				Poison.class,
				Vertigo.class);
	}
	{
		baseChargeUse = 50f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		int range = 3 + hero.pointsInTalent(Talent.WIDE_CANOPY);
		int duration = 5 + hero.pointsInTalent(Talent.ETERNAL_SPRING);
		int secondEffectChance = hero.pointsInTalent(Talent.TWIN_PETALS);
		float flowerSpawnChance = 0.01f + 0.0025f * secondEffectChance;
		boolean canSpawnFlowers = !Dungeon.isChallenged(Challenges.NO_HERBALISM);

		Ballistica aim;
		int x = hero.pos % Dungeon.level.width();
		int y = hero.pos / Dungeon.level.width();
		if (Math.max(x, Dungeon.level.width() - x) >= Math.max(y, Dungeon.level.height() - y)) {
			if (x > Dungeon.level.width() / 2) {
				aim = new Ballistica(hero.pos, hero.pos - 1, Ballistica.WONT_STOP);
			} else {
				aim = new Ballistica(hero.pos, hero.pos + 1, Ballistica.WONT_STOP);
			}
		} else {
			if (y > Dungeon.level.height() / 2) {
				aim = new Ballistica(hero.pos, hero.pos - Dungeon.level.width(), Ballistica.WONT_STOP);
			} else {
				aim = new Ballistica(hero.pos, hero.pos + Dungeon.level.width(), Ballistica.WONT_STOP);
			}
		}

		ConeAOE cone = new ConeAOE(aim, range, 360, Ballistica.IGNORE_SOFT_SOLID);

		Ballistica longestRay = null;
		for (Ballistica ray : cone.outerRays) {
			Ballistica clippedRay = clipRayToRange(hero.pos, ray, range);
			if (longestRay == null || clippedRay.dist > longestRay.dist) {
				longestRay = clippedRay;
			}
			((MagicMissile) hero.sprite.parent.recycle(MagicMissile.class)).reset(
					MagicMissile.FOLIAGE_CONE,
					hero.sprite,
					clippedRay.path.get(clippedRay.dist),
					null
			);
		}

		MagicMissile.boltFromChar(
				hero.sprite.parent,
				MagicMissile.FOLIAGE_CONE,
				hero.sprite,
				longestRay.path.get(longestRay.dist / 2),
				new Callback() {
					@Override
					public void call() {
						for (int cell = 0; cell < Dungeon.level.length(); cell++) {
							if (isInEffect(hero.pos, cell, range)) {
								CellEmitter.get(cell).burst(LeafParticle.GENERAL, 6);
								if (canSpawnFlowers && isEmptyPlantableTile(cell)
										&& Random.Float() < flowerSpawnChance) {
									Dungeon.level.plant(randomPlantSeed(), cell);
								}
							}
						}

						for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
							if (isInEffect(hero.pos, mob.pos, range)) {
								applyTo(mob, duration, secondEffectChance);
							}
						}

						applyTo(hero, duration, secondEffectChance);
					}
				}
		);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
	}

	private Ballistica clipRayToRange(int source, Ballistica ray, int range) {
		int end = source;
		int lastIndex = Math.min(ray.dist, ray.path.size() - 1);
		for (int i = 1; i <= lastIndex; i++) {
			int cell = ray.path.get(i);
			if (Dungeon.level.trueDistance(source, cell) > range || isBlockingTerrain(cell)) {
				break;
			}
			end = cell;
		}

		if (end == source) {
			return new Ballistica(source, source, Ballistica.WONT_STOP);
		}
		return new Ballistica(source, end, Ballistica.WONT_STOP);
	}

	private boolean isInEffect(int source, int target, int range) {
		if (source == target) {
			return true;
		}
		if (Dungeon.level.trueDistance(source, target) > range) {
			return false;
		}

		Ballistica ray = new Ballistica(source, target, Ballistica.WONT_STOP);
		for (int cell : ray.path) {
			if (cell == source) {
				continue;
			}
			if (isBlockingTerrain(cell)) {
				return false;
			}
			if (cell == target) {
				return true;
			}
		}
		return false;
	}

	private boolean isBlockingTerrain(int cell) {
		int terrain = Dungeon.level.map[cell];
		return terrain == Terrain.WALL
				|| terrain == Terrain.WALL_DECO
				|| terrain == Terrain.LOCKED_DOOR
				|| terrain == Terrain.HERO_LKD_DR
				|| terrain == Terrain.CRYSTAL_DOOR
				|| terrain == Terrain.LOCKED_EXIT;
	}

	private boolean isEmptyPlantableTile(int cell) {
		return Dungeon.level.passable[cell]
				&& !Dungeon.level.pit[cell]
				&& Dungeon.level.map[cell] != Terrain.ALCHEMY
				&& Dungeon.level.traps.get(cell) == null
				&& Dungeon.level.plants.get(cell) == null
				&& Dungeon.level.heaps.get(cell) == null
				&& Actor.findChar(cell) == null;
	}

	private Plant.Seed randomPlantSeed() {
		return Reflection.newInstance(Random.oneOf(
				BlandfruitBush.Seed.class,
				Blindweed.Seed.class,
				Earthroot.Seed.class,
				Fadeleaf.Seed.class,
				Firebloom.Seed.class,
				Icecap.Seed.class,
				Mageroyal.Seed.class,
				Sorrowmoss.Seed.class,
				Starflower.Seed.class,
				Stormvine.Seed.class,
				Sungrass.Seed.class,
				Swiftthistle.Seed.class,
				WandOfRegrowth.Dewcatcher.Seed.class,
				WandOfRegrowth.Seedpod.Seed.class
		));
	}

	private void applyTo(Char target, int duration, int secondEffectChance) {
		ArrayList<Class<? extends Buff>> pool;
		if (target.alignment == Char.Alignment.ALLY) {
			pool = positive_effects;
		} else if (target.alignment == Char.Alignment.ENEMY) {
			pool = negative_effects;
		} else {
			return;
		}

		Class<? extends Buff> firstEffect = chooseEffect(target, pool, null);
		if (firstEffect == null) {
			return;
		}

		applyEffect(target, firstEffect, duration);
		if (Random.Int(4) < secondEffectChance) {
			Class<? extends Buff> secondEffect = chooseEffect(target, pool, firstEffect);
			if (secondEffect != null) {
				applyEffect(target, secondEffect, duration);
			}
		}
	}

	private void applyEffect(Char target, Class<? extends Buff> effect, int duration) {
		if (effect == Earthroot.Armor.class) {
			Buff.affect(target, Earthroot.Armor.class).level(target.HT);
			Buff.prolong(target, EarthrootArmorDuration.class, duration);
		} else if (effect == BlobImmunity.class) {
			Buff.prolong(target, BlobImmunity.class, duration);
		} else if (effect == Bless.class) {
			Buff.prolong(target, Bless.class, duration);
		} else if (effect == Sungrass.Health.class) {
			Buff.affect(target, Sungrass.Health.class).boost(target.HT);
			Buff.prolong(target, SungrassHealthDuration.class, duration);
		} else if (effect == Swiftthistle.TimeBubble.class) {
			Buff.affect(target, Swiftthistle.TimeBubble.class).reset(duration);
		} else if (effect == Burning.class) {
			Buff.affect(target, Burning.class).reignite(target, duration);
		} else if (effect == Frost.class) {
			Buff.affect(target, Frost.class, duration);
		} else if (effect == Blindness.class) {
			Buff.prolong(target, Blindness.class, duration);
			Buff.prolong(target, Cripple.class, duration);
		} else if (effect == Poison.class) {
			Buff.affect(target, Poison.class).set(duration);
		} else if (effect == Vertigo.class) {
			Buff.prolong(target, Vertigo.class, duration);
		} else {
			throw new IllegalArgumentException("Unsupported Spring Blossom effect: " + effect.getName());
		}
	}

	private Class<? extends Buff> chooseEffect(Char target, ArrayList<Class<? extends Buff>> pool, Class<? extends Buff> selected) {
		ArrayList<Class<? extends Buff>> compatibleEffects = new ArrayList<>();
		for (Class<? extends Buff> effect : pool) {
			boolean alreadyApplied = target.buff(effect) != null;
			if (effect == Blindness.class) {
       			alreadyApplied = (target.buff(Blindness.class) != null && target.buff(Cripple.class) != null);
    		}

			if (!alreadyApplied && (selected == null || areCompatible(effect, selected))) {
				compatibleEffects.add(effect);
			}
		}
		return compatibleEffects.isEmpty() ? null : Random.element(compatibleEffects);
	}

	private boolean areCompatible(Class<? extends Buff> first, Class<? extends Buff> second) {
		return first != second && !((first == Frost.class && second == Burning.class)
								 || (first == Burning.class && second == Frost.class)
								 || (first == Frost.class && second == Poison.class)
								 || (first == Poison.class && second == Frost.class));
	}

	public static class EarthrootArmorDuration extends FlavourBuff {
		@Override
		public void detach() {
			Char affected = target;
			super.detach();
			if (affected != null) {
				Buff.detach(affected, Earthroot.Armor.class);
			}
		}
	}

	public static class SungrassHealthDuration extends FlavourBuff {
		@Override
		public void detach() {
			Char affected = target;
			super.detach();
			if (affected != null) {
				Buff.detach(affected, Sungrass.Health.class);
			}
		}
	}

	@Override
	public int icon() {
		return HeroIcon.SPRING_BLOSSOM;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{
				Talent.TWIN_PETALS,
				Talent.ETERNAL_SPRING,
				Talent.WIDE_CANOPY,
				Talent.HEROIC_ENERGY
		};
	}
}
