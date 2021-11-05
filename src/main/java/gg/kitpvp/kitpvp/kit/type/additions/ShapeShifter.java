package gg.kitpvp.kitpvp.kit.type.additions;

/*public class ShapeShifter extends Kit {

    {

        this.setDisabled(true);
    }

    private final Material[] blocks = {
            Material.COBBLESTONE, Material.DIRT, Material.OBSIDIAN,
            Material.WOOD
    };

    @Getter private static final List<ShapeShifterPlayer> shapeShifterPlayers = new ArrayList<>();

    @Override
    public Material getIcon() {
        return Material.STICK;
    }

    @Override
    public int getCost() {
        return 6500;
    }

    @Override
    public void onSelect(Player player) {
        player.setMetadata("requireLand", new FixedMetadataValue(KitsPlugin.getInstance(), true));
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Right-click the stick",
                "on a selected block",
                "to disguise as the block",
                "and hide for 10 seconds.");
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (item != null && item.getType() == Material.STICK && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().contains(ChatColor.GOLD + "Shape Shift" + ChatColor.GRAY + " (Right Click)")) {
                boolean inSpawn = RegionUtil.inSpawn(player);
                if (inSpawn) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }

                // We have this check in order to prevent people glitching back into Spawn in mid air - C0an.
                if(player.hasMetadata("requireLand")) {
                    player.sendMessage(ChatColor.RED + "You must land on the ground once you leave Spawn to use this!");
                    return;
                }

                if (Timer.hasTimer(player, "Shape Shift")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Shape Shift"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                // This is where we setup the disguising.
                disguise(player, Material.DIRT);
                player.sendMessage(ChatColor.YELLOW + "You are now disguised as \"" + ChatColor.LIGHT_PURPLE + "Dirt" + ChatColor.YELLOW + "\".");
                Bukkit.getScheduler().runTaskLater(KitsPlugin.getInstance(), () -> {
                    undisguise(player);
                    player.sendMessage(ChatColor.YELLOW + "You are no longer disguised...");
                }, 10 * 20);

                Timer.addTimer(player.getUniqueId(), "Shape Shift", TimeUnit.SECONDS.toMillis(30), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Shape Shift", 30L, TimeUnit.SECONDS, Material.STICK));
                XPBarTimer.runXpBar(player, 30);
            }
        }
    }


    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.LEATHER_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.CHAINMAIL_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.LEATHER_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.IRON_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build());
    }

    @Override
    public Items getItems() {
        return new Items(ItemBuilder.of(Material.IRON_SWORD).build(),
                ItemBuilder.of(Material.STICK).name(ChatColor.GOLD + "Shape Shift" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.GREEN + "Disguise as a random block").build());
    }

    @Override
    public int getId() {
        return 69;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    public boolean isDisguised(Player player) {
        return getShifter(player) != null;
    }

    public void disguise(Player player, Material material) {
        getShapeShifterPlayers().add(new ShapeShifterPlayer(player.getUniqueId(), material, (byte)0));
        for (Player otherPlayer : Bukkit.getOnlinePlayers()) otherPlayer.hidePlayer(player);
    }

    public void undisguise(Player player) {
        if(!isDisguised(player)) return;
        ShapeShifterPlayer shapeShifterPlayer = getShifter(player);

        if(shapeShifterPlayer != null) {
            if (shapeShifterPlayer.getLastBlock() != null) {
                Block block = shapeShifterPlayer.getLastBlock();
                for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
                    otherPlayer.sendBlockChange(block.getLocation(), block.getType(), block.getData());
                    otherPlayer.showPlayer(player);
                }
            }

            shapeShifterPlayers.remove(shapeShifterPlayer);
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        getOnlineShifters().forEach(hider -> event.getPlayer().hidePlayer(hider));
    }



    public ShapeShifterPlayer getShifter(Player player) {
        return getShapeShifterPlayers().stream().filter(shapeShifterPlayer -> shapeShifterPlayer.getUuid().equals(player.getUniqueId())).findFirst().orElse(null);
    }

    public List<Player> getOnlineShifters() {
        return getShapeShifterPlayers().stream().map(shapeShifterPlayer -> Bukkit.getPlayer(shapeShifterPlayer.getUuid())).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private static class ShapeShifterRunnable implements Runnable {

        @Override
        public void run() {
            getShapeShifterPlayers().forEach(shapeShifterPlayer -> {
                Player player = Bukkit.getPlayer(shapeShifterPlayer.getUuid());
                if(player == null) {
                    getShapeShifterPlayers().remove(shapeShifterPlayer);
                    return;
                }

                if(shapeShifterPlayer.getLastBlock() == null) {
                    for (final Player otherPlayer : Bukkit.getOnlinePlayers()) {
                        if (!otherPlayer.equals(player)) {
                            otherPlayer.sendBlockChange(player.getLocation(), shapeShifterPlayer.getMaterial(), shapeShifterPlayer.getBlockData());
                        }
                    }
                    shapeShifterPlayer.setLastBlock(player.getLocation().getBlock());
                    return;
                }

                Block knownBlock = shapeShifterPlayer.getLastBlock();
                if(knownBlock == null) return;
                for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
                    if(otherPlayer.equals(player)) return;
                    // Update Distance
                    if (player.getLocation().distanceSquared(otherPlayer.getLocation()) < 140) {
                        otherPlayer.sendBlockChange(player.getLocation(), shapeShifterPlayer.getMaterial(), shapeShifterPlayer.getBlockData());
                    }
                }
                shapeShifterPlayer.setLastBlock(knownBlock);
            });

        }
    }

    static {
        Bukkit.getScheduler().runTaskTimer(KitsPlugin.getInstance(), new ShapeShifterRunnable(), 0, 5);
    }

}*/
