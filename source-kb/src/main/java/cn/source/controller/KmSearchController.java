package cn.source.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

import cn.source.common.core.controller.BaseController;
import cn.source.common.core.domain.AjaxResult;
import cn.source.common.core.page.TableDataInfo;
import cn.source.api.QueryUniqueWikiVO;
import cn.source.api.KmSearchResultVO;
import cn.source.api.WikiVO;
import cn.source.service.KmSearchService;
import cn.source.utils.KmStringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.ApiOperation;

@RestController
@RequestMapping("/km/searcher")
@Slf4j
public class KmSearchController extends BaseController {
	@Autowired
	private KmSearchService kmSearchRecordService;

	 @ApiOperation(value="-热词报告")
	 @GetMapping(value = "/hotKeywordReport")
	public TableDataInfo<?> hotKeywordReport(){
		 List<String> result =  kmSearchRecordService.hotKeywordReport();
		 return getDataTable(result);
	}

	 @ApiOperation(value="-热门专题报告")
	 @GetMapping(value = "/hotTopicReport")
	 public TableDataInfo<?> hotTopicReport(){
		 List<String> result =  kmSearchRecordService.hotTopicReport();
		 return getDataTable(result);

	 }


	@ApiOperation(value="km_doc-普通检索")
	@GetMapping(value = "/searchDoc")
	public AjaxResult searchDoc(QueryUniqueWikiVO queryUniqueWikiVO,
								@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								HttpServletRequest req){
			if(queryUniqueWikiVO.getKeywords() !=null && queryUniqueWikiVO.getKeywords().size() >0) {
				queryUniqueWikiVO.setKeywords(
						KmStringUtils.splitStrListToList(
								queryUniqueWikiVO.getKeywords()));
			}
			Page<WikiVO> page = new Page<WikiVO>(pageNo, pageSize);
			KmSearchResultVO kmSearchResultVO = kmSearchRecordService.searchESKmDoc(page, queryUniqueWikiVO, req);
		return AjaxResult.success(kmSearchResultVO);
	}



	//以下是ES库综合检索api
	/**
	 * @param docId  指想排重的docid
	 * @param checkType
	 * @功能描述 传入指定的indexid，列出相似的文档
	 */
	@ApiOperation(value="km_doc-排重检索")
	@GetMapping(value = "/docDPCheck")
	public AjaxResult docDPCheck(String docId,String checkType,
								@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								HttpServletRequest req) throws IOException {
			QueryUniqueWikiVO queryUniqueWikiVO = new QueryUniqueWikiVO();
			queryUniqueWikiVO.setColumn("_score");
			queryUniqueWikiVO.setOrder("desc");
			String docTitle ="www";

			if(checkType.equals("1") && docTitle != null && !docTitle.isEmpty())
				queryUniqueWikiVO.setTitle(docTitle);

			Page<WikiVO> page = new Page<WikiVO>(pageNo, pageSize);
			KmSearchResultVO kmSearchResultVO = kmSearchRecordService.checkDuplicateESKmDoc(page, queryUniqueWikiVO, req);
			return AjaxResult.success(kmSearchResultVO);
	}
}
