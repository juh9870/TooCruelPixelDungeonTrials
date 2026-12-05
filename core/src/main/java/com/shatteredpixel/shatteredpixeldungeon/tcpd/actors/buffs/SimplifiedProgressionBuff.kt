package com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.buffs

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.Statistics
import com.shatteredpixel.shatteredpixeldungeon.actors.Char
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite
import kotlin.math.min

class SimplifiedProgressionBuff :
    Buff(),
    XpMultiplierBuff,
    SwitchLevelBuff {
    override fun xpMultiplier(source: Class<*>): Float = if (source == this::class.java) 1f else 0f

    override fun onSwitchLevel() {
        val h = Dungeon.hero
        val newLvl = min(Statistics.deepestFloor, Hero.MAX_LEVEL)
        while (h.lvl < newLvl) {
            h.earnExp(h.maxExp(), this::class.java)
        }
    }
}
