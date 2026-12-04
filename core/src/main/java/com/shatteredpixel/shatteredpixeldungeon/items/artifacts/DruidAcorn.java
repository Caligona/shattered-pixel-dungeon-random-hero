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

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.druid.AutumnalBlight;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons.SpiritRat;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons.Spriggan;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons.SpiritSquirrel;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons.SpiritTurtle;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons.SquirrelSummon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons.SquirrelSummon.SquirrelBond;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons.SquirrelSummon.SummonCooldown;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DruidAcorn extends Artifact {

	public static final String AC_SUMMON = "SUMMON";
	public static final String AC_DIRECT = "DIRECT";
	public static final String AC_STASIS = "STASIS";

	{
		image = ItemSpriteSheet.ARTIFACT_ACORN;
		exp = 0;
		levelCap = 10;
		charge = Math.min(level() + 3, 10);
		partialCharge = 0;
		chargeCap = Math.min(level() + 3, 10);
		unique = true;
		bones = false;
		defaultAction = AC_SUMMON;
	}

	@Override
	public void activate(Char ch) {
		super.activate(ch);
	}

	@Override 
	public boolean doUnequip(Hero hero, boolean collect, boolean single) {
		if (super.doUnequip(hero, collect, single)){
			SquirrelBond bond = hero.buff(SquirrelBond.class);
			if (collect && hero.hasTalent(Talent.LIGHT_GROWING)){
				activate(hero);
			} else if (bond != null && !bond.inStasis()){
				bond.putInStasis();
			}

			return true;
		} else
			return false;
	}
	
	
	@Override
	public boolean collect( Bag container ) {
		if (super.collect(container)){
			if (container.owner instanceof Hero
					&& passiveBuff == null
					&& ((Hero) container.owner).hasTalent(Talent.LIGHT_GROWING)){
				activate((Hero) container.owner);
			}
			return true;
		} else{
			return false;
		}
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		SquirrelBond bond = hero.buff(SquirrelBond.class);
		if (bond != null && !bond.inStasis() && (isEquipped(hero) || hero.hasTalent(Talent.LIGHT_GROWING))) {
			actions.add(AC_DIRECT);
			actions.add(AC_STASIS);
		} else if (isEquipped(hero) || bond != null || hero.hasTalent(Talent.LIGHT_GROWING)) {
			actions.add(AC_SUMMON);
		}
		return actions;
	}

	@Override
	public String defaultAction() {
		if (Dungeon.hero != null) {
			SquirrelBond bond = Dungeon.hero.buff(SquirrelBond.class);
			if (bond != null && !bond.inStasis()) {
				return AC_DIRECT;
			}
		}
		return AC_SUMMON;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_SUMMON)) {
			if (!isEquipped(hero) && !hero.hasTalent(Talent.LIGHT_GROWING)) GLog.i(Messages.get(Artifact.class, "need_to_equip"));
			else {summon(hero);}
		} else if (action.equals(AC_DIRECT)) {
			if (!isEquipped(hero) && !hero.hasTalent(Talent.LIGHT_GROWING)) GLog.i(Messages.get(Artifact.class, "need_to_equip"));
			else {direct(hero.buff(SquirrelBond.class));}
		} else if (action.equals(AC_STASIS)) {
			putInStasis(hero);
		}
	}

	private void summon(Hero hero) {
		if (hero.buff(MagicImmune.class) != null) return;
		if (!isEquipped(hero)) {
			GLog.w(Messages.get(Artifact.class, "need_to_equip"));
			return;
		}

		SquirrelBond bond = hero.buff(SquirrelBond.class);

		if (bond == null && hero.buff(SummonCooldown.class) != null) {
			GLog.w(Messages.get(this, "cooldown",
					((int) Math.ceil(hero.buff(SummonCooldown.class).cooldown()))+1));
			return;
		}

		Class<? extends SquirrelSummon> squirrelClass = hero.subClass == HeroSubClass.SYLVAN
				? Spriggan.class
				: hero.subClass == HeroSubClass.SHAMAN ? SpiritSquirrel.class : SpiritTurtle.class/* For Sprite Test SquirrelSummon.class*/;
		ArrayList<Class<? extends SquirrelSummon>> summonOptions = new ArrayList<>();
		summonOptions.add(squirrelClass);
		if (hero.pointsInTalent(Talent.SPIRIT_SCAVENGER) > 0) {
			summonOptions.add(SpiritRat.class);
		}
		if (hero.pointsInTalent(Talent.SHELL_GUARDIAN) > 0) {
			summonOptions.add(SpiritTurtle.class);
		}

		if (summonOptions.size() > 1) {
			String[] optionNames = new String[summonOptions.size()];
			for (int i = 0; i < summonOptions.size(); i++) {
				optionNames[i] = Messages.titleCase(Messages.get(summonOptions.get(i), "name"));
			}
			GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(name()),
					Messages.get(this, "summon_prompt"), optionNames) {
				@Override
				protected void onSelect(int index) {
					if (index >= 0 && index < summonOptions.size()) {
						summon(hero, summonOptions.get(index));
					}
				}
			});
		} else {
			summon(hero, summonOptions.get(0));
		}
		return;
	}

	private void summon(Hero hero, Class<? extends SquirrelSummon> summonClass) {
		SquirrelBond bond = hero.buff(SquirrelBond.class);
		SquirrelSummon existingSummon = bond == null ? null : bond.squirrel();
		boolean reuseSummon = bond != null && bond.inStasis()
				&& isSameSummon(existingSummon, summonClass);

		SpiritRat spiritRat = null;
		if (summonClass == SpiritRat.class) {
			if (!SpiritRat.canSummonAt(hero.pos)) {
				GLog.w(Messages.get(this, "no_room"));
				return;
			}
			spiritRat = new SpiritRat();
			spiritRat.setHomePos(hero.pos);
		}

		int pos = findSpawnCell(hero);
		if (spiritRat != null) pos = spiritRat.releaseCell(pos);
		if (pos == -1) {
			GLog.w(Messages.get(this, "no_space"));
			return;
		}
		if (!spendCharge()) {
			GLog.w(Messages.get(this, "no_charge"));
			return;
		}

		int chargeInterval = chargeInterval(hero);
		if (reuseSummon) {
			bond.release(pos, chargeInterval);
		} else {
			SquirrelSummon summon = spiritRat == null ? newSummon(summonClass) : spiritRat;
			summon.pos = pos;
			summon.followHero();
			GameScene.add(summon);
			Dungeon.level.occupyCell(summon);
			ScrollOfTeleportation.appear(summon, pos);

			if (bond == null) {
				bond = Buff.affect(hero, SquirrelBond.class);
			}
			bond.bind(summon, chargeInterval);
		}

		AutumnalBlight.BlightBuff blight = hero.buff(AutumnalBlight.BlightBuff.class);
		if (blight != null && bond.squirrel() != null) {
			blight.copyTo(bond.squirrel());
		}

		Invisibility.dispel(hero);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
	}

	private boolean isSameSummon(SquirrelSummon current, Class<? extends SquirrelSummon> summonClass) {
		return current != null && current.getClass() == summonClass;
	}

	private SquirrelSummon newSummon(Class<? extends SquirrelSummon> summonClass) {
		if (summonClass == SpiritRat.class) return new SpiritRat();
		if (summonClass == Spriggan.class) return new Spriggan();
		if (summonClass == SpiritTurtle.class) return new SpiritTurtle();
		if (summonClass == SpiritSquirrel.class) return new SpiritSquirrel();
		return new SquirrelSummon();
	}

	public static void putInStasis(Hero hero) {
		if (hero == null) return;
		SquirrelBond bond = hero.buff(SquirrelBond.class);
		if (bond == null || bond.inStasis()) return;

		bond.putInStasis();
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
	}

	private void direct(final SquirrelBond bond) {
		if (bond == null || bond.inStasis() || bond.squirrel() == null) return;

		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell != null && bond.squirrel() != null) {
					Sample.INSTANCE.play(Assets.Sounds.GHOST);
					bond.squirrel().directTocell(cell);
				}
			}

			@Override
			public String prompt() {
				return "\"" + Messages.get(DriedRose.GhostHero.class, "direct_prompt") + "\"";
			}
		});
	}

	private int findSpawnCell(Hero hero) {
		ArrayList<Integer> spawnPoints = new ArrayList<>();
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = hero.pos + offset;
			if (Dungeon.level.insideMap(cell)
					&& Dungeon.level.passable[cell]
					&& !Dungeon.level.pit[cell]
					&& Actor.findChar(cell) == null) {
				spawnPoints.add(cell);
			}
		}
		return spawnPoints.isEmpty() ? -1 : Random.element(spawnPoints);
	}

	private int chargeInterval(Hero hero) {
		switch (hero.pointsInTalent(Talent.ENDURING_BOND)) {
			case 1:
				return 11;
			case 2:
				return 12;
			case 3:
				return 14;
			default:
				return 10;
		}
	}

	public boolean spendCharge() {
		if (charge <= 0) return false;
		charge--;
		if (Dungeon.hero != null) {
			int levelDifference = Dungeon.hero.lvl - (1 + level() * 2);
			if (level() >= 7) {
				levelDifference -= level() - 6;
			}
			if (levelDifference >= 0) {
				exp += Math.round(10f * (float) Math.pow(1.1f, levelDifference));
			} else {
				exp += Math.round(10f * (float) Math.pow(0.75f, -levelDifference));
			}

			if (exp >= (level() + 1) * 50 && level() < levelCap) {
				upgrade();
				Catalog.countUse(getClass());
				exp -= level() * 50;
				GLog.p(Messages.get(this, "levelup"));
			}
		}
		updateQuickslot();
		return true;
	}

	@Override
	public Item upgrade() {
		chargeCap = Math.min(chargeCap + 1, 10);
		return super.upgrade();
	}

	@Override
	public void charge(Hero target, float amount) {
		if (cursed || target.buff(MagicImmune.class) != null || charge >= chargeCap) return;

		if (charge < chargeCap) {
			if (!isEquipped(target)) amount *= 0.25f*target.pointsInTalent(Talent.LIGHT_GROWING);
			partialCharge += 0.25f*amount;
			while (partialCharge >= 1f) {
				charge++;
				partialCharge--;
			}
			if (charge >= chargeCap){
				partialCharge = 0;
				charge = chargeCap;
			}
			updateQuickslot();
		}
	}

	public void gainCharge(float amount) {
		if (charge < chargeCap) {
			partialCharge += amount;
			while (partialCharge >= 1f) {
				charge++;
				partialCharge--;
			}
			if (charge >= chargeCap){
				partialCharge = 0;
				charge = chargeCap;
			}
			updateQuickslot();
		}
		updateQuickslot();
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new AcornRecharge();
	}

	private class AcornRecharge extends ArtifactBuff {

		

		@Override
		public boolean act() {
			if (charge < chargeCap && !cursed && target.buff(MagicImmune.class) == null) {
				SquirrelBond bond = target.buff(SquirrelBond.class);
				if ((bond == null || bond.inStasis()) && Regeneration.regenOn()) {
					float missing = (chargeCap - charge);
					if (level() > 7) missing += 5*(level() - 7)/3f;
					float turnsToCharge = (45 - missing);
					turnsToCharge /= RingOfEnergy.artifactChargeMultiplier(target);
					float chargeToGain = (1f / turnsToCharge);
					if (!isEquipped(Dungeon.hero)){
						chargeToGain *= 0.75f*Dungeon.hero.pointsInTalent(Talent.LIGHT_GROWING)/3f;
					}
					partialCharge += chargeToGain;
				}

				while (partialCharge >= 1) {
					charge++;
					partialCharge -= 1;
					if (charge == chargeCap) {
						partialCharge = 0;
					}
				}
			} else {
				partialCharge = 0;
			}

			updateQuickslot();
			spend(TICK);
			return true;
		}
	}
}
