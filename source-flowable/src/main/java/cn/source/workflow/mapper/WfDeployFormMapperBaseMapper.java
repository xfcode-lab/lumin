package cn.source.workflow.mapper;

import cn.source.common.mybatiesplus.mapper.MybatiesPlusBaseMapper;
import cn.source.workflow.domain.WfDeployForm;
import cn.source.workflow.domain.vo.WfDeployFormVo;
import org.springframework.stereotype.Repository;

/**
 * 流程实例关联表单Mapper接口
 *
 * @author KonBAI
 * @createTime 2022/3/7 22:07
 */
@Repository
public interface WfDeployFormMapperBaseMapper extends MybatiesPlusBaseMapper<WfDeployFormMapperBaseMapper, WfDeployForm, WfDeployFormVo> {

}
