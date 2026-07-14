package com.smartstudy.common.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

public record PageResponse<T>(List<T> records, long page, long size, long total, long pages) {
    public static <T> PageResponse<T> of(IPage<T> value) {
        return new PageResponse<>(value.getRecords(), value.getCurrent(), value.getSize(), value.getTotal(),
                value.getPages());
    }

    public static <S, T> PageResponse<T> of(IPage<S> value, List<T> records) {
        return new PageResponse<>(records, value.getCurrent(), value.getSize(), value.getTotal(), value.getPages());
    }
}
