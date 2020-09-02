package com.maoyan.movie.monitor.store.httpagent;

import com.maoyan.movie.monitor.LOG;
import com.maoyan.movie.monitor.collector.IMonitorCollector;
import com.maoyan.movie.monitor.config.MonitorConfig;
import com.maoyan.movie.monitor.store.MonitorStore;
import javafx.util.Pair;

import java.util.Map;

/**
 * 上报给本地agent，使用http协议
 */
public class HttpAgentStore implements MonitorStore {

	private final MonitorConfig config;
	private HttpAgentSender sender;

	public HttpAgentStore(MonitorConfig config) {
		this.config = config;
	}

	@Override
	public void start() {
		sender = new HttpAgentSender(config);
		sender.start();
		LOG.info("HttpAgentSender start.");
	}

	@Override
	public void stop() {
		if (null != sender) {
			sender.stop();
		}
		LOG.info("HttpAgentSender stop.");
	}

	@Override
	public void store(IMonitorCollector collector, Map<String, Map<String, Number>> map,
					  long mills) {
		for (Map.Entry<String, Map<String, Number>> entry : map.entrySet()) {
			// sender内部会完成批量发送，这里拆开只是为了代码方便
			for (Map.Entry<String, Number> tagValue : entry.getValue().entrySet()) {
				sender.asyncSend(entry.getKey(), tagValue.getValue().toString(), tagValue.getKey(), mills);
			}
		}
	}

	@Override
	public void store(IMonitorCollector collector, String key, Number num, String tags,
					  long mills) {
		sender.asyncSend(key, num.toString(), tags, mills);
	}

	@Override
	public void store(IMonitorCollector collector, String key, String value, String tags,
					  long mills) {
		sender.asyncSend(key, value, tags, mills);
	}

}
