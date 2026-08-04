package io.github.areebgillani.boost.utils;

import io.vertx.core.eventbus.EventBus;
import io.vertx.core.eventbus.EventBusOptions;
import io.vertx.core.internal.logging.Logger;
import io.vertx.core.internal.logging.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BoosterEventBusUtils {
    private static BoosterEventBusUtils instance;
    private static final Logger logger = LoggerFactory.getLogger(BoosterEventBusUtils.class);

    /** Tracks which codec classes have already been registered per EventBus instance. */
    private static final Map<EventBus, Set<Class<?>>> registeredCodecs = new ConcurrentHashMap<>();

    public static EventBusOptions getClusterEventBusOptions(String hostIp){
        return new EventBusOptions()
                .setClusterPublicHost(hostIp)
                .setHost(hostIp);
    }

    /**
     * Registers default codecs and all provided types on the given EventBus.
     * Already-registered types are skipped. The caller's set is never mutated.
     *
     * @param eventBus the EventBus to register codecs on
     * @param typeList the custom types to register (may be immutable)
     */
    public static void addCodecForClusteredEventBus(EventBus eventBus, Set<Class<?>> typeList){
        Set<Class<?>> combined = new LinkedHashSet<>(getDefaultCodecTypes());
        if (typeList != null) {
            combined.addAll(typeList);
        }
        for (Class<?> type : combined) {
            registerCodecIfAbsent(eventBus, type);
        }
    }

    /**
     * Dynamically registers a single codec class on the given EventBus.
     * No-ops if the type is already registered.
     *
     * @param eventBus the EventBus to register the codec on
     * @param type     the class to register
     */
    public static void addCodec(EventBus eventBus, Class<?> type) {
        registerCodecIfAbsent(eventBus, type);
    }

    /**
     * Dynamically registers multiple codec classes on the given EventBus.
     * Already-registered types are skipped. The caller's collection is never mutated.
     *
     * @param eventBus the EventBus to register codecs on
     * @param types    the classes to register (may be immutable)
     */
    public static void addCodecs(EventBus eventBus, Collection<Class<?>> types) {
        if (types == null || types.isEmpty()) {
            return;
        }
        for (Class<?> type : types) {
            registerCodecIfAbsent(eventBus, type);
        }
    }

    /**
     * Registers a codec for the given type only if it has not been registered
     * on this EventBus before.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerCodecIfAbsent(EventBus eventBus, Class<?> type) {
        Set<Class<?>> registered = registeredCodecs.computeIfAbsent(eventBus, k -> ConcurrentHashMap.newKeySet());
        if (registered.add(type)) {
            logger.info("Registering codec: " + type.getName());
            eventBus.registerDefaultCodec((Class) type, new CustomCodec<>(type));
        }
    }

    /**
     * Returns the set of default concrete collection types that are always registered.
     */
    private static Set<Class<?>> getDefaultCodecTypes() {
        // Use concrete types only - interfaces like List.class and Set.class don't work with codecs
        Set<Class<?>> defaults = new LinkedHashSet<>();
        defaults.add(LinkedList.class);
        defaults.add(HashMap.class);
        defaults.add(HashSet.class);
        defaults.add(ArrayList.class);
        defaults.add(Hashtable.class);
        defaults.add(LinkedHashSet.class);
        defaults.add(LinkedHashMap.class);
        defaults.add(TreeSet.class);
        defaults.add(TreeMap.class);
        return defaults;
    }
}
