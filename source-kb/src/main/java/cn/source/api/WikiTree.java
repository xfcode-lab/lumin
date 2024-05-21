package cn.source.api;

import lombok.Data;

/**
 * @Author qinfeng
 * @Date 2020/2/19 12:01
 * @Description:
 * @Version 1.0
 */
@Data
public class WikiTree {
    /**主键*/
    private String id;
    /**父级节点*/
    private String pid;
    /**类型名称*/
    private String name;
    /**类型编码*/
    private String code;
}
