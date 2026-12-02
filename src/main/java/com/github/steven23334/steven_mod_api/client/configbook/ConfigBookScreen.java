package com.github.steven23334.steven_mod_api.client.configbook;

import com.github.steven23334.steven_mod_api.StevenModAPI;
import com.github.steven23334.steven_mod_api.configbook.ActionConfigEntry;
import com.github.steven23334.steven_mod_api.configbook.BooleanConfigOption;
import com.github.steven23334.steven_mod_api.configbook.ConfigBookProvider;
import com.github.steven23334.steven_mod_api.configbook.ConfigBookRegistry;
import com.github.steven23334.steven_mod_api.configbook.ConfigCategory;
import com.github.steven23334.steven_mod_api.configbook.ConfigEntry;
import com.github.steven23334.steven_mod_api.configbook.DoubleConfigOption;
import com.github.steven23334.steven_mod_api.configbook.EnumConfigOption;
import com.github.steven23334.steven_mod_api.configbook.IntConfigOption;
import com.github.steven23334.steven_mod_api.configbook.JumpConfigEntry;
import com.github.steven23334.steven_mod_api.configbook.StringConfigOption;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 配置书主界面。
 *
 * <p>顶部每页显示两个模组卡片，模组过多时出现左右翻页按钮；
 * 下方左侧是配置分类，右侧是类似 NeoForge 的配置项控件。</p>
 */
public final class ConfigBookScreen extends Screen {
    private static final int MARGIN = 16;
    private static final int PROVIDER_TOP = 30;
    private static final int PROVIDER_HEIGHT = 30;
    private static final int PROVIDER_GAP = 8;
    private static final int PROVIDERS_PER_PAGE = 2;
    private static final int CONTENT_TOP = 72;
    private static final int BOTTOM_MARGIN = 34;
    private static final int CATEGORY_WIDTH = 116;
    private static final int CATEGORY_ITEM_HEIGHT = 20;
    private static final int ROW_HEIGHT = 30;
    private static final int CONTROL_WIDTH = 120;
    private static final int CONTROL_HEIGHT = 16;

    private static final int COLOR_PANEL = 0xEE202020;
    private static final int COLOR_PANEL_BORDER = 0xFF555555;
    private static final int COLOR_ROW = 0x33202020;
    private static final int COLOR_ROW_ALT = 0x22101010;
    private static final int COLOR_ROW_HOVER = 0x553A6EA5;
    private static final int COLOR_SELECTED = 0xFF2E5E8A;
    private static final int COLOR_BUTTON = 0xFF2A2A2A;
    private static final int COLOR_BUTTON_HOVER = 0xFF3E3E3E;
    private static final int COLOR_ACCENT = 0xFF7FB7E8;
    private static final int COLOR_TEXT = 0xFFF0F0F0;
    private static final int COLOR_TEXT_DIM = 0xFFAAAAAA;

    private List<ConfigBookProvider> providers = List.of();
    private List<ConfigCategory> currentCategories = List.of();
    private int providerPage;
    private int selectedProvider;
    private int selectedCategory;
    private int optionScroll;
    private int categoryScroll;

    private final List<ProviderHit> providerHits = new ArrayList<>();
    private final List<CategoryHit> categoryHits = new ArrayList<>();
    private final List<OptionRow> optionRows = new ArrayList<>();
    private final List<StringConfigOption> currentStringOptions = new ArrayList<>();
    private final Map<StringConfigOption, EditBox> stringBoxes = new LinkedHashMap<>();
    private final Map<String, ItemStack> iconCache = new HashMap<>();

    @Nullable
    private Object draggingSlider;
    private int dragControlX;
    private int dragControlWidth;
    private boolean dragging;

    public ConfigBookScreen() {
        super(Component.translatable("gui.steven_mod_api.config.title"));
    }

    @Override
    protected void init() {
        this.providers = ConfigBookRegistry.getProviders();
        if (this.providers.isEmpty()) {
            this.selectedProvider = 0;
            this.providerPage = 0;
        } else {
            this.selectedProvider = Mth.clamp(this.selectedProvider, 0, this.providers.size() - 1);
            this.providerPage = Mth.clamp(this.providerPage, 0, providerPageCount() - 1);
            if (!selectedProviderOnPage()) {
                this.selectedProvider = Math.min(firstProviderOnPage(), this.providers.size() - 1);
            }
        }
        this.selectedCategory = 0;
        this.optionScroll = 0;
        this.categoryScroll = 0;
        this.rebuildBookWidgets();
    }

    private void rebuildBookWidgets() {
        this.saveStringOptions();
        this.clearWidgets();
        this.stringBoxes.clear();
        this.currentStringOptions.clear();

        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.steven_mod_api.config.done"),
                        button -> this.onClose())
                .bounds(this.width - MARGIN - 80, this.height - 26, 80, 20).build());

        // 缓存当前模组的分类/配置项。很多提供者每次调用 categories() 都会创建新对象，
        // 缓存后 EditBox 和渲染行才能使用同一批配置项对象。
        ConfigBookProvider provider = currentProvider();
        this.currentCategories = provider == null ? List.of() : safeCategories(provider);
        if (this.currentCategories.isEmpty()) {
            this.selectedCategory = 0;
        } else {
            this.selectedCategory = Mth.clamp(this.selectedCategory, 0, this.currentCategories.size() - 1);
        }

        ConfigCategory category = currentCategory();
        if (category != null) {
            for (ConfigEntry entry : category.entries()) {
                if (entry instanceof StringConfigOption stringOption) {
                    EditBox box = new EditBox(this.font, 0, 0, CONTROL_WIDTH, CONTROL_HEIGHT, stringOption.name());
                    box.setMaxLength(stringOption.maxLength());
                    box.setValue(stringOption.get());
                    box.setResponder(stringOption::set);
                    box.setVisible(false);
                    this.addRenderableWidget(box);
                    this.currentStringOptions.add(stringOption);
                    this.stringBoxes.put(stringOption, box);
                }
            }
        }
        this.layoutStringBoxes();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        this.renderHeader(graphics);
        this.renderProviders(graphics, mouseX, mouseY);
        this.renderCategories(graphics, mouseX, mouseY);
        this.renderOptions(graphics, mouseX, mouseY);

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }
        this.renderTooltips(graphics, mouseX, mouseY);
    }

    private void renderHeader(GuiGraphics graphics) {
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
    }

    private void renderProviders(GuiGraphics graphics, int mouseX, int mouseY) {
        this.providerHits.clear();
        if (this.providers.isEmpty()) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.steven_mod_api.config.empty"),
                    this.width / 2, CONTENT_TOP + 40, COLOR_TEXT_DIM);
            return;
        }

        int first = firstProviderOnPage();
        int visible = Math.min(PROVIDERS_PER_PAGE, this.providers.size() - first);
        int available = this.width - 64;
        int cardWidth = Math.max(80, (available - PROVIDER_GAP) / 2);

        for (int i = 0; i < visible; i++) {
            int index = first + i;
            ConfigBookProvider provider = this.providers.get(index);
            int x = 32 + i * (cardWidth + PROVIDER_GAP);
            int y = PROVIDER_TOP;
            boolean selected = index == this.selectedProvider;
            boolean hovered = inside(mouseX, mouseY, x, y, cardWidth, PROVIDER_HEIGHT);

            graphics.fill(x, y, x + cardWidth, y + PROVIDER_HEIGHT,
                    selected ? COLOR_SELECTED : hovered ? COLOR_BUTTON_HOVER : COLOR_PANEL);
            drawBorder(graphics, x, y, cardWidth, PROVIDER_HEIGHT, selected ? COLOR_ACCENT : COLOR_PANEL_BORDER);

            ItemStack icon = this.icon(provider);
            if (!icon.isEmpty()) {
                graphics.renderItem(icon, x + 5, y + 7);
            }
            Component displayName = safe(provider.displayName());
            String name = this.font.plainSubstrByWidth(displayName.getString(), cardWidth - 30);
            graphics.drawString(this.font, Component.literal(name), x + 26, y + 6, 0xFFFFFFFF, false);
            String description = this.font.plainSubstrByWidth(safe(provider.description()).getString(), cardWidth - 30);
            if (!description.isBlank()) {
                graphics.drawString(this.font, Component.literal(description), x + 26, y + 18,
                        COLOR_TEXT_DIM, false);
            }
            this.providerHits.add(new ProviderHit(index, x, y, cardWidth, PROVIDER_HEIGHT));
        }

        if (providerPageCount() > 1) {
            int arrowY = PROVIDER_TOP + 4;
            int arrowHeight = PROVIDER_HEIGHT - 8;
            boolean canPrevious = this.providerPage > 0;
            boolean canNext = this.providerPage < providerPageCount() - 1;
            drawArrow(graphics, 8, arrowY, 18, arrowHeight, "<", canPrevious,
                    canPrevious && inside(mouseX, mouseY, 8, arrowY, 18, arrowHeight));
            drawArrow(graphics, this.width - 26, arrowY, 18, arrowHeight, ">", canNext,
                    canNext && inside(mouseX, mouseY, this.width - 26, arrowY, 18, arrowHeight));
            Component page = Component.translatable("gui.steven_mod_api.config.page",
                    this.providerPage + 1, providerPageCount());
            graphics.drawCenteredString(this.font, page, this.width / 2, 62, COLOR_TEXT_DIM);
        }
    }

    private void drawArrow(GuiGraphics graphics, int x, int y, int width, int height,
                           String label, boolean active, boolean hovered) {
        int background = !active ? 0xFF1A1A1A : hovered ? COLOR_BUTTON_HOVER : COLOR_BUTTON;
        graphics.fill(x, y, x + width, y + height, background);
        drawBorder(graphics, x, y, width, height, active ? COLOR_PANEL_BORDER : 0xFF333333);
        graphics.drawCenteredString(this.font, Component.literal(label), x + width / 2, y + (height - 8) / 2,
                active ? COLOR_TEXT : 0xFF666666);
    }

    private void renderCategories(GuiGraphics graphics, int mouseX, int mouseY) {
        this.categoryHits.clear();
        int left = MARGIN;
        int right = MARGIN + CATEGORY_WIDTH;
        int top = CONTENT_TOP;
        int bottom = contentBottom();
        graphics.fill(left, top, right, bottom, COLOR_PANEL);
        drawBorder(graphics, left, top, right - left, bottom - top, COLOR_PANEL_BORDER);

        ConfigBookProvider provider = currentProvider();
        if (provider == null) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.steven_mod_api.config.no_provider"),
                    (left + right) / 2, (top + bottom) / 2, COLOR_TEXT_DIM);
            return;
        }
        List<ConfigCategory> categories = this.currentCategories;
        if (categories.isEmpty()) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.steven_mod_api.config.empty_categories"),
                    (left + right) / 2, (top + bottom) / 2, COLOR_TEXT_DIM);
            return;
        }

        int innerTop = top + 4;
        int innerBottom = bottom - 4;
        int totalHeight = categories.size() * CATEGORY_ITEM_HEIGHT;
        this.categoryScroll = Mth.clamp(this.categoryScroll, 0, Math.max(0, totalHeight - (innerBottom - innerTop)));

        graphics.enableScissor(left + 2, innerTop, right - 2, innerBottom);
        for (int i = 0; i < categories.size(); i++) {
            int y = innerTop + i * CATEGORY_ITEM_HEIGHT - this.categoryScroll;
            if (y + CATEGORY_ITEM_HEIGHT < innerTop || y > innerBottom) {
                continue;
            }
            ConfigCategory category = categories.get(i);
            boolean selected = i == this.selectedCategory;
            boolean hovered = inside(mouseX, mouseY, left + 2, y, CATEGORY_WIDTH - 4, CATEGORY_ITEM_HEIGHT - 1);
            graphics.fill(left + 2, y, right - 2, y + CATEGORY_ITEM_HEIGHT - 1,
                    selected ? COLOR_SELECTED : hovered ? COLOR_BUTTON_HOVER : COLOR_ROW);
            String text = this.font.plainSubstrByWidth(category.title().getString(), CATEGORY_WIDTH - 12);
            graphics.drawString(this.font, Component.literal(text), left + 6, y + 6,
                    selected ? 0xFFFFFFFF : COLOR_TEXT, false);
            this.categoryHits.add(new CategoryHit(i, left + 2, y, CATEGORY_WIDTH - 4, CATEGORY_ITEM_HEIGHT - 1));
        }
        graphics.disableScissor();

        if (totalHeight > innerBottom - innerTop) {
            int trackHeight = innerBottom - innerTop;
            int barHeight = Math.max(16, trackHeight * (innerBottom - innerTop) / totalHeight);
            int maxScroll = Math.max(1, totalHeight - trackHeight);
            int barY = innerTop + (trackHeight - barHeight) * this.categoryScroll / maxScroll;
            graphics.fill(right - 2, barY, right, barY + barHeight, COLOR_ACCENT);
        }
    }

    private void renderOptions(GuiGraphics graphics, int mouseX, int mouseY) {
        this.optionRows.clear();
        int left = optionsLeft();
        int right = optionsRight();
        int top = CONTENT_TOP;
        int bottom = contentBottom();
        graphics.fill(left, top, right, bottom, COLOR_PANEL);
        drawBorder(graphics, left, top, right - left, bottom - top, COLOR_PANEL_BORDER);

        ConfigCategory category = currentCategory();
        if (category == null) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.steven_mod_api.config.empty_categories"),
                    (left + right) / 2, (top + bottom) / 2, COLOR_TEXT_DIM);
            return;
        }

        String categoryTitle = this.font.plainSubstrByWidth(category.title().getString(), right - left - 12);
        graphics.drawString(this.font, Component.literal(categoryTitle), left + 6, top + 6, 0xFFFFFFFF, false);
        List<ConfigEntry> entries = category.entries();
        int listTop = top + 28;
        int listBottom = bottom - 4;
        int visibleRows = Math.max(1, (listBottom - listTop) / ROW_HEIGHT);
        this.optionScroll = Mth.clamp(this.optionScroll, 0, Math.max(0, entries.size() - visibleRows));

        if (entries.isEmpty()) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.steven_mod_api.config.empty_entries"),
                    (left + right) / 2, (listTop + listBottom) / 2, COLOR_TEXT_DIM);
            return;
        }

        graphics.enableScissor(left + 2, listTop, right - 2, listBottom);
        int first = this.optionScroll;
        int last = Math.min(entries.size(), first + visibleRows);
        for (int i = first; i < last; i++) {
            ConfigEntry entry = entries.get(i);
            int rowY = listTop + (i - first) * ROW_HEIGHT;
            int rowX = left + 4;
            int rowW = right - left - 8;
            int rowH = ROW_HEIGHT - 2;
            boolean hovered = mouseX >= rowX && mouseX < rowX + rowW
                    && mouseY >= rowY && mouseY < rowY + rowH;
            graphics.fill(rowX, rowY, rowX + rowW, rowY + rowH,
                    hovered ? COLOR_ROW_HOVER : (i % 2 == 0 ? COLOR_ROW : COLOR_ROW_ALT));

            int controlX = right - CONTROL_WIDTH - 8;
            int controlY = rowY + (ROW_HEIGHT - CONTROL_HEIGHT) / 2;
            int textWidth = Math.max(20, controlX - rowX - 12);
            String name = this.font.plainSubstrByWidth(safe(entry.name()).getString(), textWidth);
            graphics.drawString(this.font, Component.literal(name), rowX + 6, rowY + 6, COLOR_TEXT, false);

            OptionRow row = new OptionRow(entry, rowX, rowY, rowW, rowH,
                    controlX, controlY, CONTROL_WIDTH, CONTROL_HEIGHT);
            this.optionRows.add(row);
            if (!(entry instanceof StringConfigOption)) {
                this.drawControl(graphics, row, mouseX, mouseY);
            }
        }
        graphics.disableScissor();

        if (entries.size() > visibleRows) {
            int trackHeight = listBottom - listTop;
            int barHeight = Math.max(16, trackHeight * visibleRows / entries.size());
            int maxScroll = Math.max(1, entries.size() - visibleRows);
            int barY = listTop + (trackHeight - barHeight) * this.optionScroll / maxScroll;
            graphics.fill(right - 2, barY, right, barY + barHeight, COLOR_ACCENT);
        }
    }

    private void drawControl(GuiGraphics graphics, OptionRow row, int mouseX, int mouseY) {
        int x = row.controlX();
        int y = row.controlY();
        int w = row.controlWidth();
        int h = row.controlHeight();
        boolean hovered = inside(mouseX, mouseY, x, y, w, h);
        ConfigEntry entry = row.entry();

        if (entry instanceof BooleanConfigOption option) {
            drawButton(graphics, x, y, w, h,
                    Component.translatable(option.get()
                            ? "gui.steven_mod_api.config.on" : "gui.steven_mod_api.config.off"), hovered);
        } else if (entry instanceof IntConfigOption option) {
            double fraction = (option.get() - option.min()) / (double) Math.max(1, option.max() - option.min());
            drawSlider(graphics, x, y, w, h, fraction, String.valueOf(option.get()), hovered);
        } else if (entry instanceof DoubleConfigOption option) {
            double range = Math.max(0.0001D, option.max() - option.min());
            double fraction = (option.get() - option.min()) / range;
            drawSlider(graphics, x, y, w, h, fraction, formatDouble(option.get()), hovered);
        } else if (entry instanceof EnumConfigOption<?> option) {
            drawButton(graphics, x, y, w, h, option.currentLabel(), hovered);
        } else if (entry instanceof ActionConfigEntry action) {
            drawButton(graphics, x, y, w, h, action.buttonLabel(), hovered);
        } else if (entry instanceof JumpConfigEntry jump) {
            drawButton(graphics, x, y, w, h, jump.buttonLabel(), hovered);
        } else {
            drawButton(graphics, x, y, w, h,
                    Component.translatable("gui.steven_mod_api.config.unsupported"), false);
        }
    }

    private void drawButton(GuiGraphics graphics, int x, int y, int w, int h,
                            Component label, boolean hovered) {
        graphics.fill(x, y, x + w, y + h, hovered ? COLOR_BUTTON_HOVER : COLOR_BUTTON);
        drawBorder(graphics, x, y, w, h, hovered ? COLOR_ACCENT : COLOR_PANEL_BORDER);
        String text = this.font.plainSubstrByWidth(label.getString(), w - 8);
        graphics.drawCenteredString(this.font, Component.literal(text), x + w / 2, y + (h - 8) / 2, COLOR_TEXT);
    }

    private void drawSlider(GuiGraphics graphics, int x, int y, int w, int h,
                            double fraction, String value, boolean hovered) {
        int trackY = y + h / 2 - 1;
        graphics.fill(x, trackY, x + w, trackY + 3, 0xFF111111);
        int filled = Mth.clamp((int) Math.round(Mth.clamp(fraction, 0.0D, 1.0D) * (w - 8)), 0, w - 8);
        graphics.fill(x, trackY, x + 4 + filled, trackY + 3, hovered ? COLOR_ACCENT : 0xFF5E8AB7);
        int knobX = x + filled;
        graphics.fill(knobX, y + 2, knobX + 8, y + h - 2, 0xFFE8E8E8);
        String text = this.font.plainSubstrByWidth(value, w - 12);
        int textWidth = this.font.width(text);
        int textX = x + w / 2;
        graphics.fill(textX - textWidth / 2 - 2, y + 2, textX + textWidth / 2 + 2, y + h - 2, 0x88000000);
        graphics.drawCenteredString(this.font, Component.literal(text), textX, y + 4, 0xFFFFFFFF);
    }

    private void renderTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        for (ProviderHit hit : this.providerHits) {
            if (hit.contains(mouseX, mouseY)) {
                ConfigBookProvider provider = this.providers.get(hit.index());
                Component description = safe(provider.description());
                if (!description.getString().isBlank()) {
                    graphics.renderComponentTooltip(this.font,
                            List.of(safe(provider.displayName()), description.copy().withStyle(ChatFormatting.GRAY)),
                            mouseX, mouseY);
                }
                return;
            }
        }

        for (CategoryHit hit : this.categoryHits) {
            if (hit.contains(mouseX, mouseY)) {
                if (hit.index() >= 0 && hit.index() < this.currentCategories.size()) {
                    ConfigCategory category = this.currentCategories.get(hit.index());
                    Component description = safe(category.description());
                    if (!description.getString().isBlank()) {
                        graphics.renderComponentTooltip(this.font,
                                List.of(category.title(), description.copy().withStyle(ChatFormatting.GRAY)),
                                mouseX, mouseY);
                    }
                }
                return;
            }
        }

        for (OptionRow row : this.optionRows) {
            Component description = safe(row.entry().description());
            if (row.contains(mouseX, mouseY) && !row.containsControl(mouseX, mouseY)
                    && !description.getString().isBlank()) {
                List<Component> lines = new ArrayList<>();
                lines.add(safe(row.entry().name()));
                lines.add(description.copy().withStyle(ChatFormatting.GRAY));
                if (row.entry() instanceof IntConfigOption option) {
                    lines.add(Component.translatable("gui.steven_mod_api.config.range",
                            option.min(), option.max()).withStyle(ChatFormatting.DARK_GRAY));
                } else if (row.entry() instanceof DoubleConfigOption option) {
                    lines.add(Component.translatable("gui.steven_mod_api.config.range",
                            formatDouble(option.min()), formatDouble(option.max()))
                            .withStyle(ChatFormatting.DARK_GRAY));
                }
                graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
                return;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button != 0) {
            return false;
        }
        if (providerPageCount() > 1) {
            int arrowY = PROVIDER_TOP + 4;
            int arrowHeight = PROVIDER_HEIGHT - 8;
            if (mouseY >= arrowY && mouseY < arrowY + arrowHeight) {
                if (mouseX >= 8 && mouseX < 26 && this.providerPage > 0) {
                    changeProviderPage(-1);
                    return true;
                }
                if (mouseX >= this.width - 26 && mouseX < this.width - 8
                        && this.providerPage < providerPageCount() - 1) {
                    changeProviderPage(1);
                    return true;
                }
            }
        }
        for (ProviderHit hit : this.providerHits) {
            if (hit.contains(mouseX, mouseY)) {
                this.selectProvider(hit.index());
                return true;
            }
        }
        for (CategoryHit hit : this.categoryHits) {
            if (hit.contains(mouseX, mouseY)) {
                this.selectCategory(hit.index());
                return true;
            }
        }
        for (OptionRow row : this.optionRows) {
            if (row.containsControl(mouseX, mouseY) && this.handleControlClick(row, mouseX)) {
                return true;
            }
        }
        return false;
    }

    private boolean handleControlClick(OptionRow row, double mouseX) {
        ConfigEntry entry = row.entry();
        if (entry instanceof BooleanConfigOption option) {
            option.set(!option.get());
            option.save();
            return true;
        }
        if (entry instanceof IntConfigOption option) {
            this.beginSlider(option, row, mouseX);
            return true;
        }
        if (entry instanceof DoubleConfigOption option) {
            this.beginSlider(option, row, mouseX);
            return true;
        }
        if (entry instanceof EnumConfigOption<?> option) {
            option.cycle();
            option.save();
            return true;
        }
        if (entry instanceof ActionConfigEntry action) {
            action.action().run();
            return true;
        }
        if (entry instanceof JumpConfigEntry jump) {
            this.handleJump(jump);
            return true;
        }
        return false;
    }

    private void beginSlider(Object option, OptionRow row, double mouseX) {
        this.draggingSlider = option;
        this.dragControlX = row.controlX();
        this.dragControlWidth = row.controlWidth();
        this.dragging = true;
        this.updateSlider(mouseX);
    }

    private void updateSlider(double mouseX) {
        double fraction = Mth.clamp((mouseX - this.dragControlX) / Math.max(1.0D, this.dragControlWidth), 0.0D, 1.0D);
        if (this.draggingSlider instanceof IntConfigOption option) {
            int value = (int) Math.round(option.min() + fraction * (option.max() - option.min()));
            option.set(value);
        } else if (this.draggingSlider instanceof DoubleConfigOption option) {
            double value = option.min() + fraction * (option.max() - option.min());
            option.set(value);
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.dragging && this.draggingSlider != null) {
            this.updateSlider(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.dragging && this.draggingSlider != null) {
            if (this.draggingSlider instanceof IntConfigOption option) {
                option.save();
            } else if (this.draggingSlider instanceof DoubleConfigOption option) {
                option.save();
            }
            this.dragging = false;
            this.draggingSlider = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0.0D && mouseX >= optionsLeft() && mouseX < optionsRight()
                && mouseY >= CONTENT_TOP + 28 && mouseY < contentBottom()) {
            int visibleRows = visibleRows();
            int maxScroll = Math.max(0, currentEntries().size() - visibleRows);
            this.optionScroll = Mth.clamp(this.optionScroll - (int) Math.signum(scrollY), 0, maxScroll);
            this.layoutStringBoxes();
            return true;
        }
        if (scrollY != 0.0D && mouseX >= MARGIN && mouseX < MARGIN + CATEGORY_WIDTH
                && mouseY >= CONTENT_TOP && mouseY < contentBottom()) {
            int total = this.currentCategories.size() * CATEGORY_ITEM_HEIGHT;
            int view = contentBottom() - CONTENT_TOP - 8;
            int maxScroll = Math.max(0, total - view);
            this.categoryScroll = Mth.clamp(this.categoryScroll - (int) Math.signum(scrollY) * 20, 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void changeProviderPage(int delta) {
        int pages = providerPageCount();
        if (pages <= 1) {
            return;
        }
        int next = Mth.clamp(this.providerPage + delta, 0, pages - 1);
        if (next == this.providerPage) {
            return;
        }
        this.saveStringOptions();
        this.providerPage = next;
        if (!selectedProviderOnPage()) {
            this.selectedProvider = Math.min(firstProviderOnPage(), Math.max(0, this.providers.size() - 1));
            this.selectedCategory = 0;
            this.optionScroll = 0;
            this.categoryScroll = 0;
        }
        this.rebuildBookWidgets();
    }

    private void selectProvider(int index) {
        if (index < 0 || index >= this.providers.size() || index == this.selectedProvider) {
            return;
        }
        this.saveStringOptions();
        this.selectedProvider = index;
        this.selectedCategory = 0;
        this.optionScroll = 0;
        this.categoryScroll = 0;
        this.rebuildBookWidgets();
    }

    private void selectCategory(int index) {
        if (index < 0 || index >= this.currentCategories.size() || index == this.selectedCategory) {
            return;
        }
        this.saveStringOptions();
        this.selectedCategory = index;
        this.optionScroll = 0;
        this.rebuildBookWidgets();
    }

    private void handleJump(JumpConfigEntry jump) {
        if (jump.isCustomAction()) {
            jump.customAction().run();
            return;
        }
        int providerIndex = -1;
        for (int i = 0; i < this.providers.size(); i++) {
            if (this.providers.get(i).id().equals(jump.targetProviderId())) {
                providerIndex = i;
                break;
            }
        }
        if (providerIndex < 0) {
            this.notifyJumpMissing();
            return;
        }
        List<ConfigCategory> categories = safeCategories(this.providers.get(providerIndex));
        int categoryIndex = -1;
        if (jump.targetCategoryId() == null || jump.targetCategoryId().isBlank()) {
            if (!categories.isEmpty()) {
                categoryIndex = 0;
            }
        } else {
            for (int i = 0; i < categories.size(); i++) {
                if (jump.targetCategoryId().equals(categories.get(i).id())) {
                    categoryIndex = i;
                    break;
                }
            }
        }
        if (categoryIndex < 0) {
            this.notifyJumpMissing();
            return;
        }
        this.saveStringOptions();
        this.selectedProvider = providerIndex;
        this.providerPage = providerIndex / PROVIDERS_PER_PAGE;
        this.selectedCategory = categoryIndex;
        this.optionScroll = 0;
        this.categoryScroll = 0;
        this.rebuildBookWidgets();
    }

    private void notifyJumpMissing() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.displayClientMessage(
                    Component.translatable("gui.steven_mod_api.config.jump_not_found"), true);
        }
    }

    private void layoutStringBoxes() {
        ConfigCategory category = currentCategory();
        if (category == null) {
            for (EditBox box : this.stringBoxes.values()) {
                box.setVisible(false);
                box.setFocused(false);
            }
            return;
        }
        List<ConfigEntry> entries = category.entries();
        int listTop = CONTENT_TOP + 28;
        int listBottom = contentBottom() - 4;
        int visibleRows = Math.max(1, (listBottom - listTop) / ROW_HEIGHT);
        this.optionScroll = Mth.clamp(this.optionScroll, 0, Math.max(0, entries.size() - visibleRows));

        for (Map.Entry<StringConfigOption, EditBox> mapEntry : this.stringBoxes.entrySet()) {
            StringConfigOption option = mapEntry.getKey();
            EditBox box = mapEntry.getValue();
            int index = indexOfIdentity(entries, option);
            int rowY = listTop + (index - this.optionScroll) * ROW_HEIGHT;
            boolean visible = index >= 0 && index >= this.optionScroll
                    && rowY >= listTop && rowY + ROW_HEIGHT <= listBottom;
            if (!visible) {
                box.setVisible(false);
                box.setFocused(false);
                continue;
            }
            int controlX = optionsRight() - CONTROL_WIDTH - 8;
            int controlY = rowY + (ROW_HEIGHT - CONTROL_HEIGHT) / 2;
            box.setX(controlX);
            box.setY(controlY);
            box.setVisible(true);
        }
    }

    private void saveStringOptions() {
        for (StringConfigOption option : this.currentStringOptions) {
            option.save();
        }
    }

    @Override
    public void onClose() {
        this.saveStringOptions();
        if (this.draggingSlider instanceof IntConfigOption option) {
            option.save();
        } else if (this.draggingSlider instanceof DoubleConfigOption option) {
            option.save();
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Nullable
    private ConfigBookProvider currentProvider() {
        if (this.selectedProvider < 0 || this.selectedProvider >= this.providers.size()) {
            return null;
        }
        return this.providers.get(this.selectedProvider);
    }

    @Nullable
    private ConfigCategory currentCategory() {
        if (this.currentCategories.isEmpty()) {
            return null;
        }
        this.selectedCategory = Mth.clamp(this.selectedCategory, 0, this.currentCategories.size() - 1);
        return this.currentCategories.get(this.selectedCategory);
    }

    private List<ConfigEntry> currentEntries() {
        ConfigCategory category = currentCategory();
        return category == null ? List.of() : category.entries();
    }

    private List<ConfigCategory> safeCategories(ConfigBookProvider provider) {
        try {
            List<ConfigCategory> categories = provider.categories();
            return categories == null ? List.of() : categories;
        } catch (Throwable throwable) {
            StevenModAPI.LOGGER.warn("Config book provider {} failed to list categories",
                    provider.id(), throwable);
            return List.of();
        }
    }

    private int visibleRows() {
        return Math.max(1, (contentBottom() - 4 - (CONTENT_TOP + 28)) / ROW_HEIGHT);
    }

    private int firstProviderOnPage() {
        return this.providerPage * PROVIDERS_PER_PAGE;
    }

    private boolean selectedProviderOnPage() {
        int first = firstProviderOnPage();
        return this.selectedProvider >= first && this.selectedProvider < first + PROVIDERS_PER_PAGE;
    }

    private int providerPageCount() {
        return Math.max(1, (this.providers.size() + PROVIDERS_PER_PAGE - 1) / PROVIDERS_PER_PAGE);
    }

    private int contentBottom() {
        return this.height - BOTTOM_MARGIN;
    }

    private int optionsLeft() {
        return MARGIN + CATEGORY_WIDTH + 8;
    }

    private int optionsRight() {
        return this.width - MARGIN;
    }

    private ItemStack icon(ConfigBookProvider provider) {
        return this.iconCache.computeIfAbsent(provider.id(), id -> {
            ItemStack stack = provider.icon();
            return stack == null ? ItemStack.EMPTY : stack;
        });
    }

    private static int indexOfIdentity(List<ConfigEntry> entries, ConfigEntry target) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i) == target) {
                return i;
            }
        }
        return -1;
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private static Component safe(Component component) {
        return component == null ? Component.empty() : component;
    }

    private static void drawBorder(GuiGraphics graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + 1, color);
        graphics.fill(x, y + height - 1, x + width, y + height, color);
        graphics.fill(x, y, x + 1, y + height, color);
        graphics.fill(x + width - 1, y, x + width, y + height, color);
    }

    private static String formatDouble(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.0001D) {
            return String.format(Locale.ROOT, "%.0f", value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private record ProviderHit(int index, int x, int y, int width, int height) {
        private boolean contains(double mouseX, double mouseY) {
            return inside(mouseX, mouseY, this.x, this.y, this.width, this.height);
        }
    }

    private record CategoryHit(int index, int x, int y, int width, int height) {
        private boolean contains(double mouseX, double mouseY) {
            return inside(mouseX, mouseY, this.x, this.y, this.width, this.height);
        }
    }

    private record OptionRow(ConfigEntry entry, int x, int y, int width, int height,
                             int controlX, int controlY, int controlWidth, int controlHeight) {
        private boolean contains(double mouseX, double mouseY) {
            return inside(mouseX, mouseY, this.x, this.y, this.width, this.height);
        }

        private boolean containsControl(double mouseX, double mouseY) {
            return inside(mouseX, mouseY, this.controlX, this.controlY,
                    this.controlWidth, this.controlHeight);
        }
    }
}
