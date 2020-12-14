package com.maoyan.movie.monitor.config;

import com.maoyan.movie.monitor.LOG;
import com.maoyan.movie.monitor.util.Utils;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * monitor config
 */
public class MonitorConfig {

	public static final Logger LOGGER = LoggerFactory.getLogger(MonitorConfig.class);

	public static final String DFT_CONFIG_FILE_NAME = "monitor.properties";

	public static final String MULTI_PROPS_SEPERATOR = ",";// 分隔符

	public static MonitorConfig loadFromFile(String filename) {
		if (Utils.isBlank(filename)) {
			filename = DFT_CONFIG_FILE_NAME;
		}
		Properties props = new Properties();
		InputStream is = MonitorConfig.class.getClassLoader().getResourceAsStream(filename);
		if (is == null) {
			is = MonitorConfig.class.getClassLoader().getResourceAsStream("monitor-dft.properties");
		}
		try {
			props.load(is);
		} catch (IOException e) {
			throw new RuntimeException("MonitorConfig failed to read " + filename, e);
		} finally {
			if (is != null) {
				try {
					is.close();
				} catch (IOException e) {
					LOGGER.error("close MonitorConfig InputStream failed", e);
				}
			}
		}
		MonitorConfig config = new MonitorConfig(props);
		return config;
	}

	private boolean disabled;

	private String store;//

	private int maxItemHold;

	private String watchFilePaths;

	private int collectorInterval;

	private String collector;

	// ---------- 新的上报需要的参数------------//
	private String endpoint;

	private String tag;

	private int step;

	private String url;

	public MonitorConfig(Properties props) {
		disabled = Boolean.parseBoolean(props.getProperty("disabled", "false"));
		if (disabled) {
			return;
		}

		collector = props.getProperty("collector", "appdata");
		collectorInterval = Integer.parseInt(props.getProperty("collector.interval", "60"));

		store = props.getProperty("store", "mem,log");
		maxItemHold = Integer.parseInt(props.getProperty("max-item-hold", "8192"));

		watchFilePaths = props.getProperty("watchfile.path");
		endpoint = props.getProperty("falcon.endpoint", getLocalHostName());
		tag = props.getProperty("http.agent.tag", "");
		step = Integer.parseInt(props.getProperty("http.agent.step", "60"));
		url = props.getProperty("http.agent.url", "http://127.0.0.1:1988/v1/push");
	}

	public boolean isDisabled() {
		return disabled;
	}

	public String getWatchFilePaths() {
		return watchFilePaths;
	}

	public int getCollectorInterval() {
		return collectorInterval;
	}

	public String getCollector() {
		return collector;
	}

	public void setDisabled(boolean disabled) {

		this.disabled = disabled;
	}

	public String getStore() {
		return store;
	}

	public void setStore(String store) {
		this.store = store;
	}

	public void setWatchFilePaths(String watchFilePaths) {
		this.watchFilePaths = watchFilePaths;
	}

	public void setCollectorInterval(int collectorInterval) {
		this.collectorInterval = collectorInterval;
	}

	public void setCollector(String collector) {
		this.collector = collector;
	}

	private String getLocalHostName() {
		String localhostname = "unknown";
		try {
			localhostname = InetAddress.getLocalHost().getHostName();

			if (!Utils.isBlank(localhostname)
			      && (localhostname.contains(".sankuai.com") || localhostname.contains(".office.mos"))) {
				localhostname = localhostname.substring(0, localhostname.indexOf("."));
			}
		} catch (final UnknownHostException ex) {
			LOG.error("monitor http agent unknown local host name,use 'unknown'.", ex);
			localhostname = "unknown";
		}
		return localhostname;
	}

	public String getEndpoint() {
		return endpoint;
	}

	public String getTag() {
		return tag;
	}

	public int getStep() {
		return step;
	}

	public String getUrl() {
		return url;
	}

	public int getMaxItemHold() {
		return maxItemHold;
	}

	public void setMaxItemHold(int maxItemHold) {
		this.maxItemHold = maxItemHold;
	}

	@Override
	public String toString() {
		return "MonitorConfig [disabled=" + disabled + ", store=" + store + ", maxItemHold=" + maxItemHold
		      + ", watchFilePaths=" + watchFilePaths
		      + ", collectorInterval=" + collectorInterval + ", collector=" + collector + ", tag=" + tag + ", step="
		      + step + ", url=" + url + "]";
	}

}
