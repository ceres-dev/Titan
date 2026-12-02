package dev.cerez.titan.storage;

import dev.cerez.titan.storage.exception.IllegalProfilerNameException;
import dev.cerez.titan.storage.exception.IsRootProfilerException;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public abstract class BaseStorageManager implements StorageManager {

    private static final String REGEX_PROFILER_NAME = "^[a-zA-Z0-9]+$";
    private final NodeProfiler nodeProfiler = new NodeProfiler();

    private String fullProfilerName = "";

    protected void concatBaseNameProfiler(@NotNull String fullProfilerName){
        this.fullProfilerName = fullProfilerName;
    }

    @Override
    public String getBaseNameProfiler() {
        return fullProfilerName;
    }

    @Override
    public @NotNull BaseStorageManager createSubProfiler(@NotNull String subProfilerName){
        if (!subProfilerName.matches(REGEX_PROFILER_NAME)){
            throw new IllegalProfilerNameException(subProfilerName);
        }
        BaseStorageManager manager = copy();
        manager.concatBaseNameProfiler(getFullProfilerName(subProfilerName));
        manager.nodeProfiler.fatherProfiler = this;
        nodeProfiler.childrenProfiler.putIfAbsent(subProfilerName, manager);
        return manager;
    }

    @Override
    public @NotNull StorageManager getFatherProfiler(){
        if (nodeProfiler.fatherProfiler == null) throw new IsRootProfilerException();
        return nodeProfiler.fatherProfiler;
    }

    @Override
    public @NotNull Set<StorageManager> getChildrenProfiler(){
        return Set.copyOf(nodeProfiler.childrenProfiler.values());
    }

    @Contract(pure = true, value = "-> new")
    protected abstract BaseStorageManager copy();

    private static class NodeProfiler{
        private final ConcurrentHashMap<String, StorageManager> childrenProfiler = new ConcurrentHashMap<>();
        @Nullable
        private StorageManager fatherProfiler = null;
    }
}
