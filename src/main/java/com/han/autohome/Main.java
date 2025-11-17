package com.han.autohome;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import java.util.*;

/**
 *
 * @Author handaye
 * @Date 2025/11/17 11:33
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        long time = System.currentTimeMillis();
        // 先获取所有车型id
        List<Item> items = getAllItem();
        if (ArrayUtil.isEmpty(items)) {
            return;
        }
        // 获取车型具体数据
        items = getItemDetail(items);
        // 开始生成excel
        generateExcel(items);
        System.out.println("处理完成 耗时:" + (System.currentTimeMillis() - time) + "ms");
    }

    /**
     * 生成excel
     *
     * @param items
     */
    static void generateExcel(List<Item> items) {
        String fileName = "./autohome_" + System.currentTimeMillis() + ".xlsx";
        EasyExcel.write(fileName)
                // 这里放入动态头
                .head(head(items)).sheet("autohome")
                // 当然这里数据也可以用 List<List<String>> 去传入
                .doWrite(data(items));
    }

    /**
     * 获取数据
     *
     * @param items
     * @return
     */
    static List<List<String>> data(List<Item> items) {
        List<List<String>> list = new ArrayList<>();
        for (Item item : items) {
            List<String> data = new ArrayList<>();
            data.add(item.getFirstletter());
            data.add(item.getBrandName());
            data.add(item.getBrandId());
            data.add(item.getItemName());
            data.add(item.getItemId());
            data.addAll(item.getParam().values());
            list.add(data);
        }
        return list;
    }

    /**
     * 构造excel的头
     *
     * @param items
     * @return
     */
    static List<List<String>> head(List<Item> items) {
        List<List<String>> list = new ArrayList<>();
        Set<String> head = new LinkedHashSet<>();
        head.add("首字母");
        head.add("品牌名称");
        head.add("品牌ID");
        head.add("车系名称");
        head.add("车系ID");
        for (Item item : items) {
            item.getParam().forEach((k, v) -> head.add(k));
        }
        for (String s : head) {
            list.add(Collections.singletonList(s));
        }
        return list;
    }

    /**
     * 获取所有车型具体数据
     *
     * @param items
     * @return
     */
    static List<Item> getItemDetail(List<Item> items) throws InterruptedException {
        List<Item> list = new ArrayList<>();
        JSONObject spec;
        JSONObject param;
        Item bean;
        Map<String, String> map;
        for (Item item : items) {
            // 开始获取车型详细数据
            System.out.println("开始处理车系数据：" + item.getItemName());
            HttpResponse response = HttpRequest.get("https://www.autohome.com.cn/web-main/car/param/getParamConf?mode=1&site=1&seriesid=" + item.getItemId()).execute();
            String jsonStr = response.body();
            JSONObject json = JSONObject.parseObject(jsonStr);
            if (json.getIntValue("returncode") != 0) {
                System.out.println("获取车型详细数据失败");
                System.out.println(jsonStr);
                break;
            }
            JSONObject result = json.getJSONObject("result");
            // 标题对应关系数据
            Map<Long, String> titleMap = getTitleMap(result);
            // 具体的车型数据
            JSONArray dataList = result.getJSONArray("datalist");
            for (int i = 0; i < dataList.size(); i++) {
                spec = dataList.getJSONObject(i);
                // 配置参数数据
                JSONArray paramList = spec.getJSONArray("paramconflist");
                bean = new Item(item.getFirstletter(), item.getBrandId(), item.getBrandName(), item.getItemId(), item.getItemName());
                map = new LinkedHashMap<>();
                for (int i1 = 0; i1 < paramList.size(); i1++) {
                    param = paramList.getJSONObject(i1);
                    if (!titleMap.containsKey(param.getLong("titleid"))) {
                        System.out.println("获取title失败 " + param.getLong("titleid") + " " + param.getString("itemname"));
                    }
                    map.put(titleMap.get(param.getLong("titleid")), param.getString("itemname"));
                }
                bean.setParam(map);
                list.add(bean);
            }
            // 睡眠一段时间 防止接口限流
            Thread.sleep(1000);
        }
        System.out.println("处理具体车型数据成功 总数量：" + list.size());
        return list;
    }

    /**
     * 获取所有车型数据
     *
     * @return
     */
    static List<Item> getAllItem() {
        HttpResponse response = HttpRequest.get("https://www.autohome.com.cn/web-main/car/web/price/treeMenu?extendseries=1").execute();
        String jsonStr = response.body();
        JSONObject json = JSONObject.parseObject(jsonStr);
        if (json.getIntValue("returncode") != 0) {
            System.out.println("获取树结构数据失败");
            System.out.println(jsonStr);
            return null;
        }
        JSONArray result = json.getJSONArray("result");
        System.out.println("获取树结构数据成功 字母数据：" + result.size());
        JSONObject letter;
        JSONArray brandItems;
        List<Item> items = new ArrayList<>();
        // 开始解析json数据
        for (int i = 0; i < result.size(); i++) {
            letter = result.getJSONObject(i);
            // 首字母
            String firstletter = letter.getString("firstletter");
            System.out.println("开始处理字母：" + firstletter);
            brandItems = letter.getJSONArray("branditems");
            System.out.println("字母：" + firstletter + " 品牌数量：" + brandItems.size());
            JSONObject brandItem;
            for (int j = 0; j < brandItems.size(); j++) {
                brandItem = brandItems.getJSONObject(j);
                // 品牌
                String brandName = brandItem.getString("name");
                String brandId = brandItem.getString("id");
                System.out.println("开始处理品牌：" + brandName);
                JSONArray fctItems = brandItem.getJSONArray("fctitems");
                for (int i1 = 0; i1 < fctItems.size(); i1++) {
                    JSONObject fctItem = fctItems.getJSONObject(i1);
                    // 车系
                    JSONArray seriesItems = fctItem.getJSONArray("seriesitems");
                    // 具体的车型
                    JSONObject item;
                    for (int i2 = 0; i2 < seriesItems.size(); i2++) {
                        item = seriesItems.getJSONObject(i2);
                        items.add(new Item(firstletter, brandId, brandName, item.getString("id"), item.getString("name")));
                    }
                }
            }
        }
        System.out.println("处理具体车型数据成功 总数量：" + items.size());
        return items;
    }

    /**
     * 获取标题对应关系数据
     *
     * @param result
     * @return
     */
    static Map<Long, String> getTitleMap(JSONObject result) {
        JSONArray titleList = result.getJSONArray("titlelist");
        Map<Long, String> titleMap = new HashMap<>();
        for (int i = 0; i < titleList.size(); i++) {
            JSONObject title = titleList.getJSONObject(i);
            JSONArray items = title.getJSONArray("items");
            for (int i1 = 0; i1 < items.size(); i1++) {
                JSONObject item = items.getJSONObject(i1);
                titleMap.put(item.getLong("titleid"), item.getString("itemname"));
            }
        }
        return titleMap;
    }


}
