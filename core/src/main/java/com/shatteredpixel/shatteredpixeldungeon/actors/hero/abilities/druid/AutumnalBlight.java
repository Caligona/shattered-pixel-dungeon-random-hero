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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.druid;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons.SquirrelSummon.SquirrelBond;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.utils.Bundle;

public class AutumnalBlight extends ArmorAbility {

	{
		baseChargeUse = 25f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		applyTo(hero, hero);
		SquirrelBond bond = hero.buff(SquirrelBond.class);
		if (bond != null && !bond.inStasis() && bond.squirrel() != null && bond.squirrel().isAlive()) {
			applyTo(bond.squirrel(), hero);
		}
		hero.sprite.operate(hero.pos);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	public static BlightBuff applyTo(Char target, Hero druid) {
		BlightBuff buff = Buff.prolong(target, BlightBuff.class,
				8f + druid.pointsInTalent(Talent.LONG_AUTUMN));
		buff.poisonDuration = 6 + druid.pointsInTalent(Talent.VIRULENT_SPORES);
		buff.witheringDuration = druid.pointsInTalent(Talent.WITHERING_STRIKES);
		return buff;
	}

	public static class BlightBuff extends FlavourBuff {

		private static final String POISON_DURATION = "poison_duration";
		private static final String WITHERING_DURATION = "withering_duration";

		private int poisonDuration = 6;
		private int witheringDuration;

		{
			type = buffType.POSITIVE;
		}

		public void proc(Char enemy) {
			if (enemy.isAlive()) {
				Buff.affect(enemy, Poison.class).set(poisonDuration);
				if (witheringDuration > 0) {
					Buff.prolong(enemy, Weakness.class, witheringDuration);
					Buff.prolong(enemy, Vulnerable.class, witheringDuration);
				}
			}
		}

		public void copyTo(Char target) {
			Buff.detach(target, BlightBuff.class);
			BlightBuff copy = Buff.affect(target, BlightBuff.class, cooldown());
			copy.poisonDuration = poisonDuration;
			copy.witheringDuration = witheringDuration;
		}

		@Override
		public int icon() {
			return BuffIndicator.AUTUMNAL_BLIGHT;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(POISON_DURATION, poisonDuration);
			bundle.put(WITHERING_DURATION, witheringDuration);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			if (bundle.contains(POISON_DURATION)) {
				poisonDuration = bundle.getInt(POISON_DURATION);
			}
			if (bundle.contains(WITHERING_DURATION)) {
				witheringDuration = bundle.getInt(WITHERING_DURATION);
			}
		}
	}

	@Override
	public int icon() {
		return HeroIcon.AUTUMNAL_BLIGHT;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{
				Talent.VIRULENT_SPORES,
				Talent.LONG_AUTUMN,
				Talent.WITHERING_STRIKES,
				Talent.HEROIC_ENERGY
		};
	}
}
