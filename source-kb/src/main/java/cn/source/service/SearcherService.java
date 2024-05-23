package cn.source.service;

import cn.source.api.QueryWikiPageVO;
import cn.source.api.KmSearchResultVO;
import cn.source.api.WikiDTO;
import cn.source.api.WikiTree;
import java.util.List;

public interface SearcherService {
    KmSearchResultVO search(QueryWikiPageVO queryPage);

    List<String> searchHotKeyword();

    List<String> searchHotTopic() ;

    List<WikiTree> searchHotTopicTree() ;

    KmSearchResultVO searchDistinct(QueryWikiPageVO queryPage);

    WikiDTO searchByProperty(String property,String value);

}
