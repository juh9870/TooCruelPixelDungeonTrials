package com.shatteredpixel.shatteredpixeldungeon.tcpd.actors.buffs

import com.shatteredpixel.shatteredpixeldungeon.Assets
import com.shatteredpixel.shatteredpixeldungeon.Dungeon
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog
import com.watabou.noosa.Image
import com.watabou.noosa.audio.Sample
import com.watabou.utils.Bundle
import kotlin.math.max

class TemporalWound :
    FlavourBuff(),
    Buff.DOTbuff,
    Hero.Doom {
    init {
        type = buffType.NEGATIVE
    }

    var damage: Int = 0

    fun setAndDelay(damage: Int) {
        this.damage = max(damage, this.damage)
        if (target != null) target.needsIncomingDOTUpdate = true
        postpone(DELAY)
    }

    override fun act(): Boolean {
        target.damage(this.damage, this)
        if (Dungeon.level.heroFOV[target.pos]) {
            Sample.INSTANCE.play(Assets.Sounds.LIGHTNING)
        }
        return super.act()
    }

    override fun totalIncomingDMG(): Int = this.damage

    override fun icon(): Int = BuffIndicator.PREPARATION

    public override fun tintIcon(icon: Image) {
        icon.hardlight(DAMAGE_COLOR)
    }

    override fun iconFadePercent(): Float = max(0f, (DELAY - visualcooldown()) / DELAY)

    override fun iconTextDisplay(): String = damage.toString()

    override fun desc(): String? = Messages.get(this, "desc", damage, dispTurns())

    override fun detach() {
        target.needsIncomingDOTUpdate = true
        super.detach()
    }

    override fun onDeath() {
        Dungeon.fail(javaClass)
        GLog.n(Messages.get(this, "ondeath"))
    }

    override fun storeInBundle(bundle: Bundle) {
        super.storeInBundle(bundle)
        bundle.put(DAMAGE, damage)
    }

    override fun restoreFromBundle(bundle: Bundle) {
        super.restoreFromBundle(bundle)
        damage = bundle.getInt(DAMAGE)
    }

    companion object {
        private const val DELAY = 5f
        private const val DAMAGE = "damage"
        private val DAMAGE_COLOR = 0x79e3d2
    }
}
