package com.maoyan.movie.taskcenter.service.support;

import com.maoyan.review.core.thrift.enums.UgcStatusEnum;
import com.maoyan.review.core.thrift.enums.UgcTypeEnum;
import com.maoyan.review.core.thrift.model.TUgc;
import java.util.List;

/**
 * @Author wuwenliang
 * @Date 2019/7/9 下午5:24
 * @Email wuwenliang02@maoyan.com
 */
public interface IUgcRemoteService {
    TUgc get(UgcTypeEnum type, long id);

    List<TUgc> getUgcs(Long subjectId, int ugcType, UgcStatusEnum ugcStatusEnum, String untillTime, int offset, int limit);
}
