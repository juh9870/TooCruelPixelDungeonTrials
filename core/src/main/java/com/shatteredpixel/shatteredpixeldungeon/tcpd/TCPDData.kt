package com.shatteredpixel.shatteredpixeldungeon.tcpd

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages
import com.shatteredpixel.shatteredpixeldungeon.tcpd.items.Currencies
import com.watabou.utils.Bundlable
import com.watabou.utils.Bundle

class TCPDData(
    trial: Trial,
) : Bundlable {
    var modifiers: Modifiers
    var trial: Trial? = null

    var currencies: Currencies = Currencies()

    constructor() : this(Trial.CUSTOM)

    init {
        this.modifiers = trial.getModifiers() ?: throw IllegalArgumentException("Invalid trial")
        if (!trial.isCustom()) this.trial = trial
    }

    fun asInfoData(): TCPDGameInfoData =
        TCPDGameInfoData().also {
            it.modifiers = modifiers
            it.trials = trial
            it.currencies = currencies
        }

    fun restoreFromInfoData(data: TCPDGameInfoData) {
        modifiers = data.modifiers
        trial = data.trials
    }

    fun isChallenged(): Boolean = modifiers.isChallenged()

    override fun restoreFromBundle(bundle: Bundle) {
        modifiers = bundle.get(MODIFIERS) as Modifiers
        if (bundle.contains(TRIAL)) {
            trial = bundle.get(TRIAL) as Trial
        }
        if (bundle.contains(CURRENCIES)) {
            currencies = bundle.get(CURRENCIES) as Currencies
        }
    }

    override fun storeInBundle(bundle: Bundle) {
        bundle.put(MODIFIERS, modifiers)
        trial?.let { bundle.put(TRIAL, it) }
        bundle.put(CURRENCIES, currencies)
    }

    companion object {
        const val MODIFIERS = "modifiers"
        const val TRIAL = "trial"
        const val CURRENCIES = "currencies"
    }
}

class TCPDGameInfoData : Bundlable {
    lateinit var modifiers: Modifiers
    var trials: Trial? = null

    var currencies: Currencies = Currencies()

    fun modifiersBtnString(): String = trials?.name ?: Messages.get(Trials::class.java, "custom")

    fun isChallenged(): Boolean = modifiers.isChallenged()

    override fun restoreFromBundle(bundle: Bundle) {
        modifiers = bundle.get(MODIFIERS) as Modifiers
        if (bundle.contains(TRIAL)) {
            trials = bundle.get(TRIAL) as Trial
        }
        if (bundle.contains(CURRENCIES)) {
            currencies = bundle.get(CURRENCIES) as Currencies
        }
    }

    override fun storeInBundle(bundle: Bundle) {
        bundle.put(MODIFIERS, modifiers)
        trials?.let { bundle.put(TRIAL, it) }
        bundle.put(CURRENCIES, currencies)
    }

    companion object {
        const val MODIFIERS = "modifiers"
        const val TRIAL = "trial"
        const val CURRENCIES = "currencies"
    }
}
