
package com.shatteredpixel.shatteredpixeldungeon.items.remains;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class UnknownBox extends RemainsItem {

	{
		image = ItemSpriteSheet.UNKNOWN_BOX;
	}

    @Override
    protected void doEffect(Hero hero) {
        int effect = (int)(Math.random()*7);
        if (effect == 0) {
            new SealShard().doEffect(hero);
            GLog.h(Messages.get("items.remains.unknown_box.warrior"));
        } else if (effect == 1) {
            new BrokenStaff().doEffect(hero);
            GLog.h(Messages.get("items.remains.unknown_box.mage"));
        } else if (effect == 2) {
            new CloakScrap().doEffect(hero);
            GLog.h(Messages.get("items.remains.unknown_box.rogue"));
        } else if (effect == 3) {
            new BowFragment().doEffect(hero);
            GLog.h(Messages.get("items.remains.unknown_box.huntress"));
        } else if (effect == 4) {
            new BrokenHilt().doEffect(hero);
            GLog.h(Messages.get("items.remains.unknown_box.duelist"));
        } else if (effect == 5) {
            new TornPage().doEffect(hero);
            GLog.h(Messages.get("items.remains.unknown_box.cleric"));
        } else if (effect == 6) {
            new MossyFang().doEffect(hero);
            GLog.h(Messages.get("items.remains.unknown_box.druid"));
        }
    }
}
