package com.shatteredpixel.shatteredpixeldungeon.tcpd.effects

import com.shatteredpixel.shatteredpixeldungeon.Assets
import com.watabou.noosa.Image
import com.watabou.noosa.TextureFilm

class TCPDFloatingText {
    companion object {
        const val CUTOFF = 1024

        private const val ICON_WIDTH: Int = 7
        private const val ICON_HEIGHT: Int = 8
        private val iconFilm: TextureFilm = TextureFilm(Assets.TCPD.Effects.TEXT_ICONS, ICON_WIDTH, ICON_HEIGHT)

        // currency icons
        const val BLACKJACK_TOKEN: Int = CUTOFF + 0

        fun getImage(iconIdx: Int): Image {
            val icon = Image(Assets.TCPD.Effects.TEXT_ICONS)
            icon.frame(iconFilm.get(iconIdx - CUTOFF))
            return icon
        }
    }
}
