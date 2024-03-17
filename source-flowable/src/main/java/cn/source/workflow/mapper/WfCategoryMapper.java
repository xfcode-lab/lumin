package cn.source.workflow.mapper;

import cn.source.common.mybatiesplus.BaseMapperPlus;
import cn.source.workflow.domain.WfCategory;
import cn.source.workflow.domain.vo.WfCategoryVo;
import org.springframework.stereotype.Repository;

/**
 * 流程分类Mapper接口
 *
 * @author KonBAI
 * @date 2022-01-15
 */
@Repository
public interface WfCategoryMapper extends BaseMapperPlus<WfCategoryMapper, WfCategory, WfCategoryVo> {

}
