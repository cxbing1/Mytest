package com.maoyan.movie.taskcenter.provider.mvc.argresolvers;

import com.maoyan.inf.thrift.profile.user.UserV1;
import com.maoyan.movie.taskcenter.common.util.WebConsts;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.BizException;
import com.maoyan.movie.taskcenter.service.support.IUserService;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.jetty.http.HttpStatus;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;

/**
 * Created by zhenghao on 2018/7/19.
 */
public class UserArgumentResolver implements HandlerMethodArgumentResolver {

    private IUserService userService;

    @Override
    public boolean supportsParameter(MethodParameter methodParameter) {
        return methodParameter.hasParameterAnnotation(com.maoyan.movie.taskcenter.provider.mvc.annotation.User.class);
    }

    @Override
    public Object resolveArgument(MethodParameter methodParameter, ModelAndViewContainer modelAndViewContainer,
                                  NativeWebRequest nativeWebRequest, WebDataBinderFactory webDataBinderFactory) throws Exception {
        HttpServletRequest inputMessage = nativeWebRequest.getNativeRequest(HttpServletRequest.class);
        RequestMapping requestMapping = methodParameter.getMethodAnnotation(RequestMapping.class);
        RequestMethod[] methods = requestMapping.method();
        boolean isNeedToken = isNeedTokenMethod(methods);
        UserV1 user = null;
        if (inputMessage != null) {
            Object userObj = inputMessage.getAttribute(WebConsts.REQUEST_ATTR_USER);
            if (userObj instanceof UserV1) {
                user = (UserV1)userObj;
            }
            if (user == null) {
                String token = "";
                if (StringUtils.isNotBlank(inputMessage.getHeader("token"))) {
                    token = inputMessage.getHeader("token");
                } else {
                    token = inputMessage.getParameter("token");
                }
                if (StringUtils.isNotBlank(token)) {
                    user = userService.getByToken(token);
                }
            }

        }
        if (user == null && isNeedToken) {
            throw new BizException(HttpStatus.FORBIDDEN_403, "未登录用户不能访问");
        }
        return user;
    }

    public UserArgumentResolver(IUserService userService) {
        this.userService = userService;
    }

    public boolean isNeedTokenMethod(RequestMethod[] methods) {
        if (methods != null && methods.length > 0) {
            long count = Arrays.stream(methods).filter(method -> (method == RequestMethod.POST || method == RequestMethod.PUT || method == RequestMethod.DELETE)).count();
            return count > 0;
        }
        return false;
    }
}
