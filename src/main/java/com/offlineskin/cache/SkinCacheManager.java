package com.offlineskin.cache;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.offlineskin.OfflineSkinCacheClient;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.*;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

public class SkinCacheManager {
    private final Path cacheDir;
    private final HttpClient httpClient;

    public SkinCacheManager(Path cacheDir) {
        this.cacheDir = cacheDir;
        this.httpClient = HttpClient.newHttpClient();
        try {
            Files.createDirectories(cacheDir.resolve("skins"));
            Files.createDirectories(cacheDir.resolve("capes"));
            Files.createDirectories(cacheDir.resolve("profiles"));
            Files.createDirectories(cacheDir.resolve("cpm"));       // CPM модели
            Files.createDirectories(cacheDir.resolve("meta"));
        } catch (IOException e) {
            OfflineSkinCacheClient.LOGGER.error("Failed to create cache dirs", e);
        }
    }

    // ==================== ELY.BY API ====================

    public CompletableFuture<Boolean> cacheElyBySkin(String nickname) {
        String url = "http://skinsystem.ely.by/skins/" + nickname + ".png";
        Path target = cacheDir.resolve("skins").resolve("ely_" + nickname + ".png");
        if (Files.exists(target) && !isCacheExpired(nickname, "ely", OfflineSkinCacheClient.CONFIG.cacheExpiryDays)) {
            return CompletableFuture.completedFuture(true);
        }
        return downloadAsync(url, target).thenApply(success -> {
            if (success) {
                saveMeta(nickname, "ely", System.currentTimeMillis());
                OfflineSkinCacheClient.LOGGER.info("Cached Ely.By skin for {}", nickname);
            }
            return success;
        });
    }

    public CompletableFuture<Boolean> cacheElyByCape(String nickname) {
        String url = "http://skinsystem.ely.by/cloaks/" + nickname + ".png";
        Path target = cacheDir.resolve("capes").resolve("ely_" + nickname + ".png");
        return downloadAsync(url, target);
    }

    public CompletableFuture<JsonObject> cacheElyByProfile(String nickname) {
        String url = "http://skinsystem.ely.by/profile/" + nickname;
        Path target = cacheDir.resolve("profiles").resolve("ely_" + nickname + ".json");

        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
                HttpResponse<String> response = httpClient.send(request, 
                    HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                    Files.writeString(target, response.body());
                    saveMeta(nickname, "ely", System.currentTimeMillis());
                    return json;
                }
                return null;
            } catch (Exception e) {
                OfflineSkinCacheClient.LOGGER.error("Failed to cache Ely.By profile for {}", nickname, e);
                return null;
            }
        });
    }

    // ==================== CPM (Customizable Player Models) ====================

    /**
     * CPM модели хранятся в:
     * 1. PNG-скинах (встроенные данные) — уже кэшируются как скины
     * 2. Отдельных .cpmproject файлах — кэшируем здесь
     * 3. Gist на GitHub — кэшируем как .cpmproject
     */

    public Path getCPMModelPath(String modelId) {
        return cacheDir.resolve("cpm").resolve(modelId + ".cpmproject");
    }

    public boolean hasCPMModel(String modelId) {
        return Files.exists(getCPMModelPath(modelId));
    }

    public void saveCPMModel(String modelId, byte[] data) {
        try {
            Files.write(getCPMModelPath(modelId), data);
            saveMeta(modelId, "cpm", System.currentTimeMillis());
            OfflineSkinCacheClient.LOGGER.info("Cached CPM model {}", modelId);
        } catch (IOException e) {
            OfflineSkinCacheClient.LOGGER.error("Failed to save CPM model {}", modelId, e);
        }
    }

    public byte[] getCPMModel(String modelId) {
        try {
            Path path = getCPMModelPath(modelId);
            if (Files.exists(path)) {
                return Files.readAllBytes(path);
            }
        } catch (IOException e) {
            OfflineSkinCacheClient.LOGGER.error("Failed to read CPM model {}", modelId, e);
        }
        return null;
    }

    public CompletableFuture<Boolean> cacheCPMModelFromURL(String modelId, String url) {
        Path target = getCPMModelPath(modelId);
        return downloadAsync(url, target).thenApply(success -> {
            if (success) {
                saveMeta(modelId, "cpm", System.currentTimeMillis());
                OfflineSkinCacheClient.LOGGER.info("Cached CPM model {} from URL", modelId);
            }
            return success;
        });
    }

    // ==================== УТИЛИТЫ ====================

    private CompletableFuture<Boolean> downloadAsync(String url, Path target) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
                HttpResponse<byte[]> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofByteArray());

                if (response.statusCode() == 200) {
                    Files.write(target, response.body());
                    return true;
                }
                return false;
            } catch (Exception e) {
                return false;
            }
        });
    }

    public Path getLocalSkin(String nickname, String source) {
        Path path = cacheDir.resolve("skins").resolve(source + "_" + nickname + ".png");
        return Files.exists(path) ? path : null;
    }

    public boolean hasLocalSkin(String nickname, String source) {
        return Files.exists(cacheDir.resolve("skins").resolve(source + "_" + nickname + ".png"));
    }

    public boolean isCacheExpired(String id, String source, int days) {
        Path meta = cacheDir.resolve("meta").resolve(source + "_" + id + ".json");
        if (!Files.exists(meta)) return true;
        try {
            String content = Files.readString(meta);
            JsonObject json = JsonParser.parseString(content).getAsJsonObject();
            long timestamp = json.get("timestamp").getAsLong();
            return Instant.ofEpochMilli(timestamp).plusSeconds(days * 86400L).isBefore(Instant.now());
        } catch (Exception e) {
            return true;
        }
    }

    private void saveMeta(String id, String source, long timestamp) {
        try {
            Files.createDirectories(cacheDir.resolve("meta"));
            Path meta = cacheDir.resolve("meta").resolve(source + "_" + id + ".json");
            JsonObject json = new JsonObject();
            json.addProperty("timestamp", timestamp);
            json.addProperty("source", source);
            json.addProperty("id", id);
            Files.writeString(meta, json.toString());
        } catch (IOException e) {
            OfflineSkinCacheClient.LOGGER.error("Failed to save meta", e);
        }
    }

    public long getCacheSizeMB() {
        try {
            return Files.walk(cacheDir)
                .filter(Files::isRegularFile)
                .mapToLong(p -> {
                    try { return Files.size(p); } catch (IOException e) { return 0; }
                })
                .sum() / (1024 * 1024);
        } catch (IOException e) {
            return 0;
        }
    }

    public int getSkinCacheCount() {
        try {
            return (int) Files.list(cacheDir.resolve("skins")).count();
        } catch (IOException e) {
            return 0;
        }
    }

    public int getCPMCacheCount() {
        try {
            return (int) Files.list(cacheDir.resolve("cpm")).count();
        } catch (IOException e) {
            return 0;
        }
    }

    public void clearExpiredCache(int days) {
        // TODO: рекурсивная очистка
    }
}
