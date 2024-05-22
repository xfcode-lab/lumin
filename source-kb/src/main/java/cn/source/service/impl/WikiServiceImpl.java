package cn.source.service.impl;

import cn.source.domain.Wiki;
import cn.source.mapper.WikiMapper;
import cn.source.service.KmSearchService;
import cn.source.service.WikiService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WikiServiceImpl  extends ServiceImpl<WikiMapper, Wiki> implements WikiService {
    @Autowired
    private KmSearchService searchService;
    @Override
    @Transactional
    public void saveToEs(Wiki wiki) {
        searchService.saveSearch(wiki.getKeywords(),wiki.getTitle(),wiki.getContent(),wiki.getTopics(),wiki.getSource());
        this.save(wiki);
    }
}
