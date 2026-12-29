package net.celsiusqc.totw_modded.client;

import net.celsiusqc.totw_modded.config.TotwConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.jspecify.annotations.Nullable;

/**
 * In-game editor for config/totw_modded-common.toml, opened from the Mods list.
 * Client only: the main mod class must not touch this class on a dedicated server.
 */
public final class TotwConfigScreen extends Screen {
    private static final String KEY = "totw_modded.configuration.";
    private static final Component WAYSTONES_LABEL = Component.translatable(KEY + "waystones");
    private static final Component REPLACEMENT_LABEL = Component.translatable(KEY + "replacementBlock");
    private static final Component REPLACEMENT_TOOLTIP = Component.translatable(KEY + "replacementBlock.tooltip");
    private static final Component NOTE = Component.translatable(KEY + "note");
    private static final Component EMPTY_ID = Component.translatable(KEY + "error.empty");
    private static final Component INVALID_ID = Component.translatable(KEY + "error.invalid");
    private static final Component UNKNOWN_ID = Component.translatable(KEY + "warning.unknown");
    private static final Component NOT_LOADED = Component.translatable(KEY + "error.not_loaded");

    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;
    private static final int YELLOW = 0xFFFFFF55;

    private final Screen parent;

    // Pending edits live here, not in the widgets, so they survive a window resize.
    private boolean waystones;
    private String replacementBlock;

    private EditBox replacementField;
    private Button doneButton;
    private @Nullable Component message;
    private int messageColor;

    private TotwConfigScreen(Screen parent) {
        super(Component.translatable(KEY + "title"));
        this.parent = parent;
        this.waystones = TotwConfig.keepWaystones();
        this.replacementBlock = TotwConfig.replacementBlock();
    }

    /** Adds the Config button for this mod to Forge's Mods list. */
    public static void register(ModLoadingContext context) {
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new TotwConfigScreen(parent)));
    }

    @Override
    protected void init() {
        boolean loaded = TotwConfig.SPEC.isLoaded();
        int left = this.left();
        int contentWidth = this.contentWidth();

        CycleButton<Boolean> toggle = CycleButton.onOffBuilder(this.waystones)
                .create(left, 36, contentWidth, 20, WAYSTONES_LABEL, (button, value) -> this.waystones = value);
        toggle.setTooltip(Tooltip.create(Component.translatable(KEY + "waystones.tooltip")));
        toggle.active = loaded;
        this.addRenderableWidget(toggle);

        this.replacementField = new EditBox(this.font, left, 80, contentWidth, 20, REPLACEMENT_LABEL);
        this.replacementField.setMaxLength(Short.MAX_VALUE);
        this.replacementField.setValue(this.replacementBlock);
        this.replacementField.setResponder(value -> {
            this.replacementBlock = value;
            this.validate();
        });
        this.replacementField.setEditable(loaded);
        this.replacementField.active = loaded;
        this.addRenderableWidget(this.replacementField);

        int buttonWidth = (contentWidth - 10) / 2;
        this.doneButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.saveAndClose())
                .bounds(left, this.height - 28, buttonWidth, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable(KEY + "cancel"), button -> this.onClose())
                .bounds(left + contentWidth - buttonWidth, this.height - 28, buttonWidth, 20).build());

        this.validate();
    }

    private int contentWidth() {
        return Math.min(310, this.width - 20);
    }

    private int left() {
        return (this.width - this.contentWidth()) / 2;
    }

    /** Updates the inline message and whether Done can be clicked. */
    private void validate() {
        String id = this.replacementBlock.trim();
        Identifier key = Identifier.tryParse(id);
        Component error = null;
        if (!TotwConfig.SPEC.isLoaded()) {
            error = NOT_LOADED;
        } else if (id.isEmpty()) {
            error = EMPTY_ID;
        } else if (key == null || key.getNamespace().isEmpty() || key.getPath().isEmpty()) {
            error = INVALID_ID;
        }

        this.doneButton.active = error == null;
        if (error != null) {
            this.message = error;
            this.messageColor = RED;
        } else {
            this.message = ForgeRegistries.BLOCKS.containsKey(key) ? null : UNKNOWN_ID;
            this.messageColor = YELLOW;
        }
        // The tooltip would cover the message while the mouse rests on the field.
        this.replacementField.setTooltip(this.message == null ? Tooltip.create(REPLACEMENT_TOOLTIP) : null);
    }

    private void saveAndClose() {
        this.validate();
        if (this.doneButton.active) {
            TotwConfig.save(this.waystones, this.replacementBlock.trim());
            this.onClose();
        }
    }

    /** Cancel and Escape end up here too: go back without writing anything. */
    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int left = this.left();
        int contentWidth = this.contentWidth();
        graphics.centeredText(this.font, this.title, this.width / 2, 15, WHITE);
        graphics.text(this.font, REPLACEMENT_LABEL, left, 67, WHITE);
        if (this.message != null) {
            graphics.textWithWordWrap(this.font, this.message, left, 105, contentWidth, this.messageColor);
        }
        graphics.textWithWordWrap(this.font, NOTE, left, 140, contentWidth, WHITE);
    }
}
