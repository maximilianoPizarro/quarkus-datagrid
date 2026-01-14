package com.example;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.infinispan.client.hotrod.RemoteCache;
import org.infinispan.client.hotrod.RemoteCacheManager;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Path("/cache")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CacheResource {

    private static final String CACHE_NAME = "default";

    @Inject
    RemoteCacheManager cacheManager;

    private RemoteCache<String, String> getOrCreateCache() {
        RemoteCache<String, String> cache = cacheManager.getCache(CACHE_NAME);
        if (cache == null) {
            // Create cache if it doesn't exist
            // Try with default template first, then without template
            try {
                cache = cacheManager.administration().getOrCreateCache(CACHE_NAME, "default");
            } catch (Exception e1) {
                try {
                    // Try with org.infinispan.DIST_SYNC template
                    cache = cacheManager.administration().getOrCreateCache(CACHE_NAME, "org.infinispan.DIST_SYNC");
                } catch (Exception e2) {
                    // Last resort: try to get cache again (it might have been created)
                    cache = cacheManager.getCache(CACHE_NAME);
                    if (cache == null) {
                        throw new RuntimeException("Unable to create or retrieve cache: " + CACHE_NAME, e2);
                    }
                }
            }
        }
        return cache;
    }

    @GET
    @Path("/{key}")
    public Response getValue(@PathParam("key") String key) {
        try {
            RemoteCache<String, String> cache = getOrCreateCache();
            String value = cache.get(key);
            
            if (value == null) {
                return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Key not found: " + key))
                    .build();
            }
            
            return Response.ok(Map.of("key", key, "value", value)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("error", e.getMessage()))
                .build();
        }
    }

    @POST
    @Path("/{key}")
    public Response putValue(@PathParam("key") String key, Map<String, String> body) {
        try {
            RemoteCache<String, String> cache = getOrCreateCache();
            String value = body.get("value");
            
            if (value == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Value is required"))
                    .build();
            }
            
            cache.put(key, value);
            return Response.ok(Map.of("key", key, "value", value, "message", "Value stored successfully"))
                .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("error", e.getMessage()))
                .build();
        }
    }

    @DELETE
    @Path("/{key}")
    public Response deleteValue(@PathParam("key") String key) {
        try {
            RemoteCache<String, String> cache = getOrCreateCache();
            String removed = cache.remove(key);
            
            if (removed == null) {
                return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Key not found: " + key))
                    .build();
            }
            
            return Response.ok(Map.of("key", key, "message", "Value deleted successfully"))
                .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("error", e.getMessage()))
                .build();
        }
    }

    @GET
    @Path("/keys")
    public Response getAllKeys() {
        try {
            RemoteCache<String, String> cache = getOrCreateCache();
            Set<String> keys = cache.keySet();
            
            return Response.ok(Map.of("keys", keys, "count", keys.size())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("error", e.getMessage()))
                .build();
        }
    }

    @GET
    @Path("/stats")
    public Response getStats() {
        try {
            RemoteCache<String, String> cache = getOrCreateCache();
            int size = cache.size();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("cacheName", CACHE_NAME);
            stats.put("size", size);
            stats.put("serverInfo", cacheManager.getServers());
            
            return Response.ok(stats).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("error", e.getMessage()))
                .build();
        }
    }
}
