package com.shatteredpixel.shatteredpixeldungeon.tcpd.sprites

import com.shatteredpixel.shatteredpixeldungeon.Assets
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet
import com.watabou.noosa.Image
import com.watabou.noosa.TextureFilm

class TCPDItemSpriteSheet {
    companion object {
        const val CUTOFF_POINT = 1024

        private const val TX_WIDTH = 256
        private const val TX_HEIGHT = 512

        private val WIDTH = TX_WIDTH / ItemSpriteSheet.SIZE

        val film: TextureFilm =
            TextureFilm(TX_WIDTH, TX_HEIGHT, ItemSpriteSheet.SIZE, ItemSpriteSheet.SIZE)

        private fun xy(
            x: Int,
            y: Int,
        ): Int = (x - 1) + WIDTH * (y - 1) + CUTOFF_POINT

        private fun assignItemRect(
            item: Int,
            width: Int,
            height: Int,
        ) {
            val item = item - CUTOFF_POINT
            val x = (item % WIDTH) * ItemSpriteSheet.SIZE
            val y = (item / WIDTH) * ItemSpriteSheet.SIZE
            film.add(item, x.toFloat(), y.toFloat(), (x + width).toFloat(), (y + height).toFloat())
        }

        fun getImage(item: Int): Image =
            if (item < CUTOFF_POINT) {
                Image(Assets.Sprites.ITEMS).also { it.frame(ItemSpriteSheet.film.get(item)) }
            } else {
                Image(Assets.TCPD.Sprites.ITEMS).also { it.frame(film.get(item - CUTOFF_POINT)) }
            }

        val SPECIAL = xy(1, 2) // 16 slots
        val BLACKJACK_TOKEN = SPECIAL + 0
        val SCROLL_UNKNOWN = SPECIAL + 1
        val SCROLL_EXOTIC_UNKNOWN = SPECIAL + 2

        init {
            assignItemRect(BLACKJACK_TOKEN, 15, 13)
            assignItemRect(SCROLL_UNKNOWN, 15, 14)
            assignItemRect(SCROLL_EXOTIC_UNKNOWN, 15, 14)
        }
    }
}
