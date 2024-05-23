package cn.source.service;
import cn.source.api.vo.CreateWikiVO;

public interface EsService {
    String saveToEs(CreateWikiVO createWikiVO);

    void initWikiTemplate();

    void updateById(String indexId, CreateWikiVO createWikiVO);

    void deleteById(String indexId);

}
