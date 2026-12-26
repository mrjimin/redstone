package io.github.mrjimin.redstone.paper.item

/** An action of items.yml, such as `heal: 4`. Add `@ItemAction("heal")`. */
fun interface RedstoneItemAction {
    fun run(use: ItemUse, argument: String)
}
