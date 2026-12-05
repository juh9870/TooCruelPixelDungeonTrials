package com.shatteredpixel.shatteredpixeldungeon.tcpd.windows

import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.items.Heap
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.Margins
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.TcpdWindow
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.Vec2
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.layout.Ui
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.painter.ItemSpriteDescriptor
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.painter.TextureDescriptor
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.activeLabel
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.dimInactiveVisual
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.horizontal
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.image
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.itemSprite
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.label
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.labelWithIcon
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.margins
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.redButton
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.spacer
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.vertical
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets.verticalJustified
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.ContainerItem
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.Currency
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.ObscuredItem
import com.shatteredpixel.shatteredpixeldungeon.tcpd.ui.TCPDCurrencyIndicator

class WndTCPDBuy(
    val currency: Currency,
    val heap: Heap,
) : TcpdWindow() {
    init {
        INSTANCE?.hide()
        INSTANCE = this
        TCPDCurrencyIndicator.show(currency)
    }

    override fun Ui.drawUi() {
        val item = heap.peek()

        val price = currency.sellPrice(item)
        vertical {
            horizontal {
                val icon = itemSprite(ItemSpriteDescriptor.Heap(heap))
                spacer(Vec2(1, 0))
                label(
                    "${currency.displayAmount(price)}: ${Messages.titleCase(item.name())}",
                    size = 9,
                    multiline = true,
                ).also {
                    it.widget.hardlight(TITLE_COLOR)
                    it.widget.setPos(it.widget.left(), icon.widget.y + (icon.widget.height() - it.widget.height()) / 2)
                }
            }
            margins(Margins.only(top = 1, bottom = 1)) {
                label(item.desc(), multiline = true, size = 6)
            }
            withEnabled(price <= currency.amount()) {
                redButton(margins = Margins.ZERO) {
                    verticalJustified {
                        labelWithIcon(
                            TextureDescriptor.ItemSprite(currency.itemIcon()),
                            Messages.get(WndTCPDBuy::class.java, "buy", currency.displayAmount(price)),
                            size = 9,
                            gap = 2,
                            dimInactive = true,
                            centered = true,
                        )
                    }
                }.onClick {
                    hide()
                    buy(heap)
                }
            }
        }
    }

    override fun hide() {
        super.hide()
        TCPDCurrencyIndicator.hide(currency)
    }

    private fun buy(heap: Heap) {
        val item = heap.pickUp() ?: return

        val price = currency.sellPrice(item)
        currency.subtract(price)
        Catalog.countUses(currency.itemClass(), price)

//        if (item is ContainerItem) {
//            item = item.unpack() ?: return
//        }

        if (!item.doPickUp(Dungeon.hero)) {
            Dungeon.level
                .drop(item, heap.pos)
                .sprite
                .drop()
        }
    }

    companion object {
        private const val GAP = 2f
        private const val BTN_HEIGHT = 18

        @Suppress("ktlint:standard:property-naming")
        private var INSTANCE: WndTCPDBuy? = null
    }
}
