package com.maoyan.movie.taskcenter.provider.mvc.argresolvers;

import com.maoyan.movie.taskcenter.common.util.UtmParam;
import com.maoyan.movie.taskcenter.provider.mvc.annotation.Utm;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import javax.servlet.http.HttpServletRequest;

/**
 * Created by zhenghao on 2018/2/6.
 */
public class UtmArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter methodParameter) {
        return methodParameter.hasParameterAnnotation(Utm.class);
    }

    @Override
    public Object resolveArgument(MethodParameter methodParameter, ModelAndViewContainer modelAndViewContainer, NativeWebRequest nativeWebRequest, WebDataBinderFactory webDataBinderFactory) throws Exception {
        HttpServletRequest inputMessage = nativeWebRequest.getNativeRequest(HttpServletRequest.class);
        if (inputMessage != null) {
            return new UtmParam(inputMessage);
        }
        return new UtmParam();
    }
}
