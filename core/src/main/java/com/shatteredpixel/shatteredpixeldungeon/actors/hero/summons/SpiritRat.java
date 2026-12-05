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

import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpiritRatSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SpiritRat extends SquirrelSummon {

	private static final String HOME_POS = "home_pos";
	private static final String HOME_DEPTH = "home_depth";
	private static final String HOME_BRANCH = "home_branch";

	private int homePos = -1;
	private int homeDepth;
	private int homeBranch;

	{
		spriteClass = SpiritRatSprite.class;
		viewDistance = 6;
		attacksAutomatically = false;
		WANDERING = new Wandering();
		state = WANDERING;
	}

	public void setHomePos(int pos) {
		homePos = pos;
		homeDepth = Dungeon.depth;
		homeBranch = Dungeon.branch;
	}

	public static boolean canSummonAt(int pos) {
		return Dungeon.level instanceof RegularLevel
				&& ((RegularLevel) Dungeon.level).room(pos) != null;
	}

	public void putInStasisOnFloorChange() {
		if (Dungeon.hero == null) return;
		SquirrelBond bond = Dungeon.hero.buff(SquirrelBond.class);
		if (bond == null || bond.squirrel() != this) return;

		bond.putInStasis();
	}

	public int releaseCell(int nearbyCell) {
		if (homeDepth != Dungeon.depth || homeBranch != Dungeon.branch) {
			if (nearbyCell == -1) return -1;
			setHomePos(nearbyCell);
			return nearbyCell;
		}

		Room room = homeRoom();
		if (room == null) return nearbyCell;
		if (isAvailableInRoom(nearbyCell, room)) return nearbyCell;

		ArrayList<Integer> cells = availableCells(room);
		return cells.isEmpty() ? -1 : Random.element(cells);
	}

	@Override
	public float speed() {
		int talentLevel = Dungeon.hero == null ? 1 : Dungeon.hero.pointsInTalent(Talent.SPIRIT_SCAVENGER);
		return 1f + 0.5f * Math.max(1, talentLevel);
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public void move(int step, boolean travelling) {
		Room room = homeRoom();
		if (room != null && !room.inside(Dungeon.level.cellToPoint(step))) return;
		super.move(step, travelling);
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		Dungeon.level.updateFieldOfView(this, fieldOfView);
		GameScene.updateFog(pos, viewDistance + (int) Math.ceil(speed()));
		return result;
	}

	private Room homeRoom() {
		if (homePos == -1 || homeDepth != Dungeon.depth || homeBranch != Dungeon.branch
				|| !(Dungeon.level instanceof RegularLevel)) {
			return null;
		}
		return ((RegularLevel) Dungeon.level).room(homePos);
	}

	private boolean isAvailableInRoom(int cell, Room room) {
		return cell != -1
				&& Dungeon.level.insideMap(cell)
				&& room.inside(Dungeon.level.cellToPoint(cell))
				&& Dungeon.level.passable[cell]
				&& !Dungeon.level.pit[cell]
				&& Actor.findChar(cell) == null;
	}

	private ArrayList<Integer> availableCells(Room room) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (cell != pos && isAvailableInRoom(cell, room)) {
				cells.add(cell);
			}
		}
		return cells;
	}

	private class Wandering extends Mob.Wandering {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			Room room = homeRoom();
			if (movingToDefendPos) {
				if ((room != null && !room.inside(Dungeon.level.cellToPoint(defendingPos)))
						|| pos == defendingPos) {
					clearDefensingPos();
					target = -1;
				} else {
					target = defendingPos;
				}
			}
			return continueWandering();
		}

		@Override
		protected int randomDestination() {
			Room room = homeRoom();
			if (room == null) return super.randomDestination();

			ArrayList<Integer> cells = availableCells(room);
			return cells.isEmpty() ? -1 : Random.element(cells);
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(HOME_POS, homePos);
		bundle.put(HOME_DEPTH, homeDepth);
		bundle.put(HOME_BRANCH, homeBranch);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(HOME_POS)) homePos = bundle.getInt(HOME_POS);
		if (bundle.contains(HOME_DEPTH)) homeDepth = bundle.getInt(HOME_DEPTH);
		if (bundle.contains(HOME_BRANCH)) homeBranch = bundle.getInt(HOME_BRANCH);
	}
}
