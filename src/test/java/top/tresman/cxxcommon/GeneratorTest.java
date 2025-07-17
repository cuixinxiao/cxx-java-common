package top.tresman.cxxcommon;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import top.tresman.cxxcommon.exception.ApiException;
import top.tresman.cxxcommon.utils.GenCodeUtils;

@Slf4j
public class GeneratorTest {
    private static final String OUTPUT_DIR = System.getProperty("user.dir") + "/src/main/java";
    private static final String PACKAGES = "top.tresman.gen";

    @Test
    void genCode() {
        String url = "jdbc:mysql://192.168.1.9:3306/drug-eva?autoReconnect=true&useUnicode=true&allowMultiQueries=true&characterEncoding=utf-8";
        String username = "root";
        String password = "SQL@root#3";
        GenCodeUtils genCodeUtils = new GenCodeUtils();
        GenCodeUtils.GenParam genParam = new GenCodeUtils.GenParam();
        genParam.setJdbcUrl(url);
        genParam.setUsername(username);
        genParam.setPassword(password);
        genParam.setOutputDir(OUTPUT_DIR);
        genParam.setBasePackage(PACKAGES);

        try {
            genCodeUtils.doGen(genParam);
        } catch (ApiException e) {
            log.error(e.getMessage());
        }
    }
}
