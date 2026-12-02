package com.practice.agrimall.common.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description: 分页基类
 **/
@Data
public class PageReqDTO {

    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码最小为 1")
    private Integer pageNum = 1;

    @NotNull(message = "每页条数不能为空")
    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 50, message = "每页最多 50 条")
    private Integer pageSize = 10;

    public int safePageNum()  { return pageNum  == null || pageNum  < 1 ? 1  : pageNum; }
    public int safePageSize() { return pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 50); }
}
