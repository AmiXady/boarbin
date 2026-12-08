package kz.amixady.boarbin.common.lock;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ResourceLockType {

    FOLDER(1),
    NOTE(2);

    private final int code;
}