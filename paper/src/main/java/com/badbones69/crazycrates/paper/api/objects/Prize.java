package com.badbones69.crazycrates.paper.api.objects;

import com.ryderbelserion.fusion.paper.utils.ItemUtils;
import us.crazycrew.crazycrates.api.enums.messages.Message;
import com.badbones69.crazycrates.paper.CrazyCrates;
import com.badbones69.crazycrates.paper.api.CrazyCratesPaper;
import com.badbones69.crazycrates.paper.api.PrizeManager;
import com.badbones69.crazycrates.paper.api.enums.other.keys.ItemKeys;
import com.badbones69.crazycrates.paper.utils.ItemUtil;
import com.badbones69.crazycrates.paper.utils.MiscUtils;
import com.ryderbelserion.fusion.core.api.enums.Level;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import com.ryderbelserion.fusion.paper.FusionPaper;
import com.ryderbelserion.fusion.paper.builders.items.ItemBuilder;
import com.ryderbelserion.fusion.paper.builders.items.types.PatternBuilder;
import com.ryderbelserion.fusion.paper.builders.items.types.PotionBuilder;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.configuration.ConfigurationSection;
import us.crazycrew.crazycrates.api.enums.types.CrateType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Prize {

    private final CrazyCrates plugin = CrazyCrates.getPlugin();

    private final CrazyCratesPaper platform = this.plugin.getPlatform();

    private final FusionPaper fusion = this.platform.getFusion();

    private final ComponentLogger logger = this.plugin.getComponentLogger();

    private final ConfigurationSection section;
    private final List<ItemBuilder> items;
    private final List<String> commands;
    private final List<String> messages;
    private final String sectionName;
    private final String prizeName;

    private List<String> permissions = new ArrayList<>();
    private ItemBuilder displayItem;
    private boolean firework = false;
    private String crateName = "";
    private double weight = -1;

    private int maxPulls;

    private List<Tier> tiers = new ArrayList<>();
    private Prize alternativePrize;

    private boolean broadcastToggle = false;
    private List<String> broadcastMessages = new ArrayList<>();
    private String broadcastPermission = "";

    private List<ItemStack> editorItems = new ArrayList<>();

    public Prize(@NotNull final ConfigurationSection section, @NotNull final List<ItemStack> editorItems, @NotNull final List<Tier> tierPrizes,
                 @NotNull final String crateName, @Nullable final Prize alternativePrize) {
        this.section = section;

        this.sectionName = section.getName();

        this.crateName = crateName;

        if (!this.section.isList("Items")) {
            this.items = ItemUtil.convertConfigurationSection(this.section.getConfigurationSection("Items"));
        } else {
            this.items = ItemUtil.convertStringList(this.section.getStringList("Items"), this.sectionName);
        }

        this.maxPulls = section.getInt("Settings.Max-Pulls", -1);

        this.tiers = tierPrizes;

        this.alternativePrize = alternativePrize;

        this.prizeName = section.getString("DisplayName", "");
        this.weight = section.getDouble("Weight", -1);
        this.firework = section.getBoolean("Firework", false);

        this.messages = section.getStringList("Messages"); // this returns an empty list if not found anyway.
        this.commands = section.getStringList("Commands"); // this returns an empty list if not found anyway.

        this.permissions = section.getStringList("BlackListed-Permissions"); // this returns an empty list if not found anyway.

        if (!this.permissions.isEmpty()) {
            this.permissions.replaceAll(String::toLowerCase);
        }

        this.broadcastToggle = section.getBoolean("Settings.Broadcast.Toggle", false);
        this.broadcastMessages = section.getStringList("Settings.Broadcast.Messages");
        this.broadcastPermission = section.getString("Settings.Broadcast.Permission", "");

        if (this.broadcastToggle && !this.broadcastPermission.isEmpty()) {
            MiscUtils.registerPermission(this.broadcastPermission, "Hides the broadcast message for prize: " + this.prizeName + " if a player has this permission", false);
        } else if (!this.broadcastToggle && !this.broadcastPermission.isEmpty()) {
            MiscUtils.unregisterPermission(this.broadcastPermission);
        }

        this.displayItem = display();

        this.editorItems = editorItems;
    }

    /**
     * Create a new prize.
     * This option is used only for Alternative Prizes.
     *
     * @param section the configuration section.
     */
    public Prize(@NotNull final String prizeName, @NotNull final String sectionName, @NotNull final ConfigurationSection section) {
        this.prizeName = prizeName;

        this.messages = section.getStringList("Messages"); // this returns an empty list if not found anyway.
        this.commands = section.getStringList("Commands"); // this returns an empty list if not found anyway.

        this.sectionName = sectionName;

        this.section = section;

        if (!this.section.isList("Items")) {
            this.items = ItemUtil.convertConfigurationSection(this.section.getConfigurationSection("Items"));
        } else {
            this.items = ItemUtil.convertStringList(this.section.getStringList("Items"), this.sectionName);
        }
    }

    /**
     * @return the name of the prize.
     */
    public @NotNull final String getPrizeName() {
        if (!this.prizeName.isEmpty()) {
            return this.prizeName;
        }

        // custom items (e.g. Nexo or ItemsAdder) carry their own name, which their base material does not
        final ItemStack itemStack = this.displayItem.getItemStack();

        Component name = itemStack.getData(DataComponentTypes.CUSTOM_NAME);

        if (name == null) {
            name = itemStack.getData(DataComponentTypes.ITEM_NAME);
        }

        final String itemName = name == null ? "<lang:" + this.displayItem.getType().translationKey() + ">" : MiniMessage.miniMessage().serialize(name);

        final int amount = itemStack.getAmount();

        return amount > 1 ? amount + "x " + itemName : itemName;
    }

    public @NotNull final String getStrippedName() {
        return PlainTextComponentSerializer.plainText().serialize(this.fusion.asComponent(getPrizeName()));
    }

    /**
     * @return the section name.
     */
    public @NotNull final String getSectionName() {
        return this.sectionName;
    }

    /**
     * @return the display item that is shown for the preview and the winning prize.
     */
    public @NotNull final ItemStack getDisplayItem(@NotNull final Crate crate) {
        return getDisplayItem(Audience.empty(), crate);
    }

    /**
     * @return the display item that is shown for the preview and the winning prize.
     */
    public @NotNull final ItemStack getDisplayItem(@NotNull final Audience audience, @NotNull final Crate crate) {
        final int pulls = PrizeManager.getCurrentPulls(this, crate);
        final int maxPulls = getMaxPulls();
        final String amount = String.valueOf(pulls);

        this.displayItem.withDisplayName(this.prizeName);

        final List<String> lore = new ArrayList<>();

        if (this.section.contains("Lore")) {
            if (this.fusion.isVerbose()) {
                List.of(
                        "Deprecated usage of Lore in your Prize " + this.sectionName + " in " + this.crateName + ".yml, please change Lore to DisplayLore",
                        "Lore will be removed in the next major version of Minecraft in favor of DisplayLore",
                        "You can turn my nagging off in config.yml, verbose_logging: true -> false"
                ).forEach(this.logger::warn);
            }

            lore.addAll(this.section.getStringList("Lore"));
        }

        if (this.section.contains("DisplayLore") && !this.section.contains("Lore")) {
            lore.addAll(this.section.getStringList("DisplayLore"));
        }

        if (maxPulls != 0 && pulls != 0 && pulls >= maxPulls) {
            final String message = Message.crate_pulls_max.getMessage(audience, Map.of(
                    "{maxpulls}", String.valueOf(maxPulls),
                    "{pulls}", amount
            ));

            if (!message.isBlank()) {
                lore.add(message);
            }
        }

        this.displayItem.withDisplayLore(lore);

        final CrateType crateType = crate.getCrateType();

        final String weight = crateType != CrateType.casino && crateType != CrateType.cosmic ? StringUtils.format(crate.getChance(getWeight())) : StringUtils.format(crate.getTierChance(getWeight()));

        this.displayItem.addPlaceholder("%chance%", weight)
                .addPlaceholder("%maxpulls%", String.valueOf(maxPulls))
                .addPlaceholder("%pulls%", amount);

        return this.displayItem.setPersistentString(ItemKeys.crate_prize.getNamespacedKey(), this.sectionName).asItemStack(audience);
    }
    
    /**
     * @return the list of tiers the prize is in.
     */
    public @NotNull final List<Tier> getTiers() {
        return this.tiers;
    }
    
    /**
     * @return the messages sent to the player.
     */
    public @NotNull final List<String> getMessages() {
        return this.messages;
    }
    
    /**
     * @return the commands that are run when the player wins.
     */
    public @NotNull final List<String> getCommands() {
        return this.commands;
    }

    /**
     * @return the ItemBuilders for all custom items made by the Items configuration section.
     */
    public @NotNull final List<ItemBuilder> getItems() {
        return this.items;
    }

    /**
     * Checks if there is any valid items.
     *
     * @return true or false
     */
    public final boolean isItemsEmpty() {
        return getItems().isEmpty();
    }

    /**
     * @return the name of the crate the prize is in.
     */
    public @NotNull final String getCrateName() {
        return this.crateName;
    }

    /**
     * Gets the weight
     *
     * @return the weight
     */
    public final double getWeight() {
        if (this.weight <= 0.0) {
            this.fusion.log(Level.WARNING, "Cannot fetch the weight as the option is not present for this prize or is less than or equal to 0.0: %s in the crate: %s", this.sectionName, this.crateName);
        }

        return this.weight;
    }
    
    /**
     * @return true if a firework explosion is played and false if not.
     */
    public final boolean useFireworks() {
        return this.firework;
    }
    
    /**
     * @return the alternative prize the player wins if they have a blacklist permission.
     */
    public @NotNull final Prize getAlternativePrize() {
        return this.alternativePrize;
    }
    
    /**
     * @return true if the prize doesn't have an alternative prize and false if it does.
     */
    public final boolean hasAlternativePrize() {
        return this.alternativePrize == null;
    }
    
    /**
     * @return true if the prize has blacklist permissions and false if not.
     */
    public final boolean hasPermission(@NotNull final Player player) {
        if (player.isOp()) return false;

        for (final String permission : this.permissions) {
            if (player.hasPermission(permission)) return true;
        }

        return false;
    }

    public void broadcast(@NotNull final Player target, @NotNull final Crate crate) {
        if (this.broadcastToggle) {
            send(target, crate);
        } else if (crate.isBroadcastToggled()) {
            send(target, crate);
        }
    }

    private void send(@NotNull final Player target, @NotNull final Crate crate) {
        final Server server = this.plugin.getServer();

        final List<String> messages = this.broadcastToggle ? this.broadcastMessages : crate.getBroadcastMessages();
        final String permission = this.broadcastToggle ? this.broadcastPermission : crate.getBroadcastPermission();

        final String current_pulls = String.valueOf(PrizeManager.getCurrentPulls(this, crate));
        final String max_pulls = String.valueOf(getMaxPulls());

        final String message = StringUtils.toString(messages);

        final Map<String, String> placeholders = Map.of(
            "%player%", target.getName(),
            "%crate%", crate.getCrateName(),
            "%reward%", getPrizeName().replaceAll("%maxpulls%", max_pulls).replaceAll("%pulls%", current_pulls),
            "%maxpulls%", max_pulls,
            "%pulls%", current_pulls,
            "%reward_stripped%", getStrippedName()
        );

        final Component component = this.fusion.asComponent(target, message, placeholders);

        if (component.equals(Component.empty())) {
            return;
        }

        if (permission.isEmpty()) {
            server.broadcast(component);

            return;
        }

        server.broadcast(component, permission);
    }

    private @NotNull ItemBuilder display() {
        ItemBuilder builder = ItemBuilder.from(this.section.getString("DisplayItem", "red_terracotta").toLowerCase());

        try {
            if (this.section.contains("DisplayData")) {
                builder.withBase64(this.section.getString("DisplayData", ""));
            }

            if (!this.prizeName.isBlank()) {
                builder.withDisplayName(this.prizeName);
            }

            if (this.section.contains("DisplayAmount")) {
                builder.setAmount(this.section.getInt("DisplayAmount", 1));
            }

            if (this.section.contains("DisplayLore") && !this.section.contains("Lore")) {
                builder.withDisplayLore(this.section.getStringList("DisplayLore"));
            }

            if (this.section.contains("Lore")) {
                if (this.fusion.isVerbose()) {
                    List.of(
                            "Deprecated usage of Lore in your Prize " + this.sectionName + " in " + this.crateName + ".yml, please change Lore to DisplayLore",
                            "Lore will be removed in the next major version of Minecraft in favor of DisplayLore",
                            "You can turn my nagging off in config.yml, verbose_logging: true -> false"
                    ).forEach(this.logger::warn);
                }

                builder.withDisplayLore(this.section.getStringList("Lore"));
            }

            ItemUtil.addGlow(builder, this.section.getString("Glowing", "none"));

            builder.setItemDamage(this.section.getInt("DisplayDamage", -1));

            if (this.section.contains("Patterns")) {
                if (this.fusion.isVerbose()) {
                    List.of(
                            "Deprecated usage of Patterns in your Prize " + this.sectionName + " in " + this.crateName + ".yml, please change Patterns to DisplayPatterns",
                            "Patterns will be removed in the next major version of Minecraft in favor of DisplayPatterns",
                            "You can turn my nagging off in config.yml, verbose_logging: true -> false"
                    ).forEach(this.logger::warn);
                }

                final PatternBuilder patternBuilder = builder.asPatternBuilder();

                for (final String pattern : this.section.getStringList("Patterns")) {
                    final String[] origin = pattern.split(":");

                    patternBuilder.addPattern(origin[0], origin[1]);
                }

                patternBuilder.build();
            }

            if (this.section.contains("DisplayPatterns")) {
                final PatternBuilder patternBuilder = builder.asPatternBuilder();

                for (final String pattern : this.section.getStringList("DisplayPatterns")) {
                    final String[] origin = pattern.split(":");

                    patternBuilder.addPattern(origin[0], origin[1]);
                }

                patternBuilder.build();
            }

            builder.hideComponents(this.section.getStringList("flags.components"));

            builder.setUnbreakable(this.section.getBoolean("Unbreakable", false));

            ItemUtil.addItemModel(builder, this.section.getString("Settings.Model.Namespace", ""), this.section.getString("Settings.Model.Id", ""));

            ItemUtil.addCustomModel(builder, this.section.getString("Settings.Custom-Model-Data", ""));

            if (this.section.contains("Skull")) {
                builder.withSkull(this.section.getString("Skull", ""));
            }

            if (this.section.contains("Player")) {
                builder.asSkullBuilder().withName(this.section.getString("Player", "")).build();
            }

            if (this.section.contains("DisplayTrim.Pattern") && this.section.contains("DisplayTrim.Material") && builder.isArmor()) {
                builder.setTrim(this.section.getString("DisplayTrim.Pattern", "sentry"), this.section.getString("DisplayTrim.Material", "quartz"));
            }

            if (this.section.contains("DisplayEnchantments")) {
                for (final String ench : this.section.getStringList("DisplayEnchantments")) {
                    String[] value = ench.split(":");

                    final String enchant = value[0];
                    final String key = value[1];

                    StringUtils.tryParseInt(key).ifPresentOrElse(number -> builder.addEnchantment(enchant, number.intValue()),
                            () -> this.fusion.log(Level.WARNING, "An invalid number was supplied(%s) for the enchant %s in prize %s", key, enchant, prizeName));
                }
            }

            if (builder.isPotion() || builder.isTippedArrow()) {
                final PotionBuilder potionBuilder = builder.asPotionBuilder();

                if (this.section.contains("DisplayPotions")) {
                    final ConfigurationSection potions = this.section.getConfigurationSection("DisplayPotions");

                    if (potions != null) {
                        for (final String potion : potions.getKeys(false)) {
                            final ConfigurationSection data = potions.getConfigurationSection(potion);

                            if (data != null) {
                                final PotionEffectType type = ItemUtils.getPotionEffect(data.getString("type", potion));

                                if (type != null) {
                                    final int duration = data.getInt("duration", 10) * 20;
                                    final int level = data.getInt("level", 1);

                                    final boolean isAmbient = data.getBoolean("style.ambient", false);
                                    final boolean hasParticles = data.getBoolean("style.particles", false);
                                    final boolean hasIcon = data.getBoolean("style.icon", false);

                                    potionBuilder.withPotionEffect(type, duration, level, isAmbient, hasParticles, hasIcon);
                                }
                            }
                        }
                    }
                }
            }

            builder.setColor(this.section.contains("Settings.RGB") ? this.section.getString("Settings.RGB", "") : this.section.getString("Settings.Color", "")).build();

            return builder;
        } catch (final Exception exception) {
            return ItemBuilder.from(ItemType.RED_TERRACOTTA).withDisplayName("<red><bold>ERROR").withDisplayLore(List.of(
                "<red>There was an error with one of your prizes!",
                "<red>The reward in question is labeled: <yellow>" + section.getName() + " <red>in crate: <yellow>" + crateName,
                "<red>Name of the reward is " + section.getString("DisplayName"),
                "<red>If you are confused, Stop by our discord for support!"
            ));
        }
    }

    public final List<ItemStack> getEditorItems() {
        return this.editorItems;
    }

    public final int getMaxPulls() {
        return this.maxPulls == -1 ? 0 : this.maxPulls;
    }
}