namespace java com.maoyan.movie.taskcenter.export.task.services.ITaskCenterRemoteService.thrift
//用户事件状态
enum TUserEventStatusEnum {
  NORMAL = 0, //正常
  CANCEL = 1, //取消
  SPAM = 2 //风控
}
//任务状态
enum TTaskStatusEnum {
  NEW = 0, //新建未上线
  ONLINE = 1, //已上线
  OFFLINE = 2 //已下线
}
//任务的回滚类型
enum TTaskRollbackTypeEnum {
  DISABLE = 0, //禁用
  ROLLBACK_BEFORE_COMPLETED = 1, //任务完成前可回滚
  SINGLE_STEP_TASK_CAN_ROLLBACK = 2 //单步任务回滚
}
//任务周期类型
enum TTaskPeriodTypeEnum {
  NONE = 0, //无固定周期
  DAY = 1, //自然日
  WEEK = 2, //自然周
  MONTH = 3, //自然月
  YEAR = 4, //自然年
  CUSTOM = 5 //自定义
}
//任务条件组合的类型
enum TTaskConditionComposeTypeEnum {
  NON_ORDER = 0, //全部无序
  ORDER = 1, //全部有序
  ANY = 2 //任一
}
//任务条件的类型
enum TTaskConditionTypeEnum {
  EVENT = 0, //事件类
  SUB_TASK = 1 //子任务类
}
//任务条件组合的条件进度类型，用于区分进度的计算类型
enum TConditionProgressTypeEnum {
  COUNTER = 0, //事件累加
  EVENT_OVERWRITE = 1, //事件输入进度值
  CONTINUOUS = 2 //连续
}
//任务条件组合的连续类型，在连续进度类的条件进度中，定义连续的单位
enum TContinuousRecordType {
  DISABLED = 0, //禁用
  MINUTE = 1, //整分钟
  HOUR = 2, //整小时
  DAY = 3, //自然日
  WEEK = 4, //自然周
  MONTH = 5, //自然月
  YEAR = 6 //自然年
}
//任务奖励的类型
enum TTaskRewardTypeEnum {
  UNKNOWN = 0, //未知奖励
  COUPON = 1 //优惠券
}


struct Error {
  1:  i64 code,
  2:  string message,
  3:  string traceInfo
}
//任务处理的结果
struct TUserTaskProcessResult {
  1:  i32 taskId, //任务ID
  2:  i64 taskProgressId, //用户的任务进度的ID，任务可重复完成时，用户会有多个进度ID
  3:  bool taskProgressCompletedNewStatus, //用户事件后的任务完成状态
  4:  bool taskProgressCompletedOldStatus, //用户事件前的任务完成状态
  5:  i64 taskProgressCompletedTime, //任务完成的事件，仅用在本次用户事件完成了任务进度时
  6:  i32 taskConditionId, //用户事件关联的任务条件ID
  7:  bool taskConditionProgressNewFinishedStatus, //用户事件关联的任务条件的新进度完成状态
  8:  bool taskConditionProgressOldFinishedStatus, //用户事件关联的任务条件的旧进度完成状态
  9:  i64 taskConditionProgressNewValue, //用户事件关联的任务条件的新进度值
  10:  i64 taskConditionProgressOldValue, //用户事件关联的任务条件的旧进度值
  11:  i64 taskConditionProgressTargetValue, //用户事件关联的任务条件的目标值
  12:  list<i32> parentTaskIdList //用户事件导致本任务完成时，包含更新了用户进度的父任务信息
}
//添加用户事件的结果
struct TAddUserEventResult {
  1:  list<i32> taskIdList, //用户进度被更新过的任务的ID
  2:  map<i32, TUserTaskProcessResult> userTaskProcessResultMap //用户进度被更新过的所有任务的更新信息，包含间接的父任务，key是任务ID，value是更新后的进度
}

struct TAddUserEventResponse {
  1:  bool success,
  2:  Error error,
  3:  TAddUserEventResult data
}
//用户事件
struct TUserEvent {
  1:  i32 eventId, //任务中心配置的事件ID
  2:  i64 userId, //用户ID
  3:  i32 channelId, //用户渠道号
  4:  string bizId, //业务记录ID
  5:  i64 valueCount, //事件包含的数量，不填则默认1
  6:  i64 timestamp, //事件发生的时间戳
  8:  TUserEventStatusEnum status, //事件状态，0：正常；1：取消；2：风控
  9:  map<string, string> extInfo, //事件类型相关的具体数据，规范为key/value形式，不支持多层嵌套
  10:  i64 eventTime //事件的业务事件，0：与timestamp相同；大于0：与timestamp不同，任务计算以eventTime为准
}

struct TAddUserEventRequest {
  1:  TUserEvent userEvent
}
//事件类型的条件内容
struct TTaskConditionEventDetail {
  1:  i32 eventId //事件ID，与已注册的事件ID匹配
}
//子任务类型的条件内容
struct TTaskConditionSubTaskDetail {
  1:  i32 subTaskId //子任务的任务ID
}
//任务条件
struct TTaskCondition {
  1:  i32 sort, //排序位置
  2:  string title, //条件标题
  3:  string subTitle, //条件副标题
  4:  string imageUrl, //条件图片
  5:  string redirectDesc, //跳转链接描述
  6:  string redirectUrl, //跳转链接
  7:  TTaskConditionTypeEnum type, //条件类型
  8:  TTaskConditionEventDetail eventDetail, //条件类型相关的基类
  9:  TTaskConditionSubTaskDetail subTaskDetail, //条件类型相关的基类
  10:  i32 targetNum //目标数量
}
//条件组合容器
struct TTaskConditionComposer {
  1:  TTaskConditionComposeTypeEnum composeType, //组合类型
  2:  list<TTaskCondition> taskConditionList, //条件列表，组合形式由composeType确定
  3:  TConditionProgressTypeEnum progressType, //进度类型
  4:  TContinuousRecordType continuousRecordType //连续进度的连续类型，仅用于progressType=CONTINUOUS
}
//任务奖励-优惠券
struct TTaskRewardCouponDetail {
  1:  i32 couponProjectId, //优惠券方案ID
  2:  i32 riskCouponProjectId //风控优惠券方案ID，用于发放优惠券被风控时替代方案ID，可选
}
//任务奖励
struct TTaskReward {
  1:  string title, //奖励标题
  2:  string subTitle, //奖励副标题
  3:  string imageUrl, //图片链接
  4:  string redirectDesc, //跳转文案
  5:  string redirectUrl, //跳转链接
  6:  TTaskRewardTypeEnum type, //类型
  7:  TTaskRewardCouponDetail couponDetail //优惠券奖励的内容
}
//任务标签
struct TTaskTag {
  1:  i32 tagId, //标签ID
  2:  string tagKey //标签副键
}
//任务，包含任务的主要信息
struct TTask {
  1:  i32 id, //任务ID
  2:  string name, //任务名称
  3:  TTaskStatusEnum onlineStatus, //上线运营状态
  4:  i64 startTime, //任务开始时间
  5:  i64 endTime, //任务结束时间
  6:  bool autoStart, //用户是否自动领取，false：用户需要手动领取，true：用户无需手动领取
  7:  TTaskRollbackTypeEnum rollbackType, //用户进度的回滚类型
  8:  string title, //标题
  9:  string subTitle, //副标题
  10:  string imageUrl, //图片链接
  11:  string redirectDesc, //跳转文案
  12:  string redirectUrl, //跳转链接
  13:  TTaskPeriodTypeEnum repeatablePeriodType, //重复完成周期类型
  14:  i64 repeatablePeriod, //自定义重复周期长度，毫秒，仅repeatablePeriodType=CUSTOM
  15:  i32 repeatableCountInPeriod, //单周期内可重复完成的次数
  16:  i32 repeatableTotalCount, //可重复完成的总次数，0：不限制，正数：限制所有周期的次数总和上限
  17:  TTaskConditionComposer conditionComposer, //条件的组合器
  18:  list<TTaskReward> rewardList, //奖励配置列表
  19:  list<TTaskTag> taskTagList, //标签列表
  20:  list<string> adminMisList, //管理员mis列表
  21:  i64 created, //创建时间
  22:  i64 updated, //更新时间
  23:  string customParam //业务自定义参数
}

struct TGetTaskResponse {
  1:  bool success,
  2:  Error error,
  3:  TTask data
}

struct TGetTaskRequest {
  1:  i32 taskId
}

struct TGetTaskByTagsResponse {
  1:  bool success,
  2:  Error error,
  3:  list<TTask> data
}

struct TGetTaskByTagsRequest {
  1:  i32 tagId, //标签ID；必传，大于0
  2:  string tagKey //标签key；可选，null不匹配，非null匹配
}

struct TGetTaskListResponse {
  1:  bool success,
  2:  Error error,
  3:  list<TTask> data
}

struct TGetTaskListRequest {
  1:  list<i32> taskIdList
}
//用户的任务条件的每个事件记录的key
struct TUserTaskConditionProgressRecordKey {
  1:  i32 bizType, //在条件进度中生效的事件的业务类型
  2:  string bizId //在条件进度中生效的事件的业务方ID
}
//用户的任务条件的每个事件记录
struct TUserTaskConditionProgressRecord {
  1:  string bizId, //在条件进度中生效的事件的业务方ID
  2:  i64 count, //事件中生效的进度数
  3:  i32 bizType //在条件进度中生效的事件的业务类型
}
//用户的任务条件的进度
struct TUserTaskConditionProgress {
  1:  i64 taskConditionProgressId, //条件进度的ID
  2:  i32 taskConditionId, //任务条件ID
  3:  i64 currentValue, //当前进度值
  4:  i64 targetValue, //进度的目标值
  5:  bool finished, //是否已完成
  6:  i64 finishedTime, //完成时间
  7:  map<TUserTaskConditionProgressRecordKey, TUserTaskConditionProgressRecord> relatedBizRecordMap //进度中生效的事件记录
}
//用户的任务进度
struct TUserTaskProgress {
  1:  i64 taskProgressId, //用户一次任务进度的ID
  2:  i64 createdTime, //进度的开始时间
  3:  map<i32, TUserTaskConditionProgress> conditionProgressMap, //条件的进度，key是任务条件ID，value是具体进度
  4:  bool finished, //是否已完成
  5:  i64 finishedTime //进度完成的时间，仅用于finished等于true时
}

struct TGetUserTaskProgressResponse {
  1:  bool success,
  2:  Error error,
  3:  list<TUserTaskProgress> data
}

struct TGetUserTaskProgressRequest {
  1:  i32 taskId, //任务ID
  2:  i64 userId, //用户ID
  3:  i32 channelId, //用户的渠道ID
  4:  i64 progressAtTime //进度对应的时间(毫秒); 0：查询服务器的当前时间 大于0：仅查询对应时间的进度
}

struct TGetUserTaskProgressListResponse {
  1:  bool success,
  2:  Error error,
  3:  map<i32, list<TUserTaskProgress>> data
}

struct TGetUserTaskProgressListRequest {
  1:  list<i32> taskIdList,
  2:  i64 userId,
  3:  i32 channelId,
  4:  i64 progressAtTime
}
//用户领取任务的结果
struct TStartUserTaskProgressResponse {
  1:  bool success,
  2:  Error error,
  3:  TUserTaskProgress data //用户领取任务后的新进度信息
}
//用户领取任务的请求
struct TStartUserTaskProgressRequest {
  1:  i32 taskId, //任务ID
  2:  i64 userId, //用户ID
  3:  i32 channelId //用户的渠道ID
}

//任务中心服务
service ITaskCenterRemoteService {
	//同步上报事件并取得相关任务的处理结果
  TAddUserEventResponse addUserEvent(1: TAddUserEventRequest arg0),		        	
	//获取任务信息
  TGetTaskResponse getTask(1: TGetTaskRequest arg0),		        	
	//通过标签查找任务信息
  TGetTaskByTagsResponse getTaskByTags(1: TGetTaskByTagsRequest arg0),		        	
	//批量获取任务信息
  TGetTaskListResponse getTaskList(1: TGetTaskListRequest arg0),		        	
	//获取用户的任务进度
  TGetUserTaskProgressResponse getUserTaskProgress(1: TGetUserTaskProgressRequest arg0),		        	
	//批量获取用户的任务进度
  TGetUserTaskProgressListResponse getUserTaskProgressList(1: TGetUserTaskProgressListRequest arg0),		        	
	//用户领取任务，开启进度
  TStartUserTaskProgressResponse startUserTaskProgress(1: TStartUserTaskProgressRequest arg0)		        	
}
