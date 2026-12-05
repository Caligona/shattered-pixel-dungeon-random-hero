package com.shatteredpixel.shatteredpixeldungeon.items.remains;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons.SpiritSquirrel;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.summons.SpiritBeast;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class MossyFang extends RemainsItem {

    {
        image = ItemSpriteSheet.MOSSY_FANG; 
    }

    @Override
    protected void doEffect(Hero hero) {
        ArrayList<Integer> spawnPoints = new ArrayList<>();
        for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
            int p = hero.pos + PathFinder.NEIGHBOURS8[i];
            if (Actor.findChar(p) == null && Dungeon.level.passable[p]) {
                spawnPoints.add(p);
            }
        }

        if (spawnPoints.isEmpty()) {
            GLog.w(Messages.get(this, "no_space"));
            return;
        }

        SpiritBeast beast = new SpiritBeast();
        beast.set(15);
        beast.pos = Random.element(spawnPoints);

        GameScene.add(beast);
        Dungeon.level.occupyCell(beast);

        CellEmitter.get(beast.pos).burst(LeafParticle.GENERAL, 10);
        Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
        GLog.p(Messages.get(this, "use"));
    }
}
