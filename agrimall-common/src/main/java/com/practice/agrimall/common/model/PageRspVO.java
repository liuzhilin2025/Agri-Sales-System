package com.practice.agrimall.common.model;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description:
 **/
@Data
public class PageRspVO<T> {

    private List<T> list;
    private long total;
    private long pageNum;
    private long pageSize;
    private long pages;

    public static <T> PageRspVO<T> of(IPage<T> page) {
        PageRspVO<T> vo = new PageRspVO<>();
        vo.setList(page.getRecords());
        vo.setTotal(page.getTotal());
        vo.setPageNum(page.getCurrent());
        vo.setPageSize(page.getSize());
        vo.setPages(page.getPages());
        return vo;
    }
}
