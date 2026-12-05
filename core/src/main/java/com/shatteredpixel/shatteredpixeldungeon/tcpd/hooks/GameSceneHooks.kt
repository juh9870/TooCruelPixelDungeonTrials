package com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed

fun convertActorThreadError(err: Throwable): Error {
    var modifiers = "<null>"
    var seed = "<null>"
    if (Dungeon.tcpdData != null) {
        modifiers = Dungeon.tcpdData.modifiers.serializeToString()
    }
    if (Dungeon.seed > 0) {
        seed = DungeonSeed.convertToCode(Dungeon.seed)
    }
    return Error(
        "Exception in actor thread. Modifiers: '$modifiers', Seed: '$seed'\n${err.message}",
    ).also { it.stackTrace = err.stackTrace }
}
