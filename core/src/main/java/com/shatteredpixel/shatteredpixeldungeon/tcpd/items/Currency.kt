package com.shatteredpixel.shatteredpixeldungeon.tcpd.items

import com.shatteredpixel.shatteredpixeldungeon.Assets
import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.Statistics
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal
import com.shatteredpixel.shatteredpixeldungeon.items.Gold
import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet
import com.shatteredpixel.shatteredpixeldungeon.tcpd.Modifier
import com.shatteredpixel.shatteredpixeldungeon.tcpd.TCPDIcons
import com.shatteredpixel.shatteredpixeldungeon.tcpd.effects.TCPDFloatingText
import com.shatteredpixel.shatteredpixeldungeon.tcpd.sprites.TCPDItemSpriteSheet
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

        override fun hardlightColor(): Int = 0xFFFF00

        override fun textIcon(): Int = FloatingText.GOLD

        override fun itemIcon(): Int = ItemSpriteSheet.GOLD

        override fun itemClass(): Class<*> = Gold::class.java

        override fun displayAmount(amount: Int): String = "${amount}g"

        override fun amount(): Int = Dungeon.gold

        override fun setAmount(amount: Int) {
            Dungeon.gold = amount
        }

        override fun itemValue(item: Item): Int = item.value()

        override fun sellPrice(item: Item): Int = Shopkeeper.sellPrice(item)
    },
    ENERGY {
        override fun iconSmall(): Image = Icons.get(Icons.ENERGY_SML)

        override fun hardlightColor(): Int = 0x44CCFF

        override fun textIcon(): Int = FloatingText.ENERGY

        override fun itemIcon(): Int = ItemSpriteSheet.ENERGY

        override fun itemClass(): Class<*> = EnergyCrystal::class.java

        override fun displayAmount(amount: Int): String = "${amount}e"

        override fun amount(): Int = Dungeon.energy

        override fun setAmount(amount: Int) {
            Dungeon.energy = amount
        }

        override fun itemValue(item: Item): Int = item.energyVal()
    },
    BLACKJACK_TOKENS {
        override fun visible(): Boolean = Modifier.BLACKJACK.active()

        override fun iconSmall(): Image = TCPDIcons.get(TCPDIcons.BLACKJACK_TOKEN)

        override fun hardlightColor(): Int = 0x3D993D

        override fun textIcon(): Int = TCPDFloatingText.BLACKJACK_TOKEN

        override fun itemIcon(): Int = TCPDItemSpriteSheet.BLACKJACK_TOKEN

        override fun itemClass(): Class<*> = BlackjackToken::class.java

        override fun displayAmount(amount: Int): String = "${amount}t"

        override fun amount(): Int = Dungeon.tcpdData.currencies.blackjackTokens

        override fun setAmount(amount: Int) {
            Dungeon.tcpdData.currencies.blackjackTokens = amount
        }

        override fun itemValue(item: Item): Int {
            // same as gold
            return item.value()
        }
    }, ;

    abstract fun iconSmall(): Image

    abstract fun hardlightColor(): Int

    abstract fun textIcon(): Int

    abstract fun itemIcon(): Int

    abstract fun itemClass(): Class<*>

    abstract fun displayAmount(amount: Int): String

    abstract fun amount(): Int

    abstract fun setAmount(amount: Int)

    abstract fun itemValue(item: Item): Int

    open fun visible(): Boolean = amount() > 0

    open fun sellPrice(item: Item): Int = itemValue(item)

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
        hero.sprite.showStatusWithIcon(CharSprite.NEUTRAL, quantity.toString(), cur.textIcon())
        hero.spendAndNext(pickupDelay())

        playPickupSound()
        updateQuickslot()

        return true
    }

    open fun playPickupSound() {
        Sample.INSTANCE.play(Assets.Sounds.GOLD, 1f, 1f, Random.Float(0.9f, 1.1f))
    }

    override fun isUpgradable(): Boolean = false

    override fun isIdentified(): Boolean = true

    companion object {
        fun isCurrency(item: Item) = item is CurrencyItem || item is Gold || item is EnergyCrystal
    }
}
