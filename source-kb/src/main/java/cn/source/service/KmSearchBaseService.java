package cn.source.service;

import cn.source.api.WikiDTO;
import cn.source.domain.Wiki;

import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class KmSearchBaseService {
    public static Integer SearchTimeOutSeconds = 10;     //秒
    public static String DocIndexAliasName = "km_doc_alias";
    public static String KMSearchRecordIndexAliasName = "log_km_search_record_alias";
    public static String KMSearchRecordIndexName = "log_km_search_record";
    public static Integer SaveTimeOutMinutes = 1;     //1分钟
    public static String SearchTermSplit = " + ";
    public static Integer SaveTimeOutHours = 1;     //1小时


    public float getContentSearchBoost() {
        return 1;
    }

    public float getKeywordSearchBoost() {
        return 1;
    }

    public float getTitleSearchBoost() {
        return 1;
    }

    public static String formatDateyyyyMM(Date date){
        SimpleDateFormat sd = new SimpleDateFormat("yyyyMM");
        return sd.format(date);
    }

    public WikiDTO convertToEsVo(Wiki wiki){
        WikiDTO wikiDTO = new WikiDTO();
        wikiDTO.setContent(wiki.getContent());
        wikiDTO.setCreateBy(wiki.getCreateBy());
        wikiDTO.setCreateTime(wiki.getCreateTime());
        wikiDTO.setKeyword(wiki.getKeywords());
        if(wiki.getKeywords() !=null && wiki.getKeywords().length()>0)
            wikiDTO.setKeywords(wiki.getKeywords().split(","));
        wikiDTO.setTitle(wiki.getTitle());
        if(wiki.getTopics() != null && wiki.getTopics().length()>0)
            wikiDTO.setTopics(wiki.getTopics().split(","));
        wikiDTO.setSource(wiki.getSource());
        return wikiDTO;
    }
}
