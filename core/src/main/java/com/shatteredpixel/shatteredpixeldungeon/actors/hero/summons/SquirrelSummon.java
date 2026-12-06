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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PotionEmpower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ScrollEmpower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.FollowupStrikeTracker;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.MarkedPreyTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight.CharAwareness;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DruidAcorn;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SquirellSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class SquirrelSummon extends DirectableAlly {

	private boolean respondingToCommand;

	{
		spriteClass = SquirellSprite.class;
		HP = HT = 8;
		defenseSkill = 2;
		viewDistance = 6;
		EXP = 0;
		maxLvl = 5;
		attacksAutomatically = false;
	}

	public SquirrelSummon() {
		scaleToHeroLevel();
	}

	@Override
	public int attackProc(Char enemy, int damage) {
    	if (Dungeon.hero != null && enemy != null && Dungeon.hero.hasTalent(Talent.MARKED_PREY) && enemy.isAlive()) {
        	Buff.prolong(Dungeon.hero, MarkedPreyTracker.class, 5f).object = enemy.id();
    	}
    	return super.attackProc(enemy, damage);
	}

	@Override
	public boolean isInStasis() {
		SquirrelBond bond = Dungeon.hero == null ? null : Dungeon.hero.buff(SquirrelBond.class);
		return bond != null && bond.squirrel() == this && bond.inStasis();
	}

	@Override
	protected void onRemove() {
		if (!isInStasis()) {
			super.onRemove();
		}
	}

	protected void addPermanentAwareness() {
		if (Dungeon.hero == null) return;

		for (PermanentCharAwareness awareness : Dungeon.hero.buffs(PermanentCharAwareness.class)) {
			if (awareness.charID == id()) return;
		}

		Buff.append(Dungeon.hero, PermanentCharAwareness.class).charID = id();
	}

	protected void removePermanentAwareness() {
		if (Dungeon.hero == null) return;

		for (PermanentCharAwareness awareness : Dungeon.hero.buffs(PermanentCharAwareness.class)) {
			if (awareness.charID == id()) {
				awareness.detach();
			}
		}
	}

	public static class PermanentCharAwareness extends CharAwareness {

		@Override
		public boolean act() {
			diactivate();
			return true;
		}
	}

	private int heroLevel() {
		return Dungeon.hero == null ? 1 : Math.max(1, Dungeon.hero.lvl);
	}

	private void scaleToHeroLevel() {
		int level = heroLevel();
		int newHT = 8 + 3 * (level - 1);
		int healthIncrease = newHT - HT;
		if (healthIncrease > 0) {
			HP = Math.min(newHT, HP + healthIncrease);
		} else {
			HP = Math.min(HP, newHT);
		}
		HT = newHT;
		defenseSkill = 2 + level - 1;
	}

	@Override
	public int attackSkill(Char target) {
		return 8 + heroLevel() - 1;
	}

	@Override
	public int damageRoll() {
		float levelsAboveOne = heroLevel() - 1f;
		int minDamage = Math.round(1 + levelsAboveOne/3);
		int maxDamage = Math.round(4 + 0.75f * levelsAboveOne);
		
		return Random.NormalIntRange(minDamage, maxDamage);
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 1);
	}

	@Override
	public void directTocell(int cell) {
		respondingToCommand = true;
		try {
			super.directTocell(cell);
		} finally {
			respondingToCommand = false;
		}
	}

	@Override
	public void defendPos(int cell) {
		respondToCommand("position");
		super.defendPos(cell);
	}

	@Override
	public void followHero() {
		respondToCommand("follow");
		super.followHero();
	}

	@Override
	public void targetChar(Char ch) {
		respondToCommand("attack");
		super.targetChar(ch);
	}

	private void respondToCommand(String command) {
		if (respondingToCommand) {
			yell(Messages.get(DriedRose.GhostHero.class, "directed_" + command + "_" + Random.IntRange(1, 5)));
		}
	}

	@Override
	public void die(Object cause) {
		if (Dungeon.hero != null) {
			SquirrelBond bond = Dungeon.hero.buff(SquirrelBond.class);
			if (bond != null && bond.squirrel() == this) {
				bond.onDeath();
			}
		}
		super.die(cause);
	}

	public static class SquirrelBond extends Buff {

		private static final String SQUIRREL = "squirrel";
		private static final String SQUIRREL_ID = "squirrel_id";
		private static final String IN_STASIS = "in_stasis";
		private static final String CHARGE_INTERVAL = "charge_interval";
		private static final String TURNS_TO_CHARGE = "turns_to_charge";
		private static final String STASIS_HEAL = "stasis_heal";

		private SquirrelSummon squirrel;
		private int squirrelID;
		private boolean inStasis;
		private int chargeInterval = 10;
		private int turnsToCharge = 10;
		private float stasisHeal;

		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}

		public SquirrelSummon squirrel() {
			if (squirrel == null && squirrelID != 0) {
				Actor actor = Actor.findById(squirrelID);
				if (actor instanceof SquirrelSummon) {
					squirrel = (SquirrelSummon) actor;
				}
				if (squirrel == null && Dungeon.level != null) {
					for (Mob mob : Dungeon.level.mobs) {
						if (mob.id() == squirrelID && mob instanceof SquirrelSummon) {
							squirrel = (SquirrelSummon) mob;
							break;
						}
					}
				}
			}
			return squirrel;
		}

		public boolean inStasis() {
			return inStasis;
		}

		@Override
		public int icon() {
			return BuffIndicator.SACRIFICE;
		}

		@Override
		public String desc() {
			String desc = super.desc();
			SquirrelSummon storedSquirrel = squirrel();
			if (inStasis && storedSquirrel != null) {
				desc += "\n\n" + Messages.get(this, "desc_health", storedSquirrel.HP, storedSquirrel.HT);
			} else {
				desc += "\n\n" + Messages.get(this, "desc_time", turnsToCharge);
			}
			return desc;
		}

		public void bind(SquirrelSummon newSquirrel, int chargeInterval) {
			SquirrelSummon existingSquirrel = squirrel();
			if (existingSquirrel != null && inStasis && existingSquirrel != newSquirrel) {
				newSquirrel.HP = Math.min(existingSquirrel.HP, newSquirrel.HT);
				for (Buff buff : existingSquirrel.buffs()) {
					buff.detach();
				}
			}
			this.squirrel = newSquirrel;
			squirrelID = newSquirrel.id();
			this.chargeInterval = chargeInterval;
			turnsToCharge = chargeInterval;
			inStasis = false;
		}

		public void release(int pos, int chargeInterval) {
			SquirrelSummon storedSquirrel = squirrel();
			if (storedSquirrel == null) return;

			this.chargeInterval = chargeInterval;
			turnsToCharge = chargeInterval;
			inStasis = false;
			storedSquirrel.pos = pos;
			storedSquirrel.followHero();

			GameScene.add(storedSquirrel);
			Dungeon.level.occupyCell(storedSquirrel);
			ScrollOfTeleportation.appear(storedSquirrel, pos);
			Dungeon.observe();
			GameScene.updateFog();
		}

		public void putInStasis() {
			SquirrelSummon storedSquirrel = squirrel();
			if (inStasis || storedSquirrel == null) return;

			inStasis = true;

			Actor.remove(storedSquirrel);
			storedSquirrel.clearTime();
			Dungeon.level.mobs.remove(storedSquirrel);
			if (storedSquirrel.sprite != null) {
				storedSquirrel.sprite.killAndErase();
				storedSquirrel.sprite = null;
			}

			Dungeon.observe();
			GameScene.updateFog();
		}

		public void onDeath() {
			squirrel = null;
			squirrelID = 0;
			detach();
			if (Dungeon.hero != null) {
				float duration = 30 - 5f*Dungeon.hero.pointsInTalent(Talent.SWIFT_REBIRTH); 
				Buff.prolong(Dungeon.hero, SummonCooldown.class, duration);
			}
		}

		@Override
		public boolean act() {
			SquirrelSummon storedSquirrel = squirrel();
			if (storedSquirrel == null || !storedSquirrel.isAlive()) {
				detach();
				return true;
			}

			storedSquirrel.scaleToHeroLevel();

			if (inStasis) {
				for (Buff buff : storedSquirrel.buffs()) {
					Actor.add(buff);
				}

				DruidAcorn acorn = Dungeon.hero.belongings.getItem(DruidAcorn.class);
				float percent = 1 / (30 - 5f * Dungeon.hero.pointsInTalent(Talent.SWIFT_REBIRTH));
				if (storedSquirrel.HP < storedSquirrel.HT && acorn != null && acorn.isEquipped(Dungeon.hero)) {
					stasisHeal += storedSquirrel.HT * percent;
					int heal = (int) stasisHeal;
					if (heal > 0) {
						storedSquirrel.HP = Math.min(storedSquirrel.HT, storedSquirrel.HP + heal);
						stasisHeal -= heal;
					}
				} else if (storedSquirrel.HP < storedSquirrel.HT && acorn != null && !acorn.isEquipped(Dungeon.hero) && Dungeon.hero.hasTalent(Talent.LIGHT_GROWING)) {
					stasisHeal += storedSquirrel.HT * (percent * 0.25f * Dungeon.hero.pointsInTalent(Talent.LIGHT_GROWING));
					int heal = (int) stasisHeal;
					if (heal > 0) {
						storedSquirrel.HP = Math.min(storedSquirrel.HT, storedSquirrel.HP + heal);
						stasisHeal -= heal;
					}
				} else{
					stasisHeal = 0;
				}
			} else if (--turnsToCharge <= 0) {
				DruidAcorn acorn = Dungeon.hero.belongings.getItem(DruidAcorn.class);
				if (acorn == null || !acorn.spendCharge()) {
					putInStasis();
				} else {
					turnsToCharge = chargeInterval;
				}
			}

			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			SquirrelSummon storedSquirrel = squirrel();
			if (storedSquirrel != null) {
				if (inStasis) {
					bundle.put(SQUIRREL, storedSquirrel);
				} else {
					bundle.put(SQUIRREL_ID, storedSquirrel.id());
				}
			} else if (squirrelID != 0) {
				bundle.put(SQUIRREL_ID, squirrelID);
			}
			bundle.put(IN_STASIS, inStasis);
			bundle.put(CHARGE_INTERVAL, chargeInterval);
			bundle.put(TURNS_TO_CHARGE, turnsToCharge);
			bundle.put(STASIS_HEAL, stasisHeal);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			inStasis = bundle.getBoolean(IN_STASIS);
			squirrelID = bundle.getInt(SQUIRREL_ID);
			if (bundle.contains(SQUIRREL)) {
				SquirrelSummon restoredSquirrel = (SquirrelSummon) bundle.get(SQUIRREL);
				if (inStasis) {
					squirrel = restoredSquirrel;
				} else if (restoredSquirrel != null) {
					squirrelID = restoredSquirrel.id();
				}
			}
			chargeInterval = bundle.getInt(CHARGE_INTERVAL);
			turnsToCharge = bundle.getInt(TURNS_TO_CHARGE);
			stasisHeal = bundle.getFloat(STASIS_HEAL);
		}

	}

	public static class SummonCooldown extends FlavourBuff {

		{
			type = buffType.NEUTRAL;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}
		
		public void tintIcon(Image icon) {
			icon.hardlight(0f, 0.55f, 0.15f);
		}

		@Override
		public float iconFadePercent() {
			return Math.min(1f, Math.max(0f, visualcooldown() / 30f));
		}
	}
}
