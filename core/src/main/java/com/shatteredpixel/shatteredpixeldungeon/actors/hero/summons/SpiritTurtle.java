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
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons;

import com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Entanglement;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression.Aggression;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpiritTurtleSprite;
import com.watabou.utils.Bundle;

public class SpiritTurtle extends SquirrelSummon {

	private static final String AMOK_COOLDOWN = "amok_cooldown";

	private int amokCooldown;

	{
		spriteClass = SpiritTurtleSprite.class;
		attacksAutomatically = false;
	}

	@Override
	protected void onAdd() {
		super.onAdd();
		addPermanentAwareness();
	}

	@Override
	protected void onRemove() {
		if (!isInStasis()) {
			removePermanentAwareness();
		}
		super.onRemove();
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return false;
	}

	@Override
	public void damage(int dmg, Object src) {
		if (dmg > 0 && buff(MagicImmune.class) == null) {
			Entanglement.applyTo(this);
		}
		super.damage(dmg, src);
	}

	@Override
	protected boolean act() {
		boolean result = super.act();

		int talentLevel = Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(Talent.SHELL_GUARDIAN);
		if (talentLevel > 0) {
			if (buff(Amok.class) == null && amokCooldown > 0) {
				amokCooldown--;
			}
			if (buff(Amok.class) == null && amokCooldown == 0) {
				Buff.prolong(this, Aggression.class, talentLevel);
				amokCooldown = 10;
			}
		}

		return result;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(AMOK_COOLDOWN, amokCooldown);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		amokCooldown = bundle.getInt(AMOK_COOLDOWN);
	}
}
