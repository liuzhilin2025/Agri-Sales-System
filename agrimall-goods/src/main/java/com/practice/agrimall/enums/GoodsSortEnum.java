package com.practice.agrimall.enums;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.practice.agrimall.common.entity.Goods;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.function.Consumer;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description:
 **/
@Getter
@AllArgsConstructor
public enum GoodsSortEnum {

    DEFAULT(0, "默认排序",
            w -> w.orderByDesc(Goods::getId)),

    PRICE_ASC(1, "价格升序",
            w -> w.orderByAsc(Goods::getPrice).orderByDesc(Goods::getId)),

    PRICE_DESC(2, "价格降序",
            w -> w.orderByDesc(Goods::getPrice).orderByDesc(Goods::getId)),

    SALES_DESC(3, "销量降序",
            w -> w.orderByDesc(Goods::getSales).orderByDesc(Goods::getCreateTime).orderByDesc(Goods::getId)),

    NEWEST(4, "最新上架",
            w -> w.orderByDesc(Goods::getCreateTime).orderByDesc(Goods::getId));

    private final int code;
    private final String description;

    /**
     * 排序动作：把排序规则作用到 Wrapper 上
     */
    private final Consumer<LambdaQueryWrapper<Goods>> orderAction;

    // accept 是 Consumer 接口里唯一的一个抽象方法。
    // 作用是 “接收” 传进去的参数，并用这个参数去执行事先写好的 Lambda 逻辑。
    public void apply(LambdaQueryWrapper<Goods> wrapper) {
        orderAction.accept(wrapper);
    }

    public static GoodsSortEnum getByCode(Integer code) {
        if (code == null) {
            return DEFAULT;
        }
        for (GoodsSortEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        return DEFAULT;   // 非法值退回默认，不报错、不放行任意 SQL
    }
}
