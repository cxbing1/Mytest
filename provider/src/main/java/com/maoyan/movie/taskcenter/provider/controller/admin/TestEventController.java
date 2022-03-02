package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.biz.support.impl.UserEventAdapter;
import com.maoyan.movie.user.behavior.export.model.UserEventMsg;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author fxf
 * @date 2022/1/11
 */
@RestController
@RequestMapping("/api/test")
public class TestEventController {
	@Autowired
	private UserEventAdapter userEventAdapter;

	@RequestMapping(value = "/submitUserEvent",method = RequestMethod.GET)
	public void submitUserEvent(@RequestBody UserEventMsg userEventMsg) {
		userEventAdapter.process(JSON.toJSONString(userEventMsg));
	}
}
