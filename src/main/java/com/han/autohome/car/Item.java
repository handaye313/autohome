package com.han.autohome.car;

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
     * 车型id
     */
    private String specId;

    /**
     * 厂商id
     */
    private String fctId;

    /**
     * 年款
     */
    private String year;

    /**
     * 销售状态
     */
    private String saleStatus;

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

    public Item(String firstletter, String brandId, String brandName, String itemId, String itemName, String fctId) {
        this.firstletter = firstletter;
        this.brandId = brandId;
        this.brandName = brandName;
        this.itemId = itemId;
        this.itemName = itemName;
        this.fctId = fctId;
    }
}
