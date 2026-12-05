package com.shatteredpixel.shatteredpixeldungeon.tcpd.ui

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.Currency
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator
import com.watabou.noosa.BitmapText
import com.watabou.noosa.Game
import com.watabou.noosa.ui.Component

class TCPDCurrencyIndicator : Component() {
    private lateinit var texts: MutableMap<Currency, BitmapText>
    private lateinit var lastValue: MutableMap<Currency, Int>
    private lateinit var showTime: MutableMap<Currency, Float>

    override fun createChildren() {
        texts = mutableMapOf()
        lastValue = mutableMapOf()
        showTime = mutableMapOf()

        for (currency in Currency.entries) {
            val text = BitmapText(PixelScene.pixelFont)
            val value = currency.amount()
            text.text(value.toString())
            text.hardlight(currency.hardlightColor())
            add(text)
            texts[currency] = text
            lastValue[currency] = value
            showTime[currency] = 0f
        }
    }

    override fun layout() {
        var top = top() + 1

        for (currency in Currency.entries) {
            val text = texts[currency]!!
            text.x = x + 1
            if (text.visible) {
                text.y = top
                top = top + text.height() - 1
            } else {
                text.y = top() + 1
            }
        }
    }

    override fun update() {
        super.update()

        for (currency in Currency.entries) {
            val text = texts[currency]!!
            val value = this.lastValue[currency]!!
            var showTime = this.showTime[currency]!!
            val force = (forceShow[currency] ?: false) or (currency == Currency.GOLD && CurrencyIndicator.showGold)

            if (text.visible) {
                showTime -= Game.elapsed
                if (showTime > 0) {
                    text.alpha(if (showTime > TIME / 2f) 1f else showTime * 2 / TIME)
                } else {
                    text.visible = false
                }
                this.showTime[currency] = showTime
            }

            val newValue = currency.amount()
            if (value != newValue) {
                this.lastValue[currency] = newValue
                text.text(newValue.toString())
                text.measure()
                text.visible = true
                this.showTime[currency] = TIME

                layout()
            }
            if (force) {
                if (!text.visible) {
                    text.visible = true
                    layout()
                }
                this.showTime[currency] = TIME / 2
            }
        }
    }

    companion object {
        private const val TIME = 2f

        private val forceShow = mutableMapOf<Currency, Boolean>()

        fun show(currency: Currency) {
            if (currency == Currency.GOLD) {
                CurrencyIndicator.showGold = true
            }
            forceShow[currency] = true
        }

        fun hide(currency: Currency) {
            if (currency == Currency.GOLD) {
                CurrencyIndicator.showGold = false
            }
            forceShow[currency] = false
        }
    }
}
