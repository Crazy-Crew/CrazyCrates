package us.crazycrew.crazycrates.api.config;

import org.jspecify.annotations.NonNull;
import us.crazycrew.crazycrates.api.config.types.config.DatabaseKeys;
import us.crazycrew.crazycrates.api.config.types.config.RootKeys;
import us.crazycrew.crazycrates.api.config.types.config.crate.CrateKeys;
import us.crazycrew.crazycrates.api.config.types.config.gui.GuiKeys;
import us.crazycrew.crazycrates.api.config.types.editor.EditorKeys;
import us.crazycrew.crazycrates.api.enums.Files;

public final class ConfigManager {

    private PropertyManager editor;
    private PropertyManager config;

    public void init() {
        this.editor = ConfigBuilder.withYamlPath(Files.editor_config.getPath())
                .configuration(EditorKeys.class)
                .withNodeStyle(NodeStyle.BLOCK)
                .withHeaderMode(HeaderMode.PRESERVE)
                .withIndent(1)
                .create();

        this.config = ConfigBuilder.withYamlPath(Files.config.getPath())
                .configuration(RootKeys.class, DatabaseKeys.class, GuiKeys.class, CrateKeys.class)
                .withNodeStyle(NodeStyle.BLOCK)
                .withHeaderMode(HeaderMode.PRESERVE)
                .withIndent(1)
                .create();
    }

    public void reload() {
        this.editor.reload();
        this.config.reload();
    }

    public @NonNull PropertyManager getEditorConfig() {
        return this.editor;
    }

    public @NonNull PropertyManager getConfig() {
        return this.config;
    }
}