package cn.source.config;

import cn.source.service.KmSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@Order(1) //指定顺序
public class EsTemplateInitiator implements CommandLineRunner {
    @Autowired
    private KmSearchService kmSearchService;
    @Override
    public void run(String... args) throws Exception {
        kmSearchService.initWikiTemplate();
    }
}
