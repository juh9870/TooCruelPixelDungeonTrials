package com.shatteredpixel.shatteredpixeldungeon.tcpd.items

import com.shatteredpixel.shatteredpixeldungeon.Assets
import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal
import com.shatteredpixel.shatteredpixeldungeon.items.Gold
import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog
import com.watabou.noosa.audio.Sample
import com.watabou.utils.Bundle
import com.watabou.utils.Random
import java.util.ArrayList
import kotlin.math.max

class ObscuredItem :
    Item,
    ContainerItem {
    init {
        image = ItemSpriteSheet.CRYSTAL_CHEST
    }

    private var item: Item = DummyItem()
    private var price: Int = 0

    constructor() : super()

    constructor(item: Item) : this() {
        this.item = item
        this.price = item.value()
    }

    /**
     * Rerolls price of this container
     */
    fun rollPrice() {
        this.price = max(1, Random.NormalFloat(item.value() * 0.66f, item.value() * 1.2f).toInt())
    }

    override fun unpack(): Item = item

    override fun isUpgradable(): Boolean = false

    override fun isIdentified(): Boolean = true

    override fun name(): String = Messages.get(this, "name", kind())

    override fun desc(): String = Messages.get(this, "desc", Messages.titleCase(kind()))

    fun kind(): String =
        when (item) {
            is MeleeWeapon -> Messages.get(this, "item_melee", item.name())
            is MissileWeapon -> Messages.get(this, "item_missile", item.name())
            is Armor -> Messages.get(this, "item_armor", item.name())
            is Bag -> Messages.get(this, "item_bag", item.name())
            is Food -> Messages.get(this, "item_food", item.name())
            is Ring -> Messages.get(this, "item_ring", item.name())
            is Artifact -> Messages.get(this, "item_artifact", item.name())
            is Wand -> Messages.get(this, "item_wand", item.name())
            is ExoticPotion -> Messages.get(this, "item_exotic_potion", item.name())
            is Potion -> Messages.get(this, "item_potion", item.name())
            is ExoticScroll -> Messages.get(this, "item_exotic_scroll", item.name())
            is Scroll -> Messages.get(this, "item_scroll", item.name())
            is Spell -> Messages.get(this, "item_spell", item.name())
            is Bomb -> Messages.get(this, "item_bomb", item.name())
            is Key -> Messages.get(this, "item_key", item.name())
            is Trinket -> Messages.get(this, "item_trinket", item.name())
            is Gold, is EnergyCrystal, is CurrencyItem -> Messages.get(this, "item_currency", item.name())
            else -> Messages.get(this, "item_misc", item.name())
        }

    override fun actions(hero: Hero): ArrayList<String> = super.actions(hero).also { it.add(AC_UNPACK) }

    override fun execute(
        hero: Hero,
        action: String,
    ) {
        if (action == AC_UNPACK) {
            if (hero.belongings.backpack.contains(this)) {
                GLog.i(Messages.get(this, "unpacked", Messages.titleCase(item.name())))
                detach(hero.belongings.backpack)

                if (!item.doPickUp(Dungeon.hero)) {
                    Dungeon.level
                        .drop(item, hero.pos)
                        .sprite
                        .drop()
                }
            }
            return
        }
        super.execute(hero, action)
    }

    override fun storeInBundle(bundle: Bundle) {
        super.storeInBundle(bundle)
        bundle.put(ITEM, item)
        bundle.put(PRICE, price)
    }

    override fun restoreFromBundle(bundle: Bundle) {
        super.restoreFromBundle(bundle)
        item = bundle.get(ITEM) as Item
        price = bundle.getInt(PRICE)
    }

    override fun value(): Int = price

    companion object {
        private const val ITEM = "item"
        private const val PRICE = "price"

        val AC_UNPACK = "UNPACK"
    }
}
