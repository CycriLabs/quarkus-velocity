package com.cycrilabs.quarkus.velocity.it;

import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;

@Path("/render")
public class TemplateResource {
    @Inject
    VelocityEngine engine;

    @GET
    @Path("/collection/{type}")
    @Produces(MediaType.TEXT_PLAIN)
    public String renderCollection(final String type) {
        final List<String> one = List.of("a");
        final Map<String, String> map = Map.of("k", "a");
        final Object values = switch (type) {
            case "ArrayList" -> new ArrayList<>(one);
            case "LinkedList" -> new LinkedList<>(one);
            case "ArrayDeque" -> new ArrayDeque<>(one);
            case "PriorityQueue" -> new PriorityQueue<>(one);
            case "CopyOnWriteArrayList" -> new CopyOnWriteArrayList<>(one);
            case "List.of" -> one;
            case "Arrays.asList" -> Arrays.asList("a");
            case "Stream.toList" -> Stream.of("a").toList();
            case "unmodifiableList" -> Collections.unmodifiableList(new ArrayList<>(one));
            case "HashSet" -> new HashSet<>(one);
            case "LinkedHashSet" -> new LinkedHashSet<>(one);
            case "TreeSet" -> new TreeSet<>(one);
            case "Set.of" -> Set.of("a");
            case "HashMap" -> new HashMap<>(map);
            case "LinkedHashMap" -> new LinkedHashMap<>(map);
            case "TreeMap" -> new TreeMap<>(map);
            case "EnumMap" -> new EnumMap<>(Map.of(DayOfWeek.MONDAY, "a"));
            case "ConcurrentHashMap" -> new ConcurrentHashMap<>(map);
            case "Map.of" -> map;
            case "HashMap.keySet" -> new HashMap<>(Map.of("a", "v")).keySet();
            case "HashMap.values" -> new HashMap<>(map).values();
            default -> throw new NotFoundException(type);
        };
        final VelocityContext context = new VelocityContext();
        context.put("values", values);
        final StringWriter writer = new StringWriter();
        engine.getTemplate("velocity/collection.vm").merge(context, writer);
        return writer.toString();
    }

    @GET
    @Path("/{template}")
    @Produces(MediaType.TEXT_PLAIN)
    public String render(final String template) {
        final VelocityContext context = new VelocityContext();
        context.put("arrayList", new ArrayList<>(List.of("a", "b")));
        context.put("immutableList", List.of("a", "b", "c"));
        context.put("hashMap", new HashMap<>(Map.of("k", "v")));
        context.put("treeMap", new TreeMap<>(Map.of("x", 1, "y", 2)));
        context.put("text", "text");
        context.put("price", new BigDecimal("1.50"));
        context.put("date", LocalDate.of(2026, 1, 31));
        context.put("item", new Item("widget"));
        final StringWriter writer = new StringWriter();
        engine.getTemplate("velocity/" + template + ".vm").merge(context, writer);
        return writer.toString();
    }
}
