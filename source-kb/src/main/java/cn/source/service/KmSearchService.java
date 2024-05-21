package cn.source.service;

import cn.source.api.QueryUniqueWikiVO;
import cn.source.api.UniqueWikiVO;
import cn.source.api.KmSearchResultVO;
import cn.source.api.WikiVO;
import cn.source.api.WikiTree;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;

public interface KmSearchService{

    void saveSearch(String keyword,String title,String content,String topicCode,String ip);

    List<String> hotKeywordReport();
    List<String> hotTopicReport() ;
    List<WikiTree> retriveHotTopic() ;

    KmSearchResultVO searchESKmDoc(Page<WikiVO> page, QueryUniqueWikiVO queryUniqueWikiVO, HttpServletRequest req);

    KmSearchResultVO checkDuplicateESKmDoc(Page<WikiVO> page, QueryUniqueWikiVO queryUniqueWikiVO, HttpServletRequest req) throws IOException;

    UniqueWikiVO getEsDocByDocId(String indexId);
}
