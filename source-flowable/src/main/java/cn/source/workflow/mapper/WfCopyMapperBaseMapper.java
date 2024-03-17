package cn.source.workflow.mapper;

import cn.source.common.mybatiesplus.mapper.MybatiesPlusBaseMapper;
import cn.source.workflow.domain.WfCopy;
import cn.source.workflow.domain.vo.WfCopyVo;
import org.springframework.stereotype.Repository;

/**
 * 流程抄送Mapper接口
 *
 * @author KonBAI
 * @date 2022-05-19
 */
@Repository
public interface WfCopyMapperBaseMapper extends MybatiesPlusBaseMapper<WfCopyMapperBaseMapper, WfCopy, WfCopyVo> {

}
