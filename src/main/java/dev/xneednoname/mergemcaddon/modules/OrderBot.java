package dev.xneednoname.mergemcaddon.modules;
import dev.xneednoname.mergemcaddon.Addon;
import dev.xneednoname.mergemcaddon.util.Market;
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

import static dev.xneednoname.mergemcaddon.Addon.LOG;

public class OrderBot extends Module {
    private int currentbid;
    private long lasttimechecked;
    private boolean closeonnext = false;
    private long lasttimepurchasecompleted;
    private static volatile boolean shouldrenderidalog = true;
    public OrderBot() {
        super(Addon.CATEGORY, "orderbot", "Automatically Order Items with the highest Bid. Set Up an Order Chest Ordering the Item and Put Money in it for Orderbot to Function you dont need to be at the Chest.");
    }
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final Setting<Item> bidItem = sgGeneral.add(new ItemSetting.Builder()
        .name("item type")
        .description("The Item to order.")
        .defaultValue(Items.CACTUS)
        .build()
    );
    private final Setting<Integer> updateSeconds = sgGeneral.add(new IntSetting.Builder()
        .name("update seconds")
        .description("How Many Seconds between Updating the Order.")
        .defaultValue(200)
        .max(3600)
        .min(10)
        .build()
    );
    private final Setting<Integer> maxBid = sgGeneral.add(new IntSetting.Builder()
        .name("max bid")
        .description("Maximum amount of Money the bot will bid.")
        .defaultValue(300)
        .max(1000000)
        .min(10)
        .build()
    );
    private final Setting<Boolean> alwaysRenderDialog = sgGeneral.add(new BoolSetting.Builder()
        .name("always render dialog")
        .description("Wether to always render the order dialog.")
        .defaultValue(false)
        .build()
    );
    @Override
    public void onActivate() {
        currentbid = 0;
        long unixTime = System.currentTimeMillis() / 1000L;
        lasttimechecked = unixTime - updateSeconds.get();
        lasttimepurchasecompleted = unixTime - updateSeconds.get();
    }
    private List<AbstractWidget> getAllWidgets(ContainerEventHandler container) {
        List<AbstractWidget> result = new ArrayList<>();
        for (GuiEventListener child : container.children()) {
            if (child instanceof AbstractWidget widget) {
                result.add(widget);
            }
            if (child instanceof ContainerEventHandler nestedContainer) {
                result.addAll(getAllWidgets(nestedContainer));
            }
        }
        return result;
    }
    public static boolean shouldRenderDialog() {
        return shouldrenderidalog;
    }
    @EventHandler
    private void onTick(TickEvent.Pre event) {
        long unixTime = System.currentTimeMillis() / 1000L;
        if (unixTime - lasttimechecked >= updateSeconds.get()) {
            lasttimechecked = unixTime;
            Market.getOrderValueOfItem(bidItem.get(), 0).thenAccept(orderval -> {
                int serverval = Market.getServerPriceOfItem(bidItem.get());
                int val = (int) Math.max(orderval, serverval);
                if (val > currentbid && val < maxBid.get()) {
                    if (!alwaysRenderDialog.get()) {
                        shouldrenderidalog = false;
                    } else {
                        shouldrenderidalog = true;
                    }
                    LOG.info("Sending /order mine. Always render: {}, Should render: {}", alwaysRenderDialog.get(), shouldrenderidalog);
                    ChatUtils.sendPlayerMsg("/order mine");
                    currentbid = val + 1;
                } else {
                    LOG.info("Didnt order higher {} {}", val, currentbid);
                }
            }).exceptionally(_ -> null);
        }
        if (closeonnext) {
            assert mc.player != null;
            assert mc.gui.screen() != null;
            String dialogtitle;
            try {
                dialogtitle = mc.gui.screen().getTitle().getString();
            } catch (NullPointerException _)  {
                dialogtitle = "";
            }
            mc.player.closeContainer();
            if (dialogtitle.toLowerCase().contains("order chest")) {
                closeonnext = false;
                shouldrenderidalog = true;
            };

        }
        else if (mc.gui.screen() instanceof DialogScreen<?> screen && unixTime - lasttimepurchasecompleted  >= updateSeconds.get() / 2) {
            for (AbstractWidget widget : getAllWidgets(screen)) {
                if (widget instanceof EditBox editBox && editBox.getValue().isEmpty() && screen.getTitle().getString().toLowerCase().contains("price for") && screen.getTitle().getString().toLowerCase().contains(Component.translatable(bidItem.get().getDescriptionId()).getString().toLowerCase())) {
                    editBox.setValue(String.valueOf(currentbid));
                    break;
                } else if (widget instanceof Button button && button.active) {
                    if (button.getMessage().getString().toLowerCase().contains("price") || button.getMessage().getString().toLowerCase().contains(Component.translatable(bidItem.get().getDescriptionId()).getString().toLowerCase())) {
                        LOG.info("Pressing Button {}", button.getMessage().getString());
                        button.onClick(new MouseButtonEvent(button.getX(), button.getY(), new MouseButtonInfo(0, 0)), false);
                        if (button.getMessage().getString().toLowerCase().contains("set price")) {
                            closeonnext = true;
                            lasttimepurchasecompleted = unixTime;
                        }
                        break;
                    } else {
                        LOG.info("Incorrect Button {} {}", button.getMessage().getString().toLowerCase(), Component.translatable(bidItem.get().getDescriptionId()).getString().toLowerCase());
                    }
                }
            }
        }
    }
}
