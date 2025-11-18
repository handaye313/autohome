package com.han.autohome.old;

import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.v137.network.Network;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 二手车数据
 * 需要使用 selenium-chromium-driver
 *
 * @Author handaye
 * @Date 2025/11/18 15:55
 */
public class OldMain {

    public static void main(String[] args) throws InterruptedException {
        long time = System.currentTimeMillis();
        init();
        List<OldCar> oldCars = new ArrayList<>();
        for (String s : brandList) {
            chromeDriver.get(s);
            System.out.println("开始从列表页面获取基本信息");
            getBaseInfo(oldCars);
            System.out.println("获取到二手车数量：" + oldCars.size());
            System.out.println("开始获取详情页面信息");
            getDetailInfo(oldCars);
            if (!faieldList.isEmpty()) {
                // 补充异常
                System.out.println("补充异常数据:" + faieldList.size());
                getDetailInfo(faieldList);
            }
            faieldList = new ArrayList<>();
            Thread.sleep(10000);
        }
        System.out.println("处理详情数据完成 数量：" + oldCars.size());
        System.out.println("开始导出到excel");
        String fileName = "./oldCar_" + System.currentTimeMillis() + ".xlsx";
        // 这里 需要指定写用哪个class去写，然后写到第一个sheet，名字为模板 然后文件流会自动关闭
        // 如果这里想使用03 则 传入excelType参数即可
        EasyExcel.write(fileName, OldCar.class).sheet("二手车").doWrite(oldCars);
        System.out.println("处理完成 耗时:" + DateUtil.formatBetween(System.currentTimeMillis() - time));
    }

    /**
     * 获取详情页面信息
     *
     * @param oldCars
     * @throws InterruptedException
     */
    static void getDetailInfo(List<OldCar> oldCars) throws InterruptedException {
        int index = 1;
        for (OldCar oldCar : oldCars) {
//            if (index > 10) {
//                return;
//            }
            try {
                System.out.println("处理进度:" + (index++) + "/" + oldCars.size());
                chromeDriver.get(oldCar.getUrl());
                WebDriverWait wait = new WebDriverWait(chromeDriver, Duration.ofSeconds(10));
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("basic-item-ul")));
                List<WebElement> basicItemUl = chromeDriver.findElements(By.className("basic-item-ul"));
                for (WebElement element : basicItemUl) {
                    List<WebElement> li = element.findElements(By.tagName("li"));
                    for (WebElement webElement : li) {
                        try {
                            String span = webElement.findElement(By.tagName("span")).getText();
                            String value = webElement.getText();
                            value = value.replace(span, "").replace("\n", "/");
                            switch (span) {
                                case "上牌时间":
                                    oldCar.setRegisterTime(value);
                                    break;
                                case "表显里程":
                                    oldCar.setMileage(value);
                                    oldCar.setShowMileage(value);
                                    break;
                                case "变  速  箱":
                                    oldCar.setGearbox(value);
                                    break;
                                case "燃料类型":
                                    oldCar.setFuelType(value);
                                    break;
                                case "CLTC纯电续航里程":
                                    oldCar.setNedc(value);
                                    break;
                                case "发布时间":
                                    oldCar.setReleaseTime(value);
                                    break;
                                case "年检到期":
                                    oldCar.setInspection(value);
                                    break;
                                case "保险到期":
                                    oldCar.setInsurance(value);
                                    break;
                                case "质保到期":
                                    oldCar.setWarranty(value);
                                    break;
                                case "过户次数":
                                    oldCar.setTransferCount(value);
                                    break;
                                case "所  在  地":
                                    oldCar.setLocation(value);
                                    break;
                                case "标准快充":
                                    oldCar.setFastChargeTime(value);
                                    break;
                                case "发  动  机":
                                    oldCar.setEngineDisplacement(value);
                                    break;
                                case "车辆级别":
                                    oldCar.setCarLevel(value);
                                    break;
                                case "车身颜色":
                                    oldCar.setCarColor(value);
                                    break;
                                case "驱动方式":
                                    oldCar.setDriveMode(value);
                                    break;
                                case "标准容量":
                                    oldCar.setBatteryCapacity(value);
                                    break;
                                case "标准慢充":
                                    oldCar.setSlowChargeTime(value);
                                    break;
                                case "配置亮点":
                                    oldCar.setHighlights(value);
                                    break;
                            }
                        } catch (Exception e) {
                            continue;
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("获取详情数据失败:" + oldCar.getName());
                faieldList.add(oldCar);
            }
            Thread.sleep(1000);
        }
    }

    /**
     * 从列表页面获取基本信息
     */
    static void getBaseInfo(List<OldCar> oldCars) {
        WebDriverWait wait = new WebDriverWait(chromeDriver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("viewlist_ul")));
        WebElement elementUl = chromeDriver.findElement(By.className("viewlist_ul"));
        List<WebElement> elementsLi = elementUl.findElements(By.tagName("li"));
        OldCar oldCar;
        for (WebElement li : elementsLi) {
            oldCar = new OldCar();
            oldCar.setUrl(li.findElement(By.tagName("a")).getAttribute("href"));
            WebElement bottom = li.findElement(By.className("cards-bottom"));
            oldCar.setName(bottom.findElement(By.className("card-name")).getText());
            WebElement priceBox = li.findElement(By.className("cards-price-box"));
            oldCar.setPrice(priceBox.findElement(By.className("pirce")).getText().replace("抢购价", ""));
            oldCar.setTaxPrice(priceBox.findElement(By.tagName("s")).getText());
            oldCars.add(oldCar);
        }
//        if (oldCars.size() > 10) {
//            return;
//        }
        // 进入下一页
        WebElement next = chromeDriver.findElement(By.className("page-item-next"));
        if (Objects.requireNonNull(next.getAttribute("class")).contains("page-disabled")) {
            // 没有了
            return;
        }
        System.out.println("进入下一页:" + oldCars.size());
        next.click();
        getBaseInfo(oldCars);
    }

    private static void init() {
        System.getProperties().setProperty("webdriver.chrome.driver", "/Users/handaye/Documents/chromedriver-mac-arm64-142/chromedriver");
//        System.getProperties().setProperty("webdriver.chrome.driver", "./chromedriver_dy");
        ChromeOptions options = new ChromeOptions();
//        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--disable-infobars");
        options.addArguments("--disable-extensions");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);
        options.addArguments("user-agent=Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/139.0.0.0 Safari/537.36");
        options.addArguments("--window-size=1920,1080");
        chromeDriver = new ChromeDriver(options);
    }

    private static ChromeDriver chromeDriver = null;

    static {
        Thread t = new Thread(() -> {
            try {
                System.out.println("程序即将终止...");
                chromeDriver.quit();
                System.out.println("OVER...");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        Runtime.getRuntime().addShutdownHook(t);
    }

    // 失败列表
    static List<OldCar> faieldList = new ArrayList<>();

    // 要抓取的品牌列表
    static List<String> brandList;

    static {
        brandList = new ArrayList<>();
        brandList.add("https://www.che168.com/china/xiaomiqiche/");
        brandList.add("https://www.che168.com/china/aitowenjie/");
    }

}
