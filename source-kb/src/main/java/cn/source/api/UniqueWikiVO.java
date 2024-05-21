package cn.source.api;

import lombok.Data;
import lombok.ToString;
import java.io.Serializable;

@Data
@ToString
public class UniqueWikiVO implements Serializable {

    //private String indexId;  //todo:考虑是否改名，跟es的_id字段一致
    private String docId;
    private String fileNo;

    /*
    状态：0-下架 1-有效
     */
    private Integer released;
    /*
    状态：0-内部公开 1-对外公开
     */
    private Integer publicized;

    private String title;

    private String category;

    private String source;

    private String pubTime;

    private String pubTimeTxt;

    private String[] versions;

    private String[] businessTypes;

    private String[] keywords;

	private String[] topics;

	private String content;
}
