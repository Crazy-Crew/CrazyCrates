package com.badbones69.crazycrates.paper.api.objects;

import com.badbones69.crazycrates.paper.api.CrazyCratesPaper;
import com.badbones69.crazycrates.paper.api.PrizeManager;
import com.badbones69.crazycrates.paper.api.objects.buttons.Button;
import com.badbones69.crazycrates.paper.api.objects.crates.CrateButton;
import com.badbones69.crazycrates.paper.managers.ButtonManager;
import com.badbones69.crazycrates.paper.tasks.menus.CratePreviewMenu;
import com.badbones69.crazycrates.paper.tasks.menus.CrateTierMenu;
import com.badbones69.crazycrates.paper.api.objects.crates.CrateHologram;
import com.badbones69.crazycrates.paper.api.enums.other.keys.ItemKeys;
import com.badbones69.crazycrates.paper.managers.BukkitUserManager;
import com.badbones69.crazycrates.paper.tasks.crates.CrateManager;
import com.badbones69.crazycrates.paper.tasks.crates.effects.SoundEffect;
import com.badbones69.crazycrates.paper.utils.ItemUtil;
import com.ryderbelserion.fusion.files.interfaces.ICustomFile;
import com.ryderbelserion.fusion.kyori.utils.AdvUtils;
import com.ryderbelserion.fusion.paper.builders.items.ItemBuilder;
import com.ryderbelserion.fusion.paper.files.PaperFileManager;
import com.ryderbelserion.fusion.paper.files.types.PaperCustomFile;
import com.ryderbelserion.fusion.paper.utils.ColorUtils;
import com.ryderbelserion.fusion.paper.utils.ItemUtils;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;
import org.bukkit.configuration.ConfigurationSection;
import us.crazycrew.crazycrates.api.config.impl.ConfigManager;
import us.crazycrew.crazycrates.api.config.impl.types.config.crate.CrateKeys;
import us.crazycrew.crazycrates.api.config.properties.PropertyManager;
import us.crazycrew.crazycrates.api.enums.types.CrateType;
import com.badbones69.crazycrates.paper.CrazyCrates;
import com.badbones69.crazycrates.paper.tasks.crates.other.CosmicCrateManager;
import com.badbones69.crazycrates.paper.tasks.crates.other.AbstractCrateManager;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import com.badbones69.crazycrates.paper.utils.MiscUtils;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class Crate {

    private final CrazyCrates plugin = CrazyCrates.getPlugin();

    private final CrazyCratesPaper platform = this.plugin.getPlatform();

    private final ConfigManager configManager = this.platform.getConfigManager();

    private final PropertyManager pluginConfig = this.configManager.getConfig();

    private final ButtonManager buttonManager = this.platform.getButtonManager();

    private final CrateManager crateManager = this.platform.getCrateManager();

    private final BukkitUserManager userManager = this.platform.getUserManager();

    private ItemBuilder previewTierBorderItem;
    private ItemBuilder borderItem;
    private ItemBuilder keyBuilder;

    private AbstractCrateManager manager;
    private final String fileName;
    private final String name;
    private String keyName;
    private int maxSlots;
    private String previewName;
    private boolean previewToggle;
    private boolean borderToggle;
    private boolean airToggle;

    private boolean previewTierToggle;
    private boolean previewTierBorderToggle;
    private int previewTierCrateRows;

    private Color color;
    private Particle particle;

    private final CrateType crateType;
    private ConfigurationSection section;
    private List<Prize> prizes;
    private String crateName;
    private boolean giveNewPlayerKeys;
    private int newPlayerKeys;
    private int rows;

    private List<Tier> tiers;
    private CrateHologram hologram;

    private int maxMassOpen;
    private int requiredKeys;

    private boolean cyclePrize;

    private boolean cyclePersistRestart;
    private boolean cyclePermissionToggle;
    private int cyclePermissionCap;

    private List<String> prizeMessage = new ArrayList<>();

    private List<String> prizeCommands = new ArrayList<>();

    private final Map<String, CrateButton> buttons = new HashMap<>();

    private boolean glassBorderToggle = true;

    private boolean isAnimationBorderRandom = true;
    private List<ItemBuilder> animationBorderItems = new ArrayList<>();

    private boolean broadcastToggle = false;
    private List<String> broadcastMessages = new ArrayList<>();
    private String broadcastPermission = "";

    private boolean isTrackingOpening = true;

    private double sum = 0;
    private double tierSum = 0;

    private String animationName;

    private boolean isKnockBackEnabled;

    private final List<String> disabledWorlds = new ArrayList<>();

    private int quadCrateTimer = -1;

    private String cycleFinishedMaterial = "";
    private String cycleRollingMaterial = "";

    private boolean playSound = true;
    private String sound = "entity.villager.no";

    /**
     * @param name The name of the crate.
     * @param crateType The crate type of the crate.
     * @param key The key as an item stack.
     * @param prizes The prizes that can be won.
     * @param section The crate section.
     */
    public Crate(@NotNull final String name,
                 @NotNull final String previewName,
                 @NotNull final CrateType crateType,
                 @NotNull final ItemBuilder key,
                 @NotNull final String keyName,
                 @NotNull final List<Prize> prizes,
                 @NotNull final ConfigurationSection section,
                 final int newPlayerKeys,
                 @NotNull final List<Tier> tiers,
                 final int maxMassOpen,
                 final int requiredKeys,
                 @NotNull final List<String> prizeMessage,
                 @NotNull final List<String> prizeCommands,
                 @NotNull final CrateHologram hologram
    ) {
        this.name = name.replaceAll(".yml", "");
        this.keyBuilder = key.withDisplayName(keyName).setPersistentString(ItemKeys.crate_key.getNamespacedKey(), this.name);
        this.keyName = keyName;

        this.section = section;
        this.fileName = name;
        this.tiers = tiers;
        this.maxMassOpen = maxMassOpen;
        this.requiredKeys = requiredKeys;
        this.prizeMessage = prizeMessage;
        this.prizeCommands = prizeCommands;

        this.glassBorderToggle = this.section.contains("Settings.Border.Glass-Border.Toggle") ?
                this.section.getBoolean("Settings.Border.Glass-Border.Toggle", this.glassBorderToggle) :
                this.section.getBoolean("Animation.Glass-Frame.Toggle", this.glassBorderToggle);

        final ConfigurationSection animationSection = this.section.contains("Animation") ? this.section.getConfigurationSection("Animation") : this.section.createSection("Animation");

        ConfigurationSection itemsSection = null;

        if (animationSection != null) {
            this.animationName = animationSection.getString("Name", "Rolling your prize...");

            final ConfigurationSection frameSection = animationSection.contains("Glass-Frame") ? animationSection.getConfigurationSection("Glass-Frame") : animationSection.createSection("Glass-Frame");

            if (frameSection != null) {
                if (this.glassBorderToggle) {
                    final ConfigurationSection randomSection = frameSection.contains("Random") ? frameSection.getConfigurationSection("Random") : frameSection.createSection("Random");

                    if (randomSection != null) {
                        this.isAnimationBorderRandom = randomSection.getBoolean("Toggle", this.isAnimationBorderRandom);

                        if (this.isAnimationBorderRandom) {
                            itemsSection = randomSection.getConfigurationSection("Items");
                        }
                    }
                } else {
                    itemsSection = frameSection.getConfigurationSection("Items"); // if glass border is off, we grab the static items.
                }
            }
        }

        if (itemsSection != null) {
            this.animationBorderItems = ItemUtil.convertConfigurationSection(itemsSection);
        }

        final ConfigurationSection buttons = this.section.getConfigurationSection("buttons");

        if (buttons != null) {
            for (final String buttonKey : buttons.getKeys(false)) {
                final ConfigurationSection node = buttons.getConfigurationSection(buttonKey);

                if (node == null) continue;

                final String id = node.getString("key", "");

                if (id.isBlank()) continue;

                final List<Integer> slots = new ArrayList<>();

                if (node.isList("slot")) {
                    slots.addAll(node.getIntegerList("slot"));
                } else {
                    slots.add(node.getInt("slot", -1));
                }

                final Optional<Button> index = this.buttonManager.getButton(id);

                if (index.isEmpty()) continue;

                this.buttons.put(buttonKey, new CrateButton(index.get(), slots));
            }
        }

        this.broadcastToggle = this.section.getBoolean("Settings.Broadcast.Toggle", false);
        this.broadcastMessages = this.section.getStringList("Settings.Broadcast.Messages");
        this.broadcastPermission = this.section.getString("Settings.Broadcast.Permission", "");

        this.cyclePrize = this.section.getBoolean("Settings.Rewards.Re-Roll-Spin", false);

        this.cyclePermissionToggle = this.section.getBoolean("Settings.Rewards.Permission.Toggle", false);
        this.cyclePersistRestart = this.section.getBoolean("Settings.Rewards.Permission.Persist", false);
        this.cyclePermissionCap = this.section.getInt("Settings.Rewards.Permission.Max-Cap", 20);

        this.isTrackingOpening = this.section.getBoolean("Settings.Tracking-Crate-Opening", false);

        for (int node = 1; node <= this.cyclePermissionCap; node++) {
            if (this.cyclePermissionToggle) {
                MiscUtils.registerPermission("crazycrates.respin." + this.name + "." + node, "Allows you to open the crate " + this.name + node + " amount of times.", false);
            } else {
                MiscUtils.unregisterPermission("crazycrates.respin." + this.name + "." + node);
            }
        }

        if (this.broadcastToggle && !this.broadcastPermission.isEmpty()) {
            MiscUtils.registerPermission(this.broadcastPermission, "Hides the broadcast message if a player has this permission", false);
        } else if (!this.broadcastToggle && !this.broadcastPermission.isEmpty()) {
            MiscUtils.unregisterPermission(this.broadcastPermission);
        }

        this.prizes = prizes;

        this.sum = this.prizes.stream().filter(prize -> prize.getWeight() > 0.0).mapToDouble(Prize::getWeight).sum();

        this.crateType = crateType;
        this.previewToggle = this.section.getBoolean("Preview.Toggle", false);
        this.borderToggle = this.section.getBoolean("Preview.Glass.Toggle", false);
        this.airToggle = this.section.getBoolean("Settings.Border.Glass-Border.Air", true);

        this.previewTierToggle = this.section.getBoolean("tier-preview.toggle", false);
        this.previewTierBorderToggle = this.section.getBoolean("tier-preview.glass.toggle", false);

        this.previewName = previewName;
        this.newPlayerKeys = newPlayerKeys;
        this.giveNewPlayerKeys = newPlayerKeys > 0;

        setPreviewRows(this.section.contains("Preview.ChestLines") ? this.section.getInt("Preview.ChestLines", 6) : this.section.getInt("Preview.Rows", 6));

        this.maxSlots = this.rows * 9;

        this.crateName = this.section.getString("Name", " ");

        this.animationName = this.section.getString("Animation.Name", this.crateName);

        @NotNull final String borderName = this.section.getString("Preview.Glass.Name", " ");

        this.borderItem = ItemBuilder.from(this.section.getString("Preview.Glass.Item", "gray_stained_glass_pane").toLowerCase())
                .hideComponents(this.section.getStringList("Preview.Glass.flags.components"))
                .withDisplayName(borderName);

        ItemUtil.addItemModel(this.borderItem, this.section.getString("Preview.Glass.Model.Namespace", ""), this.section.getString("Preview.Glass.Model.Id", ""));
        ItemUtil.addCustomModel(this.borderItem, this.section.getString("Preview.Glass.Custom-Model-Data", ""));

        this.previewTierBorderItem = ItemBuilder.from(this.section.getString("tier-preview.glass.item", "gray_stained_glass_pane").toLowerCase())
                .hideComponents(this.section.getStringList("tier-preview.glass.flags.components"))
                .withDisplayName(this.section.getString("tier-preview.glass.name", " "));

        ItemUtil.addItemModel(this.previewTierBorderItem, this.section.getString("tier-preview.glass.model.namespace", ""), this.section.getString("tier-preview.glass.model.id", ""));
        ItemUtil.addCustomModel(this.previewTierBorderItem, this.section.getString("tier-preview.glass.custom-model-data", ""));

        setTierPreviewRows(this.section.getInt("tier-preview.rows", 5));

        if (this.crateType == CrateType.quad_crate) {
            this.particle = ItemUtils.getParticleType(this.section.getString("particles.type", "dust"));

            this.color = ColorUtils.getColor(this.section.getString("particles.color", "235,64,52"));
        }

        final PropertyManager config = this.configManager.getConfig();

        this.isKnockBackEnabled = config.hasProperty(CrateKeys.is_knock_back_enabled) ? config.getProperty(CrateKeys.is_knock_back_enabled) : this.section.getBoolean("Settings.Knock-Back", true);

        this.disabledWorlds.addAll(config.hasProperty(CrateKeys.disabled_worlds) ? config.getProperty(CrateKeys.disabled_worlds) : this.section.getStringList("Settings.Disabled-Worlds"));

        this.playSound = config.hasProperty(CrateKeys.need_key_sound_toggle) ? config.getProperty(CrateKeys.need_key_sound_toggle) : this.section.getBoolean("Settings.Requirements.Key.Sound.Toggle", true);
        this.sound = config.hasProperty(CrateKeys.need_key_sound) ? config.getProperty(CrateKeys.need_key_sound) : this.section.getString("Settings.Requirements.Key.Sound.Name", "entity.villager.no");

        this.hologram = hologram;

        switch (this.crateType) {
            case cosmic -> {
                if (this.section != null) {
                    this.manager = new CosmicCrateManager(this.section);
                }

                this.tierSum = this.tiers.stream().filter(tier -> tier.getWeight() != -1).mapToDouble(Tier::getWeight).sum();
            }

            case quad_crate -> this.quadCrateTimer = config.hasProperty(CrateKeys.quad_crate_timer) ? config.getProperty(CrateKeys.quad_crate_timer) : this.section.getInt("Settings.Quad-Crate.Timer", 300);

            case csgo -> {
                this.cycleFinishedMaterial = config.hasProperty(CrateKeys.csgo_finished_material) ? config.getProperty(CrateKeys.csgo_finished_material) : this.section.getString("Settings.CSGO.Finished-Material", "iron_ingot");
                this.cycleRollingMaterial = config.hasProperty(CrateKeys.csgo_cycle_material) ? config.getProperty(CrateKeys.csgo_cycle_material) : this.section.getString("Settings.CSGO.Cycle-Material", "gold_ingot");
            }

            case casino -> this.tierSum = this.tiers.stream().filter(tier -> tier.getWeight() != -1).mapToDouble(Tier::getWeight).sum();
        }
    }

    public Crate(@NotNull final String name) {
        this.crateType = CrateType.menu;
        this.fileName = "";
        this.name = name;
    }

    public @NotNull String getAnimationName() {
        return this.animationName;
    }

    public @Nullable Color getColor() {
        return this.color;
    }

    public @Nullable Particle getParticle() {
        return this.particle;
    }

    public List<String> getDisabledWorlds() {
        return this.disabledWorlds;
    }

    public boolean isPlaySound() {
        return this.playSound;
    }

    public String getSound() {
        return this.sound;
    }

    public final String getCycleFinishedMaterial() {
        return this.cycleFinishedMaterial;
    }

    public final String getCycleRollingMaterial() {
        return this.cycleRollingMaterial;
    }

    public final int getQuadCrateTimer() {
        return this.quadCrateTimer;
    }

    public final boolean isKnockBackEnabled() {
        return this.isKnockBackEnabled;
    }

    /**
     * @return the key name.
     */
    public @NotNull String getKeyName() {
        return this.keyName;
    }

    /**
     * @return true or false if the border for the preview tier is toggled.
     */
    public final boolean isPreviewTierBorderToggle() {
        return this.previewTierBorderToggle;
    }

    /**
     * @return true or false if the border for the tier is toggled.
     */
    public final boolean isPreviewTierToggle() {
        return this.previewTierToggle;
    }

    /**
     * @return item for the preview border.
     */
    public @NotNull final ItemBuilder getPreviewTierBorderItem() {
        return this.previewTierBorderItem;
    }

    /**
     * Get the crate manager which contains all the settings for that crate type.
     */
    public @NotNull final AbstractCrateManager getManager() {
        return this.manager;
    }

    public final boolean isGlassBorderToggled() {
        return this.glassBorderToggle;
    }

    public List<ItemBuilder> getAnimationBorderItems() {
        return this.animationBorderItems;
    }

    public boolean isAnimationBorderRandom() {
        return this.isAnimationBorderRandom;
    }

    public final boolean isBroadcastToggled() {
        return this.broadcastToggle;
    }

    @Deprecated(forRemoval = true, since = "4.2.0")
    public final boolean isBroadcastToggle() {
        return isBroadcastToggled();
    }

    public @NotNull final String getBroadcastPermission() {
        return this.broadcastPermission;
    }

    public @NotNull final List<String> getBroadcastMessages() {
        return this.broadcastMessages;
    }

    /**
     * Set the preview lines for a Crate.
     *
     * @param amount the number of lines the preview has.
     */
    public void setPreviewRows(final int amount) {
        this.rows = this.borderToggle && amount < 3 ? 3 : Math.min(amount, 6);
    }

    /**
     * Set the preview lines for a Crate.
     *
     * @param amount the number of lines the preview has.
     */
    public void setTierPreviewRows(final int amount) {
        this.previewTierCrateRows = amount;
    }

    public final int getPreviewTierCrateRows() {
        return this.previewTierCrateRows;
    }

    /**
     * Get the number of rows the preview will show.
     *
     * @return the number of rows it is set to show.
     */
    public final int getPreviewRows() {
        return this.rows;
    }
    
    /**
     * Get the max number of slots in the preview.
     *
     * @return the max number of slots in the preview.
     */
    public final int getMaxSlots() {
        return this.maxSlots;
    }
    
    /**
     * Check to see if a player can win a prize from a crate.
     *
     * @param player the player you are checking.
     * @return true if they can win at least 1 prize and false if they can't win any.
     */
    public final boolean canWinPrizes(@NotNull final Player player) {
        return pickPrize(player) != null;
    }

    public @NotNull final List<String> getPrizeMessage() {
        return this.prizeMessage;
    }

    public @NotNull final List<String> getPrizeCommands() {
        return this.prizeCommands;
    }

    /**
     * Picks a random prize based on BlackList Permissions and the Chance System.
     *
     * @param player the player that will be winning the prize.
     * @return {@link Prize}
     */
    public @Nullable Prize pickPrize(@NotNull final Player player) {
        final List<Prize> prizes = new ArrayList<>();

        for (final Prize prize : getPrizes()) {
            if (validatePrize(player, prize)) continue;

            prizes.add(prize);
        }

        return getPrize(prizes);
    }

    /**
     * Picks a random prize based on BlackList Permissions and the Chance System. Only used in the Cosmic Crate and Casino Type since it is the only one with tiers.
     *
     * @param player The player that will be winning the prize.
     * @param tier The tier you wish the prize to be from.
     * @return the winning prize based on the crate's tiers.
     */
    public @Nullable final Prize pickPrize(@NotNull final Player player, @NotNull final Tier tier) {
        final List<Prize> prizes = new ArrayList<>();

        for (final Prize prize : getPrizes()) {
            if (validatePrize(player, prize)) continue;

            if (prize.getTiers().contains(tier)) prizes.add(prize);
        }

        return getPrize(prizes);
    }

    private boolean validatePrize(@NotNull Player player, Prize prize) { // if this is true at any point, we should continue the loop
        if (prize.getWeight() <= 0.0) return true;

        final int pulls = PrizeManager.getCurrentPulls(prize, this);

        if (pulls != 0) {
            if (pulls >= prize.getMaxPulls()) return true;
        }

        final boolean hasPermission = !player.isOp() && prize.hasPermission(player);

        if (hasPermission) {
            return prize.hasAlternativePrize();
        }

        return false;
    }

    /**
     * Checks the chances and returns usable prizes.
     *
     * @param origin The prizes to check
     * @return {@link Prize}
     */
    private @Nullable Prize getPrize(@NotNull final List<Prize> origin) {
        return getPrize(origin, ThreadLocalRandom.current().nextDouble());
    }

    @Nullable Prize getPrize(@NotNull final List<Prize> origin, final double roll) {
        final List<Prize> prizes = new ArrayList<>(origin.size());
        double totalWeight = 0.0;

        for (final Prize prize : origin) {
            final double weight = prize.getWeight();

            if (weight > 0.0 && Double.isFinite(weight)) {
                prizes.add(prize);
                totalWeight += weight;
            }
        }

        if (prizes.isEmpty() || totalWeight <= 0.0 || !Double.isFinite(totalWeight)) return null;

        int index = 0;

        for (double value = roll * totalWeight; index < prizes.size() - 1; index++) {
            final double weight = prizes.get(index).getWeight();

            value -= weight;

            if (value <= 0.0) break;
        }

        return prizes.get(index);
    }

    /**
     * Gets the chance of the prize.
     *
     * @param weight the weight out of the sum
     * @return the chance
     */
    public double getChance(final double weight) {
        if (this.sum <= 0.0 || weight <= 0.0) return 0.0;

        return (weight / this.sum) * 100D;
    }

    /**
     * Gets the chance of the tier.
     *
     * @param weight the weight out of the sum
     * @return the chance
     */
    public double getTierChance(final double weight) {
        if (this.tierSum <= 0.0 || weight <= 0.0) return 0.0;

        return (weight / this.tierSum) * 100D;
    }

    /**
     * Overrides the current prize pool.
     *
     * @param prizes list of prizes
     */
    public void setPrize(@NotNull final List<Prize> prizes) {
        // Purge everything for this crate.
        purge();

        // Add new prizes.
        this.prizes.addAll(prizes.stream().filter(prize -> prize.getWeight() > 0.0).toList());

        this.sum = this.prizes.stream().mapToDouble(Prize::getWeight).sum();
    }

    /**
     * Purge prizes/previews
     */
    public void purge() {
        this.prizes.clear();
        this.sum = 0;
    }

    public final boolean isCyclePermissionToggle() {
        return this.cyclePermissionToggle;
    }

    public final int getCyclePermissionCap() {
        return this.cyclePermissionCap;
    }

    /**
     * @return name file name.
     */
    public @NotNull final String getFileName() {
        return this.name;
    }
    
    /**
     * @return the name of the crate's preview page.
     */
    public @NotNull final String getPreviewName() {
        return this.previewName;
    }
    
    /**
     * Get if the preview is toggled on.
     *
     * @return true if the preview is on and false if not.
     */
    public final boolean isPreviewEnabled() {
        return this.previewToggle;
    }
    
    /**
     * Get if the preview has an item border.
     *
     * @return true if it does and false if not.
     */
    public final boolean isBorderToggle() {
        return this.borderToggle;
    }

    public boolean isAirEnabled() {
        return this.airToggle;
    }

    /**
     * Get the item that shows as the preview border if enabled.
     *
     * @return the ItemBuilder for the border item.
     */
    public @NotNull final ItemBuilder getBorderItem() {
        return this.borderItem;
    }
    
    /**
     * Get the name of the inventory the crate will have.
     *
     * @return the name of the inventory for GUI based crate types.
     */
    public @NotNull final String getCrateName() {
        return this.crateName;
    }
    
    /**
     * Gets the inventory of prizes for the crate.
     *
     * @return the preview as an Inventory object.
     */
    public final CratePreviewMenu getPreview(@NotNull final Player player) {
        return getPreview(player, null);
    }
    
    /**
     * Gets the inventory of prizes for the crate.
     *
     * @return the preview as an Inventory object.
     */
    public final CratePreviewMenu getPreview(@NotNull final Player player, @Nullable final Tier tier) {
        return new CratePreviewMenu(player, this, tier);
    }

    /**
     * Gets the inventory of prizes for the crate.
     *
     * @return the tier preview as an Inventory object.
     */
    public final CrateTierMenu getTierPreview(@NotNull final Player player) {
        return new CrateTierMenu(player, this);
    }
    
    /**
     * @return the crate type of the crate.
     */
    public @NotNull final CrateType getCrateType() {
        return this.crateType;
    }
    
    /**
     * @return the key as an item stack.
     */
    public @NotNull final ItemStack getKey() {
        return this.keyBuilder.asItemStack();
    }

    /**
     * @param player The player getting the key.
     * @return the key as an item stack.
     */
    public @NotNull final ItemStack getKey(@NotNull final Player player) {
        return this.userManager.addPlaceholders(this.keyBuilder, player, this).asItemStack(player);
    }

    /**
     * @param amount The number of keys you want.
     * @return the key as an item stack.
     */
    public @NotNull final ItemStack getKey(final int amount) {
        return this.keyBuilder.setAmount(amount).asItemStack();
    }
    
    /**
     * @param amount The number of keys you want.
     * @param player The player getting the key.
     * @return the key as an item stack.
     */
    public @NotNull final ItemStack getKey(final int amount, @NotNull final Player player) {
        return this.userManager.addPlaceholders(this.keyBuilder, player, this).setAmount(amount).asItemStack(player);
    }

    /**
     * @return the crates' this.section.
     */
    public @NotNull final ConfigurationSection getSection() {
        return this.section;
    }
    
    /**
     * @return the prizes in the crate.
     */
    public @NotNull final List<Prize> getPrizes() {
        return this.prizes;
    }

    /**
     * Gets the total chance of the prizes' weights added up
     *
     * @return the total chance added up
     */
    public final double getSum() {
        return this.sum;
    }

    /**
     * @param name name of the prize you want.
     * @return the prize you asked for.
     */
    public @Nullable final Prize getPrize(@NotNull final String name) {
        if (name.isEmpty()) return null;

        Prize prize = null;

        for (final Prize key : this.prizes) {
            if (!key.getSectionName().equalsIgnoreCase(name)) continue;

            prize = key;

            break;
        }

        return prize;
    }
    
    public @Nullable final Prize getPrize(@NotNull final ItemStack item) {
        return getPrize(item.getPersistentDataContainer().getOrDefault(ItemKeys.crate_prize.getNamespacedKey(), PersistentDataType.STRING, ""));
    }
    
    /**
     * @return true if new players get keys and false if they do not.
     */
    public final boolean doNewPlayersGetKeys() {
        return this.giveNewPlayerKeys;
    }
    
    /**
     * @return the number of keys new players get.
     */
    public final int getNewPlayerKeys() {
        return this.newPlayerKeys;
    }

    /**
     * Add a new editor item to a prize in the crate.
     *
     * @param itemStack the itemstack to add.
     * @param prizeName the name of the prize.
     * @param weight the chance to add.
     */
    public void addEditorItem(@Nullable final ItemStack itemStack, @NotNull final String prizeName, final double weight) {
        if (itemStack == null || prizeName.isEmpty() || weight <= 0) return;

        final ConfigurationSection section = getPrizeSection();

        setItem(itemStack, prizeName, section, weight, "");
    }

    /**
     * Add a new editor item to a prize in the crate.
     *
     * @param itemStack the itemstack to add.
     * @param prizeName the name of the prize.
     * @param tier the tier to add.
     * @param weight the chance to add.
     */
    public void addEditorItem(@Nullable final ItemStack itemStack, @NotNull final String prizeName, @NotNull final String tier, final double weight) {
        if (tier.isEmpty() || prizeName.isEmpty() || weight <= 0.0 || itemStack == null) return;

        final ConfigurationSection section = getPrizeSection();

        setItem(itemStack, prizeName, section, weight, tier);
    }

    /**
     * @return the configuration section.
     */
    public @NotNull final ConfigurationSection getPrizeSection() {
        final ConfigurationSection section = this.section;

        final ConfigurationSection prizeSection = section.getConfigurationSection("Prizes");

        return prizeSection == null ? section.createSection("Prizes") : prizeSection;
    }

    /**
     * Adds an item to the config to display in the crate.
     *
     * @param itemStack the ItemStack to set.
     * @param prizeName the prize name.
     * @param section the prizes section.
     * @param weight the chance of the prize.
     */
    private void setItem(@Nullable final ItemStack itemStack, @NotNull final String prizeName, @Nullable final ConfigurationSection section, final double weight, final String tier) {
        if (prizeName.isEmpty() || section == null || weight <= 0.0 || itemStack == null) return;

        final String tiers = getPath(prizeName, "Tiers");

        if (itemStack.hasData(DataComponentTypes.CUSTOM_NAME)) {
            final Component displayName = itemStack.getData(DataComponentTypes.CUSTOM_NAME);

            if (displayName != null) {
                section.set(getPath(prizeName, "DisplayName"), AdvUtils.fromComponent(displayName));
            }
        }

        if (itemStack.hasData(DataComponentTypes.LORE)) {
            @Nullable final ItemLore itemLore = itemStack.getData(DataComponentTypes.LORE);

            if (itemLore != null) {
                final List<Component> lore = itemLore.lines();

                if (!lore.isEmpty()) {
                    section.set(getPath(prizeName, "DisplayLore"), AdvUtils.fromComponent(lore));
                }
            }
        }

        final String path = getPath(prizeName, "Items");

        final String toBase64 = ItemUtils.toBase64(itemStack);

        if (!section.contains(path)) {
            section.createSection(path);
        }

        section.set(getPath(prizeName, "DisplayData"), toBase64);

        final boolean isList = section.isList(path);

        final int amount = itemStack.getAmount();

        if (isList) {
            final List<String> list = section.getStringList(path);

            list.add("Data:%s, Amount:%s".formatted(toBase64, amount));

            section.set(path, list);
        } else {
            ConfigurationSection items = section.getConfigurationSection(path);

            if (items == null) {
                items = section.createSection(path);
            }

            final String uuid = MiscUtils.randomUUID();

            items.set(uuid + ".data", toBase64);
            items.set(uuid + ".amount", amount);
        }

        section.set(getPath(prizeName, "DisplayItem"), itemStack.getType().getKey().getKey());

        section.set(getPath(prizeName, "DisplayAmount"), amount);

        List<String> enchantments = new ArrayList<>();

        for (Map.Entry<Enchantment, Integer> enchantment : itemStack.getEnchantments().entrySet()) {
            enchantments.add(enchantment.getKey().getKey().getKey() + ":" + enchantment.getValue());
        }

        if (!enchantments.isEmpty()) section.set(getPath(prizeName, "DisplayEnchantments"), enchantments);

        section.set(getPath(prizeName, "Weight"), weight);

        // The section already contains a prize name, so we update the tiers.
        if (!tier.isEmpty()) {
            if (section.contains(tiers)) {
                final List<String> list = section.getStringList(tiers);

                list.add(tier);

                section.set(tiers, list);
            } else {
                section.set(tiers, List.of(tier));
            }
        }

        saveFile();
    }

    private @NotNull String getPath(@NotNull final String section, @NotNull final String path) {
        if (section.isEmpty() || path.isEmpty()) return "";

        return section + "." + path;
    }

    private final PaperFileManager fileManager = this.platform.getFileManager();

    private final Path dataPath = this.platform.getDataPath();

    /**
     * Saves item stacks to editor-items
     */
    private void saveFile() {
        if (this.fileName.isEmpty()) return;

        final Optional<PaperCustomFile> customFile = this.fileManager.getPaperFile(this.dataPath.resolve("crates").resolve(this.fileName));

        // save to file
        customFile.ifPresent(ICustomFile::save);

        this.crateManager.reloadCrate(this.crateManager.getCrateFromName(this.name));
    }
    
    /**
     * @return a list of the tiers for the crate. Will be empty if there are none.
     */
    public @NotNull final List<Tier> getTiers() {
        return this.tiers;
    }

    /**
     * @param name name of the tier.
     * @return the tier object.
     */
    public @Nullable final Tier getTier(@Nullable final String name) {
        if (name == null || name.isEmpty()) return null;

        Tier tier = null;

        for (final Tier key : this.tiers) {
            if (!key.getName().equalsIgnoreCase(name)) continue;

            tier = key;

            break;
        }

        return tier;
    }

    /**
     * @return returns the max amount that players can specify for crate mass open.
     */
    public final int getMaxMassOpen() {
        return this.maxMassOpen;
    }

    /**
     * @return the amount of required keys.
     */
    public final int getRequiredKeys() {
        return this.requiredKeys;
    }

    /**
     * @return a CrateHologram which contains all the info about the hologram the crate uses.
     */
    public @NotNull final CrateHologram getHologram() {
        return this.hologram;
    }

    /**
     * Get prizes for tier specific preview gui's
     *
     * @param player The player
     * @param tier The tier to check
     * @return list of prizes
     */
    public @NotNull final List<ItemStack> getPreviewItems(@NotNull final Player player, @Nullable final Tier tier) {
        final List<ItemStack> prizes = new ArrayList<>();

        for (final Prize prize : getPrizes()) {
            if (tier == null) {
                prizes.add(prize.getDisplayItem(player, this));

                continue;
            }

            final List<Tier> tiers = prize.getTiers();

            if (!tiers.contains(tier)) {
                continue;
            }

            prizes.add(prize.getDisplayItem(player, this));
        }

        return prizes;
    }

    public @NotNull final Map<String, CrateButton> getButtons() {
        return Collections.unmodifiableMap(this.buttons);
    }

    public final Optional<CrateButton> getButton(@NotNull final String type) {
        return Optional.ofNullable(this.buttons.get(type));
    }

    public final boolean isCyclePersistRestart() {
        return this.cyclePersistRestart;
    }

    public final boolean isCyclePrize() {
        return this.cyclePrize;
    }

    public final boolean useRequiredKeys() {
        return this.pluginConfig.getProperty(CrateKeys.use_required_keys) && this.requiredKeys > 0;
    }

    public final boolean isTrackingOpening() {
        return this.isTrackingOpening;
    }

    /**
     * Plays a sound at different volume levels with fallbacks
     *
     * @param type stop, cycle or click sound
     * @param source sound category to respect client settings
     * @param fallback fallback sound in case no sound is found
     */
    public void playSound(@NotNull final Player player, @NotNull final Location location, @NotNull final String type, @NotNull final String fallback, @NotNull final Sound.Source source) {
        if (type.isEmpty() && fallback.isEmpty()) return;

        final ConfigurationSection section = this.section.getConfigurationSection("sound");

        if (section != null) {
            final SoundEffect sound = new SoundEffect(
                    section,
                    type,
                    fallback,
                    source
            );

            sound.play(player, location);
        }
    }
}