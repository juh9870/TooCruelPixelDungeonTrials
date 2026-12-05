package com.shatteredpixel.shatteredpixeldungeon.tcpd.levels

import com.shatteredpixel.shatteredpixeldungeon.Assets
import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.items.Heap
import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.levels.Level
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.HallsPainter
import com.shatteredpixel.shatteredpixeldungeon.tcpd.Modifier
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.mobs.npcs.BlackjackKeeper
import com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks.BRANCH_TCPD_BLACKJACK
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.ObscuredItem
import com.watabou.utils.Bundle
import com.watabou.utils.Random
import kotlin.math.min

class BlackjackShopLevel : Level() {
    private var enteredFrom: ReturnInfo = Companion.enteredFrom

    init {
        viewDistance = 16
    }

    override fun tilesTex(): String =
        when (Dungeon.depth) {
            in 1..5 -> Assets.Environment.TILES_SEWERS
            in 6..10 -> Assets.Environment.TILES_PRISON
            in 11..15 -> Assets.Environment.TILES_CAVES
            in 16..20 -> Assets.Environment.TILES_CITY
            else -> Assets.Environment.TILES_HALLS
        }

    override fun waterTex(): String =
        when (Dungeon.depth) {
            in 1..5 -> Assets.Environment.WATER_SEWERS
            in 6..10 -> Assets.Environment.WATER_PRISON
            in 11..15 -> Assets.Environment.WATER_CAVES
            in 16..20 -> Assets.Environment.WATER_CITY
            else -> Assets.Environment.WATER_HALLS
        }

    override fun build(): Boolean {
        setSize(chosenLayout.width, chosenLayout.height)
        chosenLayout.terrain.copyInto(map)

        entrance = chosenLayout.keeperPos

        HallsPainter().setGrass(0f, 3).setWater(0.3f, 6).paint(this, null)

        transitions.add(
            LevelTransition(
                this,
                entrance,
                LevelTransition.Type.BRANCH_ENTRANCE,
                Dungeon.depth,
                0,
                LevelTransition.Type.REGULAR_ENTRANCE,
            ),
        )
        return true
    }

    override fun createMobs() {
        mobs.add(BlackjackKeeper().also { it.pos = chosenLayout.keeperPos })
    }

    override fun createItems() {
        Random.pushGenerator(Random.Long())

        val positions = chosenLayout.itemPositions.copyOf()
        val items = Companion.itemsToSpawn
        Companion.itemsToSpawn = mutableListOf()
        Random.shuffle(positions)

        // If items don't fit, discard the rest. Let's hope important ones fit
        for (idx in 0..<(min(items.size, positions.size))) {
            val cell = positions[idx]

            placeItem(items[idx], cell)
        }

        Random.popGenerator()
    }

    private fun placeItem(
        item: Item,
        pos: Int,
    ) {
        if (Modifier.GAMBLECORE.active()) {
            drop(ObscuredItem(item).also { it.rollPrice() }, pos).type = Heap.Type.FOR_SALE
        } else {
            drop(item, pos).type = Heap.Type.FOR_SALE
        }
    }

    override fun storeInBundle(bundle: Bundle) {
        super.storeInBundle(bundle)
        bundle.put(ENTERED_FROM, enteredFrom)
    }

    override fun restoreFromBundle(bundle: Bundle) {
        super.restoreFromBundle(bundle)
        enteredFrom = bundle.get(ENTERED_FROM) as ReturnInfo
    }

    fun exitShop() {
        this.enteredFrom.returnTo()
    }

    companion object {
        private const val ENTERED_FROM = "entered_from"
        private val LAYOUTS =
            listOf(
                BlackjackShopLevelLayout(
                    mutableListOf(
                        "█ █ █ █ █ █ █ █ █",
                        "█ . . . . . . . █",
                        "█ . ▒ . k . ▒ . █",
                        "█ . . . p . . . █",
                        "█ . . . . . . . █",
                        "█ . . . . . . . █",
                        "█ █ █ █ @ █ █ █ █",
                        "█ █ █ █ . █ █ █ █",
                    ),
                ),
                BlackjackShopLevelLayout(
                    mutableListOf(
                        "█ █ █ █ █ █ █",
                        "█ p . . . p █",
                        "█ p . k . p █",
                        "█ p . . . p █",
                        "█ p . @ . p █",
                        "█ p . . . p █",
                        "█ █ █ █ █ █ █",
                    ),
                ),
                BlackjackShopLevelLayout(
                    mutableListOf(
                        "█ █ █ █ █ █ █ █ █ █ █",
                        "█ █ . . . . . . . █ █",
                        "█ . p p . k . p p . █",
                        "█ . p p . . . p p . █",
                        "█ . . . . . . . . . █",
                        "█ . p p . . . p p . █",
                        "█ . p p . . . p p . █",
                        "█ . . . . . . . . . █",
                        "█ . p p . . . p p . █",
                        "█ . p p . @ . p p . █",
                        "█ █ . . . . . . . █ █",
                        "█ █ █ █ █ █ █ █ █ █ █",
                    ),
                ),
                BlackjackShopLevelLayout(
                    mutableListOf(
                        "█ █ █ █ █ █ █ █ █ █ █ █ █ █ █",
                        "█ █ █ █ █ █ . p . █ █ █ █ █ █",
                        "█ █ █ █ █ . p . p . █ █ █ █ █",
                        "█ █ █ █ . p . . . p . █ █ █ █",
                        "█ █ █ . p . . . . . p . █ █ █",
                        "█ █ . p . . . k . . . p . █ █",
                        "█ . p . . p . . . p . . p . █",
                        "█ p . . p p . . . p p . . p █",
                        "█ . p . . p . . . p . . p . █",
                        "█ █ . p . . . @ . . . p . █ █",
                        "█ █ █ . p . . . . . p . █ █ █",
                        "█ █ █ █ . p . . . p . █ █ █ █",
                        "█ █ █ █ █ . p . p . █ █ █ █ █",
                        "█ █ █ █ █ █ . p . █ █ █ █ █ █",
                        "█ █ █ █ █ █ █ █ █ █ █ █ █ █ █",
                    ),
                ),
                BlackjackShopLevelLayout(
                    mutableListOf(
                        "█ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █",
                        "█ █ █ █ █ █ ▒ p p p ▒ █ █ █ █ █ █",
                        "█ █ █ █ █ █ p . . . p █ █ █ █ █ █",
                        "█ █ █ █ █ █ p . . . p █ █ █ █ █ █",
                        "█ █ █ █ █ █ p . . . p █ █ █ █ █ █",
                        "█ █ █ █ █ █ p . . . p █ █ █ █ █ █",
                        "█ ▒ p p p p p . k . p p p p p ▒ █",
                        "█ p . . . . . . . . . . . . . p █",
                        "█ p . . . . . . . . . . . . . p █",
                        "█ p . . . . . . . . . . . . . p █",
                        "█ ▒ p p p p p . @ . p p p p p ▒ █",
                        "█ █ █ █ █ █ p . . . p █ █ █ █ █ █",
                        "█ █ █ █ █ █ p . . . p █ █ █ █ █ █",
                        "█ █ █ █ █ █ p . . . p █ █ █ █ █ █",
                        "█ █ █ █ █ █ p . . . p █ █ █ █ █ █",
                        "█ █ █ █ █ █ ▒ p p p ▒ █ █ █ █ █ █",
                        "█ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █",
                    ),
                ),
                BlackjackShopLevelLayout(
                    mutableListOf(
                        "█ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p k p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . . . . . . . . . . . . . . . . . . . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p @ p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ . p p . p p . p p . p p . p p . p p . █",
                        "█ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █",
                    ),
                ),
                BlackjackShopLevelLayout(
                    mutableListOf(
                        "█ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p . . . p p p p p p p p p p █",
                        "█ p p p p p p p p p p . k . p p p p p p p p p p █",
                        "█ p p p p p p p p p p . . . p p p p p p p p p p █",
                        "█ p p p p p p p p p p . @ . p p p p p p p p p p █",
                        "█ p p p p p p p p p p . . . p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ p p p p p p p p p p p p p p p p p p p p p p p █",
                        "█ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █",
                    ),
                ),
            )

        private var itemsToSpawn: List<Item> = listOf()
        private var chosenLayout = LAYOUTS[0]
        private var enteredFrom: ReturnInfo = ReturnInfo()

        fun enter(items: List<Item>) {
            itemsToSpawn = items

            // Find layout that can fit all the items
            for (l in LAYOUTS) {
                chosenLayout = l
                if (l.itemPositions.size >= items.size) break
            }

            enteredFrom = ReturnInfo(Dungeon.depth, Dungeon.branch, Dungeon.hero.pos)

            ReturnInfo(Dungeon.depth, BRANCH_TCPD_BLACKJACK, chosenLayout.heroPos).returnTo()
        }
    }
}

private class BlackjackShopLevelLayout(
    map: MutableList<String>,
) {
    val terrain: IntArray
    val itemPositions: IntArray
    val width: Int
    val height: Int
    val heroPos: Int
    val keeperPos: Int

    init {
        for (i in map.indices) {
            map[i] = map[i].replace(" ", "")
        }

        width = map[0].length
        height = map.size
        terrain = IntArray(width * height)
        val pedestals = mutableListOf<Int>()

        var hero = -1
        var keeper = -1
        var pos = 0
        for (line in map) {
            if (line.length != width) {
                throw Error("Bad line length: expected $width, got \"$line\"")
            }
            for (ch in line) {
                val t = MAPPING[ch] ?: throw Error("Unknown map character - '$ch'")
                terrain[pos] = t
                if (ch == CHAR_HERO) hero = pos
                if (ch == CHAR_KEEPER) keeper = pos
                if (ch == CHAR_ITEM) {
                    pedestals.add(pos)
                }
                pos++
            }
        }
        itemPositions = pedestals.toIntArray()
        heroPos = hero
        keeperPos = keeper
        if (heroPos == -1) throw Error("No hero was defined for the layout")
        if (keeperPos == -1) throw Error("No keeper was defined for the layout")
    }

    companion object {
        const val CHAR_HERO = '@'
        const val CHAR_KEEPER = 'k'
        const val CHAR_ITEM = 'p'

        val MAPPING =
            mapOf(
                '.' to Terrain.EMPTY,
                CHAR_HERO to Terrain.EMPTY,
                CHAR_KEEPER to Terrain.PEDESTAL,
                CHAR_ITEM to Terrain.EMPTY_SP,
                '█' to Terrain.WALL,
                '▒' to Terrain.REGION_DECO,
            )
    }
}
