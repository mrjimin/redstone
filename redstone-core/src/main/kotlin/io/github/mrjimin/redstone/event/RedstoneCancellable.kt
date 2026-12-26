package io.github.mrjimin.redstone.event

/** An event whose listeners can stop what is about to happen. */
interface RedstoneCancellable {
    var isCancelled: Boolean
}
