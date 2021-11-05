package gg.kitpvp.kitpvp.kit.type.additions;

//disabled cause snail kit can be abused with this
/*public class Tank extends Kit {

    @Override
    public Material getIcon() {
        return Material.DIAMOND_CHESTPLATE;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Strength in hand with only armour",
                "weighing you down",
                "Gaining 2 extra hearts per kill!");
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.IRON_HELMET).build(),
                ItemBuilder.of(Material.DIAMOND_CHESTPLATE).build(),
                ItemBuilder.of(Material.DIAMOND_LEGGINGS).build(),
                ItemBuilder.of(Material.DIAMOND_BOOTS).build());
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SLOW, Integer.MAX_VALUE, 0)
        };
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build()
        );
    }

    @Override
    public int getCost() {
        return 4500;
    }

    @Override
    public void onSelect(Player player) {
//        player.setMaxHealth(20 * 4); // was for testing purposes
    }

    @Override
    public int getId() {
        return 13;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if(this.hasEquipped(event.getEntity())) {
            event.getEntity().setMaxHealth(20);
        }

        if(event.getEntity().getKiller() != null && this.hasEquipped(event.getEntity().getKiller())) {
            event.getEntity().getKiller().setHealth(Math.min(event.getEntity().getKiller().getMaxHealth(), event.getEntity().getKiller().getHealth() + 4));
        }
    }

    @EventHandler
    public void onEntityHealth(EntityRegainHealthEvent event) {
        if(event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();

            if(this.hasEquipped(player) && RegionUtil.inSpawn(player)) {
                event.setCancelled(true);
            }
        }
    }
}*/