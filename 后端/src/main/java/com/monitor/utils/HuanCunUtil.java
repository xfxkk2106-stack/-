package com.monitor.utils;

import com.monitor.Iservice.IUserService;
import com.monitor.pojo.BaseDataConfigBean;
import com.monitor.pojo.RoomBean;
import com.monitor.pojo.UserBean;
import com.monitor.pojo.WarnConfigBean;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @author qxk
 * @create 2024-07-02-13:23
 * <p>
 * 将数据库信息，存放到如下容器中，获取信息时，只需获取容器中的值即可.
 * 初始化阶段，需要将其与数据库进行同步。
 * 并定期检查更新。
 */
public class HuanCunUtil {

    /*
     * user选择展示的room元素
     * u_id & rBean
     * */
    private static Map<Integer, List<RoomBean>> relatMap = new HashMap<>();

    /*
     *   user （id_key&userBean)
     * */
    private Map<Integer, UserBean> userBeanMap;

    public static Map<Integer, List<RoomBean>>  getListRoomByUId() {
        return relatMap;
    }

    public Map<Integer, UserBean> getUserBeanMap() {
        return userBeanMap;
    }

    /*
    * 数据库配置(缓存信息）
        【已初始化】
    * */
    private static BaseDataConfigBean baseDataConfigBean;

    public static BaseDataConfigBean getBaseDataConfigBean() {
        return baseDataConfigBean;
    }

    public static void setBaseDataConfigBean(BaseDataConfigBean baseDataConfigBean) {
        HuanCunUtil.baseDataConfigBean = baseDataConfigBean;
    }
}
