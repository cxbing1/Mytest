package com.maoyan.movie.taskcenter.service.support.impl;

import com.maoyan.movie.taskcenter.domain.support.enums.AbtestHitEnum;
import com.maoyan.movie.taskcenter.service.support.IAbtestService;
import com.maoyan.service.movie.abtest.export.model.TOlapeExperiment;
import com.maoyan.service.movie.abtest.export.param.TCalOlapeRequest;
import com.maoyan.service.movie.abtest.export.param.TExpsResponse;
import com.maoyan.service.movie.abtest.export.service.OlapeExperimentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

import static com.alibaba.fastjson.JSON.toJSONString;

/**
 * @author ouyangle
 * @date 2022-05-31T16:24:05
 **/
@Slf4j
@Service("abtestService")
public class AbtestServiceImpl implements IAbtestService {

    @Resource
    private OlapeExperimentService olapeExperimentService;

    @Override
    public AbtestHitEnum getSingleAbtestHitResult(long olapeId, long experimentId, String filteredId, int cityId) {
        if (olapeId <= 0 || experimentId <= 0 || StringUtils.isBlank(filteredId)) {
            return AbtestHitEnum.OLD;
        }

        List<TOlapeExperiment> experiments = getAbtestExperiments(olapeId, filteredId, cityId);
        if (CollectionUtils.isNotEmpty(experiments)) {
            for (TOlapeExperiment experiment : experiments) {
                if (experiment.getId() == experimentId) {
                    return AbtestHitEnum.NEW;
                }
            }
        }
        return AbtestHitEnum.OLD;
    }

    private List<TOlapeExperiment> getAbtestExperiments(long olapeId, String filteredId, int cityId) {
        TCalOlapeRequest calOlapeRequest = new TCalOlapeRequest();
        calOlapeRequest.setFilteredId(filteredId);
        calOlapeRequest.setOlapeId(olapeId);
        calOlapeRequest.setCityId(cityId);
        List<TOlapeExperiment> tOlapeExperiments = Lists.newArrayList();
        try {
            TExpsResponse response = olapeExperimentService.calExpsByOlape(calOlapeRequest);
            if (response == null) {
                return tOlapeExperiments;
            }
            if (!response.isSuccess()) {
                log.error("abtest OlapeExperimentService.calExpsByOlape failed, request:{}, response:{}", toJSONString(calOlapeRequest), toJSONString(response));
                return tOlapeExperiments;
            }
            tOlapeExperiments = Optional.of(response)
                    .map(TExpsResponse::getData)
                    .orElse(Lists.newArrayList());
        } catch (TException e) {
            log.error("abtest OlapeExperimentService.calExpsByOlape error, request:{}, error:", toJSONString(calOlapeRequest), e);
        }
        return tOlapeExperiments;
    }
}
