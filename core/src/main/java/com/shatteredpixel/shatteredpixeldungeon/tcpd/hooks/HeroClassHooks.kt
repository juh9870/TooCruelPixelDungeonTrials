package com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarHammer
import com.shatteredpixel.shatteredpixeldungeon.tcpd.Modifier
import com.shatteredpixel.shatteredpixeldungeon.tcpd.Modifiers.Companion.debugModeActive
import com.shatteredpixel.shatteredpixeldungeon.tcpd.ext.curseIfAllowed

fun HeroClass.initHeroHook(hero: Hero) {
    if (Modifier.SECOND_CHANCE.active()) {
        Ankh().also { it.bless() }.collect()
    }
    if (Modifier.CURSED.active()) {
        for (item in hero.belongings) {
            item.curseIfAllowed(true)
        }
    }
    if (debugModeActive()) {
        PotionOfHealing().collect()
        PotionOfMindVision().quantity(10).identify().collect()
        ScrollOfMagicMapping().quantity(100).identify().collect()
        ScrollOfUpgrade().quantity(100).identify().collect()
        WarHammer().identify().upgrade(9001).collect()
        WandOfDisintegration().upgrade(90001).collect()
        val amulet = Amulet()
        amulet.collect()
        for (s in 0..<QuickSlot.SIZE) {
            if (Dungeon.quickslot.getItem(s) == null) {
                Dungeon.quickslot.setSlot(s, amulet)
                break
            }
        }
        Alchemize().quantity(10).collect()

        TengusMask().collect()

        ScrollOfLullaby().quantity(10).identify().collect()

        ScrollOfRemoveCurse().identify().collect()

        PotionOfShielding().quantity(100).identify().collect()
        ScrollOfRecharging().quantity(100).identify().collect()
        PotionOfExperience().quantity(100).identify().collect()
    }
}
