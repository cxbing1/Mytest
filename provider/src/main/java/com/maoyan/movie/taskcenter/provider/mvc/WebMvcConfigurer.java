package com.maoyan.movie.taskcenter.provider.mvc;

import com.alibaba.fastjson.serializer.SerializerFeature;
import com.maoyan.movie.taskcenter.provider.mvc.argresolvers.UserArgumentResolver;
import com.maoyan.movie.taskcenter.provider.mvc.argresolvers.UtmArgumentResolver;
import com.maoyan.movie.taskcenter.provider.mvc.converter.FastJsonHttpMessageConverter;
import com.maoyan.movie.taskcenter.provider.mvc.interceptor.LoginInterceptor;
import com.maoyan.movie.taskcenter.provider.mvc.interceptor.WebInterceptor;
import com.maoyan.movie.taskcenter.service.support.IUserService;
import com.meituan.mtrace.http.TraceMethodInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.List;

@Configuration
public class WebMvcConfigurer extends WebMvcConfigurerAdapter {

    @Autowired
    private IUserService userService;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(new WebInterceptor()).addPathPatterns("/**");

        registry.addInterceptor(new LoginInterceptor(userService))
                .addPathPatterns("/api/taskcenter/**")
                .excludePathPatterns("/api/taskcenter/admin/**");

        // 暂时不接入spammer check
//        registry.addInterceptor(new SpammerCheckInterceptor(spammerService))
//                .addPathPatterns("/api/taskcenter/**")
//                .excludePathPatterns("/api/taskcenter/admin/**");
//
        TraceMethodInterceptor tmi = new TraceMethodInterceptor();
        registry.addInterceptor(tmi)
                .addPathPatterns("/api/taskcenter/**")
                .excludePathPatterns("/api/admin/taskcenter/**");

        super.addInterceptors(registry);
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        argumentResolvers.add(new UtmArgumentResolver());
        argumentResolvers.add(new UserArgumentResolver(userService));
    }

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        super.configureMessageConverters(converters);
        FastJsonHttpMessageConverter fastConverter = new FastJsonHttpMessageConverter();
        fastConverter.setFeatures(SerializerFeature.DisableCircularReferenceDetect);
        converters.add(fastConverter);
    }
}
