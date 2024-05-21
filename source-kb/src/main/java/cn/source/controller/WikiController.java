package cn.source.controller;

import cn.source.common.core.controller.BaseController;
import cn.source.common.core.domain.AjaxResult;
import cn.source.common.core.page.TableDataInfo;
import cn.source.domain.Wiki;
import cn.source.api.PageTable;
import cn.source.service.WikiService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;

@RestController
@RequestMapping("/wiki")
@Slf4j
public class WikiController extends BaseController {
	@Autowired
	private WikiService wikiService;
	/**
	 * 分页列表查询
	 * @param wiki
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@ApiOperation(value="分页列表查询")
	@GetMapping(value = "/list")
	public TableDataInfo<?> queryPageList(Wiki wiki,
										  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
										  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
										  HttpServletRequest req) {
		LambdaQueryWrapper<Wiki> queryWrapper = new LambdaQueryWrapper<>();
		Page<Wiki> page = new Page<Wiki>(pageNo, pageSize);
		Page<Wiki> pageList = wikiService.page(page, queryWrapper);
		return  PageTable.getPageTable(pageList);
	}

	/**
	 *   添加
	 *
	 * @param wiki
	 * @return
	 */
	@ApiOperation(value="添加")
	@PostMapping(value = "/add")
	public AjaxResult add(@RequestBody Wiki wiki) {
		wikiService.save(wiki);
		return success();
	}

	/**
	 *  编辑
	 *
	 * @param wiki
	 * @return
	 */
	@ApiOperation(value="编辑")
	@PutMapping(value = "/edit")
	public AjaxResult edit(@RequestBody Wiki wiki) {
		wikiService.updateById(wiki);
		return success();
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@ApiOperation(value="通过id删除")
	@DeleteMapping(value = "/delete")
	public AjaxResult delete(@RequestParam(name="id",required=true) String id) {
		wikiService.removeById(id);
		return success();
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@ApiOperation(value="批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public AjaxResult deleteBatch(@RequestParam(name="ids") String ids) {
		this.wikiService.removeByIds(Arrays.asList(ids.split(",")));
		return success();
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@ApiOperation(value="通过id查询")
	@GetMapping(value = "/queryById")
	public AjaxResult queryById(@RequestParam(name="id",required=true) String id) {
		Wiki wiki = wikiService.getById(id);
		return AjaxResult.success(wiki);
	}
}
