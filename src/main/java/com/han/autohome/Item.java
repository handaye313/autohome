package com.han.autohome;

import lombok.Data;

import java.util.Map;

/**
 *
 * @Author handaye
 * @Date 2025/11/17 11:59
 */
@Data
public class Item {

    /**
     * 首字母
     */
    private String firstletter;

    /**
     * 品牌ID
     */
    private String brandId;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 具体车系ID
     */
    private String itemId;

    /**
     * 具体车系名称
     */
    private String itemName;

    /**
     * 参数
     */
    private Map<String, String> param;

    public Item(String firstletter, String brandId, String brandName, String itemId, String itemName) {
        this.firstletter = firstletter;
        this.brandId = brandId;
        this.brandName = brandName;
        this.itemId = itemId;
        this.itemName = itemName;
    }
}
