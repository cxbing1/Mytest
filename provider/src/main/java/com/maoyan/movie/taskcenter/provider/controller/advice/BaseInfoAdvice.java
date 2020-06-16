package com.maoyan.movie.taskcenter.provider.controller.advice;


import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpServletRequest;

/**
 * 如果未来接入C端，会需要这些
 */
//@ControllerAdvice("com.maoyan.movie.taskcenter.provider.controller.api")
public class BaseInfoAdvice {

//    @ModelAttribute("user")
//    public User getUser(HttpServletRequest request) {
//        return (User) request.getAttribute("user");
//    }
//
//    @ModelAttribute("city")
//    public City getCity(HttpServletRequest request) {
//        return (City) request.getAttribute("city");
//    }
//
//    @ModelAttribute("requestInfo")
//    public RequestInfo getRequestInfo(HttpServletRequest request) {
//        return (RequestInfo) request.getAttribute(WebConsts.REQUEST_ATTR_REQUEST_INFO);
//    }
//
//    @ModelAttribute("utmParam")
//    public UtmParam getUtmParam (HttpServletRequest request) {
//        return  new UtmParam(request);
//    }
}
