# 默认搜索
```shell
{
"column": "_score",
"order": "desc",
"field": "id,,,title,category_dictText,businessType_dictText,action",
"pageNo": 1,
"pageSize": 10,
"content": "工作2",
"title": "工作2",
"keywords": [
"工作2"
],

"advSearchFlag": false,
"phraseMatchSearchFlag": false,
"withinSearchFlag": true,
"filterParams": [
{
"phraseMatchSearchFlag": false,
"content": "工作",
"category": [],
"title": "工作",
"keywords": [
"工作"
],
"advSearchFlag": false
}
]
}
```

# 在结果中搜索 result:
```
{
  "content": "工作",
  "category": [],
  "column": "_score",
  "order": "desc",
  "phraseMatchSearchFlag": false,
  "title": "工作",
  "keywords": [
    "工作"
  ],
  "advSearchFlag": false
}
```
