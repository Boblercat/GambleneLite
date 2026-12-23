package io.github.boblercat.gamblenelite.client;

import io.github.boblercat.gamblenelite.Tags;
import io.github.boblercat.gamblenelite.gui.ContainerSlotMachine;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

/** Client only. Shows the slots and sends the button press. The server does the rest. */
public class GuiSlotMachine extends GuiContainer {

    private static final ResourceLocation BACKGROUND = new ResourceLocation(Tags.MOD_ID, "textures/gui/slot_machine.png");
    private static final int TEXT_COLOR = 0x404040;

    public GuiSlotMachine(ContainerSlotMachine container) {
        super(container);
    }

    @Override
    public void initGui() {
        super.initGui();
        addButton(new GuiButton(ContainerSlotMachine.PLAY_BUTTON, guiLeft + 63, guiTop + 20, 50, 20,
                I18n.format("gui.gamblenelite.slot_machine.play")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == ContainerSlotMachine.PLAY_BUTTON) {
            mc.playerController.sendEnchantPacket(inventorySlots.windowId, button.id);
        }
    }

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
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("tile.gamblenelite.slot_machine.name");
        fontRenderer.drawString(title, (xSize - fontRenderer.getStringWidth(title)) / 2, 6, TEXT_COLOR);
        fontRenderer.drawString(I18n.format("container.inventory"), 8, ySize - 94, TEXT_COLOR);
    }

}
