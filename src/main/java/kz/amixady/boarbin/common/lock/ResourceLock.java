package kz.amixady.boarbin.common.lock;

public interface ResourceLock {

    void lock(ResourceLockType type, Long userId);
}