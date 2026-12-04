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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class ArticBlast extends ArmorAbility {

	{
		baseChargeUse = 35f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		if (target == null){
			return;
		}
		if (target == hero.pos){
			GLog.w(Messages.get(this, "self_target"));
			return;
		}

		Ballistica aim = new Ballistica(hero.pos, target, Ballistica.WONT_STOP);
		int dist = Math.min(aim.dist, 4 + hero.pointsInTalent(Talent.WIDE_WINTER));
		int angle = 65 + 10 * hero.pointsInTalent(Talent.WIDE_WINTER);
		ConeAOE cone = new ConeAOE(
				aim,
				dist,
				angle,
				Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);

		float chillTurns = 2 + hero.pointsInTalent(Talent.LINGERING_FROST);
		int shielding = 5 + 3*hero.pointsInTalent(Talent.GLACIAL_AEGIS);

		for (Ballistica ray : cone.outerRays) {
			((MagicMissile)hero.sprite.parent.recycle(MagicMissile.class)).reset(
					MagicMissile.FROST_CONE,
					hero.sprite,
					ray.path.get(ray.dist),
					null
			);
		}

		MagicMissile.boltFromChar(
				hero.sprite.parent,
				MagicMissile.FROST_CONE,
				hero.sprite,
				aim.path.get(Math.min(dist * 2 / 3, aim.path.size() - 1)),
				new Callback() {
					@Override
					public void call() {
						for (int cell : cone.cells) {
							Char ch = Actor.findChar(cell);
							if (ch != null) {
								if (ch.alignment == Char.Alignment.ENEMY) {
									Buff.prolong(ch, Chill.class, chillTurns);
								} else if (ch.alignment == Char.Alignment.ALLY) {
									Buff.affect(ch, Barrier.class).setShield(shielding);
								}
							}

							if (Dungeon.level.heroFOV[cell]) {
								CellEmitter.get(cell).start(SnowParticle.FACTORY, 0.05f, 30);
							}
						}

						if (cone.cells.contains(hero.pos) || hero.alignment == Char.Alignment.ALLY) {
							Buff.affect(hero, Barrier.class).setShield(shielding);
						}
					}
				}
		);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public int icon() {
		return HeroIcon.ARTIC_BLAST;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{
				Talent.LINGERING_FROST,
				Talent.GLACIAL_AEGIS,
				Talent.WIDE_WINTER,
				Talent.HEROIC_ENERGY
		};
	}
}
