package com.shatteredpixel.shatteredpixeldungeon.tcpd.items

import com.shatteredpixel.shatteredpixeldungeon.Assets
import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.Statistics
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText
import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite
import com.shatteredpixel.shatteredpixeldungeon.tcpd.TCPDIcons
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons
import com.shatteredpixel.shatteredpixeldungeon.ui.Window
import com.watabou.noosa.Image
import com.watabou.noosa.audio.Sample
import com.watabou.utils.Bundlable
import com.watabou.utils.Bundle
import com.watabou.utils.Random
import kotlin.math.max

enum class Currency {
    GOLD {
        // Gold is always visible as a currency
        override fun visible(): Boolean = true

        override fun iconSmall(): Image = Icons.get(Icons.COIN_SML)

        override fun hardlightColor(): Int = Window.TITLE_COLOR

        override fun amount(): Int = Dungeon.gold

        override fun setAmount(amount: Int) {
            Dungeon.gold = amount
        }
    },
    ENERGY {
        override fun iconSmall(): Image = Icons.get(Icons.ENERGY_SML)

        override fun hardlightColor(): Int = 0x44CCFF

        override fun amount(): Int = Dungeon.energy

        override fun setAmount(amount: Int) {
            Dungeon.energy = amount
        }
    },
    BLACKJACK_TOKENS {
        override fun iconSmall(): Image = TCPDIcons.get(TCPDIcons.BLACKJACK_TOKEN)

        override fun hardlightColor(): Int = 0x6f38a7

        override fun amount(): Int = Dungeon.tcpdData.currencies.blackjackTokens

        override fun setAmount(amount: Int) {
            Dungeon.tcpdData.currencies.blackjackTokens = amount
        }
    }, ;

    abstract fun iconSmall(): Image

    abstract fun hardlightColor(): Int

    abstract fun amount(): Int

    abstract fun setAmount(amount: Int)

    open fun visible(): Boolean = amount() > 0

    fun subtract(subtract: Int) {
        setAmount(max(0, amount() - subtract))
    }

    fun add(toAdd: Int) {
        setAmount(amount() + toAdd)
    }

    companion object {
        fun visibleCount(): Int = Currency.entries.count { it.visible() }
    }
}

class Currencies : Bundlable {
    var blackjackTokens: Int = 0

    override fun restoreFromBundle(bundle: Bundle) {
        blackjackTokens = bundle.getInt(BLACKJACK_TOKENS)
    }

    override fun storeInBundle(bundle: Bundle) {
        bundle.put(BLACKJACK_TOKENS, blackjackTokens)
    }

    companion object {
        const val BLACKJACK_TOKENS = "blackjack_tokens"
    }
}

abstract class CurrencyItem : Item() {
    init {
        this.quantity = 1
        stackable = true
    }

    abstract fun currency(): Currency

    override fun actions(hero: Hero?): ArrayList<String> = arrayListOf()

    override fun doPickUp(
        hero: Hero,
        pos: Int,
    ): Boolean {
        Catalog.setSeen(this.javaClass)
        Statistics.itemTypesDiscovered.add(this.javaClass)

        val cur = currency()
        cur.add(quantity)
        GameScene.pickUp(this, pos)
        hero.sprite.showStatusWithIcon(CharSprite.NEUTRAL, quantity.toString(), FloatingText.GOLD)
        hero.spendAndNext(pickupDelay())

        Sample.INSTANCE.play(Assets.Sounds.GOLD, 1f, 1f, Random.Float(0.9f, 1.1f))
        updateQuickslot()

        return true
    }

    override fun isUpgradable(): Boolean = false

    override fun isIdentified(): Boolean = true
}
