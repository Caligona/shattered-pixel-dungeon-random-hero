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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpiritSquirellSprite;

public class SpiritSquirrel extends SquirrelSummon {

	{
		spriteClass = SpiritSquirellSprite.class;
		attacksAutomatically = true;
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
	public float attackDelay() {
		int primalFuryLevel = Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(Talent.PRIMAL_FURY);
		return super.attackDelay() / (1 + primalFuryLevel / 3f);
	}
}
