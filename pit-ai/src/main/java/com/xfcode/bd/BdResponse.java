package com.xfcode.bd;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.util.List;

@Data
public class BdResponse {
    private List<ImgItem> result;
    @SerializedName("result_num")
    private Integer resultNum;
    @SerializedName("log_id")
    private Long logId;
}
