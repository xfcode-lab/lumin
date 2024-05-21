package cn.source.service.impl;

import cn.source.domain.Wiki;
import cn.source.mapper.WikiMapper;
import cn.source.service.WikiService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class WikiServiceImpl  extends ServiceImpl<WikiMapper, Wiki> implements WikiService {
}
