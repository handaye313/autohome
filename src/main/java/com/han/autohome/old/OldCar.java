package com.han.autohome.old;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 二手车信息
 *
 * @Author handaye
 * @Date 2025/11/18 16:03
 */
@Data
public class OldCar {

    /**
     * 车型名称
     */
    @ExcelProperty("车型名称")
    private String name;

    /**
     * 链接
     */
    @ExcelProperty("链接")
    private String url;

    /**
     * 公里数
     */
    @ExcelProperty("公里数")
    private String mileage;

    /**
     * 上牌时间
     */
    @ExcelProperty("上牌时间")
    private String registerTime;

    /**
     * 所在地
     */
    @ExcelProperty("所在地")
    private String location;

    /**
     * 发布价格
     */
    @ExcelProperty("发布价格")
    private String price;

    /**
     * 新车含税价
     */
    @ExcelProperty("新车含税价")
    private String taxPrice;

    /**
     * 表显里程
     */
    @ExcelProperty("表显里程")
    private String showMileage;

    /**
     * 变速箱
     */
    @ExcelProperty("变速箱")
    private String gearbox;

    /**
     * 燃料类型
     */
    @ExcelProperty("燃料类型")
    private String fuelType;

    /**
     * NEDC续航
     */
    @ExcelProperty("NEDC续航")
    private String nedc;

    /**
     * 发布时间
     */
    @ExcelProperty("发布时间")
    private String releaseTime;

    /**
     * 年检到期
     */
    @ExcelProperty("年检到期")
    private String inspection;

    /**
     * 保险到期
     */
    @ExcelProperty("保险到期")
    private String insurance;

    /**
     * 质保过期
     */
    @ExcelProperty("质保过期")
    private String warranty;

    /**
     * 过户次数
     */
    @ExcelProperty("过户次数")
    private String transferCount;

    /**
     * 快充时间
     */
    @ExcelProperty("快充时间")
    private String fastChargeTime;

    /**
     * 发动机排量
     */
    @ExcelProperty("发动机排量")
    private String engineDisplacement;

    /**
     * 车辆级别
     */
    @ExcelProperty("车辆级别")
    private String carLevel;

    /**
     * 车身颜色
     */
    @ExcelProperty("车身颜色")
    private String carColor;

    /**
     * 驱动方式
     */
    @ExcelProperty("驱动方式")
    private String driveMode;

    /**
     * 电池容量
     */
    @ExcelProperty("电池容量")
    private String batteryCapacity;

    /**
     * 慢充时间
     */
    @ExcelProperty("慢充时间")
    private String slowChargeTime;

    /**
     * 亮点
     */
    @ExcelProperty("亮点")
    private String highlights;

}
