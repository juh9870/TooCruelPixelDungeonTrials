package com.shatteredpixel.shatteredpixeldungeon.tcpd.items

import com.shatteredpixel.shatteredpixeldungeon.Assets
import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.tcpd.sprites.TCPDItemSpriteSheet
import com.watabou.noosa.audio.Sample
import com.watabou.utils.Random
import kotlin.math.max

class BlackjackToken() : CurrencyItem() {
    init {
        image = TCPDItemSpriteSheet.BLACKJACK_TOKEN
    }

    constructor(value: Int) : this() {
        this.quantity = value
    }

    override fun playPickupSound() {
        Sample.INSTANCE.play(Assets.Sounds.GOLD, 1f, 1f, Random.Float(0.4f, 0.6f))
    }

    override fun currency(): Currency = Currency.BLACKJACK_TOKENS

    override fun value(): Int = quantity

    companion object {
        fun amountForItem(item: Item): Int {
            if (item.value() == 0) return 0
            return max(1, (Currency.BLACKJACK_TOKENS.itemValue(item).toFloat() * Random.NormalFloat(0.33f, 1f)).toInt())
        }
    }
}
