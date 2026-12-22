package com.cycrilabs.quarkus.velocity.deployment;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.AbstractCollection;
import java.util.AbstractList;
import java.util.AbstractMap;
import java.util.AbstractQueue;
import java.util.AbstractSequentialList;
import java.util.AbstractSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.SequencedCollection;
import java.util.SequencedMap;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.apache.velocity.runtime.directive.ForeachScope;
import org.jboss.jandex.IndexView;

import com.cycrilabs.quarkus.velocity.runtime.VelocityBuildTimeConfig;
import com.cycrilabs.quarkus.velocity.runtime.VelocityEngineProducer;

import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import io.quarkus.deployment.builditem.HotDeploymentWatchedFileBuildItem;
import io.quarkus.deployment.builditem.IndexDependencyBuildItem;
import io.quarkus.deployment.builditem.nativeimage.NativeImageResourceBuildItem;
import io.quarkus.deployment.builditem.nativeimage.NativeImageResourcePatternsBuildItem;
import io.quarkus.deployment.builditem.nativeimage.ReflectiveClassBuildItem;

public class VelocityProcessor {
    private static final String FEATURE = "velocity";

    /**
     * JDK types whose methods are commonly called in templates. Velocity searches the public classes in the hierarchy of a
     * value first and then its public interfaces. Public collections therefore have to be registered themselves, while
     * the abstract classes and interfaces cover the non-public ones, e.g. the result of {@link List#of()}.
     */
    private static final Class<?>[] JDK_TEMPLATE_TYPES = {
            Object.class, Iterable.class, Iterator.class,
            Collection.class, SequencedCollection.class, List.class, Queue.class, Deque.class,
            Set.class, SortedSet.class, NavigableSet.class,
            Map.class, Map.Entry.class, SequencedMap.class, SortedMap.class, NavigableMap.class,
            AbstractCollection.class, AbstractList.class, AbstractSequentialList.class, AbstractSet.class,
            AbstractQueue.class, AbstractMap.class,
            ArrayList.class, LinkedList.class, ArrayDeque.class, PriorityQueue.class, CopyOnWriteArrayList.class,
            HashSet.class, LinkedHashSet.class, TreeSet.class,
            HashMap.class, LinkedHashMap.class, TreeMap.class, EnumMap.class, ConcurrentHashMap.class,
            AbstractMap.SimpleEntry.class, AbstractMap.SimpleImmutableEntry.class,
            CharSequence.class, String.class, Comparable.class, Enum.class, Optional.class, UUID.class,
            Number.class, Boolean.class, Character.class, Byte.class, Short.class, Integer.class, Long.class,
            Float.class, Double.class, BigDecimal.class, BigInteger.class,
            Date.class, Duration.class, Instant.class, LocalDate.class, LocalTime.class, LocalDateTime.class,
            OffsetDateTime.class, ZonedDateTime.class
    };

    @BuildStep
    FeatureBuildItem feature() {
        return new FeatureBuildItem(FEATURE);
    }

    @BuildStep
    AdditionalBeanBuildItem engineProducer() {
        return new AdditionalBeanBuildItem(VelocityEngineProducer.class);
    }

    @BuildStep
    void templates(final VelocityBuildTimeConfig config,
            final BuildProducer<NativeImageResourcePatternsBuildItem> nativeResources,
            final BuildProducer<HotDeploymentWatchedFileBuildItem> watchedFiles) {
        final String root = normalize(config.templateRoot());
        nativeResources.produce(NativeImageResourcePatternsBuildItem.builder()
                .includeGlob(root + "/**")
                .build());
        watchedFiles.produce(HotDeploymentWatchedFileBuildItem.builder()
                .setLocationPredicate(path -> path.startsWith(root + "/"))
                .build());
    }

    private static String normalize(final String templateRoot) {
        final String root = templateRoot.strip().replaceAll("^/+|/+$", "");
        if (root.isEmpty()) {
            throw new IllegalArgumentException("quarkus.velocity.template-root must name a directory");
        }
        return root;
    }

    @BuildStep
    NativeImageResourceBuildItem initResources() {
        return new NativeImageResourceBuildItem(
                "org/apache/velocity/runtime/defaults/velocity.properties",
                "org/apache/velocity/runtime/defaults/directive.properties");
    }

    @BuildStep
    void reflectiveClass(final BuildProducer<ReflectiveClassBuildItem> reflectiveClass,
            final CombinedIndexBuildItem combinedIndex) {
        final IndexView index = combinedIndex.getIndex();
        reflectiveClass.produce(
                ReflectiveClassBuildItem.builder(
                                index.getKnownClasses().stream()
                                        .map(ci -> ci.name().toString())
                                        .filter(n -> n.startsWith("org.apache.velocity.runtime") ||
                                                n.startsWith("org.apache.velocity.util.introspection"))
                                        .toArray(String[]::new))
                        .build());
        reflectiveClass.produce(
                ReflectiveClassBuildItem.builder(ForeachScope.class.getName())
                        .methods()
                        .build());
        reflectiveClass.produce(
                ReflectiveClassBuildItem.builder(
                                Arrays.stream(JDK_TEMPLATE_TYPES)
                                        .map(Class::getName)
                                        .toArray(String[]::new))
                        .constructors(false)
                        .publicMethods()
                        .build());
    }

    @BuildStep
    IndexDependencyBuildItem registerDependencyForIndex() {
        return new IndexDependencyBuildItem("org.apache.velocity", "velocity-engine-core");
    }
}
