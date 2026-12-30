package dev.xneednoname.mergemcaddon.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.utils.network.MeteorExecutor;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static dev.xneednoname.mergemcaddon.Addon.LOG;


public class Market {
    private static final String JsonUrl = "https://mergemc.net/worth/data/prices.json";
    private static final Map<Item, Double> ordervalues = new HashMap<>();
    private static final Map<Item, Long> orderage = new HashMap<>();
    private static final Map<Item, Integer> priceMap = new HashMap<>();
    private static long unixtimetoupdate;
    private static CompletableFuture<Double> pendingRequest;
    private static Item requestedItem;
    public static int getServerPriceOfItem(Item item) {
        return priceMap.get(item);
    }

    public static CompletableFuture<Double> getOrderValueOfItem(Item item, Integer acceptableCacheAge) {
        long unixTime = System.currentTimeMillis() / 1000L;
        if (orderage.containsKey(item) && unixTime - orderage.get(item) <= acceptableCacheAge) {
            return CompletableFuture.completedFuture(ordervalues.get(item));
        }
        if (pendingRequest != null && !pendingRequest.isDone()) {
            if (item == requestedItem) {return pendingRequest;}
            return CompletableFuture.failedFuture(new IllegalStateException("Another price request is pending."));
        }
        requestedItem = item;
        pendingRequest = new CompletableFuture<>();
        ChatUtils.sendPlayerMsg("/worth " + BuiltInRegistries.ITEM.getKey(item));
        return pendingRequest.orTimeout(3, TimeUnit.SECONDS).thenApply(price -> {
            ordervalues.put(item, price);
            orderage.put(item, System.currentTimeMillis() / 1000L);
            return price;
        });
    }
    @EventHandler
    private static void onReceiveMessage(ReceiveMessageEvent event) {
        if (pendingRequest == null || pendingRequest.isDone()) return;
        String message = event.getMessage().getString();
        if (message.contains("No player order")) {
            pendingRequest.complete(0.0);
            return;
        }
        Pattern pattern = Pattern.compile("Player orders pay up to \\$([\\d,]+(?:\\.\\d+)?)([kmb])?");
        Matcher m = pattern.matcher(message);
        if (m.find()) {
            double value = Double.parseDouble(m.group(1).replace(",", ""));
            String suffix = m.group(2);
            if (suffix != null) {
                switch (suffix.toLowerCase()) {
                    case "k" -> value *= 1_000;
                    case "m" -> value *= 1_000_000;
                    case "b" -> value *= 1_000_000_000;
                }
            }
            pendingRequest.complete(value);
        }
    }

    @EventHandler
    private static void onTick(TickEvent.Pre tick) {
        long unixTime = System.currentTimeMillis() / 1000L;
        if (unixTime > unixtimetoupdate && unixtimetoupdate > 0) {
            unixtimetoupdate = -1;
            MeteorExecutor.execute(() -> {
                try {
                    downloadPriceJson();
                } catch (Exception e) {
                    LOG.error(e.toString());
                }
            });
        }
    }
    public static void downloadPriceJson() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(JsonUrl))
            .header("Accept", "application/json")
            .GET()
            .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            String pricejson = response.body();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(pricejson);
            unixtimetoupdate = 3615L + (root.get("generatedAt").asLong() / 1000L);
            JsonNode items = root.get("items");
            if (items != null && items.isArray()) {
                for (JsonNode item : items) {
                    String key = item.get("k").asText();
                    int price = item.get("p").asInt();
                    price /= 100;
                    priceMap.put(BuiltInRegistries.ITEM.getValue(Identifier.parse(key)), price);
                }
            }
        } else {
            LOG.warn("Error: HTTP {}", response.statusCode());
            unixtimetoupdate = 20L + (System.currentTimeMillis() / 1000L);
        }
    }

}
