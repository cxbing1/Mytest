package com.maoyan.movie.monitor;

import com.maoyan.movie.monitor.collector.IMonitorCollector;
import com.maoyan.movie.monitor.config.MonitorConfig;
import com.maoyan.movie.monitor.store.MonitorStore;
import com.maoyan.movie.monitor.store.StoreProxy;
import com.maoyan.movie.monitor.store.httpagent.HttpAgentStore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * monitor运行的agent，完成读取config，设置timer，运行collector等任务
 */
public final class MonitorAgent {

	private volatile boolean s_init = false;

	private Map<String, Object> propertiesMap = new HashMap<String, Object>();

	private final MonitorConfig config;

	private ScheduledExecutorService scheduledExecutorService;

	private IMonitorCollector[] collectors;

	private MonitorStore[] stores;

	public MonitorAgent(MonitorConfig config) {
		this.config = config;
	}

	@SuppressWarnings("unchecked")
	private IMonitorCollector[] findCollector() {
		Map<String, IMonitorCollector> monitorCollectorMap = new HashMap<String, IMonitorCollector>();
		String[] ary = config.getCollector().split(MonitorConfig.MULTI_PROPS_SEPERATOR);
		for (String str : ary) {
			IMonitorCollector collector = null;
			for (CollectorEnum each : CollectorEnum.values()) {
				if (each.name().equals(str)) {
					try {
						collector = each.clazz.newInstance();
					} catch (Exception e) {
						LOG.error("unknown collector:" + str + "[" + each.clazz.getCanonicalName() + "]", e);
					}
					break;
				}
			}
			if (null == collector) {// 尝试理解为classname
				try {
					Class<IMonitorCollector> clazz = (Class<IMonitorCollector>) Class.forName(str);
					collector = clazz.newInstance();
				} catch (Exception e) {
					LOG.error("unknown collector:" + str, e);
				}
			}
			if (null != collector) {
				monitorCollectorMap.put(str, collector);
			}
		}

		// 默认启动一些Collector，减少升级成本和配置项
		for (CollectorEnum autoCollectorEnum : CollectorEnum.getAutoStartCollectorEnum()) {
			if (!monitorCollectorMap.containsKey(autoCollectorEnum.name())) {
				try {
					monitorCollectorMap.put(autoCollectorEnum.name(), autoCollectorEnum.clazz.newInstance());
				} catch (InstantiationException | IllegalAccessException e) {
					LOG.error("CollectorEnum newInstance error" + autoCollectorEnum.name() + " " + autoCollectorEnum.clazz,
					      e);
				}
			}
		}

		return monitorCollectorMap.values().toArray(new IMonitorCollector[] {});
	}

	@SuppressWarnings("unchecked")
	private MonitorStore[] findStorage() {
		List<MonitorStore> list = new ArrayList<MonitorStore>();
		MonitorStore defaultStore = new HttpAgentStore(config);// 无论何种配置都默认有一个本地agent收集
		list.add(defaultStore);

		// 如果store为空,直接返回
		if (config.getStore().trim().equals(""))
			return list.toArray(new MonitorStore[] {});
		String[] ary = config.getStore().split(MonitorConfig.MULTI_PROPS_SEPERATOR);

		for (String str : ary) {
			MonitorStore store = null;
			for (StoreEnum each : StoreEnum.values()) {
				if (each.name().equals(str)) {
					try {
						store = each.clazz.newInstance();
					} catch (Exception e) {
						LOG.error("unknown store:" + str + "[" + each.clazz.getCanonicalName() + "]", e);
					}
					break;
				}
			}
			if (null == store) {
				// 尝试理解为classname
				try {
					Class<MonitorStore> clazz = (Class<MonitorStore>) Class.forName(str);
					store = clazz.newInstance();
				} catch (Exception e) {
					LOG.error("unknown store:" + str, e);
				}
			}
			if (null != store) {
				list.add(store);
			}
		}
		return list.toArray(new MonitorStore[] {});
	}

	public void start(Monitor monitor) {
		if (!s_init) {
			synchronized (this) {
				if (!s_init) {
					startAgent(monitor);
					s_init = true;
				}
			}
		}
	}

	private void startAgent(Monitor monitor) {
		if (config.isDisabled()) {
			return;
		}

		LOG.info("MonitorAgent start.config:[" + config + "]");

		scheduledExecutorService = Executors.newScheduledThreadPool(1, new ThreadFactory() {
			private final AtomicInteger threadNumber = new AtomicInteger(1);

			@Override
			public Thread newThread(Runnable r) {
				Thread t = new Thread(r, "monitor-scheduled-" + threadNumber.getAndIncrement());
				if (t.isDaemon())
					t.setDaemon(false);
				if (t.getPriority() != Thread.NORM_PRIORITY)
					t.setPriority(Thread.NORM_PRIORITY);
				return t;
			}
		});
		collectors = findCollector();
		stores = findStorage();

		final StoreProxy storeProxy = new StoreProxy();
		for (MonitorStore store : stores) {
			store.start();
			storeProxy.addStorage(store);
		}

		for (IMonitorCollector each : collectors) {
			each.setMonitor(monitor);
			each.start();
		}

		scheduledExecutorService.scheduleAtFixedRate(new Runnable() {
			@Override
			public void run() {
				for (IMonitorCollector each : collectors) {
					try {
						each.doCollect(storeProxy);
					} catch (Exception e) { // 此处必须加try/catch，否则出现异常会让线程中止
						LOG.error("", e);
					}
				}
			}
		}, 0, config.getCollectorInterval(), TimeUnit.SECONDS);
	}

	public void stop() {
		if (null != scheduledExecutorService) {
			scheduledExecutorService.shutdownNow();
		}
		if (null != collectors) {
			for (IMonitorCollector each : collectors) {
				each.stop();
			}
		}
		if (null != stores) {
			for (MonitorStore store : stores) {
				store.stop();
			}
		}
	}

	public void setProperties(String key, Object value) {
		this.propertiesMap.put(key, value);
	}

	public Object getProperties(String key) {
		if (!this.propertiesMap.containsKey(key)) {
			return null;
		}
		return this.propertiesMap.get(key);
	}

	public boolean isPropertiesSet(String key) {
		return this.propertiesMap.containsKey(key);
	}

	public MonitorConfig getConfig() {
		return config;
	}
}
