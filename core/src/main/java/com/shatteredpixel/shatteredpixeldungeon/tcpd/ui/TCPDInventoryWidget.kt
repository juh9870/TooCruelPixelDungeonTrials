package com.shatteredpixel.shatteredpixeldungeon.tcpd.ui

import com.shatteredpixel.shatteredpixeldungeon.Chrome
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.TcpdComponent
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.layout.Ui
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.Currency
import com.watabou.noosa.BitmapText
import com.watabou.noosa.Image
import com.watabou.noosa.ui.Component
import kotlin.math.max
import kotlin.math.min

const val ALIGN_ICON_WIDTH = 8f

class TCPDCurrenciesWidget(
    val grid: Boolean,
) : Component() {
    private val widgets: Map<Currency, TCPDCurrencyWidget> =
        Currency.entries.associateWith { curr ->
            val widget = TCPDCurrencyWidget(curr, grid)
            add(widget)
            widget
        }

    override fun layout() {
        if (grid) {
            // right-aligned two-rows columns
            var minX = right()
            var right = right()
            var top = y
            var isBottomRow = false

            width = 0f
            height = 0f

            for ((_, value) in widgets) {
                if (!value.visible) continue
                value.setPos(right - value.width() - 1, top)
                minX = min(minX, value.left())

                width = max(width, value.right() - x)
                height = max(height, value.bottom() - y)
                if (isBottomRow) {
                    top = y
                    isBottomRow = false
                    right = minX
                } else {
                    top = value.bottom()
                    isBottomRow = true
                }
            }
            // doesn't match the last layout, have to realign
            if (minX != x) {
                val shift = x - minX
                for ((_, value) in widgets) {
                    if (!value.visible) continue
                    value.setPos(value.left() + shift, value.top())
                    width = max(width, value.right() - x)
                }
            }
        } else {
            width = 0f
            height = 0f
            var left = x
            for ((_, value) in widgets) {
                if (!value.visible) continue
                value.setPos(left, y)
                left = value.right() + 1

                width = value.right() - x
                height = value.bottom() - y
            }
        }
    }

    fun updateInfo(
        x: Float,
        y: Float,
    ) {
        for ((_, value) in widgets) {
            value.visible = value.currency.visible()
            if (value.visible) value.updateInfo()
        }
        setPos(x, y)
    }

    fun alpha(alpha: Float) {
        for ((_, value) in widgets) {
            value.alpha(alpha)
        }
    }
}

private class TCPDCurrencyWidget(
    val currency: Currency,
    var aligned: Boolean,
) : Component() {
    private val icon: Image = currency.iconSmall()
    private val txt: BitmapText = BitmapText(PixelScene.pixelFont)

    init {
        add(icon)
        add(txt)

        txt.hardlight(currency.hardlightColor())
    }

    override fun layout() {
        txt.x = x
        txt.y = y
        PixelScene.align(txt)

        val bonus: Float =
            if (aligned && icon.width() != ALIGN_ICON_WIDTH) {
                (ALIGN_ICON_WIDTH - icon.width()) / 2f
            } else {
                0f
            }

        icon.x = txt.x + txt.width() + 1 + bonus
        icon.y = txt.y

        PixelScene.align(icon)

        width = icon.x + icon.width() - x + bonus
        height = icon.height()
    }

    fun updateInfo() {
        txt.text(currency.amount().toString())
        txt.measure()

        layout()
    }

    fun alpha(alpha: Float) {
        this.icon.alpha(alpha)
        this.txt.alpha(alpha)
    }
}

class TCPDInventoryWindowWidget : TcpdComponent(chrome = Chrome.get(Chrome.Type.BLANK)) {
    override fun Ui.drawUi() {
        TODO("Not yet implemented")
    }
}
