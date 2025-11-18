package com.han.autohome.car;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @Author handaye
 * @Date 2025/11/17 11:33
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        long time = System.currentTimeMillis();
        faildList = new ArrayList<>();
        // 先获取所有车型id
        List<Item> items = getAllItem();
        if (ArrayUtil.isEmpty(items)) {
            return;
        }
        // 获取车型具体数据
        items = getItemDetail(items);
        // 失败数据补偿
        if (!faildList.isEmpty()) {
            System.out.println("失败数据补偿开始 " + faildList.size());
            items.addAll(getItemDetail(faildList));
        }
        // 开始生成excel
        generateExcel(items);

        System.out.println("处理完成 耗时:" + DateUtil.formatBetween(System.currentTimeMillis() - time));
    }

    /**
     * 生成excel
     *
     * @param items
     */
    static void generateExcel(List<Item> items) {
        String fileName = "./autohome_" + System.currentTimeMillis() + ".xlsx";
        List<List<String>> heads = head(items);
        EasyExcel.write(fileName)
                // 这里放入动态头
                .head(heads).sheet("autohome")
                // 当然这里数据也可以用 List<List<String>> 去传入
                .doWrite(data(items, heads));
    }

    /**
     * 获取数据
     *
     * @param items
     * @return
     */
    static List<List<String>> data(List<Item> items, List<List<String>> heads) {
        List<List<String>> list = new ArrayList<>();
        for (Item item : items) {
            List<String> data = new ArrayList<>();
            data.add(item.getFirstletter());
            data.add(item.getBrandName());
            data.add(item.getBrandId());
            data.add(item.getItemName());
            data.add(item.getItemId());
            data.add(item.getSpecId());
            data.add(item.getFctId());
            data.add(item.getSaleStatus());
            data.add(item.getYear());
            for (int i = 9; i < heads.size(); i++) {
                data.add(item.getParam().getOrDefault(heads.get(i).getFirst(), ""));
            }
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
        head.add("品牌");
        head.add("品牌_id");
        head.add("车系");
        head.add("车系_id");
        head.add("车型_id");
        head.add("厂商_id");
        head.add("销售状态");
        head.add("年款");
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
        int index = 1;
        Pattern p = Pattern.compile("\\b(19|20)\\d{2}(?=款)");
        for (Item item : items) {
            // 开始获取车型详细数据
            System.out.println("开始处理车系数据：" + item.getItemName() + " " + item.getItemId() + " " + (index++) + "/" + items.size());
            HttpResponse response = HttpRequest.get("https://www.autohome.com.cn/web-main/car/param/getParamConf?mode=1&site=1&seriesid=" + item.getItemId()).execute();
            String jsonStr = response.body();
            JSONObject json;
            try {
                json = JSONObject.parseObject(jsonStr);
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("获取车型详细数据失败:" + jsonStr);
                System.out.println("获取车型详细数据失败：" + item.getItemName() + " " + item.getItemId());
                faildList.add(item);
                continue;
            }
            if (json.getIntValue("returncode") != 0) {
                System.out.println("获取车型详细数据失败");
                System.out.println(jsonStr);
                faildList.add(item);
                continue;
            }
            JSONObject result = json.getJSONObject("result");
            // 标题对应关系数据
            Map<Long, String> titleMap = getTitleMap(result);
            // 筛选条件数据
            JSONArray conditionList = result.getJSONArray("conditionlist");
            List<Year> yearList = new ArrayList<>();
            for (int i = 0; i < conditionList.size(); i++) {
                JSONObject temp = conditionList.getJSONObject(i);
                if (Objects.equals(temp.getString("typevalue"), "year")) {
                    JSONArray years = temp.getJSONArray("list");
                    for (int i1 = 0; i1 < years.size(); i1++) {
                        yearList.add(years.getJSONObject(i1).toJavaObject(Year.class));
                    }
                }
            }
            // 具体的车型数据
            JSONArray dataList = result.getJSONArray("datalist");
            if (dataList.isEmpty()) {
                bean = BeanUtil.toBean(item, Item.class);
                bean.setParam(new LinkedHashMap<>());
                list.add(bean);
                continue;
            }
            if (yearList.isEmpty()) {
                System.out.println("无年代数据!!!");
                continue;
            }
            for (int i = 0; i < dataList.size(); i++) {
                spec = dataList.getJSONObject(i);
                // 配置参数数据
                JSONArray paramList = spec.getJSONArray("paramconflist");
                bean = BeanUtil.toBean(item, Item.class);
                bean.setSpecId(spec.getString("specid"));
                Matcher m = p.matcher(spec.getString("specname"));
                if (m.find()) {
                    bean.setYear(m.group());
                }
                bean.setSaleStatus("在售");
                map = new LinkedHashMap<>();
                for (int i1 = 0; i1 < paramList.size(); i1++) {
                    param = paramList.getJSONObject(i1);
                    if (!titleMap.containsKey(param.getLong("titleid"))) {
                        continue;
                    }
                    map.put(titleMap.get(param.getLong("titleid")), param.getString("itemname"));
                }
                bean.setParam(map);
                list.add(bean);
            }
            // 获取停售数据
            for (Year year1 : yearList.stream().filter(f -> f.getLazyload() == 1).toList()) {
                response = HttpRequest.get("https://www.autohome.com.cn/web-main/car/param/getParamConf?mode=1&site=1&seriesid=" + item.getItemId() + "&year=" + year1.getId() + "&yearid=" + year1.getYearid()).execute();
                jsonStr = response.body();
                try {
                    json = JSONObject.parseObject(jsonStr);
                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("获取停售数据失败:" + jsonStr);
                    continue;
                }
                if (json.getIntValue("returncode") != 0) {
                    System.out.println("获取停售数据失败");
                    System.out.println(jsonStr);
                    continue;
                }
                result = json.getJSONObject("result");
                titleMap = getTitleMap(result);
                dataList = result.getJSONArray("datalist");
                if (dataList.isEmpty()) {
                    bean = BeanUtil.toBean(item, Item.class);
                    bean.setParam(new LinkedHashMap<>());
                    list.add(bean);
                    continue;
                }
                for (int i = 0; i < dataList.size(); i++) {
                    spec = dataList.getJSONObject(i);
                    // 配置参数数据
                    JSONArray paramList = spec.getJSONArray("paramconflist");
                    bean = BeanUtil.toBean(item, Item.class);
                    bean.setSpecId(spec.getString("specid"));
                    bean.setYear(year1.getId());
                    bean.setSaleStatus("停售");
                    map = new LinkedHashMap<>();
                    for (int i1 = 0; i1 < paramList.size(); i1++) {
                        param = paramList.getJSONObject(i1);
                        if (!titleMap.containsKey(param.getLong("titleid"))) {
                            continue;
                        }
                        map.put(titleMap.get(param.getLong("titleid")), param.getString("itemname"));
                    }
                    bean.setParam(map);
                    list.add(bean);
                }
            }
            // 睡眠一段时间 防止接口限流
//            Thread.sleep(1000);
        }
        System.out.println("处理车型参数数据成功 总数量：" + list.size());
        return list;
    }

    /**
     * 获取所有车型数据
     *
     * @return
     */
    static List<Item> getAllItem() {
        HttpResponse response = HttpRequest.get("https://www.autohome.com.cn/web-main/car/brand/getbrand?sorttype=1").execute();
        String jsonStr = response.body();
        JSONObject json = JSONObject.parseObject(jsonStr);
        if (json.getIntValue("returncode") != 0) {
            System.out.println("获取树结构数据失败");
            System.out.println(jsonStr);
            return null;
        }
        JSONObject result = json.getJSONObject("result");
        JSONArray brandList = result.getJSONArray("brandlist");
        JSONObject letter;
        List<Item> items = new ArrayList<>();
        // 开始解析json数据
        for (int i = 0; i < brandList.size(); i++) {
            letter = brandList.getJSONObject(i);
            // 首字母
            String firstletter = letter.getString("firstletter");
            // 品牌
            String brandName = letter.getString("name");
            String brandId = letter.getString("id");
            System.out.println("开始处理品牌：" + brandName);
            HttpResponse brandItemResponse = HttpRequest.get("https://www.autohome.com.cn/web-main/car/series/getserieslistbybrandid?brandid=" + brandId).execute();
            JSONObject brandJson = JSONObject.parseObject(brandItemResponse.body());
            JSONObject brandResult = brandJson.getJSONObject("result");
            JSONArray seriesList = brandResult.getJSONArray("serieslist");
            for (int i1 = 0; i1 < seriesList.size(); i1++) {
                JSONObject fctItem = seriesList.getJSONObject(i1);
                // 具体的车型
                items.add(new Item(firstletter, brandId, brandName, fctItem.getString("seriesid"), fctItem.getString("seriesname"), fctItem.getString("fctid")));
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
            if (Objects.equals(title.getString("groupname"), "个性化")) {
                continue;
            }
            JSONArray items = title.getJSONArray("items");
            for (int i1 = 0; i1 < items.size(); i1++) {
                JSONObject item = items.getJSONObject(i1);
                titleMap.put(item.getLong("titleid"), item.getString("itemname"));
            }
        }
        return titleMap;
    }

    // 处理失败的数据 接口超时 等 异常产生的
    private static List<Item> faildList = new ArrayList<>();


}
