package net.Mirik9724.ShulkerPro

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.block.ShulkerBox
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.BlockStateMeta
import org.bukkit.plugin.java.JavaPlugin
import java.util.*

class ShulkerOpen(private var pluginInstance: JavaPlugin) : Listener {
    private val openedShulkers: MutableMap<UUID, OpenedShulker> = java.util.concurrent.ConcurrentHashMap()

    @EventHandler
    fun onPlayerInteract(event: PlayerInteractEvent) {
        if (event.useItemInHand() == org.bukkit.event.Event.Result.DENY) return
        val player = event.player
        if (openedShulkers.containsKey(player.uniqueId)) return
        val item = event.item ?: return

        if (!player.isSneaking) return
        if (event.action != Action.RIGHT_CLICK_BLOCK && event.action != Action.RIGHT_CLICK_AIR) return

        val meta = item.itemMeta as? BlockStateMeta ?: return
        val shulkerState = meta.blockState as? ShulkerBox ?: return

        if (event.action == Action.RIGHT_CLICK_BLOCK) {
            val clicked = event.clickedBlock ?: return
            val target = clicked.getRelative(event.blockFace)

            if (!target.type.isSolid) return
        }

        event.isCancelled = true

        val title = if (meta.hasDisplayName()) {
            meta.displayName
        } else {
            item.type.name.lowercase()
                .replace('_', ' ')
                .replaceFirstChar { it.uppercase() }
        }

        val size = shulkerState.inventory.size
        val inv = Bukkit.createInventory(null, size, title)
        inv.contents = shulkerState.inventory.contents

        val offHand = event.hand == org.bukkit.inventory.EquipmentSlot.OFF_HAND
        val slot = if (offHand) -1 else player.inventory.heldItemSlot

        openedShulkers[player.uniqueId] = OpenedShulker(
            original = item.clone(),
            offHand = offHand,
            slot = slot,
            inventory = inv
        )


        player.openInventory(inv)
    }

    fun isShulker(item: ItemStack?): Boolean {
        if (item == null) return false
        return when (item.type) {
            Material.SHULKER_BOX,
            Material.WHITE_SHULKER_BOX,
            Material.ORANGE_SHULKER_BOX,
            Material.MAGENTA_SHULKER_BOX,
            Material.LIGHT_BLUE_SHULKER_BOX,
            Material.YELLOW_SHULKER_BOX,
            Material.LIME_SHULKER_BOX,
            Material.PINK_SHULKER_BOX,
            Material.GRAY_SHULKER_BOX,
            Material.LIGHT_GRAY_SHULKER_BOX,
            Material.CYAN_SHULKER_BOX,
            Material.PURPLE_SHULKER_BOX,
            Material.BLUE_SHULKER_BOX,
            Material.BROWN_SHULKER_BOX,
            Material.GREEN_SHULKER_BOX,
            Material.RED_SHULKER_BOX,
            Material.BLACK_SHULKER_BOX -> true
            else -> false
        }
    }

    @EventHandler
    fun onInventoryClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return
        val opened = openedShulkers[player.uniqueId] ?: return

        val topInv = event.view.topInventory
        val clickedInv = event.clickedInventory
        val cursor = event.cursor
        val current = event.currentItem

        // Намертво блокируем слот, из которого открыт шалкер (даже если в инвентаре есть дубликаты)
        if (clickedInv == player.inventory) {
            if (!opened.offHand && event.slot == opened.slot) {
                event.isCancelled = true
                return
            }
            if (opened.offHand && event.slot == 40) {
                event.isCancelled = true
                return
            }
        }
        if (event.click == ClickType.NUMBER_KEY && !opened.offHand && event.hotbarButton == opened.slot) {
            event.isCancelled = true
            return
        }
        if (event.click == ClickType.SWAP_OFFHAND && opened.offHand) {
            event.isCancelled = true
            return
        }
        if (cursor?.isSimilar(opened.original) == true || current?.isSimilar(opened.original) == true) {
            event.isCancelled = true
            return
        }

        // Защита от вложенных шалкеров
        if (conf["shulkerInShulker"]?.toBoolean() != true) {
            if (clickedInv == topInv && isShulker(cursor)) {
                event.isCancelled = true
                return
            }
            if (clickedInv != topInv && event.isShiftClick && isShulker(current)) {
                event.isCancelled = true
                return
            }
            if (event.click == ClickType.NUMBER_KEY && clickedInv == topInv && event.hotbarButton in 0..8) {
                val hotbarItem = player.inventory.getItem(event.hotbarButton)
                if (isShulker(hotbarItem)) {
                    event.isCancelled = true
                    return
                }
            }
            if (event.click == ClickType.SWAP_OFFHAND && clickedInv == topInv) {
                if (isShulker(player.inventory.itemInOffHand)) {
                    event.isCancelled = true
                    return
                }
            }
        }
    }

//    @EventHandler
//    fun onInventoryClick(event: InventoryClickEvent) {
//        val player = event.whoClicked as? Player ?: return
//        val opened = openedShulkers[player.uniqueId] ?: return
//
//        val cursor = event.cursor
//        val current = event.currentItem
//
//        if ((cursor?.isSimilar(opened.original) == true) || (current?.isSimilar(opened.original) == true)) {
//            event.isCancelled = true
//            return
//        }
//
//
//        if (conf["shulkerInShulker"] == "true") {
//        }
//        else{
//            val clickedInv = event.clickedInventory ?: return
//            val topInv = event.view.topInventory
//
//            if (clickedInv == topInv) {
//                if (isShulker(cursor)) {
//                    event.isCancelled = true
//                    return
//                }
//            }
//
//            if (clickedInv != topInv && event.isShiftClick) {
//                if (isShulker(current)) {
//                    event.isCancelled = true
//                    return
//                }
//            }
//
//            if (event.click == ClickType.NUMBER_KEY && clickedInv == topInv) {
//                val hotbarItem = player.inventory.getItem(event.hotbarButton)
//                if (isShulker(hotbarItem)) {
//                    event.isCancelled = true
//                    return
//                }
//            }
//        }
//    }

//    @EventHandler
//    fun onInventoryClose(event: InventoryCloseEvent) {
//        val player = event.player as? Player ?: return
//
//        val openedShulker = openedShulkers.remove(player.uniqueId) ?: return
//
//        val inventoryContents = player.inventory.contents
//        val shulkerItem = inventoryContents.find { it != null && it.isSimilar(openedShulker.original) }
//
//        if (shulkerItem == null) {
////            player.sendMessage("§cОшибка: Шалкер не найден в инвентаре. Изменения не сохранены!")
//            return
//        }
//
//        val meta = shulkerItem.itemMeta as? BlockStateMeta ?: return
//        val shulkerState = meta.blockState as? ShulkerBox ?: return
//
//        shulkerState.inventory.contents = event.inventory.contents
//        meta.blockState = shulkerState
//        shulkerItem.itemMeta = meta
//    }

    @EventHandler
    fun onInventoryClose(event: InventoryCloseEvent) {
        val player = event.player as? Player ?: return
        val openedShulker = openedShulkers[player.uniqueId] ?: return

        if (event.inventory != openedShulker.inventory) return
        openedShulkers.remove(player.uniqueId)
        saveContents(player, openedShulker)
    }

    private fun saveContents(player: Player, openedShulker: OpenedShulker) {
        val shulkerItem = if (openedShulker.offHand) {
            player.inventory.itemInOffHand
        } else {
            player.inventory.getItem(openedShulker.slot)
        }

        if (shulkerItem == null || !shulkerItem.isSimilar(openedShulker.original)) return

        val meta = shulkerItem.itemMeta as? BlockStateMeta ?: return
        val shulkerState = meta.blockState as? ShulkerBox ?: return

        shulkerState.inventory.contents = openedShulker.inventory.contents.map { it?.clone() }.toTypedArray()
        meta.blockState = shulkerState
        shulkerItem.itemMeta = meta
    }

    fun clearOpenedShulkers() {
        for (uuid in openedShulkers.keys.toList()) {
            val openedShulker = openedShulkers.remove(uuid) ?: continue
            val player = Bukkit.getPlayer(uuid) ?: continue
            if (player.openInventory.topInventory != openedShulker.inventory) continue

            // В onDisable Bukkit уже не вызывает наш обработчик InventoryCloseEvent.
            saveContents(player, openedShulker)
            player.closeInventory()
        }
    }

    @EventHandler
    fun onInventoryDrag(event: org.bukkit.event.inventory.InventoryDragEvent) {
        val player = event.whoClicked as? Player ?: return
        val opened = openedShulkers[player.uniqueId] ?: return

        if (event.oldCursor.isSimilar(opened.original)) {
            event.isCancelled = true
            return
        }

        if (conf["shulkerInShulker"]?.toBoolean() != true && isShulker(event.oldCursor)) {
            val topSize = event.view.topInventory.size
            if (event.rawSlots.any { it < topSize }) {
                event.isCancelled = true
            }
        }
    }

    @EventHandler
    fun onItemDrop(event: org.bukkit.event.player.PlayerDropItemEvent) {
        val opened = openedShulkers[event.player.uniqueId] ?: return
        if (event.itemDrop.itemStack.isSimilar(opened.original)) {
            event.isCancelled = true
        }
    }

    private data class OpenedShulker(
        val original: ItemStack,      // клон предмета на момент открытия
        val offHand: Boolean,         // открыт из offhand?
        val slot: Int,                // слот в инвентаре (или -1 для offhand)
        val inventory: org.bukkit.inventory.Inventory  // ссылка на открытый GUI
    )
}
