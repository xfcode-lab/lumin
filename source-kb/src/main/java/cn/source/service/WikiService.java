package cn.source.service;

import cn.source.domain.Wiki;
import com.baomidou.mybatisplus.extension.service.IService;

public interface WikiService extends  IService<Wiki>{
    void saveToEs(Wiki wiki);
}
