package com.shatteredpixel.shatteredpixeldungeon.tcpd.levels

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility
import com.shatteredpixel.shatteredpixeldungeon.levels.Level
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene
import com.watabou.noosa.Game
import com.watabou.utils.Bundlable
import com.watabou.utils.Bundle

class ReturnInfo() : Bundlable {
    var depth: Int = 0
    var branch: Int = 0
    var pos: Int = 0

    constructor(depth: Int, branch: Int, pos: Int) : this() {
        this.depth = depth
        this.branch = branch
        this.pos = pos
    }

    fun returnTo() {
        if (Dungeon.hero == null) return
        Level.beforeTransition()
        Invisibility.dispel()
        InterlevelScene.mode = InterlevelScene.Mode.RETURN
        InterlevelScene.returnDepth = depth
        InterlevelScene.returnBranch = branch
        InterlevelScene.returnPos = pos
        Game.switchScene(InterlevelScene::class.java)
    }

    override fun restoreFromBundle(bundle: Bundle) {
        depth = bundle.getInt(DEPTH)
        branch = bundle.getInt(BRANCH)
        pos = bundle.getInt(POS)
    }

    override fun storeInBundle(bundle: Bundle) {
        bundle.put(DEPTH, depth)
        bundle.put(BRANCH, branch)
        bundle.put(POS, pos)
    }

    companion object {
        private const val DEPTH = "depth"
        private const val BRANCH = "branch"
        private const val POS = "pos"
    }
}
