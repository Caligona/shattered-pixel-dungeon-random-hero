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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpiritRatSprite;
import com.watabou.utils.Bundle;

public class SpiritBeast extends SquirrelSummon {

	private static final String TIME_REMAINING = "time_remaining";

	private float timeRemaining;

	{
		spriteClass = SpiritRatSprite.class;
		attacksAutomatically = true;
	}

	@Override 
	public void damage(int dmg, Object src) {
		// Intentionally ignore damage.
	}

	public SpiritBeast set(float duration) {
		timeRemaining = duration;
		return this;
	}

	@Override
	public boolean isInStasis() {
		return false;
	}

	@Override
	protected boolean act() {
		if (timeRemaining <= 0) {
			die(null);
			return true;
		}
		return super.act();
	}

	@Override
	protected void spend(float time) {
		super.spend(time);
		timeRemaining -= time;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TIME_REMAINING, timeRemaining);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		timeRemaining = bundle.getFloat(TIME_REMAINING);
	}

}
