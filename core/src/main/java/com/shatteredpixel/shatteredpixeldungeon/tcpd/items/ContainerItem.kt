package com.shatteredpixel.shatteredpixeldungeon.tcpd.items

import com.shatteredpixel.shatteredpixeldungeon.items.Item

interface ContainerItem {
    fun unpack(): Item?
}
