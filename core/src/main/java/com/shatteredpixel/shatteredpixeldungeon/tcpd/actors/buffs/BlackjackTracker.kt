package com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.buffs

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.actors.Char
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff
import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.mobs.npcs.BlackjackKeeper
import com.shatteredpixel.shatteredpixeldungeon.tcpd.levels.BlackjackShopLevel
import com.watabou.utils.Bundle
import com.watabou.utils.PathFinder
import com.watabou.utils.Random

class BlackjackTracker : Buff() {
    init {
        // act just before hero
        actPriority = HERO_PRIO + 1
        revivePersists = true
    }

    private val items: MutableList<Item> = mutableListOf()
    private var state: State = STATE_NONE

    fun addItemsToNextSummon(items: Collection<Item>) {
        this.items.addAll(items)
    }

    fun summonKeeper(items: Collection<Item>) {
        this.items.addAll(items)
        enterState(STATE_SUMMON_SHOPKEEPER)
    }

    fun enterShop() {
        enterState(STATE_ENTER_SHOP)
    }

    fun leaveShop() {
        enterState(STATE_LEAVE_SHOP)
    }

    override fun attachTo(target: Char?): Boolean = super.attachTo(target).also { if (it) diactivate() }

    override fun act(): Boolean {
        when (state) {
            STATE_NONE -> {
                // continue
            }
            STATE_ENTER_SHOP if (Dungeon.level is BlackjackShopLevel) -> {
                for (mob in Dungeon.level.mobs) {
                    if (mob is BlackjackKeeper) {
                        mob.sayWelcome()
                    }
                }
            }
            STATE_LEAVE_SHOP if (Dungeon.level !is BlackjackShopLevel) -> {
                val toFlee = mutableListOf<BlackjackKeeper>()
                for (mob in Dungeon.level.mobs) {
                    if (mob is BlackjackKeeper) {
                        toFlee.add(mob)
                    }
                }
                for (keeper in toFlee) {
                    keeper.flee()
                }
            }
            STATE_SUMMON_SHOPKEEPER -> {
                val t = Error("Performing keeper summon on thread ${Thread.currentThread().id}")
                t.printStackTrace()

                BlackjackKeeper.appear(findGoodKeeperCell(), items)
                items.clear()
            }
        }
        state = STATE_NONE
        diactivate()
        return true
    }

    override fun storeInBundle(bundle: Bundle) {
        super.storeInBundle(bundle)
        bundle.put(ITEMS, items)
        bundle.put(STATE, state.id)
    }

    override fun restoreFromBundle(bundle: Bundle) {
        super.restoreFromBundle(bundle)
        val items = bundle.getCollection(ITEMS)
        this.items.clear()
        for (item in items) {
            this.items.add(item as Item)
        }
        this.state = State(bundle.getInt(STATE))
    }

    private fun findGoodKeeperCell(): Int {
        val lvl = Dungeon.level
        val origin = Dungeon.hero.pos

        val blocked = BooleanArray(lvl.length())

        for (mob in lvl.mobs) {
            blocked[mob.pos] = true
        }
        blocked[origin] = true
        for (transition in lvl.transitions) {
            blocked[transition.cell()] = true
            for (point in transition.points) {
                blocked[lvl.pointToCell(point)] = true
            }
        }

        val goodCells = mutableListOf<Int>()

        for (o in PathFinder.NEIGHBOURS8) {
            val cell = origin + o
            if (!lvl.insideMap(cell) || blocked[cell] || lvl.solid[cell] || lvl.pit[cell]) continue
            goodCells.add(cell)
        }

        if (goodCells.isNotEmpty()) return Random.element(goodCells)
        return origin + PathFinder.NEIGHBOURS8[Random.Int(8)]
    }

    private fun enterState(state: State) {
        this.state = state
        timeToNow()
    }

    companion object {
        private const val ITEMS = "items"
        private const val STATE = "state"

        private val STATE_NONE = State(0)
        private val STATE_ENTER_SHOP = State(1)
        private val STATE_LEAVE_SHOP = State(2)
        private val STATE_SUMMON_SHOPKEEPER = State(3)

        @JvmInline
        private value class State(
            val id: Int,
        )
    }
}
