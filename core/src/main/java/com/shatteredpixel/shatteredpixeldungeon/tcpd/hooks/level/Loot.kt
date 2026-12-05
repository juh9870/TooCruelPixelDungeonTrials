package com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks.level

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff
import com.shatteredpixel.shatteredpixeldungeon.items.Generator
import com.shatteredpixel.shatteredpixeldungeon.items.Heap
import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade
import com.shatteredpixel.shatteredpixeldungeon.levels.Level
import com.shatteredpixel.shatteredpixeldungeon.levels.Level.set
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain
import com.shatteredpixel.shatteredpixeldungeon.tcpd.Modifier
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.buffs.BlackjackTracker
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.buffs.ProtectedGoodsTracker
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.mobs.npcs.BlackjackKeeper
import com.shatteredpixel.shatteredpixeldungeon.tcpd.ext.curseIfAllowed
import com.shatteredpixel.shatteredpixeldungeon.tcpd.ext.defaultNItems
import com.shatteredpixel.shatteredpixeldungeon.tcpd.ext.furrowCell
import com.shatteredpixel.shatteredpixeldungeon.tcpd.ext.getPassableOrAvoidButNotPit
import com.shatteredpixel.shatteredpixeldungeon.tcpd.ext.isLevelBossOrSpecial
import com.shatteredpixel.shatteredpixeldungeon.tcpd.ext.transformItems
import com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks.LevelCreationHooks
import com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks.headStartRequiredPoS
import com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks.headStartRequiredSoU
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.BlackjackToken
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.Currency
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.IOU
import com.shatteredpixel.shatteredpixeldungeon.tcpd.levels.BlackjackShopLevel
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog
import com.watabou.utils.PathFinder
import com.watabou.utils.Random

@LevelCreationHooks
fun Level.applySecondTry() {
    if (isLevelBossOrSpecial()) {
        return
    }

    var barricades = 0
    for (i in 0 until length()) {
        if (map[i] == Terrain.LOCKED_DOOR) {
            set(i, Terrain.DOOR, this)
        }
        if (map[i] == Terrain.CRYSTAL_DOOR) {
            set(i, Terrain.EMPTY, this)
        }
        if (map[i] == Terrain.BARRICADE) {
            set(i, Terrain.EMBERS, this)
            barricades++
        }
    }

    var h: Heap
    for (c in heaps.keyArray()) {
        h = heaps.get(c)
        if (h.type == Heap.Type.FOR_SALE) continue
        for (item in ArrayList<Item>(h.items)) {
            // Only remove regular keys, not subclasses
            if (item.javaClass == IronKey::class.java) h.items.remove(item)
            if (item.unique) continue
            if (!guaranteedItems.contains(item)) h.items.remove(item)
            if (item is PotionOfLiquidFlame && barricades-- > 0) h.items.remove(item)
        }
        if (h.items.isEmpty()) {
            heaps.remove(c)
        }
    }

    for (blob in blobs.values) {
        if (blob is WellWater) {
            blob.fullyClear(this)
        }
    }
}

@LevelCreationHooks
fun Level.applyBlackjack() {
    if (this is BlackjackShopLevel) return
    val keeper = BlackjackKeeper()

    Random.pushGenerator(Random.Long())

    val giveFullAmount = Modifier.BOSS_RUSH.active() && Dungeon.depth == 1
    transformItems {
        val amount = if (giveFullAmount) Currency.BLACKJACK_TOKENS.itemValue(it) else BlackjackToken.amountForItem(it)
        if (amount > 0) {
            keeper.heldItems.add(it)
            BlackjackToken(amount)
        } else {
            it
        }
    }

    val traversable = getPassableOrAvoidButNotPit()
    val entrance = getTransition(null).cell()
    PathFinder.buildDistanceMap(entrance, traversable)
    val distanceMap = PathFinder.distance.copyOf()

    val cell = randomRespawnCell(keeper)

    if (cell >= 0 && distanceMap[cell] != Int.MAX_VALUE && heaps.get(cell) == null) {
        keeper.pos = cell
    } else {
        val highPriority = mutableListOf<Int>()
        val lowPriority = mutableListOf<Int>()

        // mark off mobs positions and transitions as forbidden
        for (mob in mobs) {
            traversable[mob.pos] = false
        }
        for (transition in transitions) {
            traversable[transition.cell()] = false
            for (p in transition.points) {
                traversable[pointToCell(p)] = false
            }
        }

        // avoid placing on heaps or traps
        val avoidCells = BooleanArray(length())
        for (entry in heaps) {
            avoidCells[entry.key] = true
        }
        for (entry in traps) {
            avoidCells[entry.key] = true
        }
        for (pos in distanceMap.indices) {
            if (distanceMap[pos] == Int.MAX_VALUE || !traversable[cell]) continue

            // avoid placing too close to the entrance or in enclosed spaces
            if (distance(entrance, pos) > 6 && !avoidCells[pos] && openSpace[pos] && passable[pos]) {
                highPriority.add(cell)
            } else if (highPriority.isEmpty()) {
                lowPriority.add(cell)
            }
        }

        if (highPriority.isNotEmpty()) {
            // try to place far away
            keeper.pos = Random.element(highPriority)
        } else if (lowPriority.isNotEmpty()) {
            // try to place anywhere close
            keeper.pos = Random.element(lowPriority)
        } else {
            // no place found at all?! Fallback to near the entrance
            keeper.pos = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)]
        }
    }

    keeper.generateExtraLoot()

    if (Dungeon.bossLevel() && Modifier.PROTECTED_GOODS.active()) {
        Buff.affect(Dungeon.hero, BlackjackTracker::class.java).addItemsToNextSummon(keeper.heldItems)
    } else {
        mobs.add(keeper)
        map[keeper.pos] = Terrain.PEDESTAL
        losBlocking[keeper.pos] = false
    }

    Random.popGenerator()
}

@LevelCreationHooks
fun Level.applyProtectedGoods() {
    if (isLevelBossOrSpecial()) return

    val bossRush = Modifier.BOSS_RUSH.active()
    val headstart = Modifier.HEAD_START.active() && Dungeon.depth == 1
    var allowedPoS = if (headstart) headStartRequiredPoS() else 0
    var allowedSoU = if (headstart) headStartRequiredSoU() else 0
    transformItems {
        if (
            (bossRush && it !is Key) ||
            (it is ScrollOfUpgrade || it is PotionOfStrength || it is Stylus)
        ) {
            if (headstart && it is ScrollOfUpgrade && allowedSoU > 0) {
                allowedSoU--
                it
            } else if (headstart && it is PotionOfStrength && allowedPoS > 0) {
                allowedPoS--
                it
            } else {
                Buff.affect(Dungeon.hero, ProtectedGoodsTracker::class.java).addItem(it)
                IOU.protected(it)
            }
        } else {
            it
        }
    }

    if (bossRush && Dungeon.depth == 1) {
        var last = 0
        for (i in 0 until length()) {
            val t = map[i]
            last = i
            if (t == Terrain.LOCKED_DOOR) {
                set(i, Terrain.DOOR, this)
            } else if (t == Terrain.CRYSTAL_DOOR) {
                set(i, Terrain.EMPTY, this)
            } else if (t == Terrain.BARRICADE) {
                set(i, Terrain.EMBERS, this)
            } else if (t == Terrain.TRAP || t == Terrain.SECRET_TRAP) {
                var near = 0
                for (o in PathFinder.NEIGHBOURS4) {
                    val ot = map[i + o]
                    if (ot == Terrain.TRAP || ot == Terrain.INACTIVE_TRAP || t == Terrain.SECRET_TRAP) near++
                }

                // deactivate traps near at least two other traps
                if (near >= 2) {
                    val trap = traps.get(i)
                    trap?.visible = true
                    trap?.active = false
                    set(i, Terrain.INACTIVE_TRAP, this)
                }
            } else if (t == Terrain.CHASM) {
                set(i, Terrain.EMPTY_SP, this)
            }
        }
        GLog.i("$last")
    }
}

@LevelCreationHooks
fun Level.applyLootParadise() {
    if (this is BlackjackShopLevel) return
    val validCells = mutableListOf<Int>()
    for (i in 0 until length()) {
        if (!solid[i] && !pit[i]) {
            validCells.add(i)
        }
    }
    for (t in transitions) {
        validCells.remove(t.cell())
    }
    Random.shuffle(validCells)
    val amount = defaultNItems() * 10
    for (i in 0 until amount) {
        if (validCells.size <= i) break
        val cell = validCells[i]

        val toDrop = Generator.random() ?: continue
        furrowCell(cell)
        drop(toDrop, cell)
    }
}

@LevelCreationHooks
fun Level.applyCursed() {
    transformItems {
        it.curseIfAllowed(true)
        it
    }
}
