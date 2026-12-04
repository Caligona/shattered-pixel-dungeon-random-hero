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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DruidAcorn;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class RatKingsSolstice extends ArmorAbility {

	private static final float[] ACORN_CHARGE_PER_KILL = {0f, 0.2f, 0.33f, 0.5f, 0.67f};

	{
		baseChargeUse = 50f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		int duration = 10 + 2 * hero.pointsInTalent(Talent.MIDSUMMER_REIGN);
		empower(hero, duration);

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.alignment == Char.Alignment.ALLY && Dungeon.level.heroFOV[mob.pos]) {
				empower(mob, duration);
			}
		}

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
	}

	private void empower(Char target, float duration) {
		Buff.affect(target, Empowered.class, duration);
		Buff.affect(target, Adrenaline.class, duration);
		Buff.affect(target, FireImbue.class).set(duration + 1);
	}

	public static void onEnemyDefeated(Mob defeated) {
		if (Dungeon.hero == null || Dungeon.level == null
				|| defeated.alignment != Char.Alignment.ENEMY
				|| Dungeon.hero.buff(Empowered.class) == null) {
			return;
		}

		float duration = Dungeon.hero.buff(Empowered.class).visualcooldown();
		int solarRodents = Dungeon.hero.pointsInTalent(Talent.SOLAR_RODENTS);
		Rat rat = solarRodents == 4 ? new SolsticeAlbino() : new SolsticeRat();
		((SourceStatsRat) rat).setup(defeated, solarRodents);
		rat.EXP = 0;
		rat.alignment = Char.Alignment.ALLY;
		rat.state = rat.HUNTING;

		if (solarRodents >= 3) {
			Buff.affect(rat, SolarFireImmunity.class, duration);
		}

		int spawnPos = findSpawnCell(defeated.pos);
		if (spawnPos != -1) {
			GameScene.add(rat);
			ScrollOfTeleportation.appear(rat, spawnPos);
			Buff.affect(rat, AscensionChallenge.AscensionBuffBlocker.class);
			CellEmitter.get(spawnPos).burst(Speck.factory(Speck.INFERNO), 4);
		}

		int royalFeast = Dungeon.hero.pointsInTalent(Talent.ROYAL_FEAST);
		if (royalFeast > 0) {
			int healing = 2 * royalFeast;
			healIfEmpowered(Dungeon.hero, healing);
			for (Mob ally : Dungeon.level.mobs.toArray(new Mob[0])) {
				healIfEmpowered(ally, healing);
			}

			DruidAcorn acorn = Dungeon.hero.belongings.getItem(DruidAcorn.class);
			if (acorn != null) {
				acorn.gainCharge(ACORN_CHARGE_PER_KILL[royalFeast]);
			}
		}
	}

	private static int findSpawnCell(int pos) {
		if (isValidSpawnCell(pos)) {
			return pos;
		}

		ArrayList<Integer> candidates = new ArrayList<>();
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = pos + offset;
			if (Dungeon.level.insideMap(cell) && isValidSpawnCell(cell)) {
				candidates.add(cell);
			}
		}
		return candidates.isEmpty() ? -1 : Random.element(candidates);
	}

	private static boolean isValidSpawnCell(int cell) {
		return Dungeon.level.passable[cell]
				&& !Dungeon.level.pit[cell]
				&& Actor.findChar(cell) == null;
	}

	private static void healIfEmpowered(Char ally, int amount) {
		if (ally.buff(Empowered.class) != null && ally.HP > 0) {
			ally.HP = Math.min(ally.HT, ally.HP + amount);
			ally.sprite.showStatus(CharSprite.POSITIVE, Integer.toString(amount));
		}
	}

	@Override
	public int icon() {
		return HeroIcon.RAT_KINGS_SOLSTICE;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{
			Talent.MIDSUMMER_REIGN,
			Talent.SOLAR_RODENTS,
			Talent.ROYAL_FEAST,
			Talent.HEROIC_ENERGY};
	}

	public static class Empowered extends FlavourBuff {
		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.RAT_KING_EMPOWER;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1f, 0.65f, 0.1f);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns(visualcooldown()));
		}

		@Override
		public void fx(boolean on) {
			if (on) target.sprite.aura(0xFFC852 , 10);
			else target.sprite.clearAura();
		}

	}

	public static class SolarFireImmunity extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			immunities.add(Burning.class);
		}
	}

	private interface SourceStatsRat {
		void setup(Mob original, int solarRodents);
	}

	public static class SolsticeRat extends Rat implements SourceStatsRat {

		{
			firstAdded = false;
		}

		private Mob original;

		@Override
		public void setup(Mob original, int solarRodents) {
			this.original = original;
			HT = Math.max(1, Math.round(original.HT * 0.75f * (1f + 0.1f * solarRodents)));
			HP = HT;
			defenseSkill = original.defenseSkill;
			maxLvl = original.maxLvl;
			viewDistance = original.viewDistance;
		}

		@Override
		public int damageRoll() {
			return original == null ? super.damageRoll() : original.damageRoll();
		}

		@Override
		public int attackSkill(Char target) {
			return original == null ? super.attackSkill(target) : original.attackSkill(target);
		}

		@Override
		public int defenseSkill(Char enemy) {
			return original == null ? super.defenseSkill(enemy) : original.defenseSkill(enemy);
		}

		@Override
		public int drRoll() {
			return original == null ? super.drRoll() : original.drRoll();
		}

		@Override
		public float attackDelay() {
			if (original == null) {
				return super.attackDelay();
			}
			float delay = original.attackDelay();
			if (buff(Adrenaline.class) != null && original.buff(Adrenaline.class) == null) {
				delay /= 1.5f;
			} else if (buff(Adrenaline.class) == null && original.buff(Adrenaline.class) != null) {
				delay *= 1.5f;
			}
			return delay;
		}

		@Override
		public float speed() {
			if (original == null) {
				return super.speed();
			}
			float speed = original.speed();
			if (buff(Adrenaline.class) != null && original.buff(Adrenaline.class) == null) {
				speed *= 2f;
			} else if (buff(Adrenaline.class) == null && original.buff(Adrenaline.class) != null) {
				speed /= 2f;
			}
			return speed;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("solstice_original", original);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			original = (Mob) bundle.get("solstice_original");
		}
	}

	public static class SolsticeAlbino extends Albino implements SourceStatsRat {

		{
			firstAdded = false;
		}

		private Mob original;

		@Override
		public void setup(Mob original, int solarRodents) {
			this.original = original;
			HT = Math.max(1, Math.round(original.HT * 0.75f * (1f + 0.1f * solarRodents)));
			HP = HT;
			defenseSkill = original.defenseSkill;
			maxLvl = original.maxLvl;
			viewDistance = original.viewDistance;
		}

		@Override
		public int damageRoll() {
			return original == null ? super.damageRoll() : original.damageRoll();
		}

		@Override
		public int attackSkill(Char target) {
			return original == null ? super.attackSkill(target) : original.attackSkill(target);
		}

		@Override
		public int defenseSkill(Char enemy) {
			return original == null ? super.defenseSkill(enemy) : original.defenseSkill(enemy);
		}

		@Override
		public int drRoll() {
			return original == null ? super.drRoll() : original.drRoll();
		}

		@Override
		public float attackDelay() {
			if (original == null) {
				return super.attackDelay();
			}
			float delay = original.attackDelay();
			if (buff(Adrenaline.class) != null && original.buff(Adrenaline.class) == null) {
				delay /= 1.5f;
			} else if (buff(Adrenaline.class) == null && original.buff(Adrenaline.class) != null) {
				delay *= 1.5f;
			}
			return delay;
		}

		@Override
		public float speed() {
			if (original == null) {
				return super.speed();
			}
			float speed = original.speed();
			if (buff(Adrenaline.class) != null && original.buff(Adrenaline.class) == null) {
				speed *= 2f;
			} else if (buff(Adrenaline.class) == null && original.buff(Adrenaline.class) != null) {
				speed /= 2f;
			}
			return speed;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("solstice_original", original);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			original = (Mob) bundle.get("solstice_original");
		}
	}
}
