namespace java com.maoyan.movie.taskcenter.export.notice.services.ITaskNoticeRemoteService.thrift
//用户的任务进度状态
enum TUserTaskProgressStatusEnum {
  NOT_START = 0, //未领取
  WORKING = 1, //进行中
  COMPLETED = 2, //已完成
  ROLLBACK_CANCELLED = 3, //已回滚-被取消
  ROLLBACK_SPAM = 4 //已回滚-被风控
}

//通知用户完成任务的请求
struct TNotifyUserTaskCompletedRequest {
  1:  i64 userId, //用户ID
  2:  i32 channelId, //渠道ID，最近一次用户事件的渠道
  3:  i32 taskId, //任务ID
  4:  i64 progressId, //进度ID
  5:  TUserTaskProgressStatusEnum status, //进度状态
  6:  i64 timestamp, //进度更新时间
  7:  map<string, string> customParams //通知的附加参数
}

//任务通知服务
service ITaskNoticeRemoteService {
	//通知用户完成了任务
  void notifyUserTaskCompleted(1: TNotifyUserTaskCompletedRequest arg0)		        	
}
