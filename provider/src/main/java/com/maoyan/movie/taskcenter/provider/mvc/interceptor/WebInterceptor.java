package com.maoyan.movie.taskcenter.provider.mvc.interceptor;

import com.maoyan.movie.taskcenter.common.util.WebConsts;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.BizException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author liyebing created on  15/9/14.
 * @version $Id$
 */
public class WebInterceptor implements HandlerInterceptor {

    private static final String THREAD_TIME_KEY ="traceId";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        String userAgent = StringUtils.trimToEmpty(request.getHeader(WebConsts.USER_AGENT));
        String requestMethod = request.getMethod().toUpperCase();
        boolean isWrite = !"GET".equalsIgnoreCase(requestMethod) && !"HEAD".equalsIgnoreCase(requestMethod);
        if (isWrite && userAgent.contains(WebConsts.USER_AGENT_MTDP_INF_SEC_SCAN)) {
            throw new BizException(401, requestMethod + " method not support " + WebConsts.USER_AGENT_MTDP_INF_SEC_SCAN);
        }

        MDC.put(THREAD_TIME_KEY,System.currentTimeMillis()+"_"+Thread.currentThread().getId());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        MDC.remove(THREAD_TIME_KEY);
        MDC.clear();
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // nothing to do here
    }
}
