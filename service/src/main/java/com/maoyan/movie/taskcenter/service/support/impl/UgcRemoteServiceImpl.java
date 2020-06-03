package com.maoyan.movie.taskcenter.service.support.impl;

import com.maoyan.movie.taskcenter.service.support.IUgcRemoteService;
import com.maoyan.review.core.thrift.enums.GroupEnum;
import com.maoyan.review.core.thrift.enums.UgcStatusEnum;
import com.maoyan.review.core.thrift.enums.UgcTypeEnum;
import com.maoyan.review.core.thrift.model.TUgc;
import com.maoyan.review.core.thrift.model.TUgcBaseParam;
import com.maoyan.review.core.thrift.model.TUgcPagingResult;
import com.maoyan.review.core.thrift.model.TUgcSubjectSearchParam;
import com.maoyan.review.core.thrift.service.TUgcService;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author wuwenliang
 * @Date 2019/7/9 下午5:25
 * @Email wuwenliang02@maoyan.com
 */
@Service
public class UgcRemoteServiceImpl implements IUgcRemoteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UgcRemoteServiceImpl.class);

    @Resource
    private TUgcService ugcThriftService;

    @Override
    public TUgc get(UgcTypeEnum type, long gid) {
        try {
            TUgcBaseParam tUgcBaseParam = new TUgcBaseParam();
            tUgcBaseParam.setGid(gid);
            tUgcBaseParam.setType(type);
            return ugcThriftService.getUgc(tUgcBaseParam);
        } catch (Exception e) {
            LOGGER.error("UgcRemoteServiceImpl.get exception, id: {}", gid, e);
        }
        return null;
    }

    @Override
    public List<TUgc> getUgcs(Long subjectId, int ugcType, UgcStatusEnum ugcStatusEnum, String untillTime, int offset, int limit) {
        try {
            TUgcSubjectSearchParam tUgcSubjectSearchParam = new TUgcSubjectSearchParam();
            tUgcSubjectSearchParam.setSubjectId(subjectId);
            tUgcSubjectSearchParam.setGroup(GroupEnum.MAOYAN);
            tUgcSubjectSearchParam.setType(UgcTypeEnum.getByValue(ugcType));
            tUgcSubjectSearchParam.setOffset(offset);
            tUgcSubjectSearchParam.setLimit(limit);
            tUgcSubjectSearchParam.setUntillTime(untillTime);
            TUgcPagingResult ugcs = ugcThriftService.getUgcsBySubjectWithStatus(tUgcSubjectSearchParam, ugcStatusEnum);
            return ugcs.getUgcs();
        } catch (Exception e) {
            LOGGER.error("UgcRemoteServiceImpl.getUgcsBySubject exception, subjectId: {}", subjectId, e);
        }
        return Collections.emptyList();
    }
}
