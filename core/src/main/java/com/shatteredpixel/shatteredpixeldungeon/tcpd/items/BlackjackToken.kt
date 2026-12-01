package com.shatteredpixel.shatteredpixeldungeon.tcpd.items

import com.shatteredpixel.shatteredpixeldungeon.tcpd.sprites.TCPDItemSpriteSheet

class BlackjackToken : CurrencyItem {
    init {
        image = TCPDItemSpriteSheet.BLACKJACK_TOKEN
    }

    constructor(value: Int) {
        this.quantity = value
    }

    override fun currency(): Currency = Currency.BLACKJACK_TOKENS
}
