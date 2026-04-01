# Lumin 接口文档

## 基础信息

- **Base URL**: `https://mouor.cn`（生产环境）
- **Content-Type**: `application/json;charset=UTF-8`
- **认证方式**: JWT Token（登录后获取，Header: `Authorization: Bearer {token}`）
- **通用响应格式**: `AjaxResult` / `TableDataInfo`

### 响应结构

```json
// AjaxResult（操作结果）
{ "code": 200, "msg": "操作成功", "data": {} }

// TableDataInfo（分页数据）
{ "code": 200, "msg": "查询成功", "total": 100, "rows": [] }
```

| code | 说明 |
|------|------|
| 200 | 操作成功 |
| 401 | 未授权（Token 过期或无效） |
| 403 | 无权限 |
| 500 | 服务器错误 |

---

## 1. 登录认证模块

### 1.1 获取图形验证码

```
GET /captchaImage
```

**参数：** 无

**响应：**
```json
{
  "code": 200,
  "captchaOnOff": true,
  "uuid": "唯一标识（登录时需携带）",
  "img": "Base64编码的验证码图片"
}
```

> 验证码关闭时返回 `{ "code": 200, "captchaOnOff": false }`

---

### 1.2 用户登录

```
POST /login
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | ✅ | 用户名 |
| password | String | ✅ | 密码 |
| code | String | ✅ | 验证码 |
| uuid | String | ✅ | 验证码唯一标识 |

**响应：**
```json
{
  "code": 200,
  "msg": "操作成功",
  "token": "JWT令牌",
  "userInfo": {}
}
```

---

### 1.3 获取用户信息

```
GET /getInfo
```

**参数：** 无（从 Token 自动解析）

**响应：**
```json
{
  "code": 200,
  "user": { "userId": 1, "userName": "admin", "nickName": "管理员" },
  "roles": ["admin"],
  "permissions": ["system:user:list"]
}
```

---

### 1.4 获取路由菜单

```
GET /getRouters
```

**参数：** 无（从 Token 自动解析用户 ID）

**响应：**
```json
{
  "code": 200,
  "data": [
    { "menuId": 1, "menuName": "工作台", "path": "/work", "component": "work/index" }
  ]
}
```

---

### 1.5 发送短信验证码

```
GET /api/captchaSms?loginName=13800138000
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| loginName | String | ✅ | 手机号 |

**响应：**
```json
{ "code": 200, "send": true }
```

> 10分钟内重复请求不会重新发送

---

## 2. 用户注册模块

### 2.1 用户注册

```
POST /register
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | ✅ | 用户名 |
| password | String | ✅ | 密码 |
| code | String | ✅ | 验证码 |
| uuid | String | ✅ | 验证码唯一标识 |

**响应：**
```json
{ "code": 200, "msg": "操作成功" }
```

---

## 3. 个人信息模块

### 3.1 获取个人信息

```
GET /system/user/profile
```

**参数：** 无

**响应：**
```json
{
  "code": 200,
  "data": { "userId": 1, "nickName": "管理员", "phonenumber": "13800138000" },
  "roleGroup": "管理员",
  "postGroup": "研发"
}
```

---

### 3.2 修改个人信息

```
PUT /system/user/profile
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| nickName | String | ✅ | 昵称 |
| phonenumber | String | ❌ | 手机号 |
| email | String | ❌ | 邮箱 |
| sex | String | ❌ | 性别（0男/1女/2未知） |

---

### 3.3 修改密码

```
PUT /system/user/profile/updatePwd?oldPassword=123456&newPassword=654321
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| oldPassword | String | ✅ | 旧密码 |
| newPassword | String | ✅ | 新密码 |

---

### 3.4 上传头像

```
POST /system/user/profile/avatar
Content-Type: multipart/form-data
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| avatarfile | File | ✅ | 头像图片文件 |

**响应：**
```json
{ "code": 200, "msg": "操作成功", "imgUrl": "/profile/avatar/xxx.jpg" }
```

---

## 4. 用户管理模块

> 路径：`/system/user`
> 权限前缀：`system:user`

### 4.1 获取用户列表

```
GET /system/user/list?pageNum=1&pageSize=10
```

**参数：**
| 字段 | 类型 | 位置 | 说明 |
|------|------|------|------|
| userName | String | Query | 用户名 |
| phonenumber | String | Query | 手机号 |
| status | String | Query | 状态（0正常/1停用） |
| deptId | Long | Query | 部门ID |
| pageNum | int | Query | 页码 |
| pageSize | int | Query | 每页条数 |

**响应：**
```json
{ "code": 200, "total": 100, "rows": [{ "userId": 1, "userName": "admin" }] }
```

---

### 4.2 新增用户

```
POST /system/user
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userName | String | ✅ | 用户名 |
| password | String | ✅ | 密码 |
| nickName | String | ✅ | 昵称 |
| deptId | Long | ✅ | 部门ID |
| phonenumber | String | ❌ | 手机号 |
| email | String | ❌ | 邮箱 |
| sex | String | ❌ | 性别 |

---

### 4.3 修改用户

```
PUT /system/user
Content-Type: application/json
```

**参数：** 同新增，`userId` 必填

---

### 4.4 删除用户

```
DELETE /system/user/{userIds}
```

**参数：** `userIds`（路径，Long[]，多个用逗号分隔，如 `1,2,3`）

---

### 4.5 重置用户密码

```
PUT /system/user/resetPwd
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | ✅ | 用户ID |
| password | String | ✅ | 新密码 |

---

### 4.6 修改用户状态

```
PUT /system/user/changeStatus
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | ✅ | 用户ID |
| status | String | ✅ | 状态（0正常/1停用） |

---

### 4.7 导出用户数据

```
POST /system/user/export
```

**响应：** Excel 文件流下载

---

### 4.8 导入用户数据

```
POST /system/user/importData?updateSupport=true
Content-Type: multipart/form-data
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | ✅ | Excel 文件 |
| updateSupport | boolean | ❌ | 是否更新已存在用户 |

---

## 5. 角色管理模块

> 路径：`/system/role`
> 权限前缀：`system:role`

### 5.1 获取角色列表

```
GET /system/role/list?pageNum=1&pageSize=10
```

**参数：** `roleName`、`roleKey`、`status`、`pageNum`、`pageSize`

---

### 5.2 新增角色

```
POST /system/role
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| roleName | String | ✅ | 角色名称 |
| roleKey | String | ✅ | 权限字符 |
| roleSort | int | ✅ | 显示顺序 |
| menuIds | Long[] | ✅ | 菜单权限ID数组 |

---

### 5.3 修改角色

```
PUT /system/role
Content-Type: application/json
```

**参数：** 同新增，`roleId` 必填

---

### 5.4 删除角色

```
DELETE /system/role/{roleIds}
```

---

### 5.5 获取角色下拉选项

```
GET /system/role/optionselect
```

---

### 5.6 查询已分配用户

```
GET /system/role/authUser/allocatedList?roleId=1&pageNum=1&pageSize=10
```

---

### 5.7 查询未分配用户

```
GET /system/role/authUser/unallocatedList?roleId=1
```

---

### 5.8 批量授权用户

```
PUT /system/role/authUser/selectAll?roleId=1&userIds=1,2,3
```

---

## 6. 菜单管理模块

> 路径：`/system/menu`
> 权限前缀：`system:menu`

### 6.1 获取菜单列表

```
GET /system/menu/list
```

**参数：** `menuName`、`status`

---

### 6.2 获取菜单下拉树

```
GET /system/menu/treeselect
```

---

### 6.3 加载角色菜单树

```
GET /system/menu/roleMenuTreeselect/{roleId}
```

---

### 6.4 新增菜单

```
POST /system/menu
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| menuName | String | ✅ | 菜单名称 |
| parentId | Long | ✅ | 父菜单ID |
| orderNum | int | ✅ | 显示顺序 |
| path | String | ✅ | 路由地址 |
| menuType | String | ✅ | M目录/C菜单/F按钮 |
| component | String | ❌ | 组件路径 |

---

### 6.5 修改菜单

```
PUT /system/menu
Content-Type: application/json
```

---

### 6.6 删除菜单

```
DELETE /system/menu/{menuIds}
```

---

## 7. 部门管理模块

> 路径：`/system/dept`
> 权限前缀：`system:dept`

### 7.1 获取部门列表

```
GET /system/dept/list
```

**参数：** `deptName`、`status`

---

### 7.2 获取部门下拉树

```
GET /system/dept/treeselect
```

---

### 7.3 获取用户所属部门树

```
GET /system/dept/roleDeptTreeselect/{roleId}
```

---

### 7.4 新增部门

```
POST /system/dept
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| parentId | Long | ✅ | 父部门ID |
| deptName | String | ✅ | 部门名称 |
| orderNum | int | ✅ | 显示顺序 |
| leader | String | ❌ | 负责人 |
| phone | String | ❌ | 联系电话 |

---

### 7.5 修改部门

```
PUT /system/dept
Content-Type: application/json
```

---

### 7.6 删除部门

```
DELETE /system/dept/{deptIds}
```

---

## 8. 岗位管理模块

> 路径：`/system/post`
> 权限前缀：`system:post`

### 8.1 获取岗位列表

```
GET /system/post/list
```

### 8.2 获取岗位下拉选项

```
GET /system/post/optionselect
```

### 8.3 新增岗位

```
POST /system/post
Content-Type: application/json
```

**参数：** `postName`、`postCode`、`postSort`、`status`

### 8.4 修改岗位

```
PUT /system/post
Content-Type: application/json
```

### 8.5 删除岗位

```
DELETE /system/post/{postIds}
```

---

## 9. 字典类型模块

> 路径：`/system/dict/type`
> 权限前缀：`system:dict`

### 9.1 获取字典类型列表

```
GET /system/dict/type/list
```

### 9.2 新增字典类型

```
POST /system/dict/type
Content-Type: application/json
```

**参数：** `dictName`、`dictType`、`status`、`remark`

### 9.3 修改字典类型

```
PUT /system/dict/type
Content-Type: application/json
```

### 9.4 删除字典类型

```
DELETE /system/dict/type/{dictIds}
```

### 9.5 刷新字典缓存

```
DELETE /system/dict/type/refreshCache
```

---

## 10. 字典数据模块

> 路径：`/system/dict/data`
> 权限前缀：`system:dict`

### 10.1 获取字典数据列表

```
GET /system/dict/data/list
```

**参数：** `dictType`、`dictLabel`、`status`

### 10.2 根据类型查询字典数据

```
GET /system/dict/data/type/{dictType}
```

### 10.3 新增字典数据

```
POST /system/dict/data
Content-Type: application/json
```

**参数：** `dictType`、`dictLabel`、`dictValue`、`dictSort`、`status`

### 10.4 修改字典数据

```
PUT /system/dict/data
Content-Type: application/json
```

### 10.5 删除字典数据

```
DELETE /system/dict/data/{dictCodes}
```

---

## 11. 参数配置模块

> 路径：`/system/config`
> 权限前缀：`system:config`

### 11.1 获取参数列表

```
GET /system/config/list
```

### 11.2 根据键名查询参数值

```
GET /system/config/configKey/{configKey}
```

### 11.3 新增参数

```
POST /system/config
Content-Type: application/json
```

**参数：** `configName`、`configKey`、`configValue`、`configType`

### 11.4 修改参数

```
PUT /system/config
Content-Type: application/json
```

### 11.5 删除参数

```
DELETE /system/config/{configIds}
```

### 11.6 刷新参数缓存

```
DELETE /system/config/refreshCache
```

---

## 12. 通知公告模块

> 路径：`/system/notice`
> 权限前缀：`system:notice`

### 12.1 获取通知列表

```
GET /system/notice/list
```

**参数：** `noticeTitle`、`noticeType`、`status`

### 12.2 获取通知详情

```
GET /system/notice/{noticeId}
```

### 12.3 新增通知

```
POST /system/notice
Content-Type: application/json
```

**参数：** `noticeTitle`、`noticeType`、`noticeContent`、`status`

### 12.4 修改通知

```
PUT /system/notice
Content-Type: application/json
```

### 12.5 删除通知

```
DELETE /system/notice/{noticeIds}
```

---

## 13. 基础服务接口

### 13.1 获取当前城市（自动IP）

```
GET /api/profile/getRealCity
```

### 13.2 获取当前城市（指定IP）

```
GET /api/profile/getRealCityByIP?ip=114.114.114.114
```

### 13.3 验证Token是否过期

```
GET /api/profile/isExpiration?token=xxx
```

### 13.4 重置密码

```
PUT /api/profile/updatePwd
Content-Type: application/json
```

**参数：** `oldPassword`、`newPassword`、`userId`

### 13.5 修改用户信息

```
PUT /api/profile/updateProfile
Content-Type: application/json
```

**参数：** `nickName`、`avatar`、`userId`

---

## 14. 通知公告（移动端）

> 路径：`/api/notice`

### 14.1 获取通知列表

```
GET /api/notice/findNoticeList
```

**参数：** `pageNum`、`pageSize`

### 14.2 获取通知详情

```
GET /api/notice/getNotice/{id}
```

---

## 15. 流程分类模块

> 路径：`/workflow/category`
> 权限前缀：`workflow:category`

### 15.1 获取分类列表

```
GET /workflow/category/list
```

### 15.2 获取全部分类

```
GET /workflow/category/listAll
```

### 15.3 新增分类

```
POST /workflow/category
Content-Type: application/json
```

**参数：** `categoryName`、`categoryCode`、`description`

### 15.4 修改分类

```
PUT /workflow/category
Content-Type: application/json
```

### 15.5 删除分类

```
DELETE /workflow/category/{categoryIds}
```

---

## 16. 流程部署模块

> 路径：`/workflow/deploy`
> 权限前缀：`workflow:deploy`

### 16.1 获取部署列表

```
GET /workflow/deploy/list
```

### 16.2 获取部署版本列表

```
GET /workflow/deploy/publishList?processKey=leave
```

### 16.3 激活/挂起流程

```
PUT /workflow/deploy/changeState?definitionId=xxx&state=active
```

### 16.4 获取BPMN XML

```
GET /workflow/deploy/bpmnXml/{definitionId}
```

### 16.5 删除部署

```
DELETE /workflow/deploy/{deployIds}
```

---

## 17. 流程表单模块

> 路径：`/workflow/form`
> 权限前缀：`workflow:form`

### 17.1 获取表单列表

```
GET /workflow/form/list
```

### 17.2 新增表单

```
POST /workflow/form
Content-Type: application/json
```

### 17.3 修改表单

```
PUT /workflow/form
Content-Type: application/json
```

### 17.4 删除表单

```
DELETE /workflow/form/{formIds}
```

### 17.5 挂载表单到流程

```
POST /workflow/form/addDeployForm
Content-Type: application/json
```

---

## 18. 流程实例模块

> 路径：`/workflow/instance`

### 18.1 激活/挂起实例

```
POST /workflow/instance/updateState?instanceId=xxx&state=1
```

### 18.2 结束流程

```
POST /workflow/instance/stopProcessInstance
Content-Type: application/json
```

### 18.3 获取实例详情

```
GET /workflow/instance/detail?procInsId=xxx&deployId=xxx
```

---

## 19. 流程模型模块

> 路径：`/workflow/model`
> 权限前缀：`workflow:model`

### 19.1 获取模型列表

```
GET /workflow/model/list
```

### 19.2 获取模型历史版本

```
GET /workflow/model/historyList
```

### 19.3 新增模型

```
POST /workflow/model
Content-Type: application/json
```

### 19.4 保存模型

```
POST /workflow/model/save
Content-Type: application/json
```

### 19.5 部署模型

```
POST /workflow/model/deploy?modelId=xxx
```

### 19.6 删除模型

```
DELETE /workflow/model/{modelIds}
```

---

## 20. 流程任务模块

> 路径：`/workflow/process`
> 权限前缀：`workflow:process`

### 20.1 获取可发起流程列表

```
GET /workflow/process/list
```

### 20.2 获取我发起的流程

```
GET /workflow/process/ownList
```

### 20.3 获取待办列表

```
GET /workflow/process/todoList
```

### 20.4 获取待签列表

```
GET /workflow/process/claimList
```

### 20.5 获取已办列表

```
GET /workflow/process/finishedList
```

### 20.6 获取抄送列表

```
GET /workflow/process/copyList
```

### 20.7 启动流程

```
POST /workflow/process/start/{processDefId}
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| variables | Map | ❌ | 流程变量 |
| formId | Long | ❌ | 表单ID |
| dataId | Long | ❌ | 业务数据ID |

### 20.8 删除流程实例

```
DELETE /workflow/process/instance/{instanceIds}
```

---

## 21. AI模块

> 路径：`/ai`

### 21.1 AI文本生成

```
GET /ai/generate?message=你好
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| message | String | ❌ | 消息内容（默认：Tell me a joke） |

**响应：**
```json
{ "generation": "AI生成的文本内容" }
```

---

### 21.2 AI流式生成

```
GET /ai/generateStream?message=讲个故事
```

**响应：** SSE 流式响应

---

## 22. 知识库模块

> 路径：`/wiki`

### 22.1 获取Wiki列表

```
GET /wiki
```

**参数：** `pageNo`、`pageSize`、`keyword`

### 22.2 新增Wiki

```
POST /wiki
Content-Type: application/json
```

**参数：** `title`、`content`、`category`

### 22.3 编辑Wiki

```
PUT /wiki/{id}
Content-Type: application/json
```

### 22.4 删除Wiki

```
DELETE /wiki/{id}
```

### 22.5 批量删除Wiki

```
DELETE /wiki/deleteBatch?ids=1,2,3
```

### 22.6 根据ID查询Wiki

```
GET /wiki/queryById?id=1
```

---

### 22.7 搜索Wiki

```
GET /searcher?q=关键词
```

**响应：**
```json
{ "code": 200, "data": { "results": [], "total": 10 } }
```

---

### 22.8 排重检索

```
GET /searcher/distinct?q=关键词
```

---

### 22.9 热词报告

```
GET /searcher/hotKeywordReport
```

---

### 22.10 热门专题报告

```
GET /searcher/hotTopicReport
```

---

## 23. 定时任务模块

> 路径：`/monitor/job`
> 权限前缀：`monitor:job`

### 23.1 获取任务列表

```
GET /monitor/job/list
```

**参数：** `jobName`、`jobGroup`、`status`

### 23.2 新增任务

```
POST /monitor/job
Content-Type: application/json
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| jobName | String | ✅ | 任务名称 |
| invokeTarget | String | ✅ | 调用目标 |
| cronExpression | String | ✅ | Cron表达式 |
| jobGroup | String | ✅ | 任务组 |
| misfirePolicy | String | ❌ | 错失策略 |
| concurrent | String | ❌ | 是否并发 |

### 23.3 修改任务

```
PUT /monitor/job
Content-Type: application/json
```

### 23.4 删除任务

```
DELETE /monitor/job/{jobIds}
```

### 23.5 立即执行一次

```
PUT /monitor/job/run
Content-Type: application/json
```

**参数：** `jobId`、`jobGroup`

### 23.6 修改任务状态

```
PUT /monitor/job/changeStatus
Content-Type: application/json
```

**参数：** `jobId`、`status`

---

## 24. 调度日志模块

> 路径：`/monitor/jobLog`
> 权限前缀：`monitor:job`

### 24.1 获取日志列表

```
GET /monitor/jobLog/list
```

### 24.2 删除日志

```
DELETE /monitor/jobLog/{jobLogIds}
```

### 24.3 清空日志

```
DELETE /monitor/jobLog/clean
```

---

## 25. 监控模块

### 25.1 获取Redis缓存信息

```
GET /monitor/cache
```

> 权限：`monitor:cache:list`

### 25.2 获取服务器信息

```
GET /monitor/server
```

> 权限：`monitor:server:list`

### 25.3 获取流量图表数据

```
GET /api/echarts/flowLine
```

**响应：** ECharts JSON 配置（近7天流量折线图）

### 25.4 获取在线用户列表

```
GET /monitor/online/list
```

**参数：** `ipaddr`、`userName`

### 25.5 强制退出用户

```
DELETE /monitor/online/{tokenId}
```

---

### 25.6 获取登录日志

```
GET /monitor/logininfor/list
```

**参数：** `ipaddr`、`userName`、`status`、`loginTime`

### 25.7 删除登录日志

```
DELETE /monitor/logininfor/{infoIds}
```

### 25.8 清空登录日志

```
DELETE /monitor/logininfor/clean
```

---

### 25.9 获取操作日志

```
GET /monitor/operlog/list
```

**参数：** `title`、`businessType`、`operatorType`

### 25.10 删除操作日志

```
DELETE /monitor/operlog/{operIds}
```

### 25.11 清空操作日志

```
DELETE /monitor/operlog/clean
```

---

## 26. 流量统计模块

### 26.1 查询当日流量

```
GET /api/flow/findFlow
```

**响应：**
```json
{
  "pvFlowDay": 1000,
  "uvFlowDay": 500,
  "ipFlowDay": 300,
  "ipAllFlow": 9999,
  "flowDate": "2026-04-01"
}
```

### 26.2 上报流量

```
POST /api/flow/upFlow
```

**参数：** `type`（流量类型）

---

## 27. 代码生成模块

> 路径：`/tool/gen`
> 权限前缀：`tool:gen`

### 27.1 获取表列表

```
GET /tool/gen/list
```

### 27.2 获取数据库表列表

```
GET /tool/gen/db/list
```

### 27.3 获取表字段

```
GET /tool/gen/column/{tableId}
```

### 27.4 导入表结构

```
POST /tool/gen/importTable?tables=sys_user,sys_role
```

### 27.5 保存代码配置

```
PUT /tool/gen
Content-Type: application/json
```

### 27.6 删除配置

```
DELETE /tool/gen/{tableIds}
```

### 27.7 预览代码

```
GET /tool/gen/preview/{tableId}
```

### 27.8 下载代码ZIP

```
GET /tool/gen/download/{tableName}
```

### 27.9 批量下载

```
GET /tool/gen/batchGenCode?tables=sys_user,sys_role
```

### 27.10 同步数据库

```
GET /tool/gen/synchDb/{tableName}
```

---

## 28. 第三方登录

> 路径：`/auth`

### 28.1 第三方登录

```
GET /auth/third/{source}
```

**参数：**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| source | String | ✅ | 平台来源（wechat_openid/dingtalk/code） |
| code | String | ✅ | 授权码 |

---

## 29. 通用接口

### 29.1 文件上传

```
POST /common/upload
Content-Type: multipart/form-data
```

**参数：** `file`（File）

**响应：**
```json
{
  "code": 200,
  "fileName": "/upload/xxx.jpg",
  "url": "https://xxx.com/upload/xxx.jpg"
}
```

### 29.2 文件下载

```
GET /common/download?fileName=xxx.jpg
```

### 29.3 资源下载

```
GET /common/download/resource?resource=/profile/avatar/xxx.jpg
```

---

## 30. Swagger文档

> 路径：`/tool/build`

### 30.1 生成Swagger数据

```
GET /tool/build/swagger?packageName=com.kangaroo.admin
```

---

*最后更新: 2026-04-01*
