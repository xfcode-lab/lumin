package cn.source.workflow.mapper;

import cn.source.common.mybatiesplus.mapper.MybatiesPlusBaseMapper;
import cn.source.workflow.domain.WfForm;
import cn.source.workflow.domain.vo.WfFormVo;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 流程表单Mapper接口
 *
 * @author KonBAI
 * @createTime 2022/3/7 22:07
 */
@Repository
public interface WfFormMapperBaseMapper extends MybatiesPlusBaseMapper<WfFormMapperBaseMapper, WfForm, WfFormVo> {

    List<WfFormVo> selectFormVoList(@Param(Constants.WRAPPER) Wrapper<WfForm> queryWrapper);
}
