package com.shatteredpixel.shatteredpixeldungeon.tcpd.utils

fun <T> MutableList<T?>.compactNotNull() {
    var shift = 0
    for (i in indices) {
        if (this[i] == null) {
            shift++
        } else {
            this[i - shift] = this[i]
        }
    }

    repeat(shift) {
        removeAt(size - 1)
    }
}

inline fun <T> MutableList<T>.mapInPlace(crossinline cb: (T) -> T) {
    for (i in indices) {
        this[i] = cb(this[i])
    }
}

inline fun <T> MutableList<T>.filterMapInPlace(crossinline cb: (T) -> T?) {
    var shift = 0
    for (i in indices) {
        val value = cb(this[i])
        if (value == null) {
            shift++
            continue
        }
        if (shift <= i) {
            this[i - shift] = value
        }
    }

    if (shift >= size) {
        clear()
        return
    }

    repeat(shift) {
        removeAt(size - 1)
    }
}

inline fun <T> MutableList<T>.filterInPlace(crossinline cb: (T) -> Boolean) {
    var shift = 0
    for (i in indices) {
        val value = this[i]
        if (!cb(value)) {
            shift++
            continue
        }
        if (shift <= i) {
            this[i - shift] = value
        }
    }

    if (shift >= size) {
        clear()
        return
    }

    repeat(shift) {
        removeAt(size - 1)
    }
}
