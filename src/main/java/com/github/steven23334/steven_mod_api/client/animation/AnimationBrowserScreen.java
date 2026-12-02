package com.github.steven23334.steven_mod_api.client.animation;

import com.github.steven23334.steven_mod_api.StevenModAPI;
import com.github.steven23334.steven_mod_api.network.PlayAnimationC2SPacket;
import com.github.steven23334.steven_mod_api.network.StopAnimationC2SPacket;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 女仆动画浏览器。按动画提供者所属模组自动分标签页，标签页过多时自动分页。
 */
public final class AnimationBrowserScreen extends Screen {
    private static final int TAB_WIDTH = 96;
    private static final int TAB_GAP = 4;
    private static final int TAB_Y = 30;
    private static final int TAB_HEIGHT = 20;
    private static final int LIST_TOP = 58;
    private static final int LIST_BOTTOM_MARGIN = 46;
    private static final int ROW_HEIGHT = 22;
    private static final int SIDE_MARGIN = 16;

    private final int maidId;
    private final Map<String, ItemStack> iconCache = new HashMap<>();
    private EntityMaid maid;
    private List<AnimationTab> tabs = List.of();
    private List<Row> rows = List.of();
    private int activeTab;
    private int tabPage;
    private int scroll;
    private int hoveredRow = -1;
    private String playingProviderId;
    private String playingAnimationId;

    private Button previousPageButton;
    private Button nextPageButton;

    public AnimationBrowserScreen(int maidId) {
        super(Component.translatable("gui.steven_mod_api.animation.title"));
        this.maidId = maidId;
    }

    @Override
    protected void init() {
        var level = Minecraft.getInstance().level;
        this.maid = level != null && level.getEntity(maidId) instanceof EntityMaid entityMaid ? entityMaid : null;
        if (this.maid == null) {
            this.onClose();
            return;
        }

        this.tabs = AnimationProviderRegistry.getTabs(this.maid);
        if (this.tabs.isEmpty()) {
            this.activeTab = 0;
        } else {
            this.activeTab = Mth.clamp(this.activeTab, 0, this.tabs.size() - 1);
        }
        this.tabPage = Mth.clamp(this.tabPage, 0, Math.max(0, pageCount() - 1));
        int firstOnPage = this.tabPage * tabsPerPage();
        if (!this.tabs.isEmpty()
                && (this.activeTab < firstOnPage || this.activeTab >= firstOnPage + tabsPerPage())) {
            this.activeTab = Math.min(firstOnPage, this.tabs.size() - 1);
        }
        this.rebuildRows();

        this.previousPageButton = this.addRenderableWidget(Button.builder(Component.literal("<"), button -> changePage(-1))
                .bounds(8, TAB_Y, 18, TAB_HEIGHT).build());
        this.nextPageButton = this.addRenderableWidget(Button.builder(Component.literal(">"), button -> changePage(1))
                .bounds(this.width - 26, TAB_Y, 18, TAB_HEIGHT).build());

        int centerX = this.width / 2;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.steven_mod_api.animation.stop"),
                        button -> stopAll())
                .bounds(centerX - 105, this.height - 32, 100, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.steven_mod_api.animation.close"),
                        button -> this.onClose())
                .bounds(centerX + 5, this.height - 32, 100, 20).build());

        this.updatePageButtons();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // 半透明背景：不遮挡世界，方便一边看界面一边看女仆动画。
        graphics.fill(0, 0, this.width, this.height, 0x88000000);

        this.renderHeader(graphics);
        this.renderTabs(graphics, mouseX, mouseY);
        this.renderList(graphics, mouseX, mouseY);
        this.renderStatus(graphics);

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }

        if (this.hoveredRow >= 0 && this.hoveredRow < this.rows.size()) {
            Row row = this.rows.get(this.hoveredRow);
            Component providerName = this.findProviderTitle(row.provider().id());
            graphics.renderComponentTooltip(this.font, List.of(
                    row.entry().displayName(),
                    Component.translatable("gui.steven_mod_api.animation.tooltip_id", row.entry().id())
                            .withStyle(ChatFormatting.GRAY),
                    Component.translatable("gui.steven_mod_api.animation.tooltip_provider", providerName)
                            .withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
        }
    }

    private void renderHeader(GuiGraphics graphics) {
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
        if (this.maid != null) {
            Component subtitle = Component.translatable("gui.steven_mod_api.animation.subtitle", this.maid.getDisplayName());
            String text = this.font.plainSubstrByWidth(subtitle.getString(), this.width - 40);
            graphics.drawCenteredString(this.font, Component.literal(text), this.width / 2, 20, 0xFFB8B8B8);
        }
        if (pageCount() > 1) {
            Component page = Component.translatable("gui.steven_mod_api.animation.page", this.tabPage + 1, pageCount());
            graphics.drawString(this.font, page, this.width - 8 - this.font.width(page), 12,
                    0xFFAAAAAA, false);
        }
    }

    private void renderTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        int perPage = tabsPerPage();
        int first = this.tabPage * perPage;
        int visible = Math.min(perPage, Math.max(0, this.tabs.size() - first));
        for (int i = 0; i < visible; i++) {
            int index = first + i;
            int x = 32 + i * (TAB_WIDTH + TAB_GAP);
            int y = TAB_Y;
            boolean active = index == this.activeTab;
            boolean hovered = mouseX >= x && mouseX < x + TAB_WIDTH
                    && mouseY >= y && mouseY < y + TAB_HEIGHT;

            int background = active ? 0xFF2E5E8A : hovered ? 0xFF3A3A3A : 0xFF222222;
            graphics.fill(x, y, x + TAB_WIDTH, y + TAB_HEIGHT, background);
            graphics.fill(x, y, x + TAB_WIDTH, y + 1, active ? 0xFF7FB7E8 : 0xFF555555);
            graphics.fill(x, y + TAB_HEIGHT - 1, x + TAB_WIDTH, y + TAB_HEIGHT, 0xFF111111);

            Component label = this.tabs.get(index).title();
            ItemStack icon = this.tabs.get(index).providers().isEmpty()
                    ? ItemStack.EMPTY : this.icon(this.tabs.get(index).providers().getFirst());
            if (!icon.isEmpty()) {
                graphics.renderItem(icon, x + 4, y + 2);
            }
            String text = this.font.plainSubstrByWidth(label.getString(), TAB_WIDTH - 30);
            graphics.drawCenteredString(this.font, Component.literal(text),
                    x + 24 + (TAB_WIDTH - 24) / 2, y + 6,
                    active ? 0xFFFFFFFF : 0xFFCCCCCC);
        }
    }

    private void renderList(GuiGraphics graphics, int mouseX, int mouseY) {
        this.hoveredRow = -1;
        int left = SIDE_MARGIN;
        int right = this.width - SIDE_MARGIN;
        int top = LIST_TOP;
        int bottom = listBottom();

        graphics.fill(left - 4, top - 4, right + 4, bottom + 4, 0x66000000);

        if (this.rows.isEmpty()) {
            Component message = this.tabs.isEmpty()
                    ? Component.translatable("gui.steven_mod_api.animation.empty_providers")
                    : Component.translatable("gui.steven_mod_api.animation.empty_animations");
            graphics.drawCenteredString(this.font, message, this.width / 2, (top + bottom) / 2, 0xFFAAAAAA);
            return;
        }

        int visibleRows = visibleRows();
        int first = this.scroll;
        int last = Math.min(this.rows.size(), first + visibleRows);

        graphics.enableScissor(left, top, right, bottom);
        for (int i = first; i < last; i++) {
            int rowY = top + (i - first) * ROW_HEIGHT;
            Row row = this.rows.get(i);
            boolean hovered = mouseX >= left && mouseX < right
                    && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
            if (hovered) {
                this.hoveredRow = i;
            }
            boolean playing = this.isPlaying(row);
            int background = playing ? 0x5533AA55 : hovered ? 0x553A6EA5
                    : (i % 2 == 0 ? 0x22FFFFFF : 0x11000000);
            graphics.fill(left, rowY, right, rowY + ROW_HEIGHT - 1, background);

            ItemStack icon = this.icon(row.provider());
            if (!icon.isEmpty()) {
                graphics.renderItem(icon, left + 4, rowY + 3);
            }

            Component displayName = row.entry().displayName();
            String text = this.font.plainSubstrByWidth(displayName.getString(), right - left - 150);
            graphics.drawString(this.font, Component.literal(text), left + 26, rowY + 6,
                    playing ? 0xFF88FF88 : 0xFFF0F0F0, false);

            String detail = detailText(row.entry());
            graphics.drawString(this.font, detail, right - 54 - this.font.width(detail), rowY + 6,
                    0xFF999999, false);

            graphics.drawString(this.font, playing ? "■" : "▶", right - 18, rowY + 6,
                    playing ? 0xFF55FF55 : 0xFFFFD966, false);
        }
        graphics.disableScissor();

        if (this.rows.size() > visibleRows) {
            int trackHeight = bottom - top;
            int barHeight = Math.max(16, trackHeight * visibleRows / this.rows.size());
            int maxScroll = maxScroll();
            int barY = top + (trackHeight - barHeight) * (maxScroll == 0 ? 0 : this.scroll / maxScroll);
            graphics.fill(right - 3, barY, right - 1, barY + barHeight, 0xFF7FB7E8);
        }
    }

    private void renderStatus(GuiGraphics graphics) {
        int y = this.height - 42;
        Component status;
        if (this.playingProviderId != null && this.playingAnimationId != null) {
            status = Component.translatable("gui.steven_mod_api.animation.playing",
                    this.findProviderTitle(this.playingProviderId),
                    this.findAnimationName(this.playingProviderId, this.playingAnimationId));
        } else {
            status = Component.translatable("gui.steven_mod_api.animation.idle");
        }
        String text = this.font.plainSubstrByWidth(status.getString(), this.width - SIDE_MARGIN * 2 - 20);
        graphics.drawString(this.font, Component.literal(text), SIDE_MARGIN, y,
                this.playingProviderId != null ? 0xFF88FF88 : 0xFFAAAAAA, false);
    }

    private Component findProviderTitle(String providerId) {
        for (AnimationTab tab : this.tabs) {
            for (AnimationProvider provider : tab.providers()) {
                if (provider.id().equals(providerId)) {
                    return tab.title();
                }
            }
        }
        AnimationProvider provider = AnimationProviderRegistry.get(providerId);
        return provider == null ? Component.literal(providerId) : provider.displayName();
    }

    private Component findAnimationName(String providerId, String animationId) {
        for (Row row : this.rows) {
            if (row.provider().id().equals(providerId) && row.entry().id().equals(animationId)) {
                return row.entry().displayName();
            }
        }
        return Component.literal(animationId);
    }

    private String detailText(AnimationEntry entry) {
        String loop = Component.translatable(entry.loop()
                ? "gui.steven_mod_api.animation.loop" : "gui.steven_mod_api.animation.once").getString();
        if (entry.durationSeconds() <= 0.0F) {
            return loop;
        }
        return loop + "  " + String.format(Locale.ROOT, "%.1fs", entry.durationSeconds());
    }

    private void rebuildRows() {
        List<Row> built = new ArrayList<>();
        if (this.activeTab >= 0 && this.activeTab < this.tabs.size()) {
            for (AnimationProvider provider : this.tabs.get(this.activeTab).providers()) {
                try {
                    for (AnimationEntry entry : provider.animations(this.maid)) {
                        if (entry != null && entry.id() != null && entry.displayName() != null) {
                            built.add(new Row(provider, entry));
                        }
                    }
                } catch (Throwable throwable) {
                    StevenModAPI.LOGGER.warn("Animation provider {} failed to list animations",
                            provider.id(), throwable);
                }
            }
        }
        this.rows = built;
        this.scroll = Mth.clamp(this.scroll, 0, maxScroll());
    }

    private void changePage(int delta) {
        int pages = pageCount();
        if (pages <= 1) {
            return;
        }
        this.tabPage = Mth.clamp(this.tabPage + delta, 0, pages - 1);
        int first = this.tabPage * tabsPerPage();
        if (first >= this.tabs.size()) {
            first = Math.max(0, this.tabs.size() - 1);
            this.tabPage = first / tabsPerPage();
        }
        if (this.activeTab < first || this.activeTab >= first + tabsPerPage()) {
            this.activeTab = Math.min(first, Math.max(0, this.tabs.size() - 1));
            this.rebuildRows();
        }
        this.updatePageButtons();
    }

    private void setActiveTab(int index) {
        if (index < 0 || index >= this.tabs.size() || index == this.activeTab) {
            return;
        }
        this.activeTab = index;
        this.scroll = 0;
        this.rebuildRows();
    }

    private void updatePageButtons() {
        boolean multiple = pageCount() > 1;
        this.previousPageButton.visible = multiple;
        this.nextPageButton.visible = multiple;
        this.previousPageButton.active = multiple && this.tabPage > 0;
        this.nextPageButton.active = multiple && this.tabPage < pageCount() - 1;
    }

    private void play(Row row) {
        PacketDistributor.sendToServer(new PlayAnimationC2SPacket(this.maidId,
                row.provider().id(), row.entry().id(), row.entry().loop()));
        this.playingProviderId = row.provider().id();
        this.playingAnimationId = row.entry().id();
    }

    private void stopAll() {
        Set<String> providerIds = new LinkedHashSet<>();
        for (AnimationProvider provider : AnimationProviderRegistry.getAll()) {
            providerIds.add(provider.id());
        }
        // 即使当前目标不可用，也把内置来源一起停掉，避免切换模型后残留。
        providerIds.add(TlmAnimationProvider.ID);
        providerIds.add(YsmAnimationProvider.ID);
        for (String providerId : providerIds) {
            PacketDistributor.sendToServer(new StopAnimationC2SPacket(this.maidId, providerId));
        }
        this.playingProviderId = null;
        this.playingAnimationId = null;
    }

    private boolean isPlaying(Row row) {
        return row.provider().id().equals(this.playingProviderId)
                && row.entry().id().equals(this.playingAnimationId);
    }

    private ItemStack icon(AnimationProvider provider) {
        return this.iconCache.computeIfAbsent(provider.id(), id -> {
            ItemStack icon = provider.icon();
            return icon == null ? ItemStack.EMPTY : icon;
        });
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (handleTabClick(mouseX, mouseY)) {
                return true;
            }
            if (handleRowClick(mouseX, mouseY)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean handleTabClick(double mouseX, double mouseY) {
        if (mouseY < TAB_Y || mouseY >= TAB_Y + TAB_HEIGHT) {
            return false;
        }
        int perPage = tabsPerPage();
        int first = this.tabPage * perPage;
        int visible = Math.min(perPage, Math.max(0, this.tabs.size() - first));
        for (int i = 0; i < visible; i++) {
            int x = 32 + i * (TAB_WIDTH + TAB_GAP);
            if (mouseX >= x && mouseX < x + TAB_WIDTH) {
                this.setActiveTab(first + i);
                return true;
            }
        }
        return false;
    }

    private boolean handleRowClick(double mouseX, double mouseY) {
        if (this.rows.isEmpty()) {
            return false;
        }
        int left = SIDE_MARGIN;
        int right = this.width - SIDE_MARGIN;
        int top = LIST_TOP;
        int bottom = listBottom();
        if (mouseX < left || mouseX >= right || mouseY < top || mouseY >= bottom) {
            return false;
        }
        int index = this.scroll + (int) ((mouseY - top) / ROW_HEIGHT);
        if (index < 0 || index >= this.rows.size()) {
            return false;
        }
        this.play(this.rows.get(index));
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int left = SIDE_MARGIN;
        int right = this.width - SIDE_MARGIN;
        if (mouseX >= left && mouseX < right && mouseY >= LIST_TOP && mouseY < listBottom()) {
            if (scrollY != 0.0D) {
                this.scroll = Mth.clamp(this.scroll - (int) Math.signum(scrollY), 0, maxScroll());
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void tick() {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(this.maidId) instanceof EntityMaid)) {
            this.onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int listBottom() {
        return Math.max(LIST_TOP + ROW_HEIGHT, this.height - LIST_BOTTOM_MARGIN);
    }

    private int visibleRows() {
        return Math.max(1, (listBottom() - LIST_TOP) / ROW_HEIGHT);
    }

    private int maxScroll() {
        return Math.max(0, this.rows.size() - visibleRows());
    }

    private int tabsPerPage() {
        return Math.max(1, (this.width - 64) / (TAB_WIDTH + TAB_GAP));
    }

    private int pageCount() {
        return Math.max(1, (this.tabs.size() + tabsPerPage() - 1) / tabsPerPage());
    }

    private record Row(AnimationProvider provider, AnimationEntry entry) {
    }
}
