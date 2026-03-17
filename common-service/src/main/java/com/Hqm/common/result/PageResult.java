package com.Hqm.common.result;

import lombok.Data;

import java.util.List;

@Data
public class PageResult<T> {

    private long pageNum;
    private long pageSize;
    private long total;
    private long pages;
    private List<T> records;

    public PageResult(long pageNum, long pageSize, long total, List<T> records) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.records = records;
        this.pages = pageSize == 0 ? 0 : (total + pageSize - 1) / pageSize;
    }
}
