package cn.source.controller;

import cn.source.api.WikiVO;
import cn.source.common.core.controller.BaseController;
import cn.source.common.core.domain.AjaxResult;
import cn.source.common.core.page.PageDomain;
import cn.source.common.core.page.TableDataInfo;
import cn.source.domain.Wiki;
import cn.source.api.PageTable;
import cn.source.service.KmSearchService;
import cn.source.service.WikiService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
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
	 * @param pageQuery
	 * @return
	 */
	@ApiOperation(value="分页列表查询")
	@GetMapping
	public TableDataInfo<?> queryPageList(Wiki wiki,
										  PageDomain pageQuery) {
		LambdaQueryWrapper<Wiki> queryWrapper = new LambdaQueryWrapper<>();
		Page<Wiki> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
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
	@PostMapping
	public AjaxResult add(@RequestBody Wiki wiki) {
		wikiService.saveToEs(wiki);
		return success();
	}

	/**
	 *  编辑
	 *
	 * @param wiki
	 * @return
	 */
	@ApiOperation(value="编辑")
	@PutMapping("/{id}")
	public AjaxResult edit(@PathVariable("id") Long id,@RequestBody Wiki wiki) {
		wiki.setId(id);
		wikiService.saveToEs(wiki);
		return success();
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@ApiOperation(value="通过id删除")
	@DeleteMapping("/{id}")
	public AjaxResult delete(@PathVariable("id") Long id) {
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
