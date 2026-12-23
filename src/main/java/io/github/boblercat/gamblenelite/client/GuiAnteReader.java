package io.github.boblercat.gamblenelite.client;

import io.github.boblercat.gamblenelite.Tags;
import io.github.boblercat.gamblenelite.gui.ContainerAnteReader;
import io.github.boblercat.gamblenelite.stake.StakeData;
import io.github.boblercat.gamblenelite.stake.StakeInstance;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Client only. Lists the item's stakes with their descriptions.
 * Six stakes do not fit on the panel at once, so the list scrolls with the mouse wheel or the scroll bar.
 */
public class GuiAnteReader extends GuiContainer {

    private static final ResourceLocation BACKGROUND = new ResourceLocation(Tags.MOD_ID, "textures/gui/ante_reader.png");
    private static final int TITLE_COLOR = 0x404040;
    private static final int TEXT_COLOR = 0xC0C0C0;
    private static final int BAR_COLOR = 0xFFA0A0A0;

    // These must fit inside the dark panel in the image.
    private static final int TEXT_X = 33;
    private static final int TEXT_Y = 17;
    private static final int TEXT_WIDTH = 126;
    private static final int LINE_HEIGHT = 9;
    private static final int VISIBLE_LINES = 6;
    private static final int BAR_X = 162;
    private static final int BAR_Y = 17;
    private static final int BAR_WIDTH = 5;
    private static final int BAR_HEIGHT = 52;

    private final ContainerAnteReader container;
    private final List<String> lines = new ArrayList<>();
    private ItemStack shownItem = ItemStack.EMPTY;
    /** Index of the first visible line. */
    private int scroll;
    private boolean draggingBar;

    public GuiAnteReader(ContainerAnteReader container) {
        super(container);
        this.container = container;
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        ItemStack stack = container.getItem();
        if (stack != shownItem) {
            shownItem = stack;
            scroll = 0;
        }
        updateLines(stack);
        scrollTo(scroll);
    }

    private void updateLines(ItemStack stack) {
        lines.clear();
        if (stack.isEmpty()) {
            return;
        }
        List<StakeInstance> stakes = StakeData.getStakes(stack);
        if (stakes.isEmpty()) {
            lines.addAll(fontRenderer.listFormattedStringToWidth(I18n.format("gui.gamblenelite.ante_reader.empty"), TEXT_WIDTH));
        }
        for (StakeInstance instance : stakes) {
            lines.addAll(fontRenderer.listFormattedStringToWidth(
                    instance.stake.getDisplayName(instance.level).getFormattedText(), TEXT_WIDTH));
            lines.addAll(fontRenderer.listFormattedStringToWidth(
                    instance.stake.getDescription(instance.level).getFormattedText(), TEXT_WIDTH));
        }
    }

    // Scrolling

    private int getMaxScroll() {
        return Math.max(0, lines.size() - VISIBLE_LINES);
    }

    private void scrollTo(int line) {
        scroll = MathHelper.clamp(line, 0, getMaxScroll());
    }

    private int getThumbHeight() {
        return BAR_HEIGHT * VISIBLE_LINES / lines.size();
    }

    /** Centers the bar's thumb on the mouse. */
    private void scrollToMouse(int mouseY) {
        int thumbHeight = getThumbHeight();
        float position = (mouseY - guiTop - BAR_Y - thumbHeight / 2.0F) / (BAR_HEIGHT - thumbHeight);
        scrollTo(Math.round(position * getMaxScroll()));
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scrollTo(scroll - Integer.signum(wheel));
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0 && getMaxScroll() > 0 && isPointInRegion(BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT, mouseX, mouseY)) {
            draggingBar = true;
            scrollToMouse(mouseY);
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (!draggingBar) {
            super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        } else if (getMaxScroll() > 0) {
            scrollToMouse(mouseY);
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (draggingBar) {
            // Not passed on: letting go outside the window would throw the item on the cursor.
            draggingBar = false;
            return;
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    // Drawing

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(BACKGROUND);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

        if (getMaxScroll() > 0) {
            int thumbHeight = getThumbHeight();
            int left = guiLeft + BAR_X;
            int top = guiTop + BAR_Y + (BAR_HEIGHT - thumbHeight) * scroll / getMaxScroll();
            drawRect(left, top, left + BAR_WIDTH, top + thumbHeight, BAR_COLOR);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("tile.gamblenelite.ante_reader.name");
        fontRenderer.drawString(title, (xSize - fontRenderer.getStringWidth(title)) / 2, 5, TITLE_COLOR);
        fontRenderer.drawString(I18n.format("container.inventory"), 8, ySize - 94, TITLE_COLOR);

        for (int i = 0; i < VISIBLE_LINES && scroll + i < lines.size(); i++) {
            fontRenderer.drawString(lines.get(scroll + i), TEXT_X, TEXT_Y + i * LINE_HEIGHT, TEXT_COLOR);
        }
    }

}
