package cn.source.api;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.io.Serializable;
import java.math.BigInteger;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class WikiVO implements Serializable {
    private Integer favourite;

    private String id;
    private String fileId;
    private String previewFileId;
    private String fileNo;
    private Integer downloadFlag;
    private Integer publicized;
    private Long size;
    private String title;
    private String fileType;
    private String category;
    private String source;
    private String  pubTimeTxt;
    private String versions;
    private String businessType;
    private String keywords;
    private String topics;
    private BigInteger downloads;
    private BigInteger views;
    private String effectTime;
    private String remark;
}
