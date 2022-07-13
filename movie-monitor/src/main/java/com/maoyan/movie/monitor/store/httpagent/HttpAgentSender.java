package com.maoyan.movie.monitor.store.httpagent;

import com.maoyan.movie.monitor.LOG;
import com.maoyan.movie.monitor.config.MonitorConfig;
import com.maoyan.movie.monitor.util.Utils;

import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * 使用falcon的平台
 *
 */
public class HttpAgentSender {

	public static final int MAX_CHECK_CONNECTION_INTERVAL = 1000;// mills
	public static final long SEND_ITEM_INTEVAL = 100L;// mills
	public static final int MAX_SEND_ITEM_PER_WRITE = 1024;
	public final static int MAX_TOTAL_CONNECTION = 300;
	public final static int MAX_CONNECTION_PER_ROUTE = 50;
	public final static int CONNECT_TIMEOUT = 1000;
	public final static int SOCKET_TIMEOUT = 1000;
	public final static int GET_CONNECTION_TIMEOUT = 1000;

	private final MonitorConfig config;
	private BlockingQueue<Item> queue = new ArrayBlockingQueue<Item>(10000);
	private Thread t;
	private volatile boolean running;

	public HttpAgentSender(MonitorConfig config) {
		this.config = config;
	}

	public void start() {
		initWorkThread();
		LOG.info("Http Agent start.");
	}

	public void stop() {
		stopWorkThread();
		LOG.info("Http Agent stop.");
	}

	void asyncSend(String key, String value, String tags, long mills) {
		queue.offer(new Item(key, value, tags, mills));
	}

	private boolean doIOWrite(List<Item> list) {
		URL url = null;
		PrintWriter out = null;
		boolean r = true;
		HttpURLConnection conn = null;
		try {
			url = new URL(config.getUrl());
			conn = (HttpURLConnection) url.openConnection(); 
			conn.setConnectTimeout(CONNECT_TIMEOUT);
			conn.setReadTimeout(SOCKET_TIMEOUT);
			//发送POST请求必须设置如下两行
	        conn.setDoOutput(true);
	        conn.setDoInput(true);
	        //Post 请求不能使用缓存   
	        conn.setUseCaches(false); 
	        conn.setRequestMethod("POST");   
	        conn.connect();
	        //获取URLConnection对象对应的输出流
	        out = new PrintWriter(conn.getOutputStream());
	        String body = initPostParam(list);
	        out.write(body);
			out.flush();
			
			int code  = conn.getResponseCode();
			if(code > 300){
				LOG.error("Do http agent error!! return code : " + code);
			}
		} catch (Exception e) {
			LOG.debug("Do http agent error!!");
			r = false;
		} finally{
			if(out != null){
				out.close();
			}
			if(conn != null){
				conn.disconnect();
			}
		}
		
		return r;
	}

	private String initPostParam(List<Item> list) {
		// 拼接请求的参数
		// 不希望引入jsonlib依赖，所以要手拼写json
		StringBuilder data = new StringBuilder();
		String configTags = config.getTag();
		int step = config.getStep();
		data.append("[");
		for (Item item : list) {
			String key = item.key;
			if(Utils.isBlank(key)){
				continue;
			}
			data.append("{");
			data.append("\"endpoint\":\"").append(config.getEndpoint()).append("\",");
			data.append("\"metric\":\"").append(key).append("\",");
			data.append("\"value\":\"").append(item.value).append("\",");
			data.append("\"timestamp\":").append(item.mills / 1000).append(",");
			data.append("\"step\":").append(step).append(",");
			data.append("\"counterType\":\"").append("GAUGE").append("\",");
			if (!Utils.isBlank(item.tags) && !Utils.isBlank(configTags)) {
				data.append("\"tags\":\"").append(item.tags + "," + configTags).append("\"");
			} else if (!Utils.isBlank(item.tags)) {
				data.append("\"tags\":\"").append(item.tags).append("\"");
			} else if (!Utils.isBlank(configTags)) {
				data.append("\"tags\":\"").append(configTags).append("\"");
			} else {
				data.append("\"tags\":\"\"");
			}
			data.append("},");
		}
		data.deleteCharAt(data.length() - 1);
		data.append("]\n");
		return data.toString();
	}

	private void initWorkThread() {
		t = new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					while (running && !Thread.currentThread().isInterrupted()) {
						// 一定要有一个等待过程，防止线程忙碌
						// 写在前面是为了健壮，防止后面代码发生continue之类的
						try {
							// 做一个随机防止大面积io写agent
							Thread.sleep(SEND_ITEM_INTEVAL
									+ (long) (Math.random() * SEND_ITEM_INTEVAL));
						} catch (InterruptedException e) {
							LOG.error(
									"monitor http agent sender-thread is interrupted,then the sender-thread will exit.",
									e);
							Thread.currentThread().interrupt();
							break;
						}

						// 保证持有的item不超过阀值，防止因产生过快、消耗过慢、连接失败等原因造成的内存泄露
						while (queue.size() > config.getMaxItemHold()) {
							queue.poll();
						}
						// 期望在没有连接时能暂存数据，所以不使用take，take会出队列
						if (null != queue.peek()) {// 若无数据就不必进行io检查
							try {
								List<Item> list = new ArrayList<Item>();
								for (int i = 0; i < config.getMaxItemHold(); i++) {
									Item item = queue.poll();
									if (null == item) {
										break;
									}
									list.add(item);
									if (list.size() >= MAX_SEND_ITEM_PER_WRITE) {
										doIOWrite(list);
										list.clear();
									}
								}
								if (!Utils.isEmpty(list)) {
									doIOWrite(list);
								}
							} catch (Exception e) {
								LOG.debug(
										"io exception while sending items to monitor http agent  and some items are lost. "
												+ "monitor will close the connection and reconnect");
								continue;
							}
						}
					}
				} catch (Exception e) {
					LOG.error("monitor http agent sender exit.", e);
				}
			}
		});
		t.setName("Monitor Http Agent Sender for app["+ config.getUrl() + "]");
		running = true;
		t.start();
	}

	private void stopWorkThread() {
		if (!this.running) {
			this.running = false;
			try {
				this.t.join(3000);
			} catch (InterruptedException e) {
				LOG.error("HttpAgentSender stop exception.", e);
				Thread.currentThread().interrupt();
			}
		}
	}

	/**
	 * http agent 上报的数据结构
	 */
	private static class Item {
		String key;
		String value;
		String tags;
		long mills;

		private Item(String key, String value, String tags, long mills) {
			this.key = key;
			this.value = value;
			this.tags = tags;
			this.mills = mills;
		}
	}

}
