package com.maoyan.movie.taskcenter.provider.controller.advice;

import com.maoyan.movie.taskcenter.provider.utils.exceptions.NeedLoginMisException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpServletRequest;

/**
 * Created by yutianyu on 15/4/24.
 */
@ControllerAdvice("com.maoyan.movie.taskcenter.provider.controller.admin")
public class MisInfoAdvice {

    @ModelAttribute("loginMis")
    public String getMis(HttpServletRequest request) {
        String loginMis = (String) request.getSession().getAttribute("loginMis");
        if (StringUtils.isBlank(loginMis)) {
            loginMis = StringUtils.trimToEmpty(request.getParameter("loginMis"));
        }
        String requestMethod = request.getMethod().toUpperCase();
        boolean mustLogin = !"GET".equalsIgnoreCase(requestMethod) && !"HEAD".equalsIgnoreCase(requestMethod);
        if (mustLogin && StringUtils.isBlank(loginMis)) {
            throw new NeedLoginMisException();
        }
        return loginMis;
    }
}
