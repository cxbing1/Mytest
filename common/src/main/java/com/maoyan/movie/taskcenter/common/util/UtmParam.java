package com.maoyan.movie.taskcenter.common.util;

import com.google.common.base.Strings;
import com.meituan.mobile.movie.common.enums.ClientTypeEnum;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;

public class UtmParam implements Serializable {

    private static final long serialVersionUID = 6297921675015988611L;

    //软件版本，例如1.3.4等
    private String utmTerm = "";
    //客户端类型,例如iphone、ipad、android、wp7、androidhd等
    private String utmMedium = "";
    //用户的deviceid
    private String utmContent = "";
    //表示推广渠道，例如appstore，tongbu等
    private String utmSource = "";
    //按照数据组 stat_para_extend 的定义
    private String utmCampaign = "";

    private String uuid = "";
    private String ci = "1";
    private String clientIp = "";
    private String lng = "";
    private String lat = "";
    private String net = "";
    private String token = "";
    private String source = "";
    private String refer = "";
    private String pos = "";
    private String userid = "";
    private int channelId = 0;
    private int userFrom = 1;
    private String userAgent;
    private int index = 0;
    private String sign = "";
    private long timeStamp = 0;

    // 指纹信息
    private String fingerprint;
    // 客户端类型
    private int clientType;

    public UtmParam() {
    }

    public int getBusiness() {
        if (StringUtils.startsWith(utmCampaign, "Amovie")) {
            return 1;
        }
        if (StringUtils.startsWith(utmCampaign, "Agroup")) {
            return 2;
        }
        return 0;
    }

    public UtmParam(HttpServletRequest request) {
        if (StringUtils.isNotBlank(request.getHeader("user-agent"))) {
            userAgent = request.getHeader("user-agent");
        } else {
            userAgent = request.getParameter("user-agent");
        }
        utmTerm = request.getParameter("utm_term");
        utmMedium = request.getParameter("utm_medium");
        utmContent = request.getParameter("utm_content");
        utmSource = request.getParameter("utm_source");
        utmCampaign = request.getParameter("utm_campaign");
        uuid = request.getParameter("uuid");
        ci = request.getParameter("ci");
        if (StringUtils.isEmpty(ci) || "0".equals(ci)) {
            ci = "1";
        }
        if (StringUtils.isNotBlank(request.getHeader("index"))) {
            try {
                index = Integer.parseInt(request.getHeader("index"));
            } catch (NumberFormatException ignored) {
            }
        }
        if (StringUtils.isNotBlank(request.getHeader("timeStamp"))) {
            try {
                timeStamp = Long.parseLong(request.getHeader("timeStamp"));
            } catch (NumberFormatException ignored) {
            }
        }
        sign = request.getHeader("sign");
        lng = request.getParameter("lng");
        lat = request.getParameter("lat");
        net = request.getParameter("net");
        if (StringUtils.isNotBlank(request.getHeader("token"))) {
            token = request.getHeader("token");
        } else {
            token = request.getParameter("token");
        }
        source = request.getParameter("source");
        refer = request.getParameter("refer");
        pos = request.getParameter("pos");
        userid = request.getParameter("userid");
        clientIp = HttpUtils.getIPAddr(request);
        fingerprint = request.getParameter("fingerprint");
        if (StringUtils.isNotBlank(request.getHeader("X-Channel-ID"))) {
            try {
                channelId = Integer.parseInt(request.getParameter("channelId"));
            } catch (NumberFormatException ignored) {
            }
        }
        if (StringUtils.isNotBlank(request.getParameter("channelId"))) {
            try {
                channelId = Integer.parseInt(request.getParameter("channelId"));
            } catch (NumberFormatException ignored) {
            }
        }
        if (StringUtils.isNotBlank(request.getParameter("userFrom"))) {
            try {
                userFrom = Integer.parseInt(request.getParameter("userFrom"));
            } catch (NumberFormatException ignored) {
            }
        }
        if (StringUtils.isNotBlank(request.getParameter("clientType"))) {
            try {
                clientType = Integer.parseInt(request.getParameter("clientType"));
            } catch (NumberFormatException ignored) {
            }
        } else {
            ClientTypeEnum clientTypeEnum = ClientTypeEnum.getByClientName(utmMedium);
            if (clientTypeEnum != null) {
                clientType = clientTypeEnum.getValue();
            }
        }
    }

    public boolean isIPhone() {
        return StringUtils.equals(utmMedium, "iphone");
    }

    public boolean isAndroid() {
        return StringUtils.equals(utmMedium, "android");
    }

    public int getCityIdAsInt() {
        if (Strings.isNullOrEmpty(ci)) {
            return -1;
        }
        try {
            return Integer.parseInt(ci);
        } catch (Exception e) {
            return -1;
        }
    }

    public int getUserIdAsInt() {
        if (Strings.isNullOrEmpty(userid)) {
            return -1;
        }
        try {
            return Integer.parseInt(userid);
        } catch (Exception e) {
            return -1;
        }
    }

    public int getLngAsDouble() {
        String doubleStr = this.lng;
        double de = 0d;
        return (int) string2Double(doubleStr, de);
    }

    public int getLatAsDouble() {
        String doubleStr = this.lat;
        double de = 0d;
        return (int) string2Double(doubleStr, de);
    }

    private static double string2Double(String doubleStr, double de) {
        if (Strings.isNullOrEmpty(doubleStr)) {
            return de;
        }
        try {
            return Double.parseDouble(doubleStr);
        } catch (Exception e) {
            return de;
        }
    }

    public String getUtmTerm() {
        return utmTerm;
    }

    public void setUtmTerm(String utmTerm) {
        this.utmTerm = utmTerm;
    }

    public String getUtmMedium() {
        return utmMedium;
    }

    public void setUtmMedium(String utmMedium) {
        this.utmMedium = utmMedium;
    }

    public String getUtmContent() {
        return utmContent;
    }

    public void setUtmContent(String utmContent) {
        this.utmContent = utmContent;
    }

    public String getUtmSource() {
        return utmSource;
    }

    public void setUtmSource(String utmSource) {
        this.utmSource = utmSource;
    }

    public String getUtmCampaign() {
        return utmCampaign;
    }

    public void setUtmCampaign(String utmCampaign) {
        this.utmCampaign = utmCampaign;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getCi() {
        return ci;
    }

    public void setCi(String ci) {
        this.ci = ci;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public String getLng() {
        return lng;
    }

    public void setLng(String lng) {
        this.lng = lng;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public String getNet() {
        return net;
    }

    public void setNet(String net) {
        this.net = net;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getRefer() {
        return refer;
    }

    public void setRefer(String refer) {
        this.refer = refer;
    }

    public String getPos() {
        return pos;
    }

    public void setPos(String pos) {
        this.pos = pos;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public int getChannelId() {
        return channelId;
    }

    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    public int getUserFrom() {
        return userFrom;
    }

    public void setUserFrom(int userFrom) {
        this.userFrom = userFrom;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public long getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(long timeStamp) {
        this.timeStamp = timeStamp;
    }

    public String getFingerprint() {
        return fingerprint;
    }

    public void setFingerprint(String fingerprint) {
        this.fingerprint = fingerprint;
    }

    public int getClientType() {
        return clientType;
    }

    public void setClientType(int clientType) {
        this.clientType = clientType;
    }
}
