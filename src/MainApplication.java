import enums.CrawlerYear;
import util.CrawlerUtils;

import java.io.IOException;

/**
 * <pre>
 * -.-----......../-.-..----.-...-/--------...--.-./--..---.-..---./---..---...-..-/--.--...-.-----
 *  这里是文件说明
 * --.-/-.-..------.---/--------...--.-./.----/-----/...--/..---/-..../----./....-/--.../-..../-----
 * </pre>
 *
 * @author 山野羡民（1032694760@qq.com）
 * @since 2024/11/21
 */
public class MainApplication {

    public static void main(String[] args) throws IOException {
        CrawlerUtils.crawlMcaGov(CrawlerYear.MCA_2023);
    }

}
