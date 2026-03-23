package com.xfcode.ai.platform.bean;

import lombok.Data;

import java.util.List;
@Data
public class ModelsList {
    private List<Model> data;
    public ModelsList(List<Model> data) {
        this.data = data;
    }
}
