package com.monitor.utils;

import java.util.*;

/**
 *  Map工具类
 */
public class MapUtils {

    //根据下标获取Map中的value，
    public static Map<String,Integer> getByIndex(Map<String,Integer> map,int index){
        if(map ==null||map.isEmpty() || map.size() <= 0)
            return null;
        List<String> list = new ArrayList<>();
        for(String key : map.keySet())
            list.add(key);
        Map<String, Integer> newMap = new HashMap<>();
        newMap.put(list.get(index), map.get(list.get(index)));
        return newMap;
    }
    //根据下标获取Map中的value，
    public static Map<Map<Integer,String>, Map<Integer, Integer>> getByIndexs( Map<Map<Integer,String>, Map<Integer, Integer>> map,int index){
        if(map ==null||map.isEmpty() || map.size() <= 0)
            return null;
        List<Map<Integer,String>> list = new ArrayList<>();
        for(Map<Integer,String> key : map.keySet())
            list.add(key);
        Map<Map<Integer,String>, Map<Integer, Integer>> newMap = new HashMap<>();
        newMap.put(list.get(index), map.get(list.get(index)));
        return newMap;
    }

    //对Map中的Values进行排序
    public static Map<String,Integer> MapValuesSort(Map<String, Integer> map){
        List<Map.Entry<String, Integer>> list = new LinkedList<>(map.entrySet());
        Collections.sort(list, new Comparator<Map.Entry<String, Integer>>() {
            @Override
            public int compare(Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) {
                return o1.getValue().compareTo(o2.getValue());
            }
        });

        Map<String, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }
}
