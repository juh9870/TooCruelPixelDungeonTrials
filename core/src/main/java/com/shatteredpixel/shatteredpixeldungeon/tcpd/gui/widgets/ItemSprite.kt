package com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.widgets

import com.shatteredpixel.shatteredpixeldungeon.items.Item
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.Vec2
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.layout.Ui
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.layout.UiResponse
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.layout.WidgetResponse
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.painter.ItemSpriteDescriptor
import com.shatteredpixel.shatteredpixeldungeon.tcpd.gui.painter.TextureDescriptor
import com.watabou.noosa.Image

class UiItemSprite {
    fun show(
        ui: Ui,
        descriptor: ItemSpriteDescriptor,
        allocatedSize: Vec2?,
    ): WidgetResponse<Image> {
        val top = ui.top()
        val id = top.nextAutoId()
        val space = top.layout.nextAvailableSpace(top.style())
        val img = top.painter().drawItemSprite(id, space.min, descriptor)
        val originalSize = Vec2(img.width.toInt(), img.height.toInt())
        val imageSize = allocatedSize ?: originalSize
        val allocated = top.allocateSize(imageSize)

        val res =
            if (allocated.size() != imageSize || imageSize != originalSize) {
                val centered = allocated.centerInside(originalSize)
                img.x = centered.min.x.toFloat()
                img.y = centered.min.y.toFloat()
                PixelScene.align(img)

                UiResponse(centered, id)
            } else {
                img.x = allocated.min.x.toFloat()
                img.y = allocated.min.y.toFloat()
                UiResponse(allocated, id)
            }

        return WidgetResponse(img, res)
    }
}

fun Ui.itemSprite(
    item: ItemSpriteDescriptor,
    allocatedSize: Vec2? = null,
): WidgetResponse<Image> = UiItemSprite().show(this, item, allocatedSize)
