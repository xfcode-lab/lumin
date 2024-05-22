package cn.source.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.source.api.*;
import cn.source.common.utils.ServletUtils;
import cn.source.domain.Wiki;
import cn.source.api.WikiTree;
import cn.source.service.KmSearchBaseService;
import cn.source.service.KmSearchService;
import cn.source.utils.KmStringUtils;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.admin.indices.alias.Alias;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.support.WriteRequest;
import org.elasticsearch.action.support.master.AcknowledgedResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.AnalyzeRequest;
import org.elasticsearch.client.indices.AnalyzeResponse;
import org.elasticsearch.client.indices.IndexTemplatesExistRequest;
import org.elasticsearch.client.indices.PutIndexTemplateRequest;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.text.Text;
import org.elasticsearch.common.unit.TimeValue;
import org.elasticsearch.common.xcontent.XContentBuilder;
import org.elasticsearch.common.xcontent.XContentFactory;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.rest.RestStatus;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class KmSearchServiceImpl extends KmSearchBaseService implements KmSearchService {
    @Autowired
    private RestHighLevelClient restHighLevelClient;

    public void saveSearch(String keyword, String title, String content, String topicCode, String ip){
        Wiki wiki = new Wiki();
        String userId="";
        wiki.setCreateBy(userId);
        wiki.setSource(ip);
        wiki.setKeywords(keyword);
        wiki.setTitle(title);
        wiki.setContent(content);
        wiki.setTopics(topicCode);
        wiki.setCreateBy(userId);
        wiki.setCreateTime(new Date());

        String keywordString = "";
        if(content != null) keywordString += content;
        if(title != null) keywordString = keywordString + "," + title;
     /*   List<String> paramKeywordList = getIkAnalyzeSearchTerms(keywordString);
        //keyword不做分词
        if(keyword != null)
            paramKeywordList.add(keyword);
        wiki.setKeywords(KmStringUtils.concatListToString(paramKeywordList));*/
        //入库ES
        saveToEs(convertToEsVo(wiki));
    }

    @Override
    public List<String> hotKeywordReport() {


        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        TermsAggregationBuilder aggregationBuilder =
                AggregationBuilders
                        .terms("keyword")
                        .field("keywordsMax")
                        .size(10);

        searchSourceBuilder.aggregation(aggregationBuilder);
//
        //超时 60S
        searchSourceBuilder.timeout(new TimeValue(SearchTimeOutSeconds, TimeUnit.SECONDS));

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.source(searchSourceBuilder);
        searchRequest.indices(LogKbWikiAliasName);


        List<String> result = new ArrayList<>();
        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            if(searchResponse.status() != RestStatus.OK || searchResponse.getHits().getTotalHits().value<=0){
                return null;
            }
            else {
                Aggregations responseAggregations = searchResponse.getAggregations();
                ParsedStringTerms terms = responseAggregations.get("keyword");
                List<? extends Terms.Bucket> buckets = terms.getBuckets();

                for (Terms.Bucket bucket : buckets) {
                    String term = bucket.getKeyAsString();
                    //Integer docCount = new Long( bucket.getDocCount()).intValue();
                    result.add(term);
                }
            }
        } catch (IOException e) {
          log.warn("es查询失败",e);
        }
        return  result;
    }

    @Override
    public List<WikiTree> retriveHotTopic(){
        List<WikiTree> result = new ArrayList<>();

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        TermsAggregationBuilder aggregationBuilder =
                AggregationBuilders
                        .terms("topicCode")
                        .field("topicCodes")
                        .size(10);

        searchSourceBuilder.aggregation(aggregationBuilder);
        //超时 60S
        searchSourceBuilder.timeout(new TimeValue(SearchTimeOutSeconds, TimeUnit.SECONDS));

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.source(searchSourceBuilder);
        searchRequest.indices(LogKbWikiAliasName);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.warn("es查询失败",e);
        }
        if(searchResponse.status() != RestStatus.OK || searchResponse.getHits().getTotalHits().value<=0){
            return null;
        }
        else {
            Aggregations responseAggregations = searchResponse.getAggregations();
            ParsedStringTerms terms = responseAggregations.get("topicCode");
            List<? extends Terms.Bucket> buckets = terms.getBuckets();

            for (Terms.Bucket bucket : buckets) {
                String term = bucket.getKeyAsString();
                WikiTree wikiTree = new WikiTree();
                wikiTree.setId("");
                wikiTree.setPid("");
                wikiTree.setName(term);
                wikiTree.setCode("");
                if(wikiTree !=null ){
                    result.add(wikiTree);
                }
            }
        }
        return  result;
    }

    /*
   管理排重检索
    */
    @Override
    public KmSearchResultVO checkDuplicateESKmDoc(Page<WikiVO> page, QueryUniqueWikiVO queryUniqueWikiVO)  {
        List<UniqueWikiVO> uniqueWikiVOList = new ArrayList<>();
        Page<WikiVO> resultVOPage = new Page<WikiVO>(page.getCurrent(), page.getSize());
        KmSearchResultVO kmSearchResultVO = new KmSearchResultVO();

        Wiki wiki = new Wiki();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        List<String> keywords = new ArrayList<>();
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        String duplicateCheckHitRate =  "50%";
        //1、标题检索 高级用must，高级用should
        if (queryUniqueWikiVO.getTitle() != null && !queryUniqueWikiVO.getTitle().isEmpty()) {
            keywords.add(queryUniqueWikiVO.getTitle());
            wiki.setTitle(queryUniqueWikiVO.getTitle());
            boolQueryBuilder
                    .should()
                    .add(QueryBuilders.matchQuery("title", queryUniqueWikiVO.getTitle()).minimumShouldMatch(duplicateCheckHitRate)
                            .analyzer("ik_smart"));

        }

        //2、全文检索  高级用must，高级用should
        if (queryUniqueWikiVO.getContent() != null && !queryUniqueWikiVO.getContent().isEmpty()) {
            keywords.add(queryUniqueWikiVO.getContent());
            wiki.setContent(queryUniqueWikiVO.getContent());
            boolQueryBuilder
                    .should()
                    .add(QueryBuilders.matchQuery("content", queryUniqueWikiVO.getContent()).minimumShouldMatch(duplicateCheckHitRate)
                            .analyzer("ik_smart"));

        }

        //排序，对字典文本字段，去掉后缀
        if(queryUniqueWikiVO.getColumn() != null
                && !queryUniqueWikiVO.getColumn().isEmpty()
                && queryUniqueWikiVO.getOrder() != null
                && !queryUniqueWikiVO.getOrder().isEmpty()) {
            String column = queryUniqueWikiVO.getColumn();
            String order = queryUniqueWikiVO.getOrder();
            if(column.endsWith("_dictText")) {
                column = column.substring(0, column.lastIndexOf("_dictText"));
            }


            FieldSortBuilder fieldSortBuilder = SortBuilders.fieldSort(column).order(SortOrder.fromString(order));
            searchSourceBuilder.sort(fieldSortBuilder);
        }

        searchSourceBuilder.query(boolQueryBuilder);

        // highlight field 仅对title
        if(queryUniqueWikiVO.getTitle() != null && !queryUniqueWikiVO.getTitle().isEmpty()) {
            HighlightBuilder highlightBuilder = new HighlightBuilder().field("title").requireFieldMatch(false);
            highlightBuilder.preTags("<span style=\"color:blue\">");
            highlightBuilder.postTags("</span>");
            searchSourceBuilder.highlighter(highlightBuilder);
        }

        //注意分页的坑，from要从0开始
        long from = page.getCurrent() < 1 ? 0 : page.getSize() *(page.getCurrent()- 1) ;
        long size = page.getSize() > 100 ? 100 : page.getSize();
        size = size < 0 ? 10 : size;
        searchSourceBuilder.from((int) from);
        searchSourceBuilder.size((int) size);

        //超时 60S
        searchSourceBuilder.timeout(new TimeValue(SearchTimeOutSeconds, TimeUnit.SECONDS));

        // 过滤返回结果字段，去掉非必要信息，关键：去掉content
        String excludeFields[] = {"content"}; //{"content","keywords"};
        String includeFields[] = {};
        searchSourceBuilder.fetchSource(includeFields,excludeFields);

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.source(searchSourceBuilder);
        searchRequest.indices(LogKbWikiAliasName);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            e.printStackTrace();
        }
        if(searchResponse.status() != RestStatus.OK || searchResponse.getHits().getTotalHits().value<=0){
            kmSearchResultVO.setPage(resultVOPage);
            kmSearchResultVO.setSuccess(true);
        }
        else {
            SearchHits hits = searchResponse.getHits();
            SearchHit[] searchHits = hits.getHits();

            for (SearchHit hit : searchHits) {
                log.debug(hit.getSourceAsString());
                UniqueWikiVO uniqueWikiVO = JSON.parseObject(hit.getSourceAsString(), UniqueWikiVO.class);

                if(queryUniqueWikiVO.getTitle() != null && !queryUniqueWikiVO.getTitle().isEmpty()) {

                    Map<String, HighlightField> highlightFields = hit.getHighlightFields();
                    //获取title高亮显示
                    if (highlightFields != null && highlightFields.size() > 0) {
                        HighlightField highlight = highlightFields.get("title");
                        //获取高亮显示的字段
                        Text[] fragments = highlight.fragments();
                        String fragmentString = fragments[0].string();

                        uniqueWikiVO.setTitle(fragmentString);
                    }
                }
                uniqueWikiVOList.add(uniqueWikiVO);
            }

            List<WikiVO> wikiVOList = retrieveDocDbInfo(uniqueWikiVOList);
            resultVOPage.setRecords(wikiVOList);
            //set page
            resultVOPage.setTotal(hits.getTotalHits().value);
//          resultVOPage.setHitCount(hits.getTotalHits().value > 0);
            kmSearchResultVO.setPage(resultVOPage);
            kmSearchResultVO.setSuccess(true);
        }
        return kmSearchResultVO;
    }


    @Override
    public KmSearchResultVO searchESKmDoc(Page<WikiVO> page, QueryUniqueWikiVO queryUniqueWikiVO )  {
        List<UniqueWikiVO> uniqueWikiVOList = new ArrayList<>();
        Page<WikiVO> resultVOPage = new Page<WikiVO>(page.getCurrent(), page.getSize());
        KmSearchResultVO kmSearchResultVO = new KmSearchResultVO();

        Wiki wiki = new Wiki();
        HttpServletRequest req= ServletUtils.getRequest();
        HttpSession session = req.getSession();
        Map<String, String[]> parameterMap = req.getParameterMap();
        //最终条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //普通检索的条件，综合 ： 标题、关键字、全文 合并检索
        BoolQueryBuilder boolQueryBuilderDefault = QueryBuilders.boolQuery();
        List<String> paramPaths = new ArrayList<>();
        List<String> keywords = new ArrayList<>();

        if(queryUniqueWikiVO.getWithinSearch() != null
                && queryUniqueWikiVO.getWithinSearch() == 1
                && (session.getAttribute("searchParamsMust") != null
                || session.getAttribute("searchParamsFilter") != null
                || session.getAttribute("searchParamsShould") != null)){
            //历史参数处理，历史参数全部用filter
            Object paramObjMust = session.getAttribute("searchParamsMust");
            List<QueryBuilder> must = (List<QueryBuilder>) paramObjMust;
            if(must.size()>0)
                must.forEach(e -> boolQueryBuilder.filter().add(e)) ;

            Object paramObjFilter = session.getAttribute("searchParamsFilter");
            List<QueryBuilder> filter = (List<QueryBuilder>) paramObjFilter;
            if(filter.size()>0)
                filter.forEach(e -> boolQueryBuilder.filter().add(e));

            Object paramObjShould = session.getAttribute("searchParamsShould");
            List<QueryBuilder> should = (List<QueryBuilder>) paramObjShould;
            if(should.size()>0)
                should.forEach(e -> boolQueryBuilder.filter().add(e));

            //参数路径处理
            Object  pathObj = session.getAttribute("paramPaths");
//            Object  pathObj = redisUtil.get(SearchParamPrefix + userId + "_" + "paramPaths");
            if(pathObj != null) {
                List<String> historyParamPath = (List<String>) pathObj;
                if(historyParamPath.size()>0) {
                    for (String s : historyParamPath) {
                        paramPaths.add(s);
                    }
                }
            }
            //搜索关键字处理
            Object  keywordObj = session.getAttribute("keywords");
//            Object  keywordObj = redisUtil.get(SearchParamPrefix + userId + "_" +  "keywords");
            if(keywordObj != null) {
                List<String> historyKeywords = (List<String>) keywordObj;
                if(historyKeywords.size()>0) {
                    for (String s : historyKeywords) {
                        keywords.add(s);
                    }
                }
            }
        }

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        String paramPath = "";
        //1、分类为必需条件 用filter
        if (queryUniqueWikiVO.getCategory() != null) {
            paramPath = SearchTermSplit + "分类: ";
            List<String> categorys = queryUniqueWikiVO.getCategory();
            for (int i = 0; i < categorys.size(); i++) {
//                paramPath = paramPath.concat(dictUtils.getDicText("km_dict_category", categorys.get(i)));
                paramPath = paramPath.concat(categorys.get(i));
                paramPath = paramPath.concat(",");
            }
            paramPath = paramPath.substring(0, paramPath.length() - 1);
            boolQueryBuilder
                    .filter()
                    .add(QueryBuilders.termsQuery("category", categorys));
        }

        //2、标题检索 高级用must，高级用should
        if (queryUniqueWikiVO.getTitle() != null && !queryUniqueWikiVO.getTitle().isEmpty()) {
            paramPath = SearchTermSplit + "标题: " + queryUniqueWikiVO.getTitle() +  paramPath;
            keywords.add(queryUniqueWikiVO.getTitle());
            wiki.setTitle(queryUniqueWikiVO.getTitle());
            if(queryUniqueWikiVO.getAdvanceSearch() != null && queryUniqueWikiVO.getAdvanceSearch() == 1) {
                boolQueryBuilder
                        .must()
                        .add(QueryBuilders.matchQuery("title", queryUniqueWikiVO.getTitle())
                                .analyzer("ik_smart").boost(getTitleSearchBoost()));
            }
            else{
                boolQueryBuilderDefault
                        .should()
                        .add(QueryBuilders.matchQuery("title", queryUniqueWikiVO.getTitle())
                                .analyzer("ik_smart").boost(getTitleSearchBoost()));
            }
        }
        //3、关键字检索 用term精确匹配;  高级用must，高级用should
        String keywordString = "";
        if (queryUniqueWikiVO.getKeywords() != null && queryUniqueWikiVO.getKeywords().size() > 0) {
            keywordString = String.join(",", queryUniqueWikiVO.getKeywords() );
            if((queryUniqueWikiVO.getTitle() != null && !queryUniqueWikiVO.getTitle().isEmpty()
                    && keywordString.equals(queryUniqueWikiVO.getTitle()))
                    || queryUniqueWikiVO.getAdvanceSearch()!=1){
                paramPath = SearchTermSplit + "关键字" + paramPath;
            }
            else{
                paramPath = SearchTermSplit + "关键字: " + keywordString + paramPath ;
            }

            keywords.addAll(queryUniqueWikiVO.getKeywords().subList(0, queryUniqueWikiVO.getKeywords().size()));
            wiki.setKeywords(KmStringUtils.concatListToString(queryUniqueWikiVO.getKeywords()));
            BoolQueryBuilder boolQueryBuilderKeywords = QueryBuilders.boolQuery();
            queryUniqueWikiVO.getKeywords().forEach(e -> {
                boolQueryBuilderKeywords
                        .should()
                        .add(QueryBuilders.termsQuery("keywords", e)
                                .boost(getKeywordSearchBoost()));
            });
            if(queryUniqueWikiVO.getAdvanceSearch() != null && queryUniqueWikiVO.getAdvanceSearch() == 1) {
                boolQueryBuilder
                        .must()
                        .add(boolQueryBuilderKeywords);
            }
            else{
                boolQueryBuilderDefault
                        .should()
                        .add(boolQueryBuilderKeywords);
            }
        }
        //4、全文检索  高级用must，高级用should
        if (queryUniqueWikiVO.getContent() != null && !queryUniqueWikiVO.getContent().isEmpty()) {
            if((keywordString != null && !keywordString.isEmpty()
                    && keywordString.equals(queryUniqueWikiVO.getContent()))
                    ||  queryUniqueWikiVO.getAdvanceSearch()!=1){
                paramPath = SearchTermSplit + "全文" + paramPath;
            }
            else {
                paramPath = SearchTermSplit + "全文: " + queryUniqueWikiVO.getContent() + paramPath ;
            }
            keywords.add(queryUniqueWikiVO.getContent());
            wiki.setContent(queryUniqueWikiVO.getContent());
            if(queryUniqueWikiVO.getAdvanceSearch() != null && queryUniqueWikiVO.getAdvanceSearch() == 1) {
                boolQueryBuilder
                        .must()
                        .add(QueryBuilders.matchQuery("content", queryUniqueWikiVO.getContent())
                                .analyzer("ik_smart").boost(getContentSearchBoost()));
            }
            else {
                boolQueryBuilderDefault
                        .should()
                        .add(QueryBuilders.matchQuery("content", queryUniqueWikiVO.getContent())
                                .analyzer("ik_smart").boost(getContentSearchBoost()));
            }
        }

        //处理普通检索的合并条件：标题、关键字、全文
        if(queryUniqueWikiVO.getAdvanceSearch() == null || queryUniqueWikiVO.getAdvanceSearch() == 0) {
            boolQueryBuilder
                    .must()
                    .add(boolQueryBuilderDefault);
        }


        //5、发布时间检索 用filter
        if (parameterMap.containsKey("publicEndTime")) {
            paramPath = SearchTermSplit + "发布时间结束: " + queryUniqueWikiVO.getPublicEndTime() + paramPath ;
            boolQueryBuilder.filter().add(
                    QueryBuilders
                            .rangeQuery("pubTime")
                            .lte(queryUniqueWikiVO.getPublicEndTime()));
        }
        if (parameterMap.containsKey("publicBeginTime")) {
            paramPath = SearchTermSplit + "发布时间开始: " + queryUniqueWikiVO.getPublicBeginTime() + paramPath ;
            boolQueryBuilder.filter().add(
                    QueryBuilders
                            .rangeQuery("pubTime")
                            .gte(queryUniqueWikiVO.getPublicBeginTime()));
        }

        //6、来源检索 用filter
        if (queryUniqueWikiVO.getSource() != null && !queryUniqueWikiVO.getSource().isEmpty()) {
            String tmpSource ="";
            List<String> source = queryUniqueWikiVO.getSource();
            for (int i = 0; i < source.size(); i++) {
//                tmpSource = tmpSource.concat(dictUtils.getDicText("km_dict_source", source.get(i)));
                tmpSource=source.get(i);
                tmpSource = tmpSource.concat(",");
            }
            paramPath =  SearchTermSplit + "来源: " + tmpSource.substring(0, tmpSource.length() - 1) +  paramPath ;
            boolQueryBuilder
                    .filter()
                    .add(QueryBuilders.termsQuery("source", source));
        }

        //7、业务类型检索（多选） 用filter
        if (queryUniqueWikiVO.getBusinessTypes() != null && queryUniqueWikiVO.getBusinessTypes().size() > 0) {
            String tmpBusinessType = "";
            List<String> businessTypes = queryUniqueWikiVO.getBusinessTypes();
            for (int i = 0; i < businessTypes.size(); i++) {
//                tmpBusinessType = tmpBusinessType.concat(dictUtils.getDicText("km_dict_business", businessTypes.get(i)));
                tmpBusinessType =businessTypes.get(i);
                tmpBusinessType = tmpBusinessType.concat(",");
            }
            paramPath =  SearchTermSplit + "业务类型: " + tmpBusinessType.substring(0, tmpBusinessType.length() - 1) + paramPath  ;
            boolQueryBuilder
                    .filter()
                    .add(QueryBuilders.termsQuery("businessTypes", businessTypes));
        }

        //8、版本状态检索（多选） 用filter
        if (queryUniqueWikiVO.getVersions() != null && queryUniqueWikiVO.getVersions().size() > 0) {
            String tmpVersion = "";
            List<String> versions = queryUniqueWikiVO.getVersions();
            for (int i = 0; i < versions.size(); i++) {
//                tmpVersion = tmpVersion.concat(dictUtils.getDicText("km_dict_versions", versions.get(i)));
                tmpVersion = versions.get(i);
                tmpVersion = tmpVersion.concat(",");
            }
            paramPath = SearchTermSplit + "版本: " +  tmpVersion.substring(0, tmpVersion.length() - 1) + paramPath ;
            boolQueryBuilder
                    .filter()
                    .add(QueryBuilders.termsQuery("versions", versions));
        }

        //9、专题检索（多选，前缀模糊匹配） 用filter
        if (queryUniqueWikiVO.getTopics() != null && queryUniqueWikiVO.getTopics().size() > 0) {
            String tmpTopicCodes = "";
            wiki.setTopics(KmStringUtils.concatListToString(queryUniqueWikiVO.getTopics()));
            BoolQueryBuilder boolQueryBuilderTopicCodes = QueryBuilders.boolQuery();
            List<String> topicCodes = queryUniqueWikiVO.getTopics();
            for (int i = 0; i < topicCodes.size(); i++) {
                //模糊匹配，匹配某个字符串开头的记录prefixQuery
                boolQueryBuilderTopicCodes
                        .should()
                        .add(QueryBuilders.prefixQuery("topicCodes", topicCodes.get(i)));

                tmpTopicCodes = tmpTopicCodes.concat(topicCodes.get(i));

                tmpTopicCodes = tmpTopicCodes.concat(",");
            }
            paramPath = SearchTermSplit + "专题: " + tmpTopicCodes.substring(0, tmpTopicCodes.length() - 1) + paramPath ;

            boolQueryBuilder
                    .filter()
                    .add(boolQueryBuilderTopicCodes);
        }

        //10、文号，（前缀模糊匹配） 用filter
        if(queryUniqueWikiVO.getFileNo() != null && !queryUniqueWikiVO.getFileNo().isEmpty()){
            paramPath = SearchTermSplit + "文号: " + queryUniqueWikiVO.getFileNo() + paramPath  ;
            boolQueryBuilder
                    .filter()
                    .add(QueryBuilders.wildcardQuery("fileNo", queryUniqueWikiVO.getFileNo()));
        }

        //去掉检索参数第一个+
        if(!paramPath.isEmpty() && paramPath.length()>3)
            paramPath = paramPath.substring(3);


        //11、发布状态必须为1
       /* boolQueryBuilder
                .filter()
                .add(QueryBuilders.termQuery("releaseFlag",1));*/

        //排序，对字典文本字段，去掉后缀
        if(queryUniqueWikiVO.getColumn() != null
                && !queryUniqueWikiVO.getColumn().isEmpty()
                && queryUniqueWikiVO.getOrder() != null
                && !queryUniqueWikiVO.getOrder().isEmpty()) {
            String column = queryUniqueWikiVO.getColumn();
            String order = queryUniqueWikiVO.getOrder();
            if(column.endsWith("_dictText")) {
                column = column.substring(0, column.lastIndexOf("_dictText"));
            }

            FieldSortBuilder fieldSortBuilder = SortBuilders.fieldSort(column).order(SortOrder.fromString(order));
            searchSourceBuilder.sort(fieldSortBuilder);
        }

        searchSourceBuilder.query(boolQueryBuilder);

        // highlight field 仅对title
        HighlightBuilder highlightBuilder = new HighlightBuilder().field("title").requireFieldMatch(false);
        highlightBuilder.preTags("<span style=\"color:red\">");
        highlightBuilder.postTags("</span>");
        searchSourceBuilder.highlighter(highlightBuilder);

        //分页，注意分页的坑，from要从0开始
        long from = page.getCurrent() < 1 ? 0 : page.getSize() *(page.getCurrent()- 1) ;
        long size = page.getSize() > 100 ? 100 : page.getSize();
        size = size < 0 ? 10 : size;
        searchSourceBuilder.from((int) from);
        searchSourceBuilder.size((int) size);

        //超时 60S
        searchSourceBuilder.timeout(new TimeValue(SearchTimeOutSeconds, TimeUnit.SECONDS));

        // 过滤返回结果字段，去掉非必要信息，关键：去掉content
        String excludeFields[] = {"content"}; //{"content","keywords"};
        String includeFields[] = {}; //{"id","title","source","versions","pubTime"};
        searchSourceBuilder.fetchSource(includeFields,excludeFields);

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.source(searchSourceBuilder);
        searchRequest.indices(LogKbWikiAliasName);

        log.debug(searchRequest.source().toString());
        //保存session，以便在结果中查询以及记录日志
        //分页、排序变换的时候不更新session，历史条件不叠加
        if(paramPaths == null
                || paramPaths.size() == 0
                || !paramPaths.get(paramPaths.size() -1).equals(paramPath)) {
            paramPaths.add(paramPath);
            session.setAttribute("searchParamsMust", boolQueryBuilder.must());
            session.setAttribute("searchParamsFilter", boolQueryBuilder.filter());
            session.setAttribute("searchParamsShould", boolQueryBuilder.should());
            session.setAttribute("paramPaths", paramPaths);
            session.setAttribute("keywords", keywords);
        }

        kmSearchResultVO.setParamPath(paramPaths);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.warn("es查询失败",e);
        }
        if(searchResponse.status() != RestStatus.OK || searchResponse.getHits().getTotalHits().value<=0){
            kmSearchResultVO.setPage(resultVOPage);
            kmSearchResultVO.setSuccess(true);
        }
        else {
            SearchHits hits = searchResponse.getHits();
            SearchHit[] searchHits = hits.getHits();
            for (SearchHit hit : searchHits) {
                log.debug(hit.getSourceAsString());
                UniqueWikiVO uniqueWikiVO = JSON.parseObject(hit.getSourceAsString(), UniqueWikiVO.class);
                Map<String, HighlightField> highlightFields = hit.getHighlightFields();
                //获取title高亮显示
                if (highlightFields != null && highlightFields.size() > 0) {
                    HighlightField highlight = highlightFields.get("title");
                    //获取高亮显示的字段
                    Text[] fragments = highlight.fragments();
                    String fragmentString = fragments[0].string();

                    uniqueWikiVO.setTitle(fragmentString);
                }
                uniqueWikiVOList.add(uniqueWikiVO);

            }

            List<WikiVO> wikiVOList = retrieveDocDbInfo(uniqueWikiVOList);
            resultVOPage.setRecords(wikiVOList);
            //set page
            resultVOPage.setTotal(hits.getTotalHits().value);

            kmSearchResultVO.setPage(resultVOPage);
            kmSearchResultVO.setSuccess(true);
        }
        return kmSearchResultVO;
    }

    private List<WikiVO> retrieveDocDbInfo(List<UniqueWikiVO> uniqueWikiVOList){
        if(uniqueWikiVOList == null || uniqueWikiVOList.isEmpty()){
            return Collections.EMPTY_LIST;
        }
        //get info from DB
        List<String> docIdList = new ArrayList<>();
        uniqueWikiVOList.forEach(e->{docIdList.add(e.getDocId());});
        List<WikiVO> wikiVOList = new ArrayList<>();
            uniqueWikiVOList.forEach((e) -> {
                WikiVO wikiVO = new WikiVO();
                wikiVO.setCategory(e.getCategory());
                wikiVO.setId(e.getDocId());
                //kmSearchResultVO.setPubTime(e.getPubTime());
                wikiVO.setSource(e.getSource());
                wikiVO.setTitle(e.getTitle());
                wikiVO.setFileNo(e.getFileNo());

                wikiVOList.add(wikiVO);
            });
            return wikiVOList;
        }


    @Override
    public List<String> hotTopicReport()  {
        List<String> result = new ArrayList<>();
        List<WikiTree> wikiTrees = retriveHotTopic();
        if(wikiTrees != null && !wikiTrees.isEmpty()) {
            wikiTrees
                    .stream()
                    .forEach(
                            e -> {
                                result.add(e.getName());
                            });
            return result;
        }
        return result;
    }

    private void saveToEs(WikiDTO wikiDTO) {
        try {
            //插入数据，index不存在则自动根据匹配到的template创建。index没必要每天创建一个，如果是为了灵活管理，最低建议每月一个 yyyyMM。
            String indexSuffix =formatDateyyyyMM(new Date());
            IndexRequest indexRequest = new IndexRequest(LogKbWikiAlias + "_" + indexSuffix);
            indexRequest.timeout(TimeValue.timeValueHours(SaveTimeOutMinutes));
            indexRequest.setRefreshPolicy(WriteRequest.RefreshPolicy.IMMEDIATE);
            indexRequest.source(new JSONObject(wikiDTO,
                            new JSONConfig().setDateFormat(DatePattern.NORM_DATETIME_PATTERN)).toString()
                    , XContentType.JSON);
            IndexResponse response = restHighLevelClient.index(indexRequest, RequestOptions.DEFAULT);
            if (!response.status().equals(RestStatus.CREATED)) {
                log.error("入库ES发生错误，返回码:" + response.status().toString() );
            }
            else{
                log.info("记录入库ES成功");
            }
        }
        catch (Exception e){
            log.error("入库ES发生错误" ,e );
        }
    }


    @Override
    public UniqueWikiVO getEsDocByDocId(String docId){
        try {
            if(docId != null && !docId.isEmpty()) {
                //通过id查询
                SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
                QueryBuilder queryBuilder = QueryBuilders.termsQuery("docId",docId);//.idsQuery().addIds(indexId);
                searchSourceBuilder.query(queryBuilder);
                //超时 10S
                searchSourceBuilder.timeout(new TimeValue(SearchTimeOutSeconds, TimeUnit.SECONDS));
                SearchRequest searchRequest = new SearchRequest();
                searchRequest.source(searchSourceBuilder);
                searchRequest.indices(LogKbWikiAliasName);

                SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                if(searchResponse.status() != RestStatus.OK){
                    return  null;
                }
                else{
                    long c = searchResponse.getHits().getTotalHits().value;
                    if(c == 0){
                        return null;
                    }
                    else{
                        //返回ES记录
                        SearchHits hits = searchResponse.getHits();
                        SearchHit[] searchHits = hits.getHits();
                        SearchHit hit = searchHits[0];
                        UniqueWikiVO uniqueWikiVO = JSON.parseObject(hit.getSourceAsString(), UniqueWikiVO.class);
                        return uniqueWikiVO;
                    }
                }
            }
            else{
                return null;
            }

        }
        catch (Exception e){
            return null;
        }
    }
    public static String DocIndexName = "km_doc";
    private void saveDocToEs(UniqueWikiVO uniqueWikiVO, String indexId) {
        try {
            boolean indexExistFlag = true ;
            if(indexId != null && !indexId.isEmpty()) {
                //通过索引id查询
                SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
                QueryBuilder queryBuilder = QueryBuilders.idsQuery().addIds(indexId);
                searchSourceBuilder.query(queryBuilder);
                //超时 10S
                searchSourceBuilder.timeout(new TimeValue(SearchTimeOutSeconds, TimeUnit.SECONDS));
                SearchRequest searchRequest = new SearchRequest();
                searchRequest.source(searchSourceBuilder);
                searchRequest.indices(LogKbWikiAliasName);

                SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                if(searchResponse.status() != RestStatus.OK){
//                    return  Result.error("从ES查询文档索引失败");
                }
                else{
                    long c = searchResponse.getHits().getTotalHits().value;
                    if(c == 0){
                        indexExistFlag = false;
                    }
                    else{
                        //更新ES记录
                        UpdateRequest updateRequest = new UpdateRequest(LogKbWikiAliasName,indexId);
                        updateRequest.timeout(TimeValue.timeValueHours(SaveTimeOutHours));
                        updateRequest.doc(new JSONObject(uniqueWikiVO,
                                        new JSONConfig().setDateFormat(DatePattern.NORM_DATE_PATTERN)).toString()
                                ,XContentType.JSON);
                        updateRequest.setRefreshPolicy(WriteRequest.RefreshPolicy.IMMEDIATE);
                        UpdateResponse updateResponse = restHighLevelClient.update(updateRequest,RequestOptions.DEFAULT);
                        if (!updateResponse.status().equals(RestStatus.OK)) {
//                            return Result.error("更新ES发生错误，返回码[" + updateResponse.status().toString() + "]");
                        }
                    }
                }
            }
            else{
                indexExistFlag = false;
            }

            if(!indexExistFlag){
                //插入数据，index不存在则自动根据匹配到的template创建。index没必要每天创建一个，如果是为了灵活管理，最低建议每月一个 yyyyMM。
                IndexRequest indexRequest = new IndexRequest(DocIndexName);
                //考虑大文件，允许1小时超时时间，前提是异步执行入库ES
                indexRequest.timeout(TimeValue.timeValueHours(SaveTimeOutHours));
                indexRequest.source(new JSONObject(uniqueWikiVO,
                                new JSONConfig().setDateFormat(DatePattern.NORM_DATE_PATTERN)).toString()
                        , XContentType.JSON);
                IndexResponse response = restHighLevelClient.index(indexRequest, RequestOptions.DEFAULT);
                if (!response.status().equals(RestStatus.CREATED)) {
//                    return Result.error("入库ES发生错误，返回码[" + response.status().toString() + "]");
                }
            }
            else{
//                return Result.error("未知错误");
            }
        }
        catch (Exception e){
//            return Result.error("操作ES发生异常:" + e.getMessage());
        }
    }

    @Override
    public void initWikiTemplate()  {
        try {
            if(checkTemplateExists(LogKbWikiAlias)){
                log.info("索引已经存在");
                return;
            }

            PutIndexTemplateRequest request = new PutIndexTemplateRequest(LogKbWikiAlias);
            request.alias(new Alias(LogKbWikiAliasName));
            request.patterns(CollUtil.newArrayList(LogKbWikiAlias + "*"));
            request.settings(Settings.builder()
                    .put("index.refresh_interval", "60s")
                    .put("index.translog.durability", "async")
                    .put("index.translog.sync_interval", "600s")
                    .put("index.number_of_shards", "2")
                    .put("index.number_of_replicas", "0")
                    .put("index.max_result_window", "10000"));
            XContentBuilder jsonMapping = XContentFactory.jsonBuilder();
            jsonMapping.startObject().startObject("properties")
                    .startObject("title").field("type", "text").field("analyzer", "ik_smart").endObject()
                    .startObject("content").field("type", "text").field("analyzer", "ik_smart").endObject()
                    .startObject("keywords").field("type", "text").field("analyzer", "ik_smart").endObject()
                    .startObject("keywordsMax").field("type", "keyword").endObject()
                    .startObject("topicCodes").field("type", "keyword").endObject()
                    .startObject("createBy").field("type", "keyword").endObject()
                    .startObject("createTime").field("type", "date").field("format", "yyyy-MM-dd HH:mm:ss").endObject()
                    .startObject("sourceIp").field("type", "ip").endObject()
                    .endObject().endObject();
            request.mapping(jsonMapping);
            request.create(false);
            AcknowledgedResponse response = restHighLevelClient.indices().putTemplate(request, RequestOptions.DEFAULT);
            if (response.isAcknowledged()) {
                log.info("创建模版成功!");
            } else {
                log.error("创建模版失败!");
            }
        }catch (Exception e){
            log.error("创建模版失败,请检查es连接");
        }
    }

    private  boolean checkTemplateExists(String templateName)throws IOException {
        IndexTemplatesExistRequest request = new IndexTemplatesExistRequest(templateName);
        boolean response = restHighLevelClient.indices().existsTemplate(request, RequestOptions.DEFAULT);
        return response;
    }


    private void deleteDocFromEs(String indexId){
        try {
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

            QueryBuilder queryBuilder = QueryBuilders.idsQuery().addIds(indexId);
            searchSourceBuilder.query(queryBuilder);
            //超时 10S
            searchSourceBuilder.timeout(new TimeValue(SearchTimeOutSeconds, TimeUnit.SECONDS));
            SearchRequest searchRequest = new SearchRequest();
            searchRequest.source(searchSourceBuilder);
            searchRequest.indices(LogKbWikiAliasName);

            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            if(searchResponse.status() != RestStatus.OK){
//                return  Result.error("从ES查询文档索引失败");
            }
            else {
                long c = searchResponse.getHits().getTotalHits().value;
                if(c == 0){
                    return;
//                    return Result.OK();
                }
                else{
                    DeleteRequest deleteRequest = new DeleteRequest(LogKbWikiAliasName,indexId);
                    deleteRequest.timeout(TimeValue.timeValueHours(SaveTimeOutHours));
                    deleteRequest.setRefreshPolicy(WriteRequest.RefreshPolicy.IMMEDIATE);
                    DeleteResponse deleteResponse = restHighLevelClient.delete(deleteRequest,RequestOptions.DEFAULT);
                    if (!deleteResponse.status().equals(RestStatus.OK)) {
                        log.info("从ES删除文档失败:{}",indexId);
//                        return Result.error("从ES删除文档发生错误，返回码[" + deleteResponse.status().toString() + "]");
                    }
                }
            }
        }
        catch (Exception e){
            log.error(e.getMessage());
//            return Result.error("操作ES发生异常:" + e.getMessage());
        }
    }

    public List<String> getIkAnalyzeSearchTerms(String searchContent){
        AnalyzeRequest analyzeRequest = AnalyzeRequest.withIndexAnalyzer(LogKbWikiAliasName,
                "ik_smart",searchContent);
        List<String> result = new ArrayList<>();
        try {
            if(!searchContent.isEmpty()) {
                AnalyzeResponse analyzeResponse = restHighLevelClient.indices().analyze(analyzeRequest, RequestOptions.DEFAULT);
                analyzeResponse.getTokens().forEach((e) -> result.add(e.getTerm()));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return  result;
    }
}
