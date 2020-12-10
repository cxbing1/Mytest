package com.maoyan.movie.monitor;

import com.maoyan.movie.monitor.config.MonitorConfig;
import com.maoyan.movie.monitor.util.Utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 持有用户写入的数据，做简单的统计
 */
public class Monitor {

	private static final String emptyString = "";
	private static final int MAX_TAG_VALUE_LENGTH = 200;

	private ConcurrentHashMap<String, Item> map = new ConcurrentHashMap<String, Item>();

	public MonitorAgent agent = null;

	private boolean enable = true;

	public Monitor(MonitorConfig config) {
		MonitorAgent agent = new MonitorAgent(config);
		this.agent = agent;

		MonitorConfig cfg = agent.getConfig();
		if (cfg.isDisabled()) {
			enable = false;
		} else if (!cfg.getCollector().contains(CollectorEnum.appdata.name())) {
			enable = false;
		}
	}

	public void start() {
		this.agent.start(this);
	}

	public void stop() {
		this.agent.stop();
	}

	private boolean isEnabled() {
		return enable;
	}

	public Map<String, Item> getAndReset() {
		Map<String, Item> cloned = map;
		synchronized (Monitor.class) {
			map = new ConcurrentHashMap<String, Item>();
			for (Map.Entry<String, Item> entry : cloned.entrySet()) {
				Item item = new Item();
				item.key = entry.getKey();
				map.put(item.key, item);
			}
		}
		return cloned;
	}

	public Map<String, Item> get() {
		return Collections.unmodifiableMap(map);
	}

	private TagItem makeSureExist(String key, Map<String, String> tags) {
		Item item = map.get(key);
		if (null == item) {
			synchronized (Monitor.class) {
				item = map.get(key);// 一定要赋值item，不然可能出现map数据重置造成item取不到
				if (null == item) {
					item = new Item();
					item.key = key;
					map.put(item.key, item);
				}
			}
		}
		String tagKey = buildTagKey(tags);
		TagItem tagItem = item.getTagItemMap().get(tagKey);
		if (null == tagItem) {
			synchronized (item) {
				tagItem = item.getTagItemMap().get(tagKey);
				if (null == tagItem) {
					tagItem = new TagItem();
					tagItem.tagKey = tagKey;
					item.getTagItemMap().put(tagItem.tagKey, tagItem);
				}
			}
		}
		return tagItem;
	}

	private String buildTagKey(Map<String, String> tags) {
		if (tags == null || tags.size() == 0) {
			return emptyString;
		} else {
			StringBuilder sb = new StringBuilder();
			boolean first = true;

			if (tags.size() == 1) {
				// 优化大部分仅1个tag情况下的排序开销
				for (Map.Entry<String, String> tag : tags.entrySet()) {
					String value = tag.getValue();
					if (value != null && value.length() > MAX_TAG_VALUE_LENGTH) {
						value = value.substring(0, MAX_TAG_VALUE_LENGTH);
					}
					sb.append(tag.getKey()).append('=').append(value);
					break;
				}
			} else {
				List<Map.Entry<String, String>> orderedTags = new ArrayList<>(tags.entrySet());
				for (Map.Entry<String, String> tag : orderedTags) {
					if (!first) {
						sb.append(',');
					} else {
						first = false;
					}
					String value = tag.getValue();

					if (value != null && value.length() > MAX_TAG_VALUE_LENGTH) {
						value = value.substring(0, MAX_TAG_VALUE_LENGTH);
					}

					sb.append(tag.getKey()).append('=').append(value);
				}
			}
			return sb.toString();
		}
	}

	public void setCount(String key, Integer value) {
		setCount(key, Utils.EMPTY_TAGS, value);
	}

	public void setCount(String key, Map<String, String> tags, Integer value) {
		if (!enable) {
			return;
		}
		TagItem item = makeSureExist(key, tags);
		item.count.set(value);
	}

	public void add(String key) {
		add(key, Utils.EMPTY_TAGS);
	}

	public void add(String key, Map<String, String> tags) {
		if (!enable) {
			return;
		}
		makeSureExist(key, tags).count.incrementAndGet();
	}

	public void addNum(String key, int value) {
		addNum(key, Utils.EMPTY_TAGS, value);
	}

	public void addNum(String key, Map<String, String> tags, int value) {
		if (!enable) {
			return;
		}
		makeSureExist(key, tags).count.addAndGet(value);
	}

	public static class Item {
		private Item() {
		}

		String key;

		ConcurrentHashMap<String, TagItem> tagItemMap = new ConcurrentHashMap<>();
		
		public String getKey() {
			return key;
		}

		public ConcurrentHashMap<String, TagItem> getTagItemMap() {
			return tagItemMap;
		}
	}

	public static class TagItem {
		private TagItem() {
		}

		String tagKey;

		AtomicInteger count = new AtomicInteger();

		public String getTagKey() {
			return tagKey;
		}

		public int getCount() {
			return count.get();
		}
	}
}
