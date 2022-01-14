package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.maoyan.movie.taskcenter.biz.support.impl.UserEventAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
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

	@RequestMapping("/submitUserEvent")
	public void submitUserEvent(String message) {
		userEventAdapter.process(message);
	}
}
