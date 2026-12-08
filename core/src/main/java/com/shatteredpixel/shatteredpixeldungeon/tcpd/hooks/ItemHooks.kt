package com.shatteredpixel.shatteredpixeldungeon.tcpd.hooks

import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade
import com.shatteredpixel.shatteredpixeldungeon.tcpd.Modifier

fun Item.doPickUpHook(): Boolean {
    if (Modifier.COMPLETE_KNOWLEDGE.active()) {
        identify()
    }
    return true
}

fun Item.canBeUpgraded(): Boolean {
    if (Modifier.YET_ANOTHER_UPGRADE.active() && level() >= 3) {
        return false
    }
    return isUpgradable()
}
