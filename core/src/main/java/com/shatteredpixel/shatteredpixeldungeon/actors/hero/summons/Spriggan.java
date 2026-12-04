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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpriganSprite;
import com.watabou.utils.Random;

public class Spriggan extends SquirrelSummon {

	{
		spriteClass = SpriganSprite.class;
		attacksAutomatically = true;
		immunities.add(Poison.class);
		immunities.add(Roots.class);
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		int thornyEmbrace = Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(Talent.THORNY_EMBRACE);
		if (Random.Int(20) < 1 + 1 * thornyEmbrace) {
			Buff.prolong(enemy, Roots.class, 5f);
		}
		return super.attackProc(enemy, damage);
	}
}
