package com.shatteredpixel.shatteredpixeldungeon.tcpd.sprites

import com.shatteredpixel.shatteredpixeldungeon.Assets
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite
import com.watabou.noosa.TextureFilm
import com.watabou.noosa.particles.PixelParticle

class BlackjackKeeperSprite : MobSprite() {
    private var coin: PixelParticle? = null

    init {
        texture(Assets.TCPD.Sprites.BJ_KEEPER)
        val film = TextureFilm(texture, 14, 14)

        idle = Animation(10, true)
        idle.frames(film, 1, 1, 1, 1, 1, 0, 0, 0, 0)

        die = Animation(20, false)
        die.frames(film, 0)

        run = idle.clone()

        attack = idle.clone()

        idle()
    }

    override fun onComplete(anim: Animation?) {
        super.onComplete(anim)

        if (visible && anim === idle) {
            if (coin == null) {
                coin = PixelParticle()
                parent.add(coin)
            }
            coin!!.reset(x + (if (flipHorizontal) 0 else 13), y + 7, 0x800000, 1f, 0.5f)
            coin!!.speed.y = -40f
            coin!!.acc.y = +160f
        }
    }
}
