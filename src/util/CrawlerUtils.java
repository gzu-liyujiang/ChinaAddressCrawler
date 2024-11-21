package util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import entity.Region;
import logger.MyLog;
import org.jsoup.Jsoup;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 采集国家民政部县以上行政区划代码数据。
 *
 * @author 大定府羡民（QQ：1032694760）
 */
@SuppressWarnings({"NonAsciiCharacters"})
public class CrawlerUtils {
    public enum Year {
        MCA_1980(1980),
        MCA_1990(1990),
        MCA_2000(2000),
        MCA_2010(2010),
        MCA_2020(2020),
        MCA_2021(2021),
        MCA_2022(2022),
        MCA_2023(2023),
        ;

        private final int value;

        Year(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    public static void crawlMcaGov(Year year) throws IOException {
        MyLog.enable(true);
        SslUtils.ignoreSsl();
        String url = switch (year) {
            case MCA_1980 -> "https://www.mca.gov.cn/mzsj/tjbz/a/201713/201708040959.html";
            case MCA_1990 -> "https://www.mca.gov.cn/mzsj/tjbz/a/201713/201708041018.html";
            case MCA_2000 -> "https://www.mca.gov.cn/mzsj/tjbz/a/201713/201708220923.html";
            case MCA_2010 -> "https://www.mca.gov.cn/mzsj/tjbz/a/201713/201708220946.html";
            case MCA_2020 -> "https://www.mca.gov.cn/mzsj/xzqh/2020/20201201.html";
            case MCA_2021 -> "https://www.mca.gov.cn/mzsj/xzqh/2021/20211201.html";
            case MCA_2022 -> "https://www.mca.gov.cn/mzsj/xzqh/2022/202201xzqh.html";
            case MCA_2023 -> "https://www.mca.gov.cn/mzsj/xzqh/2023/202301xzqh.html";
        };
        Document document = Jsoup.connect(url)
                .header("Accept", "*/*")
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36 Edg/122.0.0.0")
                .maxBodySize(0)
                .followRedirects(true)
                .ignoreHttpErrors(true)
                .ignoreContentType(true)
                .timeout(10000)
                .get();
        // <tr height=19 style='mso-height-source:userset;height:14.25pt'>
        //   <td height=19 class=xl659301 style='height:14.25pt'></td>
        //   <td class=xl719301>520525</td>
        //   <td class=xl719301><span style='mso-spacerun:yes'>   </span>纳雍县</td>
        //   <td class=xl719301></td>
        //   <td class=xl719301></td>
        //   <td class=xl699301></td>
        //   <td class=xl699301></td>
        //   <td class=xl639301></td>
        //   <td class=xl639301></td>
        //   <td class=xl159301></td>
        // </tr>
        // ...
        // <tr height=19 style='mso-height-source:userset;height:14.25pt'>
        //   <td height=19 class=xl659301 style='height:14.25pt'></td>
        //   <td class=xl719301></td>
        //   <td class=xl719301><span style='mso-spacerun:yes'>   </span>西沙区</td>
        //   <td class=xl709301></td>
        //   <td class=xl709301></td>
        //   <td class=xl699301></td>
        //   <td class=xl699301></td>
        //   <td class=xl639301></td>
        //   <td class=xl639301></td>
        //   <td class=xl159301></td>
        // </tr>
        Elements elements = document.select("tr");
        ArrayList<Region> matchList = new ArrayList<>();
        ArrayList<Region> ignoreList = new ArrayList<>();
        for (Element element : elements) {
            Elements selected = element.select("td");
            if (selected.size() >= 3) {
                String td0 = selected.get(0).text();
                String td1 = selected.get(1).text();
                String td2 = selected.get(2).text();
                String regionCode;
                String regionName;
                if (td0.matches("^[1-9]\\d{5}$")) {
                    regionCode = td0;
                    regionName = td1;
                } else {
                    regionCode = td1;
                    regionName = td2;
                }
                MyLog.debug("regionCode=%s, regionName=%s, selectedElement=%s".formatted(regionCode, regionName, selected));
                Region.Level level;
                String parentCode;
                List<String> skipKeywords = Arrays.asList("单位名称", "行政区划名称", "省直辖县级行政单位");
                if ((StringUtil.isBlank(regionCode) && StringUtil.isBlank(regionName)) ||
                        skipKeywords.contains(regionCode) || skipKeywords.contains(regionName)
                ) {
                    // 跳过无效的 tr/td 标签
                    continue;
                } else if (StringUtil.isBlank(regionCode)) {
                    // 适配：三沙市下的区没有编码
                    level = Region.Level.未知;
                    parentCode = "";
                } else if (regionCode.endsWith("0000")) {
                    level = Region.Level.省级;
                    parentCode = "000000";
                } else if (regionCode.endsWith("00")) {
                    level = Region.Level.地级;
                    parentCode = regionCode.substring(0, 2) + "0000";
                } else {
                    level = Region.Level.县级;
                    parentCode = regionCode.substring(0, 4) + "00";
                }
                Region region = new Region();
                region.code = regionCode;
                region.name = regionName;
                region.level = level.getValue();
                region.levelName = level.name();
                region.parentCode = parentCode;
                if (regionCode.matches("^[1-9]\\d{5}$")) {
                    matchList.add(region);
                } else {
                    ignoreList.add(region);
                }
            }
        }
        MyLog.debug("正则匹配的总数量为：" + matchList.size());
        MyLog.debug("正则未匹配的总数量为：" + ignoreList.size());
        saveAsSQL(year, matchList);
        MessyUtils.saveToFile("json/region_mca_%d.json".formatted(year.getValue()), JSON.toJSONString(matchList, JSONWriter.Feature.PrettyFormat));
        MessyUtils.saveToFile("json/region_mca_%d_ignore.json".formatted(year.getValue()), JSON.toJSONString(ignoreList, JSONWriter.Feature.PrettyFormat));
    }

    private static void saveAsSQL(Year year, List<Region> regions) {
        StringBuilder sb = new StringBuilder();
        sb.append("-- 国家民政部，%d年中华人民共和国县以上行政区划代码\n".formatted(year.getValue()));
        sb.append("SET FOREIGN_KEY_CHECKS = 0;\n");
        sb.append("REPLACE INTO `region_mca` (`code`, `name`, `level`, `parent_code`) VALUES\n");
        int i = 0, n = regions.size();
        for (Region region : regions) {
            sb.append("(");
            sb.append("'").append(region.code).append("', ");
            sb.append("'").append(region.name).append("', ");
            sb.append("'").append(region.level).append("', ");
            sb.append("'").append(region.parentCode).append("'");
            sb.append(i == n - 1 ? ");\n" : "), \n");
            i++;
        }
        sb.append("SET FOREIGN_KEY_CHECKS = 1;\n");
        MessyUtils.saveToFile("sql/region_mca_%d.sql".formatted(year.getValue()), sb.toString());
    }

}
