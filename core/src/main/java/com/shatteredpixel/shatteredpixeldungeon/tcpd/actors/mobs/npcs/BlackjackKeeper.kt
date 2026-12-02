package com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.mobs.npcs

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.actors.Char
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle
import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages
import com.shatteredpixel.shatteredpixeldungeon.tcpd.levels.BlackjackShopLevel
import com.shatteredpixel.shatteredpixeldungeon.tcpd.sprites.BlackjackKeeperSprite
import com.watabou.utils.Bundle

class BlackjackKeeper : NPC() {
    init {
        spriteClass = BlackjackKeeperSprite::class.java

        properties.add(Property.IMMOVABLE)
    }

    var heldItems: MutableList<Item> = mutableListOf()
    var seenHero: Boolean = false

    protected override fun act(): Boolean {
        sprite.turnTo(pos, Dungeon.hero.pos)
        throwItems()

        if (!seenHero && Dungeon.level.heroFOV[pos] && Dungeon.level is BlackjackShopLevel) {
            yell(Messages.get(this, "welcome"))
            seenHero = true
        }

        spend(TICK)
        return super.act()
    }

    override fun defenseSkill(enemy: Char?): Int = INFINITE_EVASION

    override fun damage(
        dmg: Int,
        src: Any?,
    ) {
        // do nothing
    }

    override fun add(buff: Buff): Boolean = false

    fun flee() {
        destroy()

        sprite.killAndErase()
        CellEmitter.get(pos).burst(ElmoParticle.FACTORY, 6)
    }

    override fun reset(): Boolean = true

    override fun interact(c: Char?): Boolean {
        if (c !== Dungeon.hero) {
            return true
        }
        when (val lvl = Dungeon.level) {
            is BlackjackShopLevel -> {
                lvl.exitShop()
            }

            else if (Dungeon.level.locked) -> {
                yell(Messages.get(this, "locked"))
                return true
            }

            else -> {
                Buff.affect(Dungeon.hero, LockedFloor::class.java).removeTime(1000f)
                BlackjackShopLevel.enter(heldItems)
            }
        }
        return false
    }

    override fun storeInBundle(bundle: Bundle) {
        super.storeInBundle(bundle)
        bundle.put(HELD_ITEMS, heldItems)
    }

    override fun restoreFromBundle(bundle: Bundle) {
        super.restoreFromBundle(bundle)
        heldItems = mutableListOf()
        for (item in bundle.getCollection(HELD_ITEMS)) {
            if (item != null) {
                heldItems.add(item as Item)
            }
        }
    }

    companion object {
        private const val HELD_ITEMS = "held_items"
    }
}
