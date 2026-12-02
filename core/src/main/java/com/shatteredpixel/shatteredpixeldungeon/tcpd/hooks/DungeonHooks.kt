package com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.levels.Level
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.buffs.RetieredBuff
import com.shatteredpixel.shatteredpixeldungeon.tcpd.levels.BlackjackShopLevel

private const val TCPD_BRANCH_OFFSET = 9870
const val BRANCH_TCPD_BLACKJACK = TCPD_BRANCH_OFFSET + 1

fun postInit() {
    Dungeon.hero.buff(RetieredBuff::class.java)?.processInventory(Dungeon.hero)
}

fun newLevel(): Level? {
    if (Dungeon.branch == BRANCH_TCPD_BLACKJACK) {
        return BlackjackShopLevel()
    }
    return null
}
