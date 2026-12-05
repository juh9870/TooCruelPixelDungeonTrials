package com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.mobs.npcs

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.actors.Char
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal
import com.shatteredpixel.shatteredpixeldungeon.items.Generator
import com.shatteredpixel.shatteredpixeldungeon.items.Gold
import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.buffs.BlackjackTracker
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.CurrencyItem
import com.shatteredpixel.shatteredpixeldungeon.tcpd.levels.BlackjackShopLevel
import com.shatteredpixel.shatteredpixeldungeon.tcpd.sprites.BlackjackKeeperSprite
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions
import com.watabou.noosa.Game
import com.watabou.noosa.Image
import com.watabou.utils.Bundle
import com.watabou.utils.Random

class BlackjackKeeper : NPC() {
    init {
        spriteClass = BlackjackKeeperSprite::class.java

        properties.add(Property.IMMOVABLE)
    }

    var heldItems: MutableList<Item> = mutableListOf()
    private var seenHero: Boolean = false

    protected override fun act(): Boolean {
        sprite.turnTo(pos, Dungeon.hero.pos)
        throwItems()

        if (!seenHero && Dungeon.level.heroFOV[pos]) {
            if (Dungeon.level !is BlackjackShopLevel) {
                yell(Messages.get(this, "greeting", Messages.titleCase(Dungeon.hero.name())))
            }
            seenHero = true
        }

        spend(TICK)
        return super.act()
    }

    fun sayWelcome() {
        yell(Messages.get(this, "welcome"))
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
        if (Dungeon.level is BlackjackShopLevel) return
        yell(Messages.get(this, "goodbye"))
        destroy()

        sprite?.killAndErase()
        if (GameScene.emitter() != null) {
            CellEmitter.get(pos).burst(ElmoParticle.FACTORY, 6)
        }
    }

    override fun reset(): Boolean = true

    fun generateExtraLoot() {
        var amount = Random.NormalIntRange(2, 5)
        if (heldItems.size < 5) amount += 2
        var attempts = 30
        while (amount > 0 && attempts-- > 0) {
            val item = Generator.randomUsingDefaults()
            if (item.value() == 0 || CurrencyItem.isCurrency(item)) continue
            heldItems.add(item)
            amount--
        }
    }

    override fun interact(c: Char?): Boolean {
        if (c !== Dungeon.hero) {
            return true
        }
        if (Dungeon.level.locked) {
            yell(Messages.get(this, "locked"))
            return true
        }
        when (val lvl = Dungeon.level) {
            is BlackjackShopLevel -> {
                Game.runOnRenderThread {
                    GameScene.show(
                        object : WndOptions(
                            BlackjackKeeperSprite() as Image,
                            Messages.get(this@BlackjackKeeper, "exit_shop"),
                            Messages.get(this@BlackjackKeeper, "exit_shop_warn"),
                            Messages.get(this@BlackjackKeeper, "exit_shop_confirm"),
                            Messages.get(this@BlackjackKeeper, "exit_shop_stay"),
                        ) {
                            override fun onSelect(index: Int) {
                                if (index == 0) {
                                    Buff.affect(Dungeon.hero, BlackjackTracker::class.java).leaveShop()
                                    lvl.exitShop()
                                }
                            }
                        },
                    )
                }
            }

            else -> {
                Game.runOnRenderThread {
                    GameScene.show(
                        object : WndOptions(
                            BlackjackKeeperSprite() as Image,
                            Messages.get(this@BlackjackKeeper, "enter_shop"),
                            Messages.get(this@BlackjackKeeper, "enter_shop_desc"),
                            Messages.get(this@BlackjackKeeper, "enter_shop_confirm"),
                            Messages.get(this@BlackjackKeeper, "enter_shop_stay"),
                        ) {
                            override fun onSelect(index: Int) {
                                if (index == 0) {
                                    Buff.affect(Dungeon.hero, BlackjackTracker::class.java).enterShop()
                                    BlackjackShopLevel.enter(heldItems)
                                }
                            }
                        },
                    )
                }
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

        fun appear(
            pos: Int,
            items: List<Item>,
        ) {
            if (Dungeon.level is BlackjackShopLevel) return

            for (mob in Dungeon.level.mobs) {
                if (mob is BlackjackKeeper) {
                    mob.heldItems.addAll(items)
                    return
                }
            }

            GameScene.add(
                BlackjackKeeper().also {
                    it.pos = pos
                    it.heldItems.addAll(items)
                },
            )
            CellEmitter.get(pos).burst(ElmoParticle.FACTORY, 6)
        }
    }
}
