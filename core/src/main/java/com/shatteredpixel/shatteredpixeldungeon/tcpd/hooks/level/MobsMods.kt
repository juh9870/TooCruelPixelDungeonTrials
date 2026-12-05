package com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks.level

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue
import com.shatteredpixel.shatteredpixeldungeon.levels.Level
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom
import com.shatteredpixel.shatteredpixeldungeon.tcpd.Modifier
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.blobs.ExterminationItemLock
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.blobs.findBlob
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.buffs.DelayedBeckon
import com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.buffs.Exterminating
import com.shatteredpixel.shatteredpixeldungeon.tcpd.ext.getPassableOrAvoidButNotPit
import com.shatteredpixel.shatteredpixeldungeon.tcpd.ext.isLevelBossOrSpecial
import com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks.LevelCreationHooks
import com.watabou.utils.PathFinder
import com.watabou.utils.Random

@LevelCreationHooks
fun Level.applyExtermination() {
    // Don't exterminate on boss levels
    if (isLevelBossOrSpecial()) return

    val exterminateItemHolders = Modifier.MIMICS.active()

    PathFinder.buildDistanceMap(
        getTransition(null).cell(),
        getPassableOrAvoidButNotPit(),
    )

    if (Modifier.POSTPAID_LOOT.active()) {
        val lock = ExterminationItemLock()
        blobs[ExterminationItemLock::class.java] = lock
        for (h in heaps.valueList()) {
            lock.lockItem(this, h)
        }

        for (mob in mobs.toTypedArray()) {
            if (mob is Mimic) lock.lockMimic(this, mob)
            if (mob is Statue) lock.lockStatue(this, mob)
        }
    }
    var appliedToAny = false
    for (m in mobs) {
        if (!exterminateItemHolders && (m is Mimic || m is Statue)) continue
        if (PathFinder.distance[m.pos] == Integer.MAX_VALUE) continue
        Buff.affect(m, Exterminating::class.java)
        appliedToAny = true
    }

    // undo lock if no mobs were affected
    if (!appliedToAny) {
        findBlob<ExterminationItemLock>()?.unlockAll(this)
    }
}

@LevelCreationHooks
fun Level.applyInYourFace() {
    if (isLevelBossOrSpecial()) return
    val entrance = getTransition(null)?.cell() ?: return

    val suitableCells = mutableListOf<Int>()

    for (o in PathFinder.NEIGHBOURS8) {
        val cell = entrance + o

        if (!solid[cell] &&
            !pit[cell] &&
            (passable[cell] || avoid[cell]) &&
            insideMap(cell) &&
            findMob(
                cell,
            ) == null
        ) {
            suitableCells.add(cell)
        }
    }
    Random.shuffle(suitableCells)

    var count = Random.NormalIntRange(1, 3)
    if (Dungeon.depth == 1) {
        count = 1
    }
    while (count-- > 0 && suitableCells.isNotEmpty()) {
        val cell = suitableCells.removeLast()
        val mob = createMob()
        mob.pos = cell
        mob.state = mob.PASSIVE
        Buff.affect(mob, DelayedBeckon::class.java).start(0)
        this.mobs.add(mob)
    }
}

@LevelCreationHooks
fun Level.applyApproachingInfinity() {
    if (isLevelBossOrSpecial()) return

    val blocked = BooleanArray(length())
    for (mob in mobs) {
        blocked[mob.pos] = true
    }
    for (transition in transitions) {
        blocked[transition.cell()] = true
        for (point in transition.points) {
            blocked[pointToCell(point)] = true
        }
    }

    if (this is RegularLevel) {
        val entrancePos = getTransition(null)?.cell()
        if (entrancePos != null) {
            val room = room(entrancePos)
            if (room != null) {
                for (point in room.points) {
                    blocked[pointToCell(point)] = true
                }
            }
        }
        for (room in rooms()) {
            if (room is SpecialRoom) {
                for (point in room.points) {
                    blocked[pointToCell(point)] = true
                }
            }
        }
    }

    for (pos in 0..<length()) {
        if (solid[pos] || blocked[pos] || pit[pos] || !insideMap(pos)) continue
        val mob = createMob()
        mob.pos = pos
        mob.state = mob.SLEEPING
        this.mobs.add(mob)
    }
}
