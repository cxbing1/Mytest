package com.maoyan.movie.taskcenter.provider.mvc.interceptor;

import com.maoyan.inf.thrift.profile.user.UserV1;
import com.maoyan.movie.taskcenter.common.util.WebConsts;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.InvalidTokenException;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.NeedLoginException;
import com.maoyan.movie.taskcenter.service.support.IUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class LoginInterceptor extends HandlerInterceptorAdapter {

    private IUserService userService;

    public LoginInterceptor(IUserService userService) {
        this.userService = userService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = getHeaderValue(request, WebConsts.HEADER_TOKEN);
        String requestMethod = request.getMethod().toUpperCase();
        boolean mustLogin = !requestMethod.equalsIgnoreCase("GET") && !requestMethod.equalsIgnoreCase("HEAD");
        if (mustLogin && StringUtils.isBlank(token)) {
            throw new NeedLoginException();
        }
        if (StringUtils.isNotBlank(token)) {
            UserV1 user = userService.getByToken(StringUtils.trimToEmpty(token));
            if (mustLogin && null == user) {
                throw new InvalidTokenException();
            }
            if (null != user) {
                request.setAttribute(WebConsts.REQUEST_ATTR_USER, user);
            }
        }
        return true;
    }

    private String getHeaderValue(HttpServletRequest request, String headerKey) {
        return StringUtils.trimToEmpty(request.getHeader(headerKey));
    }
}
